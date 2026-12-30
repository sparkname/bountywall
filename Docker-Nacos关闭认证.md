# Docker Nacos 关闭认证配置

## 方案1: 重启容器时禁用认证(推荐)

停止并删除当前Nacos容器:
```bash
docker stop nacos
docker rm nacos
```

重新启动Nacos容器并禁用认证:
```bash
docker run -d ^
  --name nacos ^
  -e MODE=standalone ^
  -e NACOS_AUTH_ENABLE=false ^
  -p 8848:8848 ^
  -p 9848:9848 ^
  nacos/nacos-server:latest
```

## 方案2: 修改运行中容器的配置

### 进入容器:
```bash
docker exec -it nacos bash
```

### 修改配置:
```bash
# 在容器内执行
vi /home/nacos/conf/application.properties
# 或者用 nano(如果vi不熟悉)
nano /home/nacos/conf/application.properties
```

### 找到并修改:
```properties
nacos.core.auth.enabled=false
```

### 退出容器:
```bash
exit
```

### 重启容器:
```bash
docker restart nacos
```

---

## 方案3: 在应用中使用正确的认证配置

如果你的Nacos用户名是 nacos,密码是 123456,我已经修改了配置。

但需要确认一下,让我检查当前配置...

---

## 快速诊断命令

查看Nacos容器日志:
```bash
docker logs nacos | findstr "auth"
```

查看容器配置:
```bash
docker exec nacos cat /home/nacos/conf/application.properties | findstr "auth"
```
