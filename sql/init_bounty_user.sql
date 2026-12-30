-- ===================================
-- Uni-Bounty 数据库初始化脚本
-- 阶段一：用户中心数据库
-- ===================================

-- 创建数据库
CREATE DATABASE IF NOT EXISTS `bounty_user` 
DEFAULT CHARACTER SET utf8mb4 
DEFAULT COLLATE utf8mb4_unicode_ci;

USE `bounty_user`;

-- 用户表
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `username` VARCHAR(50) NOT NULL COMMENT '用户名（学号）',
  `password` VARCHAR(100) NOT NULL COMMENT '密码',
  `role` VARCHAR(20) DEFAULT 'STUDENT' COMMENT '角色：STUDENT-学生，TEACHER-教师，ADMIN-管理员',
  `balance` DECIMAL(10, 2) DEFAULT 0.00 COMMENT '余额（冗余字段，实际在钱包服务）',
  `reputation_score` INT DEFAULT 100 COMMENT '信誉分',
  `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`),
  KEY `idx_role` (`role`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 插入测试数据
INSERT INTO `user` (`username`, `password`, `role`, `balance`, `reputation_score`) VALUES
('20230001', '123456', 'STUDENT', 100.00, 100),
('20230002', '123456', 'STUDENT', 200.00, 95),
('teacher01', '123456', 'TEACHER', 0.00, 100);

-- 查看数据
SELECT * FROM `user`;
