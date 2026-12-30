-- ===================================
-- Uni-Bounty 数据库初始化脚本
-- 阶段四：钱包服务数据库
-- ===================================

-- 创建数据库
CREATE DATABASE IF NOT EXISTS `bounty_wallet` 
DEFAULT CHARACTER SET utf8mb4 
DEFAULT COLLATE utf8mb4_unicode_ci;

USE `bounty_wallet`;

-- 钱包交易记录表
DROP TABLE IF EXISTS `wallet_transaction`;
CREATE TABLE `wallet_transaction` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '交易ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `amount` DECIMAL(10, 2) NOT NULL COMMENT '金额',
  `type` VARCHAR(20) NOT NULL COMMENT '交易类型：DEPOSIT-托管扣款, EARN-入账, REFUND-退款',
  `task_id` BIGINT NOT NULL COMMENT '关联任务ID',
  `status` INT DEFAULT 1 COMMENT '状态：0-失败, 1-成功',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `remark` VARCHAR(255) COMMENT '备注',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_task_id` (`task_id`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='钱包交易记录表';

-- 用户余额表（冗余设计，也可以直接使用 user 表的 balance 字段）
DROP TABLE IF EXISTS `user_balance`;
CREATE TABLE `user_balance` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `balance` DECIMAL(10, 2) DEFAULT 0.00 COMMENT '可用余额',
  `frozen_balance` DECIMAL(10, 2) DEFAULT 0.00 COMMENT '冻结余额',
  `total_income` DECIMAL(10, 2) DEFAULT 0.00 COMMENT '累计收入',
  `total_expense` DECIMAL(10, 2) DEFAULT 0.00 COMMENT '累计支出',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户余额表';

-- Seata AT 模式需要的 undo_log 表
DROP TABLE IF EXISTS `undo_log`;
CREATE TABLE `undo_log` (
  `id` BIGINT(20) NOT NULL AUTO_INCREMENT,
  `branch_id` BIGINT(20) NOT NULL,
  `xid` VARCHAR(100) NOT NULL,
  `context` VARCHAR(128) NOT NULL,
  `rollback_info` LONGBLOB NOT NULL,
  `log_status` INT(11) NOT NULL,
  `log_created` DATETIME NOT NULL,
  `log_modified` DATETIME NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `ux_undo_log` (`xid`, `branch_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Seata AT 模式 undo_log 表';

-- 初始化用户余额（对应 user 表的用户）
INSERT INTO `user_balance` (`user_id`, `balance`, `frozen_balance`) VALUES
(1, 100.00, 0.00),
(2, 200.00, 0.00),
(3, 0.00, 0.00);

-- 查看数据
SELECT * FROM `user_balance`;
