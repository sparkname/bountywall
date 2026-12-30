-- ===================================
-- Uni-Bounty 数据库初始化脚本
-- 阶段二：任务中心数据库
-- ===================================

-- 创建数据库
CREATE DATABASE IF NOT EXISTS `bounty_task` 
DEFAULT CHARACTER SET utf8mb4 
DEFAULT COLLATE utf8mb4_unicode_ci;

USE `bounty_task`;

-- 任务表
DROP TABLE IF EXISTS `task`;
CREATE TABLE `task` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '任务ID',
  `publisher_id` BIGINT NOT NULL COMMENT '发布者ID',
  `hunter_id` BIGINT DEFAULT NULL COMMENT '抢单者ID（接单人）',
  `title` VARCHAR(100) NOT NULL COMMENT '任务标题',
  `description` TEXT COMMENT '任务描述',
  `bounty` DECIMAL(10, 2) NOT NULL COMMENT '赏金金额',
  `status` INT DEFAULT 0 COMMENT '任务状态：0-待抢单, 1-进行中, 2-待验收, 3-已完成, -1-已取消',
  `image_url` VARCHAR(255) COMMENT '任务附图URL',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deadline` DATETIME COMMENT '截止时间',
  PRIMARY KEY (`id`),
  KEY `idx_publisher_id` (`publisher_id`),
  KEY `idx_hunter_id` (`hunter_id`),
  KEY `idx_status` (`status`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='任务表';

-- 插入测试数据
INSERT INTO `task` (`publisher_id`, `title`, `description`, `bounty`, `status`, `deadline`) VALUES
(1, '帮忙取快递', '图书馆一楼快递站取快递，编号：SF123456', 5.00, 0, '2025-12-11 18:00:00'),
(1, '代购午餐', '帮忙带一份食堂的盖浇饭', 8.00, 0, '2025-12-10 12:30:00'),
(2, '打印文件', '图书馆三楼打印10页资料', 3.00, 0, '2025-12-10 16:00:00');

-- 查看数据
SELECT * FROM `task`;
