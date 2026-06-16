/*
 Navicat Premium Data Transfer

 Source Server         : Root
 Source Server Type    : MySQL
 Source Server Version : 80406 (8.4.6)
 Source Host           : localhost:3306
 Source Schema         : taskmanager

 Target Server Type    : MySQL
 Target Server Version : 80406 (8.4.6)
 File Encoding         : 65001

 Date: 24/12/2025 16:12:55
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for attachments
-- ----------------------------
DROP TABLE IF EXISTS `attachments`;
CREATE TABLE `attachments`  (
  `attachment_id` int NOT NULL AUTO_INCREMENT COMMENT '附件ID',
  `task_id` int NOT NULL COMMENT '任务ID',
  `uploader_id` int NOT NULL COMMENT '上传人ID',
  `file_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '文件名',
  `file_path` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '文件路径',
  `file_size` bigint NOT NULL COMMENT '文件大小(字节)',
  `file_type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '文件类型',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '上传时间',
  PRIMARY KEY (`attachment_id`) USING BTREE,
  INDEX `idx_task`(`task_id` ASC) USING BTREE,
  INDEX `idx_uploader`(`uploader_id` ASC) USING BTREE,
  CONSTRAINT `attachments_ibfk_1` FOREIGN KEY (`task_id`) REFERENCES `tasks` (`task_id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `attachments_ibfk_2` FOREIGN KEY (`uploader_id`) REFERENCES `users` (`user_id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 3 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '附件表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of attachments
-- ----------------------------

-- ----------------------------
-- Table structure for backup_records
-- ----------------------------
DROP TABLE IF EXISTS `backup_records`;
CREATE TABLE `backup_records`  (
  `backup_id` int NOT NULL AUTO_INCREMENT COMMENT '备份ID',
  `backup_name` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '备份文件名',
  `backup_path` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '备份路径',
  `backup_size` bigint NULL DEFAULT NULL COMMENT '备份大小(字节)',
  `created_by` int NOT NULL COMMENT '创建人ID',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '备份时间',
  PRIMARY KEY (`backup_id`) USING BTREE,
  INDEX `created_by`(`created_by` ASC) USING BTREE,
  INDEX `idx_created`(`created_at` ASC) USING BTREE,
  CONSTRAINT `backup_records_ibfk_1` FOREIGN KEY (`created_by`) REFERENCES `users` (`user_id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '数据备份记录表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of backup_records
-- ----------------------------

-- ----------------------------
-- Table structure for comments
-- ----------------------------
DROP TABLE IF EXISTS `comments`;
CREATE TABLE `comments`  (
  `comment_id` int NOT NULL AUTO_INCREMENT COMMENT '评论ID',
  `task_id` int NOT NULL COMMENT '任务ID',
  `user_id` int NOT NULL COMMENT '评论人ID',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '评论内容',
  `mentioned_users` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '被@的用户ID列表(逗号分隔)',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '评论时间',
  PRIMARY KEY (`comment_id`) USING BTREE,
  INDEX `idx_task`(`task_id` ASC) USING BTREE,
  INDEX `idx_user`(`user_id` ASC) USING BTREE,
  INDEX `idx_created`(`created_at` ASC) USING BTREE,
  CONSTRAINT `comments_ibfk_1` FOREIGN KEY (`task_id`) REFERENCES `tasks` (`task_id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `comments_ibfk_2` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 9 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '评论表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of comments
-- ----------------------------
INSERT INTO `comments` VALUES (7, 41, 1, '@user1', NULL, '2025-12-24 00:52:28');
INSERT INTO `comments` VALUES (8, 44, 1, '@user1@user2', NULL, '2025-12-24 10:59:04');

-- ----------------------------
-- Table structure for notifications
-- ----------------------------
DROP TABLE IF EXISTS `notifications`;
CREATE TABLE `notifications`  (
  `notification_id` int NOT NULL AUTO_INCREMENT COMMENT '通知ID',
  `user_id` int NOT NULL COMMENT '接收人ID',
  `type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '通知类型: deadline/mention/status_change/assignment',
  `title` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '通知标题',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '通知内容',
  `related_task_id` int NULL DEFAULT NULL COMMENT '相关任务ID',
  `is_read` tinyint(1) NULL DEFAULT 0 COMMENT '是否已读',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '通知时间',
  PRIMARY KEY (`notification_id`) USING BTREE,
  INDEX `related_task_id`(`related_task_id` ASC) USING BTREE,
  INDEX `idx_user`(`user_id` ASC) USING BTREE,
  INDEX `idx_read`(`is_read` ASC) USING BTREE,
  INDEX `idx_type`(`type` ASC) USING BTREE,
  INDEX `idx_created`(`created_at` ASC) USING BTREE,
  CONSTRAINT `notifications_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `notifications_ibfk_2` FOREIGN KEY (`related_task_id`) REFERENCES `tasks` (`task_id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 6 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '通知表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of notifications
-- ----------------------------
INSERT INTO `notifications` VALUES (3, 2, 'mention', '系统管理员 在评论中提到了你', '在任务「上课」中: @user1', 41, 1, '2025-12-24 00:52:28');
INSERT INTO `notifications` VALUES (4, 2, 'mention', '系统管理员 在评论中提到了你', '在任务「下课」中: @user1@user2', 44, 1, '2025-12-24 10:59:04');
INSERT INTO `notifications` VALUES (5, 3, 'mention', '系统管理员 在评论中提到了你', '在任务「下课」中: @user1@user2', 44, 0, '2025-12-24 10:59:04');

-- ----------------------------
-- Table structure for operation_logs
-- ----------------------------
DROP TABLE IF EXISTS `operation_logs`;
CREATE TABLE `operation_logs`  (
  `log_id` int NOT NULL AUTO_INCREMENT COMMENT '日志ID',
  `task_id` int NULL DEFAULT NULL COMMENT '任务ID',
  `user_id` int NOT NULL COMMENT '操作人ID',
  `operation_type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '操作类型: create/update/delete/assign/comment/upload',
  `operation_desc` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '操作描述',
  `old_value` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '旧值(JSON格式)',
  `new_value` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '新值(JSON格式)',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
  PRIMARY KEY (`log_id`) USING BTREE,
  INDEX `idx_task`(`task_id` ASC) USING BTREE,
  INDEX `idx_user`(`user_id` ASC) USING BTREE,
  INDEX `idx_type`(`operation_type` ASC) USING BTREE,
  INDEX `idx_created`(`created_at` ASC) USING BTREE,
  CONSTRAINT `operation_logs_ibfk_1` FOREIGN KEY (`task_id`) REFERENCES `tasks` (`task_id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `operation_logs_ibfk_2` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '操作日志表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of operation_logs
-- ----------------------------

-- ----------------------------
-- Table structure for tags
-- ----------------------------
DROP TABLE IF EXISTS `tags`;
CREATE TABLE `tags`  (
  `tag_id` int NOT NULL AUTO_INCREMENT COMMENT '标签ID',
  `tag_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '标签名称',
  `color` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '#3498db' COMMENT '标签颜色',
  `creator_id` int NOT NULL COMMENT '创建人ID',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`tag_id`) USING BTREE,
  UNIQUE INDEX `tag_name`(`tag_name` ASC) USING BTREE,
  INDEX `creator_id`(`creator_id` ASC) USING BTREE,
  INDEX `idx_name`(`tag_name` ASC) USING BTREE,
  CONSTRAINT `tags_ibfk_1` FOREIGN KEY (`creator_id`) REFERENCES `users` (`user_id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 28 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '标签表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of tags
-- ----------------------------
INSERT INTO `tags` VALUES (3, '团队活动', '#2ecc71', 1, '2025-11-30 13:46:40');
INSERT INTO `tags` VALUES (4, '紧急', '#e67e22', 1, '2025-11-30 13:46:40');
INSERT INTO `tags` VALUES (5, 'TestTagEdited', '#3498db', 1, '2025-11-30 13:46:40');
INSERT INTO `tags` VALUES (6, 'Bug修复', '#e91e63', 1, '2025-11-30 13:46:40');
INSERT INTO `tags` VALUES (7, '文档编写', '#00bcd4', 1, '2025-11-30 13:46:40');
INSERT INTO `tags` VALUES (8, '代码审查', '#ff9800', 1, '2025-11-30 13:46:40');
INSERT INTO `tags` VALUES (9, 'english', '#3498db', 1, '2025-12-13 19:47:57');
INSERT INTO `tags` VALUES (12, 'mikkm', '#f39c12', 1, '2025-12-13 19:58:11');
INSERT INTO `tags` VALUES (18, '新标签测试', '#e74c3c', 1, '2025-12-17 12:13:58');
INSERT INTO `tags` VALUES (20, 'TestTagFinal', '#e74c3c', 1, '2025-12-17 12:23:14');
INSERT INTO `tags` VALUES (21, 'CreateTest', '#3498db', 1, '2025-12-17 12:29:21');
INSERT INTO `tags` VALUES (24, '444', '#ff5733', 1, '2025-12-17 23:10:58');
INSERT INTO `tags` VALUES (25, 'TestTag1765984492', '#ff5733', 1, '2025-12-17 23:14:52');

-- ----------------------------
-- Table structure for task_assignments
-- ----------------------------
DROP TABLE IF EXISTS `task_assignments`;
CREATE TABLE `task_assignments`  (
  `assignment_id` int NOT NULL AUTO_INCREMENT COMMENT '分配ID',
  `task_id` int NOT NULL COMMENT '任务ID',
  `user_id` int NOT NULL COMMENT '负责人ID',
  `assigned_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '分配时间',
  PRIMARY KEY (`assignment_id`) USING BTREE,
  UNIQUE INDEX `unique_task_user`(`task_id` ASC, `user_id` ASC) USING BTREE,
  INDEX `idx_task`(`task_id` ASC) USING BTREE,
  INDEX `idx_user`(`user_id` ASC) USING BTREE,
  CONSTRAINT `task_assignments_ibfk_1` FOREIGN KEY (`task_id`) REFERENCES `tasks` (`task_id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `task_assignments_ibfk_2` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 49 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '任务分配表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of task_assignments
-- ----------------------------
INSERT INTO `task_assignments` VALUES (33, 41, 1, '2025-12-24 00:51:57');
INSERT INTO `task_assignments` VALUES (34, 41, 9, '2025-12-24 00:52:44');
INSERT INTO `task_assignments` VALUES (35, 41, 8, '2025-12-24 00:52:44');
INSERT INTO `task_assignments` VALUES (38, 41, 6, '2025-12-24 00:52:55');
INSERT INTO `task_assignments` VALUES (39, 41, 5, '2025-12-24 00:52:55');
INSERT INTO `task_assignments` VALUES (41, 42, 14, '2025-12-24 10:05:07');
INSERT INTO `task_assignments` VALUES (42, 44, 15, '2025-12-24 10:57:29');
INSERT INTO `task_assignments` VALUES (44, 44, 9, '2025-12-24 10:58:47');
INSERT INTO `task_assignments` VALUES (45, 44, 8, '2025-12-24 10:58:47');
INSERT INTO `task_assignments` VALUES (46, 45, 1, '2025-12-24 11:00:23');
INSERT INTO `task_assignments` VALUES (47, 46, 7, '2025-12-24 11:02:04');
INSERT INTO `task_assignments` VALUES (48, 46, 6, '2025-12-24 11:02:04');

-- ----------------------------
-- Table structure for task_drafts
-- ----------------------------
DROP TABLE IF EXISTS `task_drafts`;
CREATE TABLE `task_drafts`  (
  `draft_id` int NOT NULL AUTO_INCREMENT COMMENT '草稿ID',
  `user_id` int NOT NULL COMMENT '用户ID',
  `title` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '任务标题',
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '任务描述',
  `priority` enum('high','medium','low') CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '优先级',
  `deadline` datetime NULL DEFAULT NULL COMMENT '截止日期',
  `tags` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '标签(逗号分隔)',
  `assignees` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '负责人ID(逗号分隔)',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`draft_id`) USING BTREE,
  INDEX `idx_user`(`user_id` ASC) USING BTREE,
  CONSTRAINT `task_drafts_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '任务草稿表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of task_drafts
-- ----------------------------

-- ----------------------------
-- Table structure for task_tags
-- ----------------------------
DROP TABLE IF EXISTS `task_tags`;
CREATE TABLE `task_tags`  (
  `task_id` int NOT NULL COMMENT '任务ID',
  `tag_id` int NOT NULL COMMENT '标签ID',
  PRIMARY KEY (`task_id`, `tag_id`) USING BTREE,
  INDEX `tag_id`(`tag_id` ASC) USING BTREE,
  CONSTRAINT `task_tags_ibfk_1` FOREIGN KEY (`task_id`) REFERENCES `tasks` (`task_id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `task_tags_ibfk_2` FOREIGN KEY (`tag_id`) REFERENCES `tags` (`tag_id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '任务标签关系表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of task_tags
-- ----------------------------
INSERT INTO `task_tags` VALUES (41, 3);
INSERT INTO `task_tags` VALUES (44, 3);
INSERT INTO `task_tags` VALUES (44, 8);
INSERT INTO `task_tags` VALUES (41, 12);
INSERT INTO `task_tags` VALUES (45, 21);

-- ----------------------------
-- Table structure for task_templates
-- ----------------------------
DROP TABLE IF EXISTS `task_templates`;
CREATE TABLE `task_templates`  (
  `template_id` int NOT NULL AUTO_INCREMENT COMMENT '模板ID',
  `template_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '模板名称',
  `title` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '任务标题',
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '任务描述',
  `priority` enum('high','medium','low') CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'medium' COMMENT '优先级',
  `estimated_days` int NULL DEFAULT NULL COMMENT '预计完成天数',
  `creator_id` int NOT NULL COMMENT '创建人ID',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`template_id`) USING BTREE,
  INDEX `idx_creator`(`creator_id` ASC) USING BTREE,
  INDEX `idx_created`(`created_at` ASC) USING BTREE,
  CONSTRAINT `task_templates_ibfk_1` FOREIGN KEY (`creator_id`) REFERENCES `users` (`user_id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 6 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '任务模板表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of task_templates
-- ----------------------------
INSERT INTO `task_templates` VALUES (1, '课程作业模板', '完成XX课程作业', '完成XX课程的作业，包括：\n\n提交要求：\n1. 提交源代码\n2. 提交实验报告\n3. 截止日期前完成', 'medium', 7, 1, '2025-11-30 13:46:40');
INSERT INTO `task_templates` VALUES (2, '项目开发模板', '开发XX功能模块', '项目名称：\n开发内容：\n技术栈：\n交付时间：\n\n开发要求：\n1. 编写单元测试\n2. 代码审查通过\n3. 完成文档编写', 'high', 14, 1, '2025-11-30 13:46:40');
INSERT INTO `task_templates` VALUES (3, '团队活动模板', '组织XX团队活动', '活动名称：\n活动时间：\n活动地点：\n参与人员：\n\n准备事项：\n1. 确定活动场地\n2. 准备活动物资\n3. 通知参与人员', 'low', 3, 1, '2025-11-30 13:46:40');
INSERT INTO `task_templates` VALUES (4, 'Bug修复模板', '修复XX问题', 'Bug描述：\n重现步骤：\n预期结果：\n实际结果：\n\n修复方案：\n测试验证：', 'high', 2, 1, '2025-11-30 13:46:40');
INSERT INTO `task_templates` VALUES (5, '周报任务模板', '提交本周工作周报', '本周工作内容：\n1. \n2. \n3. \n\n下周工作计划：\n1. \n2. \n3. \n\n遇到的问题和解决方案：', 'medium', 1, 1, '2025-11-30 13:46:40');

-- ----------------------------
-- Table structure for tasks
-- ----------------------------
DROP TABLE IF EXISTS `tasks`;
CREATE TABLE `tasks`  (
  `task_id` int NOT NULL AUTO_INCREMENT COMMENT '任务ID',
  `title` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '任务标题',
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '任务描述',
  `creator_id` int NOT NULL COMMENT '创建人ID',
  `status` enum('pending','in_progress','completed','archived') CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'pending' COMMENT '任务状态',
  `priority` enum('high','medium','low') CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'medium' COMMENT '优先级',
  `start_date` datetime NULL DEFAULT NULL COMMENT '开始日期',
  `deadline` datetime NULL DEFAULT NULL COMMENT '截止日期',
  `completed_at` datetime NULL DEFAULT NULL COMMENT '完成时间',
  `parent_task_id` int NULL DEFAULT NULL COMMENT '前置任务ID(任务依赖)',
  `is_template` tinyint(1) NULL DEFAULT 0 COMMENT '是否为模板任务',
  `template_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '模板名称',
  `deleted_at` datetime NULL DEFAULT NULL,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`task_id`) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE,
  INDEX `idx_priority`(`priority` ASC) USING BTREE,
  INDEX `idx_deadline`(`deadline` ASC) USING BTREE,
  INDEX `idx_creator`(`creator_id` ASC) USING BTREE,
  INDEX `idx_parent`(`parent_task_id` ASC) USING BTREE,
  FULLTEXT INDEX `idx_title_desc`(`title`, `description`),
  CONSTRAINT `tasks_ibfk_1` FOREIGN KEY (`creator_id`) REFERENCES `users` (`user_id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `tasks_ibfk_2` FOREIGN KEY (`parent_task_id`) REFERENCES `tasks` (`task_id`) ON DELETE SET NULL ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 47 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '任务表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of tasks
-- ----------------------------
INSERT INTO `tasks` VALUES (1, '课程作业任务模板', '完成XX课程的作业，包括...\n\n提交要求：\n1. 提交源代码\n2. 提交实验报告\n3. 截止日期前完成', 1, 'pending', 'medium', NULL, NULL, NULL, NULL, 1, '课程作业任务', NULL, '2025-11-30 13:46:40', '2025-11-30 13:46:40');
INSERT INTO `tasks` VALUES (2, '项目开发任务模板', '项目名称：\n开发内容：\n技术栈：\n交付时间：\n\n开发要求：\n1. 编写单元测试\n2. 代码审查通过\n3. 完成文档编写', 1, 'pending', 'high', NULL, NULL, NULL, NULL, 1, '项目开发任务', NULL, '2025-11-30 13:46:40', '2025-11-30 13:46:40');
INSERT INTO `tasks` VALUES (3, '团队活动任务模板', '活动名称：\n活动时间：\n活动地点：\n参与人员：\n\n准备事项：\n1. 确定活动场地\n2. 准备活动物资\n3. 通知参与人员', 1, 'pending', 'low', NULL, NULL, NULL, NULL, 1, '团队活动任务', NULL, '2025-11-30 13:46:40', '2025-11-30 13:46:40');
INSERT INTO `tasks` VALUES (41, '上课', '进行JavaEE', 1, 'completed', 'high', '2025-12-24 00:51:00', '2025-12-26 02:53:00', '2025-12-24 11:00:58', NULL, 0, NULL, NULL, '2025-12-24 00:51:57', '2025-12-24 11:00:58');
INSERT INTO `tasks` VALUES (42, '完成XX课程作业', '完成XX课程的作业，包括：\n\n提交要求：\n1. 提交源代码\n2. 提交实验报告\n3. 截止日期前完成', 1, 'pending', 'medium', NULL, '2025-12-31 10:05:07', NULL, NULL, 0, NULL, NULL, '2025-12-24 10:05:07', '2025-12-24 10:05:07');
INSERT INTO `tasks` VALUES (43, '组织XX团队活动', '活动名称：\n活动时间：\n活动地点：\n参与人员：\n\n准备事项：\n1. 确定活动场地\n2. 准备活动物资\n3. 通知参与人员', 1, 'pending', 'low', NULL, '2025-12-27 10:05:24', NULL, NULL, 0, NULL, NULL, '2025-12-24 10:05:24', '2025-12-24 10:05:24');
INSERT INTO `tasks` VALUES (44, '下课', '1100', 15, 'in_progress', 'low', '2025-12-24 10:57:00', '2025-12-27 10:57:00', NULL, NULL, 0, NULL, NULL, '2025-12-24 10:57:29', '2025-12-24 11:00:55');
INSERT INTO `tasks` VALUES (45, '66', '444', 1, 'pending', 'medium', '2025-12-24 14:00:00', NULL, NULL, NULL, 0, NULL, NULL, '2025-12-24 11:00:23', '2025-12-24 11:00:23');
INSERT INTO `tasks` VALUES (46, '完成javaee课程作业', '完成XX课程的作业，包括：\r\n\r\n提交要求：\r\n1. 提交源代码\r\n2. 提交实验报告\r\n3. 截止日期前完成', 1, 'pending', 'medium', NULL, '2025-12-31 11:02:00', NULL, NULL, 0, NULL, NULL, '2025-12-24 11:02:04', '2025-12-24 11:02:15');

-- ----------------------------
-- Table structure for user_settings
-- ----------------------------
DROP TABLE IF EXISTS `user_settings`;
CREATE TABLE `user_settings`  (
  `setting_id` int NOT NULL AUTO_INCREMENT COMMENT '设置ID',
  `user_id` int NOT NULL COMMENT '用户ID',
  `dark_mode` tinyint(1) NULL DEFAULT 0 COMMENT '深色模式',
  `email_notification` tinyint(1) NULL DEFAULT 1 COMMENT '邮件通知',
  `browser_notification` tinyint(1) NULL DEFAULT 0 COMMENT '浏览器通知',
  `deadline_reminder` tinyint(1) NULL DEFAULT 1 COMMENT '截止日期提醒',
  `compact_mode` tinyint(1) NULL DEFAULT 0 COMMENT '紧凑模式',
  `page_size` int NULL DEFAULT 20 COMMENT '每页显示数量',
  `show_online_status` tinyint(1) NULL DEFAULT 1 COMMENT '显示在线状态',
  `public_profile` tinyint(1) NULL DEFAULT 1 COMMENT '公开个人资料',
  `workspace_layout` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'default' COMMENT '工作台布局',
  `language` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'zh_CN' COMMENT '语言',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`setting_id`) USING BTREE,
  UNIQUE INDEX `unique_user_setting`(`user_id` ASC) USING BTREE,
  CONSTRAINT `user_settings_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '用户设置表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of user_settings
-- ----------------------------

-- ----------------------------
-- Table structure for users
-- ----------------------------
DROP TABLE IF EXISTS `users`;
CREATE TABLE `users`  (
  `user_id` int NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `username` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '用户名',
  `password` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '密码(BCrypt加密)',
  `email` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '邮箱',
  `nickname` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '昵称',
  `role` enum('admin','member','guest') CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'member' COMMENT '角色: 管理员/成员/访客',
  `avatar` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '/images/default-avatar.png' COMMENT '头像路径',
  `status` enum('active','inactive','locked') CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'active' COMMENT '账户状态',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `last_login_at` timestamp NULL DEFAULT NULL COMMENT '最后登录时间',
  PRIMARY KEY (`user_id`) USING BTREE,
  UNIQUE INDEX `username`(`username` ASC) USING BTREE,
  UNIQUE INDEX `email`(`email` ASC) USING BTREE,
  INDEX `idx_username`(`username` ASC) USING BTREE,
  INDEX `idx_email`(`email` ASC) USING BTREE,
  INDEX `idx_role`(`role` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 16 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '用户表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of users
-- ----------------------------
INSERT INTO `users` VALUES (1, 'admin', '123456', 'admin@taskmanager.com', '系统管理员', 'admin', '/images/default-avatar.png', 'active', '2025-11-30 13:46:40', '2025-12-24 11:00:00', '2025-12-24 11:00:00');
INSERT INTO `users` VALUES (2, 'user1', '123456', 'user1@taskmanager.com', '测试用户1', 'member', '/images/default-avatar.png', 'active', '2025-11-30 13:46:40', '2025-12-24 10:59:14', '2025-12-24 10:59:14');
INSERT INTO `users` VALUES (3, 'user2', '123456', 'user2@taskmanager.com', '测试用户2', 'member', '/images/default-avatar.png', 'active', '2025-11-30 13:46:40', '2025-12-18 12:06:00', '2025-12-10 10:06:48');
INSERT INTO `users` VALUES (4, 'zhouyu', '123456', 'zhouyu@taskmanager.com', '周瑜', 'member', '/images/default-avatar.png', 'active', '2025-11-30 13:46:40', '2025-12-17 10:25:03', NULL);
INSERT INTO `users` VALUES (5, 'student', '123456', '2238397291@qq.com', 'kkk', 'member', '/images/default-avatar.png', 'active', '2025-12-10 11:07:46', '2025-12-17 10:25:03', '2025-12-10 11:07:55');
INSERT INTO `users` VALUES (6, 'teacher', '123456', '121@qq.com', '55', 'member', '/images/default-avatar.png', 'active', '2025-12-10 11:09:48', '2025-12-17 10:25:03', '2025-12-10 11:09:59');
INSERT INTO `users` VALUES (7, 'testadmin', '123456', 'admin@test.com', 'Admin', 'member', '/images/default-avatar.png', 'active', '2025-12-12 13:58:13', '2025-12-17 10:25:03', '2025-12-12 13:59:05');
INSERT INTO `users` VALUES (8, 'testuser1', '123456', 'user1@test.com', 'User1', 'member', '/images/default-avatar.png', 'active', '2025-12-12 13:58:20', '2025-12-17 10:25:03', NULL);
INSERT INTO `users` VALUES (9, 'testuser2', '123456', 'user2@test.com', 'User2', 'member', '/images/default-avatar.png', 'active', '2025-12-12 13:58:28', '2025-12-17 10:25:03', NULL);
INSERT INTO `users` VALUES (10, 'testuser', '123456', 'test@test.com', '�����û�', 'member', '/images/default-avatar.png', 'active', '2025-12-13 16:49:23', '2025-12-17 10:20:13', '2025-12-16 20:55:34');
INSERT INTO `users` VALUES (12, 'testuser1765983773', 'test123', 'test1765983773@test.com', 'TestUser', 'member', '/images/default-avatar.png', 'active', '2025-12-17 23:02:53', '2025-12-17 23:02:53', NULL);
INSERT INTO `users` VALUES (13, 'testuser1765984492', 'test123', 'test1765984492@test.com', 'TestUser', 'member', '/images/default-avatar.png', 'active', '2025-12-17 23:14:52', '2025-12-17 23:14:52', NULL);
INSERT INTO `users` VALUES (14, 'qq', '123456', '999@qq.com', '99', 'member', '/images/default-avatar.png', 'active', '2025-12-24 10:02:31', '2025-12-24 10:02:44', '2025-12-24 10:02:44');
INSERT INTO `users` VALUES (15, '88', '123456', '777@qq.com', '1', 'member', '/images/default-avatar.png', 'active', '2025-12-24 10:56:35', '2025-12-24 10:56:44', '2025-12-24 10:56:44');

SET FOREIGN_KEY_CHECKS = 1;
