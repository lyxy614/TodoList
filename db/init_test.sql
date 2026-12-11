SET NAMES utf8mb4;

CREATE DATABASE IF NOT EXISTS todo_test
    DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;

USE todo_test;

CREATE TABLE IF NOT EXISTS users (
                                     `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
                                     `name` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '用户昵称',
                                     `email` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '电子邮箱',
                                     `password` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '密码哈希',
                                     `register_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
                                     PRIMARY KEY (`id`) USING BTREE,
                                     UNIQUE KEY `uk_name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS todos (
                                     `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
                                     `title` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '标题',
                                     `content` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT '' COMMENT '内容',
                                     `status` tinyint NOT NULL DEFAULT 0 COMMENT '状态0/1',
                                     `user_id` bigint NOT NULL COMMENT '用户外键',
                                     `start_time` datetime NULL DEFAULT NULL COMMENT '待办开始时间',
                                     `end_time` datetime NULL DEFAULT NULL COMMENT '待办结束时间',
                                     `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                     `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                                     PRIMARY KEY (`id`) USING BTREE,
                                     INDEX `idx_fk_user_id`(`user_id` ASC) USING BTREE,
                                     CONSTRAINT `fk_user_id` FOREIGN KEY (`user_id`) REFERENCES users(`id`) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;