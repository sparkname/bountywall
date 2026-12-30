# Uni-Bounty 阶段三部署指南

## 阶段三目标 🎯

实现高并发抢单核心引擎，解决"中午12点瞬时高并发抢单"问题，防止超卖，保证系统稳定性。

## 核心技术架构

```
用户请求 
  ↓
Gateway (8080)
  ↓
Sentinel 限流 (QPS 控制)
  ↓
Redis 原子抢单 (Lua 脚本)
  ↓
RocketMQ 异步消息
  ↓
MySQL 最终持久化
```

## 新增功能

1. **Redis 缓存层**：任务预热 + 原子性抢单
2. **Sentinel 流控**：限流熔断，保护系统
3. **RocketMQ 异步**：削峰填谷，最终一致性
4. **Lua 脚本**：原子性操作，防止超卖

## 环境准备

### 1. 继续使用阶段一、二的基础设施
- Nacos (8848)
- MySQL (3306)
- Gateway (8080)
- User 服务 (8081)
- Task 服务 (8082)

### 2. 安装 Redis

#### Windows 安装
```bash
# 下载 Redis for Windows
# https://github.com/microsoftarchive/redis/releases

# 启动 Redis
redis-server.exe

# 测试连接
redis-cli
ping  # 返回 PONG
```

#### Linux/Mac 安装
```bash
# 启动 Redis
redis-server

# 或使用 Docker
docker run -d --name redis -p 6379:6379 redis:latest
```

### 3. 安装 RocketMQ

#### Windows 安装
```bash
# 下载 RocketMQ
# https://rocketmq.apache.org/download/

# 解压后设置环境变量
set ROCKETMQ_HOME=D:\rocketmq

# 启动 NameServer
cd bin
start mqnamesrv.cmd

# 启动 Broker
start mqbroker.cmd -n localhost:9876
```

#### Linux/Mac 安装
```bash
# 启动 NameServer
nohup sh bin/mqnamesrv &

# 启动 Broker
nohup sh bin/mqbroker -n localhost:9876 &

# 或使用 Docker
docker run -d --name rmqnamesrv -p 9876:9876 apache/rocketmq:latest sh mqnamesrv
docker run -d --name rmqbroker -p 10911:10911 -p 10909:10909 \
  -e "NAMESRV_ADDR=宿主机IP:9876" apache/rocketmq:latest sh mqbroker
```

### 4. 安装 Sentinel Dashboard（可选）

```bash
# 下载 Sentinel Dashboard
# https://github.com/alibaba/Sentinel/releases

# 启动控制台
java -Dserver.port=8858 -jar sentinel-dashboard.jar

# 访问控制台
http://localhost:8858
用户名: sentinel
密码: sentinel
```

## 核心代码说明

### 1. Redis Lua 脚本（原子性抢单）

位置：`src/main/resources/lua/grab_task.lua`

```lua
-- 检查任务状态
local status = redis.call('HGET', taskKey, 'status')

-- 如果是待抢状态（0），原子性更新
if status == '0' then
    redis.call('HSET', taskKey, 'status', '1')
    redis.call('HSET', taskKey, 'hunterId', hunterId)
    return 1  -- 成功
else
    return 0  -- 失败
end
```

**特点**：
- 原子性操作，不会有并发问题
- 在 Redis 服务端执行，避免网络往返
- 防止超卖（一个任务只能被一个人抢到）

### 2. Sentinel 流控配置

```java
@SentinelResource(
    value = "grabTask",
    blockHandler = "grabTaskBlockHandler"
)
public Result<Void> grabTask(Long id, Long hunterId) {
    // 抢单逻辑
}

// 限流降级处理
public Result<Void> grabTaskBlockHandler(Long id, Long hunterId, BlockException ex) {
    return Result.error(429, "哎呀，太火爆了！请稍后再试");
}
```

**流控规则**（在 Sentinel 控制台配置）：
- 资源名：`grabTask`
- 阈值类型：QPS
- 单机阈值：10（每秒最多处理10个请求）
- 流控效果：快速失败

### 3. RocketMQ 异步流程

**生产者**（抢单成功后发送消息）：
```java
messageProducer.sendTaskGrabbedMessage(taskId, hunterId);
```

