@echo off
chcp 65001 >nul
title 注册登录教学示例（SQL Server 版）

echo ============================================================
echo   注册与登录功能教学示例  ·  SQL Server 版
echo ============================================================
echo.
echo 启动前请确认：
echo   1. SQL Server 服务已启动（实例 SQLEXPRESS）
echo   2. 已执行 sql\auth_sqlserver.sql 建库
echo   3. application.yml 里的数据库账号密码正确
echo.
echo 访问入口：http://localhost:8090
echo 测试请求：用 IDEA 打开 api.http
echo.
echo ============================================================
echo.

REM 使用本机已安装的 Maven（原工程用的 mvnw 包装器已移除）
call mvn spring-boot:run

pause
