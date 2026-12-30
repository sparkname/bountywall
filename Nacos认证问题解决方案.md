# Nacos "user not found!" 错误解决方案

## 问题原因
Nacos 2.x 默认开启了认证模式,但你的服务配置无法正确连接。

## 解决方案(3选1)

### 方案1: 关闭Nacos认证(推荐用于开发环境)

找到Nacos安装目录下的 `conf/application.properties`,修改:

```properties
# 关闭认证
nacos.core.auth.enabled=false
```

**重启Nacos后,当前配置即可正常使用(已移除username/password)。**

---

### 方案2: 配置正确的认证信息

如果必须使用认证,需要:

1. 确认Nacos的用户名密码(默认 nacos/nacos)
2. 在每个服务的 application.properties 添加:

```properties
spring.cloud.nacos.username=nacos
spring.cloud.nacos.password=nacos
```

注意:是 `spring.cloud.nacos.username` 不是 `spring.cloud.nacos.discovery.username`

---

### 方案3: 检查Nacos配置文件

打开 `nacos/conf/application.properties`,检查:

```properties
# 如果这行是 true,说明开启了认证
nacos.core.auth.enabled=true

# 如果开启认证,还需要配置:
nacos.core.auth.server.identity.key=serverIdentity
nacos.core.auth.server.identity.value=security
nacos.core.auth.plugin.nacos.token.secret.key=SecretKey012345678901234567890123456789012345678901234567890123456789
```

## 推荐操作步骤

**立即执行:**

1. 找到Nacos目录(通常是 `D:\nacos\` 或 `C:\nacos\`)
2. 打开 `conf\application.properties`
3. 添加或修改这一行:
   ```properties
   nacos.core.auth.enabled=false
   ```
4. 重启Nacos:
   - 在Nacos窗口按 `Ctrl+C` 停止
   - 重新运行 `startup.cmd -m standalone`

5. 等待30秒后,在uni-bounty目录重新运行:
   ```bash
   .\start_all.bat
   ```

## 验证方法

访问 http://127.0.0.1:8848/nacos
- 如果直接进入控制台(不需要登录) = 认证已关闭 ✅
- 如果需要输入用户名密码 = 认证仍开启
