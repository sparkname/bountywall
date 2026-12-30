# 关闭 Nacos 认证 - 操作步骤

## 第1步: 停止 Nacos
在 Nacos 的命令行窗口按 **Ctrl+C** 停止服务

## 第2步: 修改配置文件
找到你的 Nacos 安装目录(可能是以下位置之一):
- `D:\nacos\conf\application.properties`
- `C:\nacos\conf\application.properties`
- 或者你解压 Nacos 的其他位置

用记事本打开 `conf\application.properties`,找到或添加以下内容:

```properties
### 关闭认证(开发环境推荐)
nacos.core.auth.enabled=false
```

如果文件中已经有 `nacos.core.auth.enabled=true`,改成 `false`

## 第3步: 重启 Nacos
在 Nacos 目录的 `bin` 文件夹中,双击或运行:
```bash
startup.cmd -m standalone
```

## 第4步: 验证认证已关闭
访问 http://127.0.0.1:8848/nacos
- ✅ 如果直接进入控制台(不需要登录) = 成功
- ❌ 如果仍需要输入账号密码 = 需要重新检查配置

## 第5步: 启动微服务
回到 uni-bounty 目录,运行:
```bash
.\start_all.bat
```

等待60秒,然后访问 http://127.0.0.1:8848/nacos 查看服务列表,应该看到4个服务全部注册成功!

---

## 如果找不到 Nacos 目录
在 PowerShell 中运行:
```powershell
Get-Process | Where-Object {$_.ProcessName -like "*nacos*" -or $_.ProcessName -like "*java*"} | Select-Object ProcessName, Path
```

或者搜索文件:
```powershell
Get-ChildItem -Path C:\ -Filter "application.properties" -Recurse -ErrorAction SilentlyContinue | Where-Object {$_.FullName -like "*nacos*conf*"}
```
