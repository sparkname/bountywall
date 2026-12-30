# Uni-Bounty 阶段一部署指南

## 环境准备

### 1. 安装 Nacos
```bash
# 下载 Nacos 2.x 版本
# 官网: https://nacos.io/zh-cn/

# Windows 启动命令
cd nacos/bin
startup.cmd -m standalone

# Linux/Mac 启动命令
cd nacos/bin
sh startup.sh -m standalone

# 访问 Nacos 控制台
http://localhost:8848/nacos
用户名: nacos
密码: nacos
```

### 2. 安装 MySQL
```bash
# 确保 MySQL 8.0+ 已安装并启动
# 执行数据库初始化脚本
mysql -u root -p < sql/init_bounty_user.sql
```

## 服务启动顺序

### 1. 启动 Nacos
确保 Nacos 服务已启动并可访问 http://localhost:8848/nacos

### 2. 启动 User 服务
```bash
cd bounty-user
mvn clean package
java -jar target/bounty-user-1.0-SNAPSHOT.jar

# 或者使用 IDE 直接运行 BountyUserApplication
```

### 3. 启动 Gateway 服务
```bash
cd bounty-gateway
mvn clean package
java -jar target/bounty-gateway-1.0-SNAPSHOT.jar

# 或者使用 IDE 直接运行 BountyGatewayApplication
```

## 服务验证

### 1. 检查服务注册
访问 Nacos 控制台，确认以下服务已注册：
- bounty-gateway (8080)
- bounty-user (8081)

### 2. 测试用户登录接口
```bash
# 通过 Gateway 访问登录接口（无需 userId header）
curl -X POST http://localhost:8080/users/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "20230001",
    "password": "123456"
  }'

# 预期返回：
{
  "code": 200,
  "message": "success",
  "data": {
    "userId": 1,
    "username": "20230001",
    "token": "USER_TOKEN_1",
    "role": "STUDENT",
    "reputationScore": 100
  }
}
```

### 3. 测试用户注册接口
```bash
curl -X POST http://localhost:8080/users/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "20230003",
    "password": "123456"
  }'
```

### 4. 测试 Gateway 身份认证
```bash
# 不带 userId header 访问（应该被拦截）
curl -X GET http://localhost:8080/users/1

# 预期返回 401 Unauthorized

# 带 userId header 访问（应该成功）
curl -X GET http://localhost:8080/users/1 \
  -H "userId: 1"

# 预期返回用户信息
```

## 项目结构说明

```
uni-bounty/
├── bounty-gateway/          # 网关服务 (8080)
│   └── filter/
│       └── AuthGlobalFilter # 全局身份认证过滤器
├── bounty-user/             # 用户服务 (8081)
│   ├── controller/          # 控制器层
│   ├── service/             # 服务层
│   ├── mapper/              # 数据访问层
│   ├── entity/              # 实体类
│   └── dto/                 # 数据传输对象
└── sql/                     # 数据库脚本
    └── init_bounty_user.sql
```

## 核心功能说明

### 1. 服务注册与发现
- 使用 Nacos 作为注册中心
- Gateway 和 User 服务自动注册到 Nacos
- Gateway 通过服务名路由到 User 服务

### 2. 身份认证（阶段一简化版）
- **白名单机制**：登录、注册接口无需认证
- **Header 校验**：其他接口需要在 Header 中携带 `userId`
- **后续升级**：阶段二会升级为 JWT Token 认证

### 3. 用户登录
- 登录成功返回模拟 Token（格式：`USER_TOKEN_{userId}`）
- 返回用户基本信息（ID、用户名、角色、信誉分）

## 配置说明

### Gateway 配置 (application.properties)
```properties
server.port=8080
spring.cloud.nacos.discovery.server-addr=127.0.0.1:8848
# 路由配置：/users/** -> bounty-user 服务
```

### User 服务配置 (application.properties)
```properties
server.port=8081
spring.cloud.nacos.discovery.server-addr=127.0.0.1:8848
# MySQL 连接配置
spring.datasource.url=jdbc:mysql://localhost:3306/bounty_user
```

## 常见问题

### 1. Nacos 无法启动
- 检查 8848 端口是否被占用
- 确保 JDK 版本 >= 8

### 2. 服务无法注册到 Nacos
- 检查 Nacos 服务是否启动
- 检查网络连接和防火墙设置

### 3. Gateway 无法路由到 User 服务
- 确认 User 服务已在 Nacos 中注册
- 检查 Gateway 路由配置是否正确

### 4. 数据库连接失败
- 检查 MySQL 服务是否启动
- 确认数据库用户名密码是否正确
- 确认数据库 `bounty_user` 是否已创建

## 下一步计划

阶段一完成后，下一步将进入：
- **阶段二**：任务中心 + Redis 缓存
- **阶段三**：高并发抢单 + RocketMQ 消息队列
- **阶段四**：钱包结算 + Seata 分布式事务
