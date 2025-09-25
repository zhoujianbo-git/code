/*
 Navicat Premium Dump SQL

 Source Server         : localhost
 Source Server Type    : MySQL
 Source Server Version : 80039 (8.0.39)
 Source Host           : localhost:3306
 Source Schema         : sharesystem

 Target Server Type    : MySQL
 Target Server Version : 80039 (8.0.39)
 File Encoding         : 65001

 Date: 12/09/2025 09:43:35
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for activity
-- ----------------------------
DROP TABLE IF EXISTS `activity`;
CREATE TABLE `activity`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `capacity` int NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `created_by` bigint NOT NULL,
  `description` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `end_time` datetime(6) NOT NULL,
  `location` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `start_time` datetime(6) NOT NULL,
  `status` enum('CLOSED','PUBLISHED') CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `title` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for activity_signup
-- ----------------------------
DROP TABLE IF EXISTS `activity_signup`;
CREATE TABLE `activity_signup`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `activity_id` bigint NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `user_id` bigint NOT NULL,
  `student_no` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `student_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `college` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `phone` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_activity_user`(`activity_id` ASC, `user_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 18 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for comments
-- ----------------------------
DROP TABLE IF EXISTS `comments`;
CREATE TABLE `comments`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `author_id` bigint NOT NULL,
  `content` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `post_id` bigint NOT NULL,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 14 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for lost_found
-- ----------------------------
DROP TABLE IF EXISTS `lost_found`;
CREATE TABLE `lost_found`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `contact` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `description` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `image_urls` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `publisher_id` bigint NOT NULL,
  `status` enum('CLAIMED','CLOSED','OPEN') CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `title` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `type` enum('FOUND','LOST') CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 5 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for posts
-- ----------------------------
DROP TABLE IF EXISTS `posts`;
CREATE TABLE `posts`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `author_id` bigint NOT NULL,
  `content` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `image_urls` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 16 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for second_hand_item
-- ----------------------------
DROP TABLE IF EXISTS `second_hand_item`;
CREATE TABLE `second_hand_item`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `category` enum('BOOKS','CLOTHING','DAILY','ELECTRONICS','OTHER','SPORTS') CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `contact` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `description` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `image_urls` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `price` decimal(10, 2) NOT NULL,
  `seller_id` bigint NOT NULL,
  `status` enum('OFF_SHELF','ON_SALE','SOLD') CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `title` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 10 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for users
-- ----------------------------
DROP TABLE IF EXISTS `users`;
CREATE TABLE `users`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `avatar_url` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `created_at` datetime(6) NOT NULL,
  `nickname` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `password` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `role` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `username` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `blacklisted` tinyint(1) NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `UKr43af9ap4edm43mmtq01oddj6`(`username` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 8 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Procedure structure for InsertActivities
-- ----------------------------
DROP PROCEDURE IF EXISTS `InsertActivities`;
delimiter ;;
CREATE DEFINER=`root`@`localhost` PROCEDURE `InsertActivities`(IN num INT)
BEGIN
    DECLARE i INT DEFAULT 1;
    DECLARE maxUserId INT;
    SELECT MAX(id) INTO maxUserId FROM users;
    
    WHILE i <= num DO
        SET @startTime = NOW() + INTERVAL FLOOR(RAND() * 30) DAY;
        INSERT INTO activity (capacity, created_at, created_by, description, end_time, location, start_time, status, title)
        VALUES (
            FLOOR(10 + RAND() * 90),
            NOW() - INTERVAL FLOOR(RAND() * 15) DAY,
            FLOOR(1 + RAND() * maxUserId),
            CONCAT('这是第', i, '个活动的详细描述，包含活动的具体安排和要求。'),
            @startTime + INTERVAL FLOOR(1 + RAND() * 5) HOUR,
            CONCAT('地点', FLOOR(1 + RAND() * 20)),
            @startTime,
            IF(RAND() > 0.2, 'PUBLISHED', 'CLOSED'),
            CONCAT('活动标题', i)
        );
        SET i = i + 1;
    END WHILE;
END
;;
delimiter ;

-- ----------------------------
-- Procedure structure for InsertActivitySignups
-- ----------------------------
DROP PROCEDURE IF EXISTS `InsertActivitySignups`;
delimiter ;;
CREATE DEFINER=`root`@`localhost` PROCEDURE `InsertActivitySignups`(IN num INT)
BEGIN
    DECLARE i INT DEFAULT 1;
    DECLARE maxUserId INT;
    DECLARE maxActivityId INT;
    SELECT MAX(id) INTO maxUserId FROM users;
    SELECT MAX(id) INTO maxActivityId FROM activity;
    
    WHILE i <= num DO
        BEGIN
            DECLARE EXIT HANDLER FOR 1062 BEGIN END; -- 处理唯一键冲突
            INSERT INTO activity_signup (activity_id, created_at, user_id)
            VALUES (
                FLOOR(1 + RAND() * maxActivityId),
                NOW() - INTERVAL FLOOR(RAND() * 10) DAY,
                FLOOR(1 + RAND() * maxUserId)
            );
            SET i = i + 1;
        END;
    END WHILE;
END
;;
delimiter ;

-- ----------------------------
-- Procedure structure for InsertComments
-- ----------------------------
DROP PROCEDURE IF EXISTS `InsertComments`;
delimiter ;;
CREATE DEFINER=`root`@`localhost` PROCEDURE `InsertComments`(IN num INT)
BEGIN
    DECLARE i INT DEFAULT 1;
    DECLARE maxUserId INT;
    DECLARE maxPostId INT;
    SELECT MAX(id) INTO maxUserId FROM users;
    SELECT MAX(id) INTO maxPostId FROM posts;
    
    WHILE i <= num DO
        INSERT INTO comments (author_id, content, created_at, post_id)
        VALUES (
            FLOOR(1 + RAND() * maxUserId),
            CONCAT('这是第', i, '条评论，对帖子表达一些看法。'),
            NOW() - INTERVAL FLOOR(RAND() * 20) DAY,
            FLOOR(1 + RAND() * maxPostId)
        );
        SET i = i + 1;
    END WHILE;
END
;;
delimiter ;

-- ----------------------------
-- Procedure structure for InsertLostFounds
-- ----------------------------
DROP PROCEDURE IF EXISTS `InsertLostFounds`;
delimiter ;;
CREATE DEFINER=`root`@`localhost` PROCEDURE `InsertLostFounds`(IN num INT)
BEGIN
    DECLARE i INT DEFAULT 1;
    DECLARE maxUserId INT;
    SELECT MAX(id) INTO maxUserId FROM users;
    
    WHILE i <= num DO
        INSERT INTO lost_found (contact, created_at, description, image_urls, publisher_id, status, title, type)
        VALUES (
            CONCAT('contact', i, '@example.com'),
            NOW() - INTERVAL FLOOR(RAND() * 45) DAY,
            CONCAT('这是第', i, '条失物招领信息的详细描述。'),
            IF(RAND() > 0.4, CONCAT('https://image.example.com/lostfound/', i, '.jpg'), NULL),
            FLOOR(1 + RAND() * maxUserId),
            ELT(FLOOR(1 + RAND() * 3), 'CLAIMED', 'CLOSED', 'OPEN'),
            CONCAT(IF(RAND() > 0.5, '失物：', '招领：'), '物品', i),
            IF(RAND() > 0.5, 'FOUND', 'LOST')
        );
        SET i = i + 1;
    END WHILE;
END
;;
delimiter ;

-- ----------------------------
-- Procedure structure for InsertPosts
-- ----------------------------
DROP PROCEDURE IF EXISTS `InsertPosts`;
delimiter ;;
CREATE DEFINER=`root`@`localhost` PROCEDURE `InsertPosts`(IN num INT)
BEGIN
    DECLARE i INT DEFAULT 1;
    DECLARE maxUserId INT;
    SELECT MAX(id) INTO maxUserId FROM users;
    
    WHILE i <= num DO
        INSERT INTO posts (author_id, content, created_at, image_urls)
        VALUES (
            FLOOR(1 + RAND() * maxUserId),
            CONCAT('这是第', i, '条帖子内容，包含一些随机生成的文本。'),
            NOW() - INTERVAL FLOOR(RAND() * 30) DAY,
            IF(RAND() > 0.3, CONCAT('https://image.example.com/post/', i, '.jpg,https://image.example.com/post/', i+1, '.jpg'), NULL)
        );
        SET i = i + 1;
    END WHILE;
END
;;
delimiter ;

-- ----------------------------
-- Procedure structure for InsertSecondHandItems
-- ----------------------------
DROP PROCEDURE IF EXISTS `InsertSecondHandItems`;
delimiter ;;
CREATE DEFINER=`root`@`localhost` PROCEDURE `InsertSecondHandItems`(IN num INT)
BEGIN
    DECLARE i INT DEFAULT 1;
    DECLARE maxUserId INT;
    SELECT MAX(id) INTO maxUserId FROM users;
    
    WHILE i <= num DO
        INSERT INTO second_hand_item (category, contact, created_at, description, image_urls, price, seller_id, status, title)
        VALUES (
            ELT(FLOOR(1 + RAND() * 6), 'BOOKS', 'CLOTHING', 'DAILY', 'ELECTRONICS', 'OTHER', 'SPORTS'),
            CONCAT('contact', i, '@example.com'),
            NOW() - INTERVAL FLOOR(RAND() * 60) DAY,
            CONCAT('这是第', i, '个二手物品的描述，物品状态良好。'),
            IF(RAND() > 0.2, CONCAT('https://image.example.com/secondhand/', i, '.jpg,https://image.example.com/secondhand/', i+1, '.jpg'), NULL),
            FLOOR(10 + RAND() * 990) + RAND(),
            FLOOR(1 + RAND() * maxUserId),
            ELT(FLOOR(1 + RAND() * 3), 'OFF_SHELF', 'ON_SALE', 'SOLD'),
            CONCAT('二手', ELT(FLOOR(1 + RAND() * 6), '书籍', '衣物', '日用品', '电子产品', '其他物品', '运动器材'), i)
        );
        SET i = i + 1;
    END WHILE;
END
;;
delimiter ;

-- ----------------------------
-- Procedure structure for InsertUsers
-- ----------------------------
DROP PROCEDURE IF EXISTS `InsertUsers`;
delimiter ;;
CREATE DEFINER=`root`@`localhost` PROCEDURE `InsertUsers`(IN num INT)
BEGIN
    DECLARE i INT DEFAULT 1;
    WHILE i <= num DO
        INSERT INTO users (avatar_url, created_at, nickname, password, role, username, blacklisted)
        VALUES (
            CONCAT('https://avatar.example.com/', i, '.jpg'),
            NOW() - INTERVAL FLOOR(RAND() * 365) DAY,
            CONCAT('用户', i),
            SHA2(CONCAT('password', i), 256),
            IF(RAND() > 0.9, 'ADMIN', 'USER'),
            CONCAT('user', i),
            IF(RAND() < 0.05, 1, 0)
        );
        SET i = i + 1;
    END WHILE;
END
;;
delimiter ;

SET FOREIGN_KEY_CHECKS = 1;
