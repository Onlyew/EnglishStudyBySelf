/*
 Navicat Premium Dump SQL

 Source Server         : english
 Source Server Type    : MySQL
 Source Server Version : 80407 (8.4.7)
 Source Host           : localhost:3306
 Source Schema         : englishstudy

 Target Server Type    : MySQL
 Target Server Version : 80407 (8.4.7)
 File Encoding         : 65001

 Date: 16/12/2025 19:46:15
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for rank_history
-- ----------------------------
DROP TABLE IF EXISTS `rank_history`;
CREATE TABLE `rank_history`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `rank_type` tinyint NOT NULL COMMENT '排行类型:1连续打卡/2学习时长/3单词数量',
  `rank_value` int NOT NULL COMMENT '排行值',
  `rank_position` int NOT NULL COMMENT '排名',
  `statistics_date` date NOT NULL COMMENT '统计日期',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_type_date`(`user_id` ASC, `rank_type` ASC, `statistics_date` ASC) USING BTREE,
  INDEX `idx_type_date`(`rank_type` ASC, `statistics_date` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '排行榜历史记录表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of rank_history
-- ----------------------------

-- ----------------------------
-- Table structure for user
-- ----------------------------
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `phone` varchar(11) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '手机号',
  `password` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '密码(加密)',
  `nickname` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '昵称',
  `avatar` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '头像URL',
  `level` int NULL DEFAULT 1 COMMENT '用户等级',
  `exp` int NULL DEFAULT 0 COMMENT '经验值',
  `coins` int NULL DEFAULT 0 COMMENT '金币',
  `current_study_level` tinyint NULL DEFAULT 1 COMMENT '当前学习等级:1零基础/2入门/3初级/4中级/5高级/6雅思',
  `continuous_days` int NULL DEFAULT 0 COMMENT '连续打卡天数',
  `total_study_time` int NULL DEFAULT 0 COMMENT '总学习时长(分钟)',
  `total_words_learned` int NULL DEFAULT 0 COMMENT '累计学习单词数',
  `status` tinyint NULL DEFAULT 1 COMMENT '状态:0禁用/1正常',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_phone`(`phone` ASC) USING BTREE,
  INDEX `idx_level`(`level` ASC) USING BTREE,
  INDEX `idx_continuous_days`(`continuous_days` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '用户表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of user
-- ----------------------------

-- ----------------------------
-- Table structure for user_achievement
-- ----------------------------
DROP TABLE IF EXISTS `user_achievement`;
CREATE TABLE `user_achievement`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `achievement_id` int NOT NULL COMMENT '成就ID',
  `achievement_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '成就名称',
  `achievement_desc` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '成就描述',
  `achievement_type` tinyint NOT NULL COMMENT '成就类型:1学习类/2坚持类/3特殊类',
  `unlock_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '解锁时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_user_achievement`(`user_id` ASC, `achievement_id` ASC) USING BTREE,
  INDEX `idx_achievement_type`(`achievement_type` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '用户成就表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of user_achievement
-- ----------------------------

-- ----------------------------
-- Table structure for user_study_log
-- ----------------------------
DROP TABLE IF EXISTS `user_study_log`;
CREATE TABLE `user_study_log`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `study_date` date NOT NULL COMMENT '学习日期',
  `new_words_count` int NULL DEFAULT 0 COMMENT '新学单词数',
  `review_words_count` int NULL DEFAULT 0 COMMENT '复习单词数',
  `study_time` int NULL DEFAULT 0 COMMENT '学习时长(分钟)',
  `exp_gained` int NULL DEFAULT 0 COMMENT '获得经验值',
  `coins_gained` int NULL DEFAULT 0 COMMENT '获得金币',
  `is_checked_in` tinyint NULL DEFAULT 1 COMMENT '是否打卡:0否/1是',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_user_date`(`user_id` ASC, `study_date` ASC) USING BTREE,
  INDEX `idx_study_date`(`study_date` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '用户学习日志表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of user_study_log
-- ----------------------------

-- ----------------------------
-- Table structure for user_word_learning
-- ----------------------------
DROP TABLE IF EXISTS `user_word_learning`;
CREATE TABLE `user_word_learning`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `word_id` bigint NOT NULL COMMENT '单词ID',
  `book_id` bigint NULL DEFAULT NULL COMMENT '词库ID',
  `mastery_level` tinyint NULL DEFAULT 0 COMMENT '掌握程度:0未学/1学习中/2已掌握',
  `review_count` int NULL DEFAULT 0 COMMENT '复习次数',
  `correct_count` int NULL DEFAULT 0 COMMENT '正确次数',
  `wrong_count` int NULL DEFAULT 0 COMMENT '错误次数',
  `last_review_time` datetime NULL DEFAULT NULL COMMENT '最后复习时间',
  `next_review_time` datetime NULL DEFAULT NULL COMMENT '下次复习时间',
  `first_learn_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '首次学习时间',
  `is_in_word_book` tinyint NULL DEFAULT 0 COMMENT '是否在生词本:0否/1是',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_user_word`(`user_id` ASC, `word_id` ASC) USING BTREE,
  INDEX `idx_user_mastery`(`user_id` ASC, `mastery_level` ASC) USING BTREE,
  INDEX `idx_next_review`(`user_id` ASC, `next_review_time` ASC) USING BTREE,
  INDEX `idx_word_book`(`user_id` ASC, `is_in_word_book` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '用户单词学习记录表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of user_word_learning
-- ----------------------------

-- ----------------------------
-- Table structure for word
-- ----------------------------
DROP TABLE IF EXISTS `word`;
CREATE TABLE `word`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '单词ID',
  `word` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '单词',
  `phonetic_uk` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '英式音标',
  `phonetic_us` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '美式音标',
  `translation` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '中文翻译',
  `definition` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '英文释义',
  `level` tinyint NULL DEFAULT 1 COMMENT '等级:1零基础/2入门/3初级/4中级/5高级/6雅思',
  `collins_star` tinyint NULL DEFAULT 0 COMMENT '柯林斯星级1-5',
  `is_oxford3000` tinyint NULL DEFAULT 0 COMMENT '是否牛津3000词:0否/1是',
  `frequency` int NULL DEFAULT 0 COMMENT '词频(BNC)',
  `example_sentence` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '例句',
  `word_root` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '词根词缀',
  `word_exchange` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '词形变化(复数/过去式等)',
  `audio_url_uk` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '英式发音URL',
  `audio_url_us` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '美式发音URL',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_word`(`word` ASC) USING BTREE,
  INDEX `idx_level`(`level` ASC) USING BTREE,
  INDEX `idx_collins`(`collins_star` ASC) USING BTREE,
  INDEX `idx_frequency`(`frequency` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '单词表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of word
-- ----------------------------

-- ----------------------------
-- Table structure for word_book
-- ----------------------------
DROP TABLE IF EXISTS `word_book`;
CREATE TABLE `word_book`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '词库ID',
  `book_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '词库名称',
  `level` tinyint NOT NULL COMMENT '等级:1零基础/2入门/3初级/4中级/5高级/6雅思',
  `word_count` int NULL DEFAULT 0 COMMENT '单词总数',
  `description` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '描述',
  `sort_order` int NULL DEFAULT 0 COMMENT '排序',
  `status` tinyint NULL DEFAULT 1 COMMENT '状态:0禁用/1启用',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_level`(`level` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 7 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '词库分类表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of word_book
-- ----------------------------
INSERT INTO `word_book` VALUES (1, '零基础核心500词', 1, 500, '最基础最常用的500个单词，适合零基础学习者', 1, 1, '2025-12-16 19:45:53');
INSERT INTO `word_book` VALUES (2, '入门必备1500词', 2, 1500, '日常交流必备词汇，覆盖生活常见场景', 2, 1, '2025-12-16 19:45:53');
INSERT INTO `word_book` VALUES (3, '初级进阶3000词', 3, 3000, '初级英语核心词汇，包含基础语法词汇', 3, 1, '2025-12-16 19:45:53');
INSERT INTO `word_book` VALUES (4, '中级提升5000词', 4, 5000, '中级英语词汇，阅读理解必备', 4, 1, '2025-12-16 19:45:53');
INSERT INTO `word_book` VALUES (5, '高级突破8000词', 5, 8000, '高级英语词汇，学术阅读基础', 5, 1, '2025-12-16 19:45:53');
INSERT INTO `word_book` VALUES (6, '雅思冲刺10000词', 6, 10000, '雅思考试必备词汇，冲击高分', 6, 1, '2025-12-16 19:45:53');

-- ----------------------------
-- Table structure for word_book_relation
-- ----------------------------
DROP TABLE IF EXISTS `word_book_relation`;
CREATE TABLE `word_book_relation`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `book_id` bigint NOT NULL COMMENT '词库ID',
  `word_id` bigint NOT NULL COMMENT '单词ID',
  `sort_order` int NULL DEFAULT 0 COMMENT '排序',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_book_word`(`book_id` ASC, `word_id` ASC) USING BTREE,
  INDEX `idx_word_id`(`word_id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '词库单词关联表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of word_book_relation
-- ----------------------------

SET FOREIGN_KEY_CHECKS = 1;
