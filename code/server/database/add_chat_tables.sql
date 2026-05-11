-- 私聊功能数据库表
-- 创建时间：2026-04

-- 1. 私聊会话表
CREATE TABLE IF NOT EXISTS `chat_session` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '会话ID',
  `user1_id` BIGINT NOT NULL COMMENT '用户1 ID（较小的ID）',
  `user2_id` BIGINT NOT NULL COMMENT '用户2 ID（较大的ID）',
  `last_message_id` BIGINT COMMENT '最后一条消息ID',
  `last_message_time` DATETIME COMMENT '最后消息时间',
  `user1_unread_count` INT DEFAULT 0 COMMENT '用户1未读消息数',
  `user2_unread_count` INT DEFAULT 0 COMMENT '用户2未读消息数',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  UNIQUE KEY `uk_user1_user2` (`user1_id`, `user2_id`),
  INDEX `idx_user1_id` (`user1_id`),
  INDEX `idx_user2_id` (`user2_id`),
  INDEX `idx_last_message_time` (`last_message_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='私聊会话表';

-- 2. 私聊消息表
CREATE TABLE IF NOT EXISTS `chat_message` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '消息ID',
  `session_id` BIGINT NOT NULL COMMENT '会话ID',
  `from_user_id` BIGINT NOT NULL COMMENT '发送用户ID',
  `to_user_id` BIGINT NOT NULL COMMENT '接收用户ID',
  `content` TEXT COMMENT '消息内容（文本消息）',
  `image_url` VARCHAR(500) COMMENT '图片URL（图片消息）',
  `message_type` TINYINT DEFAULT 1 COMMENT '消息类型：1-文本，2-图片',
  `is_read` TINYINT DEFAULT 0 COMMENT '是否已读：0-未读，1-已读',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  INDEX `idx_session_id` (`session_id`),
  INDEX `idx_from_user_id` (`from_user_id`),
  INDEX `idx_to_user_id` (`to_user_id`),
  INDEX `idx_is_read` (`is_read`),
  INDEX `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='私聊消息表';
