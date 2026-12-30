# Uni-Bounty 阶段二部署指南

## 阶段二目标

实现任务发布与管理功能，集成阿里云 OSS 存储图片，使用 Nacos Config 进行动态配置管理。

## 新增功能

1. **任务发布**：发布者可以创建任务，支持图片上传
2. **文件上传**：集成阿里云 OSS 存储任务附图
3. **任务查询**：查询待抢单任务、我发布的任务、我接取的任务
4. **任务抢单**：用户可以抢单（接取任务）
5. **动态配置**：使用 Nacos Config 管理 OSS 配置，支持热更新

## 环境准备

### 1. 继续使用阶段一的基础设施
- Nacos（8848）
- MySQL（3306）
- Gateway（8080）
- User 服务（8081）

### 2. 准备阿里云 OSS（或使用 MinIO 本地测试）

#### 方案一：使用阿里云 OSS（推荐生产环境）
```
1. 登录阿里云控制台
2. 开通对象存储 OSS 服务
3. 创建 Bucket（如：uni-bounty）
4. 获取 AccessKey ID 和 AccessKey Secret
5. 记录 Endpoint（如：oss-cn-hangzhou.aliyuncs.com）
```

#### 方案二：使用 MinIO 本地测试（推荐开发环境）
```bash
# 下载 MinIO
# Windows: https://dl.min.io/server/minio/release/windows-amd64/minio.exe

# 启动 MinIO
minio.exe server C:\minio-data --console-address :9001

# 访问控制台
http://localhost:9001
默认账号: minioadmin
默认密码: minioadmin

# 创建 Bucket: uni-bounty
# 获取 Access Key 和 Secret Key
```

### 3. 初始化任务数据库
```bash
mysql -u root -p < sql/init_bounty_task.sql
```

## 配置 Nacos Config

### 1. 登录 Nacos 控制台
```
http://localhost:8848/nacos
用户名: nacos
密码: nacos
```

### 2. 创建配置文件

**配置管理 -> 配置列表 -> 创建配置**

- **Data ID**: `bounty-task-dev.yaml`
- **Group**: `DEFAULT_GROUP`
- **配置格式**: `YAML`
- **配置内容**:

```yaml
# OSS 配置（阿里云）
oss:
  endpoint: oss-cn-hangzhou.aliyuncs.com
  accessKeyId: your-access-key-id
  accessKeySecret: your-access-key-secret
  bucketName: uni-bounty
  prefix: task-images/
  urlPrefix: https://uni-bounty.oss-cn-hangzhou.aliyuncs.com

# 或者使用 MinIO 本地配置
# oss:
#   endpoint: http://localhost:9000
#   accessKeyId: minioadmin
#   accessKeySecret: minioadmin
#   bucketName: uni-bounty
#   prefix: task-images/
#   urlPrefix: http://localhost:9000/uni-bounty
```

点击"发布"保存配置。

### 3. 测试动态配置刷新

启动 Task 服务后，可以在 Nacos 控制台修改 OSS 配置，服务会自动刷新配置（无需重启）。

查看日志确认配置刷新：
```
Refresh keys changed: [oss.endpoint, oss.accessKeyId, ...]
```

## 服务启动

### 1. 启动顺序
```
1. Nacos (8848)
2. MySQL (3306)
3. User 服务 (8081) - 已在阶段一启动
4. Task 服务 (8082) - 新增
5. Gateway (8080) - 已在阶段一启动
```

### 2. 启动 Task 服务
```bash
cd bounty-task
mvn clean package
java -jar target/bounty-task-1.0-SNAPSHOT.jar

# 或使用 IDE 运行 BountyTaskApplication
```

### 3. 验证服务注册
访问 Nacos 控制台，确认以下服务已注册：
- bounty-gateway (8080)
- bounty-user (8081)
- bounty-task (8082) ✨ 新增

## API 测试

### 1. 发布任务（不带图片）
```bash
curl -X POST http://localhost:8080/tasks/json \
  -H "Content-Type: application/json" \
  -H "userId: 1" \
  -d '{
    "title": "帮忙取快递",
    "description": "图书馆一楼快递站取快递",
    "bounty": 5.00,
    "deadline": "2025-12-11T18:00:00"
  }'
```

### 2. 发布任务（带图片上传）
```bash
# 使用 multipart/form-data 格式
curl -X POST http://localhost:8080/tasks \
  -H "userId: 1" \
  -F "title=代购午餐" \
  -F "description=帮忙带一份食堂的盖浇饭" \
  -F "bounty=8.00" \
  -F "deadline=2025-12-10T12:30:00" \
  -F "image=@/path/to/image.jpg"
```

### 3. 单独上传图片
```bash
curl -X POST http://localhost:8080/tasks/upload \
  -H "userId: 1" \
  -F "file=@/path/to/image.jpg"

# 返回图片 URL
{
  "code": 200,
  "message": "success",
  "data": "https://uni-bounty.oss-cn-hangzhou.aliyuncs.com/task-images/xxx.jpg"
}
```