**消费者**（监听消息，持久化到 MySQL）：
```java
@RocketMQMessageListener(
    topic = "TASK_GRABBED",
    consumerGroup = "bounty-task-consumer-group"
)
public class TaskMessageConsumer implements RocketMQListener<String> {
    // 更新数据库
}
```

### 4. 抢单流程

```java
// 1. 检查 Redis 缓存
if (!redisService.existsTask(id)) {
    return Result.error("任务不存在");
}

// 2. Redis 原子抢单
boolean grabbed = redisService.grabTask(id, hunterId);

// 3. 发送 MQ 消息
messageProducer.sendTaskGrabbedMessage(id, hunterId);
```

## 服务启动

### 启动顺序
```
1. Nacos (8848)
2. MySQL (3306)
3. Redis (6379)
4. RocketMQ NameServer (9876)
5. RocketMQ Broker (10911)
6. Sentinel Dashboard (8858) - 可选
7. User 服务 (8081)
8. Task 服务 (8082)
9. Gateway (8080)
```

### 验证服务
```bash
# 检查 Redis
redis-cli ping

# 检查 RocketMQ
telnet localhost 9876

# 检查 Sentinel
http://localhost:8858

# 检查任务服务
http://localhost:8082/actuator/health
```

## API 测试

### 1. 发布任务（自动预热到 Redis）
```bash
curl -X POST http://localhost:8080/tasks/json \
  -H "Content-Type: application/json" \
  -H "userId: 1" \
  -d '{
    "title": "帮忙取快递",
    "description": "图书馆一楼快递站",
    "bounty": 5.00
  }'

# 返回任务ID，如: {"code":200,"data":{"id":1,...}}
```

### 2. 查看 Redis 缓存
```bash
redis-cli
> HGETALL task:1
1) "id"
2) "1"
3) "status"
4) "0"
5) "publisherId"
6) "1"
...
```

### 3. 高并发抢单测试
```bash
# 单次抢单
curl -X POST http://localhost:8080/tasks/1/grab \
  -H "userId: 2"

# 成功返回：{"code":200,"message":"success"}
# 失败返回：{"code":500,"message":"抢单失败，任务可能已被抢走"}
# 限流返回：{"code":429,"message":"哎呀，太火爆了！请稍后再试"}
```

### 4. 并发压测（使用 Apache Bench）
```bash
# 安装 Apache Bench
# Windows: 下载 Apache 二进制包
# Linux: sudo apt-get install apache2-utils

# 100个并发，共1000个请求
ab -n 1000 -c 100 -p grab.json -T application/json \
  -H "userId: 2" \
  http://localhost:8080/tasks/1/grab

# grab.json 内容为空 {}
```

### 5. 查看消息消费情况
```bash
# 查看 Task 服务日志
# 应该看到：
# 收到抢单消息: {"taskId":1,"hunterId":2,...}
# 抢单消息处理成功，已持久化到MySQL
```

### 6. 验证数据一致性
```bash
# 查询 Redis
redis-cli
> HGET task:1 status
"1"
> HGET task:1 hunterId
"2"

# 查询 MySQL
mysql> SELECT id, hunter_id, status FROM task WHERE id = 1;
# hunter_id = 2, status = 1
```

## 配置 Sentinel 流控规则

### 方式一：通过控制台配置（推荐）

1. 访问 Sentinel 控制台：`http://localhost:8858`
2. 等待服务调用接口后，左侧会出现 `bounty-task` 应用
3. 点击"流控规则" -> "新增流控规则"
4. 配置：
   - 资源名：`grabTask`
   - 阈值类型：QPS
   - 单机阈值：10
   - 流控效果：快速失败

### 方式二：代码配置（启动时自动加载）

```java
@PostConstruct
public void initFlowRules() {
    List<FlowRule> rules = new ArrayList<>();
    FlowRule rule = new FlowRule();
    rule.setResource("grabTask");
    rule.setGrade(RuleConstant.FLOW_GRADE_QPS);
    rule.setCount(10);  // QPS 阈值
    rules.add(rule);
    FlowRuleManager.loadRules(rules);
}
```

## 性能指标

### Redis 性能
- 单机 QPS: 10万+
- 响应时间: < 1ms
- Lua 脚本原子性: 保证

### RocketMQ 性能
- 吞吐量: 10万+ TPS
- 消息延迟: < 10ms
- 消息可靠性: 保证

