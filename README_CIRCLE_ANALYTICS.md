# Uni-Bounty 社区模块 & 数据大屏模块部署指南

## 新增模块概览

### 1. bounty-circle 社区模块 (端口: 8084)

**功能特性：**
- 🔍 **失物招领**：校园最高频需求，可一键转为悬赏任务
- ⚠️ **避雷/红黑榜**：曝光"某宿舍楼外卖常被偷"等情报
- 📚 **经验分享**：老猎人分享接单攻略

**技术栈：**
- MongoDB：存储非结构化帖子/评论数据
- Redis：缓存热门帖子
- Spring Data MongoDB

### 2. bounty-analytics 数据大屏模块 (端口: 8085)

**功能特性：**
- 🗺️ **实时热力图**：地图上显示任务密集区域
- 📊 **转化漏斗**：浏览→抢单→完成→好评
- 👥 **用户画像**：土豪(只发单)、肝帝(只接单)等

**技术栈：**
- MySQL：存储事件和统计数据（可替换为 ClickHouse）
- RocketMQ：接收任务事件消息
- ECharts：前端可视化大屏
- Redis：缓存分析结果

---

## 环境准备

### 1. 必要依赖

| 组件 | 版本 | 端口 | 用途 |
|------|------|------|------|
| MongoDB | 6.0+ | 27017 | 社区模块数据存储 |
| Redis | 6.0+ | 6379 | 缓存 |
| MySQL | 8.0+ | 3306 | 分析模块数据存储 |
| RocketMQ | 5.0+ | 9876 | 事件消息 |
| Nacos | 2.0+ | 8848 | 服务注册发现 |

### 2. Docker 快速安装

```bash
# MongoDB
docker run -d --name mongodb -p 27017:27017 mongo:6.0

# 验证 MongoDB
docker exec -it mongodb mongosh
> show dbs
```

---

## 数据库初始化

### 1. 创建数据分析库

```bash
# 连接 MySQL
mysql -u root -p

# 执行初始化脚本
source sql/init_bounty_analytics.sql
```

### 2. MongoDB 自动初始化

MongoDB 数据库和集合会在首次写入时自动创建，无需手动初始化。

索引会在应用启动时自动创建（通过 `@Indexed` 注解）。

---

## 编译项目

```bash
cd uni-bounty

# 编译所有模块
mvn clean compile -DskipTests

# 或仅编译新模块
mvn clean compile -pl bounty-circle,bounty-analytics -am
```

---

## 启动服务

### 启动顺序

```
1. Nacos (8848)
2. MySQL (3306)
3. MongoDB (27017)
4. Redis (6379)
5. RocketMQ (9876)
6. bounty-user (8081)
7. bounty-task (8082)
8. bounty-wallet (8083)
9. bounty-circle (8084)     <- 新增
10. bounty-analytics (8085)  <- 新增
11. bounty-gateway (8080)
```

### 启动命令

```bash
# 启动社区模块
cd bounty-circle
mvn spring-boot:run

# 启动数据分析模块 (新终端)
cd bounty-analytics
mvn spring-boot:run
```

---

## API 测试

### 社区模块 API

```bash
# 1. 发布失物招领帖子
curl -X POST http://localhost:8080/circle/posts \
  -H "Content-Type: application/json" \
  -H "X-User-Id: 1" \
  -H "X-User-Name: 测试用户" \
  -d '{
    "title": "图书馆丢了一张饭卡",
    "content": "今天下午在图书馆三楼自习室丢了饭卡，卡号123456",
    "category": "LOST_FOUND",
    "location": "图书馆三楼",
    "tags": ["饭卡", "图书馆"]
  }'

# 2. 查询帖子列表
curl "http://localhost:8080/circle/posts?category=LOST_FOUND&page=0&size=10"

# 3. 搜索帖子
curl "http://localhost:8080/circle/search?keyword=饭卡"

# 4. 发表评论
curl -X POST http://localhost:8080/circle/posts/{postId}/comments \
  -H "Content-Type: application/json" \
  -H "X-User-Id: 2" \
  -d '{"content": "我好像在门口看到过"}'

# 5. 点赞
curl -X POST http://localhost:8080/circle/posts/{postId}/like \
  -H "X-User-Id: 2"

# 6. 获取分类统计
curl http://localhost:8080/circle/stats/categories
```

### 数据分析模块 API

```bash
# 1. 访问数据大屏 (浏览器打开)
http://localhost:8080/analytics/dashboard

# 2. 获取大屏数据
curl http://localhost:8080/analytics/api/dashboard

# 3. 获取热力图数据
curl http://localhost:8080/analytics/api/heatmap

# 4. 获取漏斗数据
curl http://localhost:8080/analytics/api/funnel

# 5. 获取实时GMV
curl http://localhost:8080/analytics/api/realtime/gmv

# 6. 获取用户排行榜
curl http://localhost:8080/analytics/api/leaderboards

# 7. 手动记录事件 (测试用)
curl -X POST "http://localhost:8080/analytics/api/events?eventType=VIEW&taskId=1&userId=2&location=图书馆"
```

---

## 数据大屏预览

访问 `http://localhost:8085/analytics/dashboard` 或通过 Gateway `http://localhost:8080/analytics/dashboard`

大屏包含：
- **核心指标卡片**：今日任务数、抢单数、完成数、GMV
- **任务趋势图**：近7天任务量和GMV柱状图+折线图
- **转化漏斗**：浏览→抢单→完成→好评转化率
- **用户画像饼图**：土豪/肝帝/均衡型/新手分布
- **热门地点柱状图**：TOP10高频地点
- **猎人排行榜**：接单量和收入排名

---

## 常见问题

### 1. MongoDB 连接失败

```
确认 MongoDB 已启动: docker ps | grep mongo
确认端口可访问: telnet localhost 27017
检查防火墙设置
```

### 2. 大屏页面空白

```
打开浏览器开发者工具查看控制台错误
确认 ECharts CDN 可访问
检查 API 返回数据是否正常
```

### 3. 事件数据不更新

```
确认 RocketMQ 已启动
检查 analytics 模块日志是否收到消息
确认 task 模块发送了事件消息
```

---

## 架构图

```
                          ┌─────────────────┐
                          │   前端 APP      │
                          └────────┬────────┘
                                   │
                          ┌────────▼────────┐
                          │  Gateway :8080  │
                          └────────┬────────┘
                                   │
          ┌────────────────────────┼────────────────────────┐
          │                        │                        │
   ┌──────▼──────┐         ┌──────▼──────┐         ┌──────▼──────┐
   │ bounty-user │         │ bounty-task │         │bounty-wallet│
   │    :8081    │         │    :8082    │         │    :8083    │
   └──────┬──────┘         └──────┬──────┘         └──────┬──────┘
          │                        │                        │
          └────────────────┬──────┴────────────────────────┘
                           │
                    ┌──────▼──────┐
                    │   MySQL     │
                    └─────────────┘

   ┌──────────────┐         ┌──────────────┐
   │bounty-circle │         │ bounty-      │
   │    :8084     │         │ analytics    │
   │              │         │    :8085     │
   └──────┬───────┘         └──────┬───────┘
          │                        │
   ┌──────▼───────┐         ┌──────▼───────┐
   │   MongoDB    │         │    MySQL     │
   │   :27017     │         │  (analytics) │
   └──────────────┘         └──────────────┘
```
