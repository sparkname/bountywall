-- ========================================
-- Uni-Bounty 数据分析模块数据库初始化脚本
-- ========================================

-- 创建数据库
CREATE DATABASE IF NOT EXISTS `bounty_analytics` 
DEFAULT CHARACTER SET utf8mb4 
DEFAULT COLLATE utf8mb4_unicode_ci;

USE `bounty_analytics`;

-- ========================================
-- 任务事件表（核心数据表）
-- 记录任务生命周期中的所有事件
-- ========================================
DROP TABLE IF EXISTS `task_event`;
CREATE TABLE `task_event` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '事件ID',
    `event_type` VARCHAR(32) NOT NULL COMMENT '事件类型: VIEW/GRAB/COMPLETE/RATE/CANCEL/PUBLISH',
    `task_id` BIGINT NOT NULL COMMENT '任务ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `user_type` VARCHAR(16) COMMENT '用户类型: PUBLISHER/HUNTER',
    `bounty` DECIMAL(10, 2) COMMENT '涉及赏金',
    `latitude` DOUBLE COMMENT '纬度',
    `longitude` DOUBLE COMMENT '经度',
    `location` VARCHAR(255) COMMENT '地点描述',
    `event_time` DATETIME NOT NULL COMMENT '事件时间',
    `event_date` VARCHAR(10) NOT NULL COMMENT '事件日期(用于分区查询)',
    `extra_data` TEXT COMMENT '额外数据(JSON)',
    PRIMARY KEY (`id`),
    KEY `idx_event_type_date` (`event_type`, `event_date`),
    KEY `idx_task_id` (`task_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_event_date` (`event_date`),
    KEY `idx_location` (`location`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='任务事件表';

-- ========================================
-- 用户统计表
-- 存储用户维度的聚合数据
-- ========================================
DROP TABLE IF EXISTS `user_stats`;
CREATE TABLE `user_stats` (
    `id` BIGINT NOT NULL COMMENT '用户ID(主键)',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `publish_count` INT DEFAULT 0 COMMENT '发布任务数',
    `grab_count` INT DEFAULT 0 COMMENT '接单数',
    `complete_count` INT DEFAULT 0 COMMENT '完成任务数',
    `total_publish_bounty` DECIMAL(12, 2) DEFAULT 0 COMMENT '累计发布赏金',
    `total_earn_bounty` DECIMAL(12, 2) DEFAULT 0 COMMENT '累计赚取赏金',
    `good_rate_count` INT DEFAULT 0 COMMENT '好评数',
    `bad_rate_count` INT DEFAULT 0 COMMENT '差评数',
    `profile_type` VARCHAR(32) COMMENT '用户画像类型: TYCOON/LIVER_KING/BALANCED/BEGINNER/ACTIVE',
    `update_time` DATETIME COMMENT '最后更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_profile_type` (`profile_type`),
    KEY `idx_grab_count` (`grab_count`),
    KEY `idx_total_earn` (`total_earn_bounty`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户统计表';

-- ========================================
-- 插入测试数据
-- ========================================

-- 插入一些模拟事件数据
INSERT INTO `task_event` (`event_type`, `task_id`, `user_id`, `user_type`, `bounty`, `latitude`, `longitude`, `location`, `event_time`, `event_date`) VALUES
-- 今天的数据
('PUBLISH', 1, 1, 'PUBLISHER', 10.00, 31.2345, 121.4567, '图书馆', NOW(), DATE_FORMAT(NOW(), '%Y-%m-%d')),
('VIEW', 1, 2, 'HUNTER', NULL, 31.2345, 121.4567, '图书馆', NOW(), DATE_FORMAT(NOW(), '%Y-%m-%d')),
('GRAB', 1, 2, 'HUNTER', 10.00, 31.2345, 121.4567, '图书馆', NOW(), DATE_FORMAT(NOW(), '%Y-%m-%d')),
('COMPLETE', 1, 2, 'HUNTER', 10.00, 31.2345, 121.4567, '图书馆', NOW(), DATE_FORMAT(NOW(), '%Y-%m-%d')),
('RATE', 1, 1, 'PUBLISHER', NULL, NULL, NULL, NULL, NOW(), DATE_FORMAT(NOW(), '%Y-%m-%d')),

('PUBLISH', 2, 1, 'PUBLISHER', 8.00, 31.2350, 121.4570, '食堂', NOW(), DATE_FORMAT(NOW(), '%Y-%m-%d')),
('VIEW', 2, 3, 'HUNTER', NULL, 31.2350, 121.4570, '食堂', NOW(), DATE_FORMAT(NOW(), '%Y-%m-%d')),
('VIEW', 2, 4, 'HUNTER', NULL, 31.2350, 121.4570, '食堂', NOW(), DATE_FORMAT(NOW(), '%Y-%m-%d')),
('GRAB', 2, 3, 'HUNTER', 8.00, 31.2350, 121.4570, '食堂', NOW(), DATE_FORMAT(NOW(), '%Y-%m-%d')),

('PUBLISH', 3, 2, 'PUBLISHER', 5.00, 31.2360, 121.4580, '快递站', NOW(), DATE_FORMAT(NOW(), '%Y-%m-%d')),
('VIEW', 3, 5, 'HUNTER', NULL, 31.2360, 121.4580, '快递站', NOW(), DATE_FORMAT(NOW(), '%Y-%m-%d'));

-- 插入用户统计数据
INSERT INTO `user_stats` (`id`, `user_id`, `publish_count`, `grab_count`, `complete_count`, `total_publish_bounty`, `total_earn_bounty`, `good_rate_count`, `profile_type`, `update_time`) VALUES
(1, 1, 15, 0, 0, 150.00, 0, 0, 'TYCOON', NOW()),
(2, 2, 2, 25, 22, 20.00, 220.00, 18, 'LIVER_KING', NOW()),
(3, 3, 5, 8, 7, 50.00, 56.00, 5, 'BALANCED', NOW()),
(4, 4, 1, 2, 2, 10.00, 16.00, 1, 'BEGINNER', NOW()),
(5, 5, 12, 15, 14, 120.00, 105.00, 12, 'ACTIVE', NOW());

-- 查看数据
SELECT '===== 任务事件统计 =====' AS '';
SELECT event_type, COUNT(*) as count FROM task_event GROUP BY event_type;

SELECT '===== 用户画像分布 =====' AS '';
SELECT profile_type, COUNT(*) as count FROM user_stats GROUP BY profile_type;