### 4. 查询待抢单任务
```bash
curl -X GET http://localhost:8080/tasks/waiting
```

### 5. 查询我发布的任务
```bash
curl -X GET http://localhost:8080/tasks/published \
  -H "userId: 1"
```

### 6. 查询我接取的任务
```bash
curl -X GET http://localhost:8080/tasks/taken \
  -H "userId: 2"
```

### 7. 查询任务详情
```bash
curl -X GET http://localhost:8080/tasks/1 \
  -H "userId: 1"
```

### 8. 抢单（接取任务）
```bash
curl -X POST http://localhost:8080/tasks/1/take \
  -H "userId: 2"
```

### 9. 取消任务
```bash
curl -X POST http://localhost:8080/tasks/1/cancel \
  -H "userId: 1"
```

## 任务状态说明

| 状态码 | 状态名称 | 说明 |
|--------|----------|------|
| 0 | 待抢单 | 任务已发布，等待用户接单 |
| 1 | 进行中 | 任务已被接取，正在进行 |
| 2 | 待验收 | 任务已完成，等待发布者验收 |
| 3 | 已完成 | 任务验收通过，已完成 |
| -1 | 已取消 | 任务已取消 |

## 核心技术实现

### 1. Nacos Config 动态配置
- 使用 `@RefreshScope` 注解支持配置热更新
- OSS 配置存储在 Nacos Config 中
- 修改配置后无需重启服务即可生效

### 2. 阿里云 OSS 文件上传
- 使用阿里云 OSS SDK 上传文件
- 支持自动生成唯一文件名（UUID）
- 返回文件访问 URL 存入数据库

### 3. MultipartFile 文件上传
- Controller 接收 `MultipartFile` 类型参数
- 支持 `multipart/form-data` 格式
- 配置文件大小限制（10MB）

### 4. 任务状态管理
- 使用枚举类管理任务状态
- 发布任务默认状态为"待抢单"（0）
- 抢单后状态变为"进行中"（1）

## 项目结构（新增）

```
bounty-task/                   # 任务服务 (8082)
├── config/
│   └── OSSProperties         # OSS 配置类（@RefreshScope）
├── controller/
│   └── TaskController        # 任务控制器
├── service/
│   ├── OSSService           # OSS 服务接口
│   ├── TaskService          # 任务服务接口
│   └── impl/
│       ├── OSSServiceImpl   # OSS 服务实现
│       └── TaskServiceImpl  # 任务服务实现
├── mapper/
│   └── TaskMapper           # 任务数据访问层
├── entity/
│   └── Task                 # 任务实体类
├── dto/
│   ├── Result               # 统一响应
│   └── TaskPublishRequest   # 发布任务请求
└── enums/
    └── TaskStatus           # 任务状态枚举
```

## 动态配置演示

### 测试配置热更新（无需重启）

1. **启动 Task 服务**
2. **在 Nacos 控制台修改 OSS 配置**：
   - 修改 `oss.endpoint`
   - 点击"发布"
3. **查看服务日志**：
   ```
   Refresh keys changed: [oss.endpoint]
   ```
4. **调用文件上传接口**：
   - 使用新配置的 endpoint 上传文件
   - 无需重启服务

## 常见问题

### 1. OSS 上传失败
- 检查 AccessKey 和 SecretKey 是否正确
- 检查 Bucket 名称和 Endpoint 是否正确
- 检查 Bucket 权限设置（公共读）

### 2. Nacos Config 不生效
- 确认配置文件名称：`bounty-task-dev.yaml`
- 确认 Group 为：`DEFAULT_GROUP`
- 确认配置格式为：`YAML`
- 检查 `bootstrap.properties` 中的配置

### 3. 文件大小限制
- 默认限制 10MB
- 可在 `application.properties` 中修改：
  ```properties
  spring.servlet.multipart.max-file-size=20MB
  spring.servlet.multipart.max-request-size=20MB
  ```

### 4. Gateway 无法路由到 Task 服务
- 确认 Task 服务已在 Nacos 注册
- 检查 Gateway 路由配置：`/tasks/** -> bounty-task`

## 下一步计划

阶段二完成后，下一步将进入：
- **阶段三**：高并发抢单 + RocketMQ 消息队列 + Redis 缓存
- **阶段四**：钱包结算 + Seata 分布式事务
- **阶段五**：链路追踪 + 性能监控

## 阶段二完成清单 ✅

- [x] 创建 bounty-task 服务（8082）
- [x] 集成 Nacos Config 动态配置
- [x] 集成阿里云 OSS 文件存储
- [x] 实现任务发布（支持文件上传）
- [x] 实现任务查询（待抢单、我发布的、我接取的）
- [x] 实现任务抢单功能
- [x] 实现任务取消功能
- [x] 使用 @RefreshScope 支持配置热更新
- [x] Gateway 路由配置（/tasks/** -> bounty-task）
- [x] 数据库表设计（task 表）
- [x] 完整的分层架构（Controller/Service/Mapper）
