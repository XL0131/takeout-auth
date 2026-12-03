/* =============================================================
   注册与登录教学示例 —— SQL Server 版数据库初始化脚本
   （原文件 sql/auth.sql 为 MySQL 版，此处已改写为 T-SQL）

   用法：
     1) 命令行：sqlcmd -S localhost\SQLEXPRESS -U sa -P 123456 -C -f 65001 -i sql/auth_sqlserver.sql
     2) SSMS / Navicat：打开本文件，全选执行

   与 MySQL 版的三处差异：
     1. AUTO_INCREMENT  →  IDENTITY(1,1)
     2. `user` 反引号    →  [user] 方括号（user 是 T-SQL 保留字）
     3. DATETIME + NOW() →  DATETIME2 + SYSDATETIME()
   ============================================================= */

IF DB_ID('takeout_auth') IS NULL
BEGIN
    CREATE DATABASE takeout_auth;
END
GO

USE takeout_auth;
GO

/* 重复执行时先删表，保证脚本幂等 */
IF OBJECT_ID('employee', 'U') IS NOT NULL DROP TABLE employee;
IF OBJECT_ID('[user]', 'U') IS NOT NULL DROP TABLE [user];
GO

/* -------------------------------------------------------------
   1. 管理端员工账号
   ------------------------------------------------------------- */
CREATE TABLE employee (
    id          BIGINT       IDENTITY(1,1) NOT NULL PRIMARY KEY,
    username    VARCHAR(32)  NOT NULL,
    password    VARCHAR(100) NOT NULL,
    name        VARCHAR(32)  NOT NULL,
    phone       VARCHAR(20)  NULL DEFAULT NULL,
    role        VARCHAR(20)  NOT NULL DEFAULT 'EMPLOYEE',
    status      INT          NOT NULL DEFAULT 1,
    create_time DATETIME2    NULL DEFAULT NULL,
    update_time DATETIME2    NULL DEFAULT NULL,
    /* ★ 唯一约束：并发注册同名账号时，第二条 insert 会被数据库直接拒绝 */
    CONSTRAINT uk_employee_username UNIQUE (username)
);
GO

/* -------------------------------------------------------------
   2. 用户端用户（表名必须加方括号）
   ------------------------------------------------------------- */
CREATE TABLE [user] (
    id          BIGINT       IDENTITY(1,1) NOT NULL PRIMARY KEY,
    phone       VARCHAR(20)  NOT NULL,
    name        VARCHAR(32)  NULL DEFAULT NULL,
    avatar      VARCHAR(255) NULL DEFAULT NULL,
    create_time DATETIME2    NULL DEFAULT NULL,
    /* ★ 唯一约束：同一个手机号只能注册一次 */
    CONSTRAINT uk_user_phone UNIQUE (phone)
);
GO

/* -------------------------------------------------------------
   3. 演示数据：三个管理端账号，密码都是 123456
      下面这串是 123456 经 BCrypt 加盐哈希后的结果（60 个字符）
   ------------------------------------------------------------- */
INSERT INTO employee (username, password, name, phone, role, status, create_time, update_time) VALUES
('admin',    '$2a$10$sYWRqiynSNyM.w9EYZMxqOBMDKKLMe6hlm5r.rXtT8XOAyH5okdG.', '超级管理员', '13800000000', 'ADMIN',    1, SYSDATETIME(), SYSDATETIME()),
('manager',  '$2a$10$sYWRqiynSNyM.w9EYZMxqOBMDKKLMe6hlm5r.rXtT8XOAyH5okdG.', '门店店长',   '13800000001', 'EMPLOYEE', 1, SYSDATETIME(), SYSDATETIME()),
('disabled', '$2a$10$sYWRqiynSNyM.w9EYZMxqOBMDKKLMe6hlm5r.rXtT8XOAyH5okdG.', '已停用账号', '13800000009', 'EMPLOYEE', 0, SYSDATETIME(), SYSDATETIME());
GO

/* 用户端不预置数据：首次用手机号登录时会自动注册 */

PRINT '=== takeout_auth 数据库初始化完成 ===';
SELECT username, name, role, status FROM employee ORDER BY id;
GO
