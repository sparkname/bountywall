@echo off
chcp 65001 >nul
echo ========================================
echo Uni-Bounty 快速启动脚本
echo ========================================
echo.

echo 检查 Nacos 是否运行...
timeout /t 1 >nul

echo [1/4] 启动 bounty-gateway (端口 8080)
start "Gateway-8080" cmd /k "cd bounty-gateway && mvn spring-boot:run"
timeout /t 5 >nul

echo [2/4] 启动 bounty-user (端口 8081)
start "User-8081" cmd /k "cd bounty-user && mvn spring-boot:run"
timeout /t 5 >nul

echo [3/4] 启动 bounty-task (端口 8082)
start "Task-8082" cmd /k "cd bounty-task && mvn spring-boot:run"
timeout /t 5 >nul

echo [4/4] 启动 bounty-wallet (端口 8083)
start "Wallet-8083" cmd /k "cd bounty-wallet && mvn spring-boot:run"

echo.
echo ========================================
echo 所有服务已在新窗口中启动
echo.
echo 预计 60 秒后可访问:
echo   - Gateway: http://localhost:8080
echo   - Nacos:   http://127.0.0.1:8848/nacos
echo.
echo 注意: 请确保 Nacos、MySQL、Redis 已启动
echo 按任意键退出...
echo ========================================
pause >nul
