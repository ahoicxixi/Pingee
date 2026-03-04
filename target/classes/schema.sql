-- ============================================================
-- 项目：锁屏备忘录与智能记账 App - 数据库 DDL 脚本
-- 数据库：MySQL 8.0
-- 字符集：UTF-8 MB4（支持 Emoji 等特殊字符）
-- 作者：毕业设计项目
-- 日期：2026-03-02
-- ============================================================

-- 创建并选择数据库
CREATE DATABASE IF NOT EXISTS `memo_finance_db`
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;

USE `memo_finance_db`;

-- ============================================================
-- 1. sys_user：系统用户表
--    用于存储 Android 客户端及 Web 管理端的登录账号信息
-- ============================================================
DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '用户主键 ID（自增）',
    `phone`       VARCHAR(20)  NOT NULL                COMMENT '手机号（作为登录账号，全局唯一）',
    `password`    VARCHAR(128) NOT NULL                COMMENT '密码（BCrypt 加密后的哈希值）',
    `nickname`    VARCHAR(50)  NULL     DEFAULT NULL   COMMENT '昵称（可选）',
    `role`        TINYINT      NOT NULL DEFAULT 0      COMMENT '角色：0=普通用户，1=管理员',
    `is_deleted`  TINYINT      NOT NULL DEFAULT 0      COMMENT '逻辑删除标志：0=正常，1=已删除',
    `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '账号创建时间',
    `update_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_phone` (`phone`) COMMENT '手机号唯一索引，防止重复注册'
) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_unicode_ci
  COMMENT='系统用户表';


-- ============================================================
-- 2. app_memo：备忘录表
--    支持普通备忘录、待办事项（Todo）和时间胶囊三种类型
-- ============================================================
DROP TABLE IF EXISTS `app_memo`;
CREATE TABLE `app_memo` (
    `id`           BIGINT       NOT NULL AUTO_INCREMENT COMMENT '备忘录主键 ID（自增）',
    `user_id`      BIGINT       NOT NULL               COMMENT '所属用户 ID（外键关联 sys_user.id）',
    `title`        VARCHAR(100) NULL     DEFAULT NULL   COMMENT '标题（可选，AI 智能摘要可填充此字段）',
    `content`      TEXT         NOT NULL               COMMENT '备忘录正文内容',
    `type`         TINYINT      NOT NULL DEFAULT 0      COMMENT '类型：0=普通备忘录，1=待办事项，2=时间胶囊',
    `is_capsule`   TINYINT      NOT NULL DEFAULT 0      COMMENT '是否为时间胶囊：0=否，1=是（冗余字段，便于快速查询）',
    `unlock_time`  DATETIME     NULL     DEFAULT NULL   COMMENT '时间胶囊解锁时间（仅 type=2 时有效）',
    `is_completed` TINYINT      NOT NULL DEFAULT 0      COMMENT '待办完成状态：0=未完成，1=已完成（仅 type=1 时有效）',
    `is_deleted`   TINYINT      NOT NULL DEFAULT 0      COMMENT '逻辑删除标志：0=正常，1=已删除',
    `create_time`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`)      COMMENT '按用户查询的普通索引',
    KEY `idx_user_type` (`user_id`, `type`) COMMENT '按用户+类型联合查询的复合索引',
    CONSTRAINT `fk_memo_user` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_unicode_ci
  COMMENT='备忘录表（含待办与时间胶囊）';


-- ============================================================
-- 3. app_transaction：账单流水表
--    记录用户的每一条收支流水，支持 AI 智能分类
-- ============================================================
DROP TABLE IF EXISTS `app_transaction`;
CREATE TABLE `app_transaction` (
    `id`               BIGINT         NOT NULL AUTO_INCREMENT COMMENT '账单主键 ID（自增）',
    `user_id`          BIGINT         NOT NULL               COMMENT '所属用户 ID（外键关联 sys_user.id）',
    `amount`           DECIMAL(12, 2) NOT NULL               COMMENT '金额（保留两位小数；正数=收入，负数=支出）',
    `type`             TINYINT        NOT NULL DEFAULT 0      COMMENT '类型：0=支出，1=收入',
    `category`         VARCHAR(50)    NOT NULL DEFAULT '其他' COMMENT '消费分类（如：餐饮、交通、购物，由 AI 或用户填写）',
    `note`             VARCHAR(255)   NULL     DEFAULT NULL   COMMENT '账单备注（用户手写或 AI 解析后填充）',
    `transaction_time` DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '实际交易时间（可由用户手动修改）',
    `is_deleted`       TINYINT        NOT NULL DEFAULT 0      COMMENT '逻辑删除标志：0=正常，1=已删除',
    `create_time`      DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '记录创建时间',
    `update_time`      DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`)                        COMMENT '按用户查询索引',
    KEY `idx_user_time` (`user_id`, `transaction_time`)  COMMENT '按用户+时间范围查询的复合索引（月度统计常用）',
    CONSTRAINT `fk_transaction_user` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_unicode_ci
  COMMENT='账单流水表';


-- ============================================================
-- 4. sys_log：系统操作日志表
--    用于记录用户关键操作，便于后台审计与统计分析
-- ============================================================
DROP TABLE IF EXISTS `sys_log`;
CREATE TABLE `sys_log` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '日志主键 ID（自增）',
    `user_id`     BIGINT       NULL     DEFAULT NULL   COMMENT '操作用户 ID（NULL 表示匿名操作，如注册）',
    `action`      VARCHAR(100) NOT NULL               COMMENT '操作描述（如：用户登录、创建备忘录）',
    `module`      VARCHAR(50)  NULL     DEFAULT NULL   COMMENT '所属功能模块（如：auth、memo、finance、ai）',
    `ip_address`  VARCHAR(50)  NULL     DEFAULT NULL   COMMENT '客户端 IP 地址',
    `request_url` VARCHAR(255) NULL     DEFAULT NULL   COMMENT '请求的 API 路径',
    `status`      TINYINT      NOT NULL DEFAULT 1      COMMENT '操作结果：0=失败，1=成功',
    `remark`      VARCHAR(500) NULL     DEFAULT NULL   COMMENT '附加备注（如错误信息摘要）',
    `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '日志记录时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`)     COMMENT '按用户查询日志的普通索引',
    KEY `idx_create_time` (`create_time`) COMMENT '按时间范围查询日志的索引'
) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_unicode_ci
  COMMENT='系统操作日志表';