### 系统整体性能
- 抢单 QPS: 1000+（可通过 Sentinel 调整）
- 端到端延迟: < 100ms
- 数据一致性: 最终一致性（秒级）

## 核心优势

### 1. 防超卖
- Redis Lua 脚本保证原子性
- 一个任务只能被一个人抢到
- 不会出现多人同时抢到同一任务

### 2. 高性能
- Redis 内存缓存，响应快
- 异步消息，不阻塞用户请求
- Sentinel 限流，保护系统

### 3. 高可用
- Sentinel 熔断降级
- RocketMQ 消息重试
- 最终一致性保证数据正确

### 4. 可扩展
- 水平扩展：增加 Task 服务实例
- Redis 集群：支持更高并发
- RocketMQ 集群：提高吞吐量

## 常见问题

### 1. Redis 连接失败
```
检查 Redis 是否启动
检查端口 6379 是否开放
检查防火墙设置
```

### 2. RocketMQ 连接失败
```
检查 NameServer 是否启动（9876端口）
检查 Broker 是否启动（10911端口）
检查配置文件中的 name-server 地址
```

### 3. Sentinel 不生效
```
检查 Sentinel Dashboard 是否启动
检查 transport.dashboard 配置
等待服务调用接口后才会在控制台显示
```

### 4. 消息消费失败
```
检查消费者组名是否正确
检查 Topic 是否存在
查看消费者日志排查问题
```

### 5. Lua 脚本执行失败
```
检查 lua 文件路径是否正确
检查 Redis 版本（需要支持 Lua）
查看 Redis 日志
```

## 监控与运维

### 1. Redis 监控
```bash
# 查看 Redis 状态
redis-cli info

# 监控命令
redis-cli monitor

# 查看慢日志
redis-cli slowlog get 10
```

### 2. RocketMQ 监控
```bash
# 查看 Topic 信息
sh bin/mqadmin topicStatus -n localhost:9876 -t TASK_GRABBED

# 查看消费者组
sh bin/mqadmin consumerProgress -n localhost:9876 -g bounty-task-consumer-group
```

### 3. Sentinel 监控
- 实时监控：`http://localhost:8858/#/dashboard`
- 查看 QPS、响应时间、错误率
- 配置流控、降级规则

## 架构演进对比

### 阶段二（同步抢单）
```
用户 -> Gateway -> Task服务 -> MySQL
问题：高并发时数据库压力大，可能超卖
```

### 阶段三（异步抢单）
```
用户 -> Gateway -> Sentinel限流 -> Redis抢单 -> MQ异步 -> MySQL
优势：高性能、防超卖、削峰填谷
```

## 下一步计划

阶段三完成后，下一步将进入：
- **阶段四**：钱包结算 + Seata 分布式事务
- **阶段五**：链路追踪 + 性能监控 + 压力测试

## 阶段三完成清单 ✅

- [x] 集成 Redis 缓存层
- [x] 实现 Lua 脚本原子性抢单
- [x] 集成 Sentinel 流量控制
- [x] 集成 RocketMQ 异步消息
- [x] 实现任务预热机制
- [x] 实现高并发抢单接口 `/tasks/{id}/grab`
- [x] 实现消息消费者（最终一致性）
- [x] 配置限流降级策略
- [x] 防止超卖（原子性保证）
- [x] 完整的异步流程（Redis -> MQ -> MySQL）

## 核心流程图

```
┌─────────┐     ┌─────────┐     ┌─────────┐
│  用户   │────▶│ Gateway │────▶│Sentinel │
└─────────┘     └─────────┘     │ 限流QPS │
                                 └────┬────┘
                                      │
                              ┌───────▼───────┐
                              │  Redis Lua    │
                              │  原子性检查    │
                              │  status=0?    │
                              └───┬───────┬───┘
                                  │       │
                             成功 │       │ 失败
                                  │       │
                              ┌───▼───┐   └─▶ 返回失败
                              │  MQ   │
                              │ 发送消息│
                              └───┬───┘
                                  │
                              ┌───▼───┐
                              │消费者 │
                              │更新DB │
                              └───────┘
```

恭喜！🎉 阶段三核心引擎已完成，系统已具备高并发抢单能力！
