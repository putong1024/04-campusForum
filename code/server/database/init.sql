/*
 Navicat Premium Data Transfer

 Source Server         : 本地连接
 Source Server Type    : MySQL
 Source Server Version : 80033
 Source Host           : localhost:3306
 Source Schema         : 2026_07_code

 Target Server Type    : MySQL
 Target Server Version : 80033
 File Encoding         : 65001

 Date: 01/03/2026 13:44:21
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for admin
-- ----------------------------
DROP TABLE IF EXISTS `admin`;
CREATE TABLE `admin`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT '管理员ID',
  `username` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '用户名',
  `password` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '密码（加密）',
  `real_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '真实姓名',
  `email` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '邮箱',
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '手机号',
  `status` tinyint(0) DEFAULT 1 COMMENT '状态：0-禁用，1-正常',
  `create_time` datetime(0) DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime(0) DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `username`(`username`) USING BTREE,
  INDEX `idx_username`(`username`) USING BTREE,
  INDEX `idx_status`(`status`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '管理员表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of admin
-- ----------------------------
INSERT INTO `admin` VALUES (1, 'admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iwK8p6wPa', '系统管理员', NULL, NULL, 1, '2026-03-01 12:36:05', '2026-03-01 12:36:05');

-- ----------------------------
-- Table structure for campus_notice
-- ----------------------------
DROP TABLE IF EXISTS `campus_notice`;
CREATE TABLE `campus_notice`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `type` tinyint(0) NOT NULL COMMENT '类型：1-校历，2-校车时间，3-校园地图',
  `title` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '标题',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci COMMENT '内容',
  `file_url` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '文件URL',
  `image_url` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '图片URL',
  `is_enabled` tinyint(0) DEFAULT 1 COMMENT '是否启用：0-禁用，1-启用',
  `create_time` datetime(0) DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime(0) DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_type`(`type`) USING BTREE,
  INDEX `idx_is_enabled`(`is_enabled`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '校园公告表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for comment
-- ----------------------------
DROP TABLE IF EXISTS `comment`;
CREATE TABLE `comment`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT '评论ID',
  `post_id` bigint(0) NOT NULL COMMENT '帖子ID',
  `user_id` bigint(0) DEFAULT NULL COMMENT '用户ID（匿名评论为NULL）',
  `parent_id` bigint(0) DEFAULT 0 COMMENT '父评论ID（0表示顶级评论）',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '评论内容',
  `is_anonymous` tinyint(0) DEFAULT 0 COMMENT '是否匿名：0-否，1-是',
  `status` tinyint(0) DEFAULT 1 COMMENT '状态：0-删除，1-正常',
  `like_count` int(0) DEFAULT 0 COMMENT '点赞数',
  `create_time` datetime(0) DEFAULT CURRENT_TIMESTAMP COMMENT '评论时间',
  `update_time` datetime(0) DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_post_id`(`post_id`) USING BTREE,
  INDEX `idx_user_id`(`user_id`) USING BTREE,
  INDEX `idx_parent_id`(`parent_id`) USING BTREE,
  INDEX `idx_status`(`status`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '评论表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for comment_like
-- ----------------------------
DROP TABLE IF EXISTS `comment_like`;
CREATE TABLE `comment_like`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `comment_id` bigint(0) NOT NULL COMMENT '评论ID',
  `user_id` bigint(0) NOT NULL COMMENT '用户ID',
  `create_time` datetime(0) DEFAULT CURRENT_TIMESTAMP COMMENT '点赞时间',
  `update_time` datetime(0) DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_comment_user`(`comment_id`, `user_id`) USING BTREE,
  INDEX `idx_comment_id`(`comment_id`) USING BTREE,
  INDEX `idx_user_id`(`user_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '评论点赞表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for errand
-- ----------------------------
DROP TABLE IF EXISTS `errand`;
CREATE TABLE `errand`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `user_id` bigint(0) NOT NULL COMMENT '发布用户ID',
  `type` tinyint(0) NOT NULL COMMENT '类型：1-需求，2-服务',
  `title` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '标题',
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci COMMENT '描述',
  `location` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '地点',
  `deadline` datetime(0) DEFAULT NULL COMMENT '截止时间',
  `fee` decimal(10, 2) DEFAULT NULL COMMENT '费用',
  `contact` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '联系方式',
  `status` tinyint(0) DEFAULT 1 COMMENT '状态：1-进行中，2-已完成，3-已取消',
  `create_time` datetime(0) DEFAULT CURRENT_TIMESTAMP COMMENT '发布时间',
  `update_time` datetime(0) DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_id`(`user_id`) USING BTREE,
  INDEX `idx_type`(`type`) USING BTREE,
  INDEX `idx_status`(`status`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '跑腿需求表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for flea_market
-- ----------------------------
DROP TABLE IF EXISTS `flea_market`;
CREATE TABLE `flea_market`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `user_id` bigint(0) NOT NULL COMMENT '用户ID',
  `item_name` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '物品名称',
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci COMMENT '物品描述',
  `price` decimal(10, 2) DEFAULT NULL COMMENT '价格',
  `images` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci COMMENT '图片URL列表（JSON格式）',
  `contact` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '联系方式',
  `status` tinyint(0) DEFAULT 1 COMMENT '状态：1-上架，2-下架，3-删除',
  `create_time` datetime(0) DEFAULT CURRENT_TIMESTAMP COMMENT '发布时间',
  `update_time` datetime(0) DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_id`(`user_id`) USING BTREE,
  INDEX `idx_status`(`status`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '跳蚤市场表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for forum_section
-- ----------------------------
DROP TABLE IF EXISTS `forum_section`;
CREATE TABLE `forum_section`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT '板块ID',
  `name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '板块名称',
  `description` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '板块描述',
  `icon` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '板块图标',
  `type` tinyint(0) DEFAULT 1 COMMENT '板块类型：1-普通板块，2-表白墙板块',
  `is_anonymous` tinyint(0) DEFAULT 0 COMMENT '是否强制匿名：0-否，1-是',
  `is_enabled` tinyint(0) DEFAULT 1 COMMENT '是否启用：0-禁用，1-启用',
  `sort_order` int(0) DEFAULT 0 COMMENT '排序顺序',
  `post_count` int(0) DEFAULT 0 COMMENT '帖子数量',
  `create_time` datetime(0) DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime(0) DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_type`(`type`) USING BTREE,
  INDEX `idx_is_enabled`(`is_enabled`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 8 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '论坛板块表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of forum_section
-- ----------------------------
INSERT INTO `forum_section` VALUES (1, '表白墙', '匿名表白，传递心意', NULL, 2, 1, 1, 1, 0, '2026-03-01 12:36:05', '2026-03-01 12:36:05');
INSERT INTO `forum_section` VALUES (2, '跳蚤市场', '二手物品交易', NULL, 1, 0, 1, 2, 0, '2026-03-01 12:36:05', '2026-03-01 12:36:05');
INSERT INTO `forum_section` VALUES (3, '跑腿', '跑腿需求与服务', NULL, 1, 0, 1, 3, 0, '2026-03-01 12:36:05', '2026-03-01 12:36:05');
INSERT INTO `forum_section` VALUES (4, '组局', '拼车、游戏、外出组局', NULL, 1, 0, 1, 4, 0, '2026-03-01 12:36:05', '2026-03-01 12:36:05');
INSERT INTO `forum_section` VALUES (5, '学习服务', '资料分享、答疑、经验交流', NULL, 1, 0, 1, 5, 0, '2026-03-01 12:36:05', '2026-03-01 12:36:05');
INSERT INTO `forum_section` VALUES (6, '校园公告', '校历、校车时间、校园地图', NULL, 1, 0, 1, 6, 0, '2026-03-01 12:36:05', '2026-03-01 12:36:05');
INSERT INTO `forum_section` VALUES (7, '失物招领', '失物与招领信息', NULL, 1, 0, 1, 7, 0, '2026-03-01 12:36:05', '2026-03-01 12:36:05');

-- ----------------------------
-- Table structure for group_activity
-- ----------------------------
DROP TABLE IF EXISTS `group_activity`;
CREATE TABLE `group_activity`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `user_id` bigint(0) NOT NULL COMMENT '发起用户ID',
  `category` tinyint(0) NOT NULL COMMENT '类别：1-拼车，2-游戏组局，3-外出组局，4-其他',
  `title` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '标题',
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci COMMENT '描述',
  `location` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '地点',
  `activity_time` datetime(0) DEFAULT NULL COMMENT '活动时间',
  `max_participants` int(0) DEFAULT NULL COMMENT '最大参与人数',
  `current_participants` int(0) DEFAULT 0 COMMENT '当前参与人数',
  `contact` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '联系方式',
  `status` tinyint(0) DEFAULT 1 COMMENT '状态：1-招募中，2-已满员，3-已结束，4-已取消',
  `create_time` datetime(0) DEFAULT CURRENT_TIMESTAMP COMMENT '发布时间',
  `update_time` datetime(0) DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_id`(`user_id`) USING BTREE,
  INDEX `idx_category`(`category`) USING BTREE,
  INDEX `idx_status`(`status`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '组局表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for group_activity_participant
-- ----------------------------
DROP TABLE IF EXISTS `group_activity_participant`;
CREATE TABLE `group_activity_participant`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `activity_id` bigint(0) NOT NULL COMMENT '组局ID',
  `user_id` bigint(0) NOT NULL COMMENT '参与用户ID',
  `create_time` datetime(0) DEFAULT CURRENT_TIMESTAMP COMMENT '参与时间',
  `update_time` datetime(0) DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_activity_user`(`activity_id`, `user_id`) USING BTREE,
  INDEX `idx_activity_id`(`activity_id`) USING BTREE,
  INDEX `idx_user_id`(`user_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '组局参与表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for lost_found
-- ----------------------------
DROP TABLE IF EXISTS `lost_found`;
CREATE TABLE `lost_found`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `user_id` bigint(0) NOT NULL COMMENT '用户ID',
  `type` tinyint(0) NOT NULL COMMENT '类型：1-失物，2-招领',
  `item_name` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '物品名称',
  `location` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '丢失/拾取地点',
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci COMMENT '物品描述',
  `images` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci COMMENT '图片URL列表（JSON格式）',
  `contact` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '联系方式',
  `status` tinyint(0) DEFAULT 1 COMMENT '状态：1-招领中，2-已找回，3-已下架',
  `create_time` datetime(0) DEFAULT CURRENT_TIMESTAMP COMMENT '发布时间',
  `update_time` datetime(0) DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_id`(`user_id`) USING BTREE,
  INDEX `idx_type`(`type`) USING BTREE,
  INDEX `idx_status`(`status`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '失物招领表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for message
-- ----------------------------
DROP TABLE IF EXISTS `message`;
CREATE TABLE `message`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT '消息ID',
  `from_user_id` bigint(0) DEFAULT NULL COMMENT '发送用户ID（系统消息为NULL）',
  `to_user_id` bigint(0) NOT NULL COMMENT '接收用户ID',
  `type` tinyint(0) NOT NULL COMMENT '消息类型：1-私信，2-@提醒，3-点赞，4-评论，5-系统通知',
  `related_id` bigint(0) DEFAULT NULL COMMENT '关联ID（帖子ID、评论ID等）',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci COMMENT '消息内容',
  `is_read` tinyint(0) DEFAULT 0 COMMENT '是否已读：0-未读，1-已读',
  `create_time` datetime(0) DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime(0) DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_to_user_id`(`to_user_id`) USING BTREE,
  INDEX `idx_type`(`type`) USING BTREE,
  INDEX `idx_is_read`(`is_read`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '消息表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for post
-- ----------------------------
DROP TABLE IF EXISTS `post`;
CREATE TABLE `post`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT '帖子ID',
  `section_id` bigint(0) NOT NULL COMMENT '板块ID',
  `user_id` bigint(0) DEFAULT NULL COMMENT '用户ID（匿名帖子为NULL）',
  `title` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '标题',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '内容',
  `images` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci COMMENT '图片URL列表（JSON格式）',
  `is_anonymous` tinyint(0) DEFAULT 0 COMMENT '是否匿名：0-否，1-是',
  `status` tinyint(0) DEFAULT 0 COMMENT '状态：0-待审核，1-正常，2-下架，3-删除',
  `audit_status` tinyint(0) DEFAULT 0 COMMENT '审核状态：0-待审核，1-通过，2-拒绝',
  `audit_reason` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '审核原因',
  `view_count` int(0) DEFAULT 0 COMMENT '浏览量',
  `like_count` int(0) DEFAULT 0 COMMENT '点赞数',
  `comment_count` int(0) DEFAULT 0 COMMENT '评论数',
  `is_top` tinyint(0) DEFAULT 0 COMMENT '是否置顶：0-否，1-是',
  `is_hot` tinyint(0) DEFAULT 0 COMMENT '是否热门：0-否，1-是',
  `create_time` datetime(0) DEFAULT CURRENT_TIMESTAMP COMMENT '发布时间',
  `update_time` datetime(0) DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_section_id`(`section_id`) USING BTREE,
  INDEX `idx_user_id`(`user_id`) USING BTREE,
  INDEX `idx_status`(`status`) USING BTREE,
  INDEX `idx_audit_status`(`audit_status`) USING BTREE,
  INDEX `idx_create_time`(`create_time`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '帖子表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for post_favorite
-- ----------------------------
DROP TABLE IF EXISTS `post_favorite`;
CREATE TABLE `post_favorite`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `post_id` bigint(0) NOT NULL COMMENT '帖子ID',
  `user_id` bigint(0) NOT NULL COMMENT '用户ID',
  `create_time` datetime(0) DEFAULT CURRENT_TIMESTAMP COMMENT '收藏时间',
  `update_time` datetime(0) DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_post_user`(`post_id`, `user_id`) USING BTREE,
  INDEX `idx_post_id`(`post_id`) USING BTREE,
  INDEX `idx_user_id`(`user_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '帖子收藏表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for post_like
-- ----------------------------
DROP TABLE IF EXISTS `post_like`;
CREATE TABLE `post_like`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `post_id` bigint(0) NOT NULL COMMENT '帖子ID',
  `user_id` bigint(0) NOT NULL COMMENT '用户ID',
  `create_time` datetime(0) DEFAULT CURRENT_TIMESTAMP COMMENT '点赞时间',
  `update_time` datetime(0) DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_post_user`(`post_id`, `user_id`) USING BTREE,
  INDEX `idx_post_id`(`post_id`) USING BTREE,
  INDEX `idx_user_id`(`user_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '帖子点赞表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for study_service
-- ----------------------------
DROP TABLE IF EXISTS `study_service`;
CREATE TABLE `study_service`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `user_id` bigint(0) NOT NULL COMMENT '用户ID',
  `type` tinyint(0) NOT NULL COMMENT '类型：1-资料分享，2-答疑专区，3-经验分享',
  `title` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '标题',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci COMMENT '内容',
  `files` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci COMMENT '文件URL列表（JSON格式）',
  `images` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci COMMENT '图片URL列表（JSON格式）',
  `category` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '分类（如：课件、复习资料、选课经验、考试经验等）',
  `view_count` int(0) DEFAULT 0 COMMENT '浏览量',
  `like_count` int(0) DEFAULT 0 COMMENT '点赞数',
  `download_count` int(0) DEFAULT 0 COMMENT '下载量',
  `status` tinyint(0) DEFAULT 1 COMMENT '状态：1-正常，2-下架',
  `create_time` datetime(0) DEFAULT CURRENT_TIMESTAMP COMMENT '发布时间',
  `update_time` datetime(0) DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_id`(`user_id`) USING BTREE,
  INDEX `idx_type`(`type`) USING BTREE,
  INDEX `idx_status`(`status`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '学习服务表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for system_statistics
-- ----------------------------
DROP TABLE IF EXISTS `system_statistics`;
CREATE TABLE `system_statistics`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `stat_date` date NOT NULL COMMENT '统计日期',
  `user_count` int(0) DEFAULT 0 COMMENT '用户总数',
  `post_count` int(0) DEFAULT 0 COMMENT '帖子总数',
  `comment_count` int(0) DEFAULT 0 COMMENT '评论总数',
  `section_count` int(0) DEFAULT 0 COMMENT '板块总数',
  `create_time` datetime(0) DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_stat_date`(`stat_date`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '系统统计表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for user
-- ----------------------------
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `student_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '学号',
  `username` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '用户名',
  `password` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '密码（加密）',
  `nickname` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '昵称',
  `avatar` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '头像URL',
  `signature` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '个性签名',
  `email` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '邮箱',
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '手机号',
  `status` tinyint(0) DEFAULT 1 COMMENT '状态：0-封禁，1-正常，2-禁言',
  `mute_end_time` datetime(0) DEFAULT NULL COMMENT '禁言结束时间（NULL表示永久禁言）',
  `mute_reason` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '禁言原因',
  `post_count` int(0) DEFAULT 0 COMMENT '发帖数量',
  `comment_count` int(0) DEFAULT 0 COMMENT '评论数量',
  `follower_count` int(0) DEFAULT 0 COMMENT '粉丝数量',
  `following_count` int(0) DEFAULT 0 COMMENT '关注数量',
  `create_time` datetime(0) DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
  `update_time` datetime(0) DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `username`(`username`) USING BTREE,
  UNIQUE INDEX `student_id`(`student_id`) USING BTREE,
  INDEX `idx_student_id`(`student_id`) USING BTREE,
  INDEX `idx_username`(`username`) USING BTREE,
  INDEX `idx_status`(`status`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '学生用户表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for user_follow
-- ----------------------------
DROP TABLE IF EXISTS `user_follow`;
CREATE TABLE `user_follow`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `user_id` bigint(0) NOT NULL COMMENT '用户ID',
  `follow_user_id` bigint(0) NOT NULL COMMENT '关注的用户ID',
  `create_time` datetime(0) DEFAULT CURRENT_TIMESTAMP COMMENT '关注时间',
  `update_time` datetime(0) DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_user_follow`(`user_id`, `follow_user_id`) USING BTREE,
  INDEX `idx_user_id`(`user_id`) USING BTREE,
  INDEX `idx_follow_user_id`(`follow_user_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '用户关注关系表' ROW_FORMAT = Dynamic;

SET FOREIGN_KEY_CHECKS = 1;
