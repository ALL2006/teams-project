-- =============================================
-- User Management System Database Schema
-- Version: 1.0.0
-- Description: Enterprise-level RBAC user management system
-- =============================================

CREATE DATABASE IF NOT EXISTS `user_management` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE `user_management`;

-- =============================================
-- System Configuration Table
-- =============================================
DROP TABLE IF EXISTS `sys_config`;
CREATE TABLE `sys_config`
(
    `id`          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT 'Primary key',
    `config_key`  VARCHAR(100)     NOT NULL COMMENT 'Configuration key',
    `config_value` TEXT                     DEFAULT NULL COMMENT 'Configuration value',
    `config_type`  VARCHAR(50)      NOT NULL DEFAULT 'string' COMMENT 'Value type: string, number, boolean, json',
    `category`    VARCHAR(50)               DEFAULT NULL COMMENT 'Configuration category',
    `description` VARCHAR(500)              DEFAULT NULL COMMENT 'Configuration description',
    `is_system`   TINYINT(1)       NOT NULL DEFAULT 0 COMMENT 'Is system configuration (0: no, 1: yes)',
    `created_by`  BIGINT UNSIGNED                    DEFAULT NULL COMMENT 'Creator ID',
    `updated_by`  BIGINT UNSIGNED                    DEFAULT NULL COMMENT 'Updater ID',
    `created_at`  DATETIME         NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'Creation time',
    `updated_at`  DATETIME         NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'Update time',
    `deleted`     TINYINT(1)       NOT NULL DEFAULT 0 COMMENT 'Logical delete flag',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_config_key` (`config_key`, `deleted`),
    KEY `idx_category` (`category`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'System configuration table';

-- =============================================
-- Department/Organization Table
-- =============================================
DROP TABLE IF EXISTS `sys_department`;
CREATE TABLE `sys_department`
(
    `id`            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT 'Primary key',
    `parent_id`     BIGINT UNSIGNED          DEFAULT 0 COMMENT 'Parent department ID (0: root)',
    `department_name` VARCHAR(100)    NOT NULL COMMENT 'Department name',
    `department_code` VARCHAR(50)     NOT NULL COMMENT 'Department code (unique)',
    `department_path` VARCHAR(500)            DEFAULT NULL COMMENT 'Department hierarchy path (e.g., /1/2/3)',
    `level`         INT                       DEFAULT 0 COMMENT 'Department level',
    `sort_order`    INT              NOT NULL DEFAULT 0 COMMENT 'Sort order',
    `leader_id`     BIGINT UNSIGNED          DEFAULT NULL COMMENT 'Department leader user ID',
    `phone`         VARCHAR(20)               DEFAULT NULL COMMENT 'Contact phone',
    `email`         VARCHAR(100)              DEFAULT NULL COMMENT 'Contact email',
    `status`        TINYINT(1)       NOT NULL DEFAULT 1 COMMENT 'Status (0: disabled, 1: enabled)',
    `description`   VARCHAR(500)             DEFAULT NULL COMMENT 'Department description',
    `created_by`    BIGINT UNSIGNED          DEFAULT NULL COMMENT 'Creator ID',
    `updated_by`    BIGINT UNSIGNED          DEFAULT NULL COMMENT 'Updater ID',
    `created_at`    DATETIME         NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'Creation time',
    `updated_at`    DATETIME         NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'Update time',
    `deleted`       TINYINT(1)       NOT NULL DEFAULT 0 COMMENT 'Logical delete flag',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_department_code` (`department_code`, `deleted`),
    KEY `idx_parent_id` (`parent_id`),
    KEY `idx_status` (`status`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'Department/Organization table';

-- =============================================
-- User Table
-- =============================================
DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user`
(
    `id`                BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT 'Primary key',
    `username`          VARCHAR(50)     NOT NULL COMMENT 'Username (unique login)',
    `password`          VARCHAR(200)    NOT NULL COMMENT 'Password (BCrypt encrypted)',
    `real_name`         VARCHAR(100)    NOT NULL COMMENT 'Real name',
    `nickname`          VARCHAR(100)             DEFAULT NULL COMMENT 'Nickname/Display name',
    `email`             VARCHAR(100)             DEFAULT NULL COMMENT 'Email',
    `phone`             VARCHAR(20)              DEFAULT NULL COMMENT 'Phone number',
    `gender`            CHAR(1)                  DEFAULT NULL COMMENT 'Gender (M: male, F: female, O: other)',
    `avatar`            VARCHAR(500)             DEFAULT NULL COMMENT 'Avatar URL',
    `department_id`     BIGINT UNSIGNED          DEFAULT NULL COMMENT 'Department ID',
    `position`          VARCHAR(100)             DEFAULT NULL COMMENT 'Position/Job title',
    `employee_no`       VARCHAR(50)              DEFAULT NULL COMMENT 'Employee number',
    `status`            TINYINT(1)      NOT NULL DEFAULT 1 COMMENT 'Status (0: disabled, 1: enabled, 2: locked)',
    `type`              TINYINT(1)      NOT NULL DEFAULT 1 COMMENT 'User type (1: system user, 2: external user)',
    `is_admin`          TINYINT(1)      NOT NULL DEFAULT 0 COMMENT 'Is administrator (0: no, 1: yes)',
    `last_login_at`     DATETIME                 DEFAULT NULL COMMENT 'Last login time',
    `last_login_ip`     VARCHAR(50)              DEFAULT NULL COMMENT 'Last login IP',
    `password_updated_at` DATETIME               DEFAULT NULL COMMENT 'Last password update time',
    `expire_at`         DATETIME                 DEFAULT NULL COMMENT 'Account expiration time',
    `remark`            VARCHAR(500)             DEFAULT NULL COMMENT 'Remark',
    `created_by`        BIGINT UNSIGNED          DEFAULT NULL COMMENT 'Creator ID',
    `updated_by`        BIGINT UNSIGNED          DEFAULT NULL COMMENT 'Updater ID',
    `created_at`        DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'Creation time',
    `updated_at`        DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'Update time',
    `deleted`           TINYINT(1)      NOT NULL DEFAULT 0 COMMENT 'Logical delete flag',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`, `deleted`),
    UNIQUE KEY `uk_email` (`email`, `deleted`),
    UNIQUE KEY `uk_employee_no` (`employee_no`, `deleted`),
    KEY `idx_department_id` (`department_id`),
    KEY `idx_status` (`status`),
    KEY `idx_type` (`type`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'User table';

-- =============================================
-- Role Table
-- =============================================
DROP TABLE IF EXISTS `sys_role`;
CREATE TABLE `sys_role`
(
    `id`              BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT 'Primary key',
    `role_name`       VARCHAR(100)    NOT NULL COMMENT 'Role name',
    `role_code`       VARCHAR(50)     NOT NULL COMMENT 'Role code (unique)',
    `data_scope`      TINYINT(1)      NOT NULL DEFAULT 1 COMMENT 'Data permission scope (1: all, 2: custom, 3: department, 4: department and below, 5: self only)',
    `status`          TINYINT(1)      NOT NULL DEFAULT 1 COMMENT 'Status (0: disabled, 1: enabled)',
    `sort_order`      INT             NOT NULL DEFAULT 0 COMMENT 'Sort order',
    `is_system`       TINYINT(1)      NOT NULL DEFAULT 0 COMMENT 'Is system role (0: no, 1: yes)',
    `description`     VARCHAR(500)             DEFAULT NULL COMMENT 'Role description',
    `created_by`      BIGINT UNSIGNED          DEFAULT NULL COMMENT 'Creator ID',
    `updated_by`      BIGINT UNSIGNED          DEFAULT NULL COMMENT 'Updater ID',
    `created_at`      DATETIME         NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'Creation time',
    `updated_at`      DATETIME         NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'Update time',
    `deleted`         TINYINT(1)       NOT NULL DEFAULT 0 COMMENT 'Logical delete flag',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_role_code` (`role_code`, `deleted`),
    KEY `idx_status` (`status`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'Role table';

-- =============================================
-- Permission Table
-- =============================================
DROP TABLE IF EXISTS `sys_permission`;
CREATE TABLE `sys_permission`
(
    `id`              BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT 'Primary key',
    `parent_id`       BIGINT UNSIGNED          DEFAULT 0 COMMENT 'Parent permission ID (0: root)',
    `permission_name` VARCHAR(100)    NOT NULL COMMENT 'Permission name',
    `permission_code` VARCHAR(100)    NOT NULL COMMENT 'Permission code (unique, e.g., user:create)',
    `permission_type` VARCHAR(20)     NOT NULL COMMENT 'Permission type (menu, button, API)',
    `menu_path`       VARCHAR(200)             DEFAULT NULL COMMENT 'Frontend routing path',
    `component_path`  VARCHAR(200)             DEFAULT NULL COMMENT 'Frontend component path',
    `api_path`        VARCHAR(200)             DEFAULT NULL COMMENT 'Backend API path',
    `api_method`      VARCHAR(10)              DEFAULT NULL COMMENT 'HTTP method (GET, POST, PUT, DELETE)',
    `icon`            VARCHAR(100)             DEFAULT NULL COMMENT 'Menu icon',
    `sort_order`      INT              NOT NULL DEFAULT 0 COMMENT 'Sort order',
    `visible`         TINYINT(1)       NOT NULL DEFAULT 1 COMMENT 'Is visible (0: hidden, 1: visible)',
    `status`          TINYINT(1)       NOT NULL DEFAULT 1 COMMENT 'Status (0: disabled, 1: enabled)',
    `is_system`       TINYINT(1)       NOT NULL DEFAULT 0 COMMENT 'Is system permission (0: no, 1: yes)',
    `description`     VARCHAR(500)             DEFAULT NULL COMMENT 'Permission description',
    `created_by`      BIGINT UNSIGNED          DEFAULT NULL COMMENT 'Creator ID',
    `updated_by`      BIGINT UNSIGNED          DEFAULT NULL COMMENT 'Updater ID',
    `created_at`      DATETIME         NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'Creation time',
    `updated_at`      DATETIME         NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'Update time',
    `deleted`         TINYINT(1)       NOT NULL DEFAULT 0 COMMENT 'Logical delete flag',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_permission_code` (`permission_code`, `deleted`),
    KEY `idx_parent_id` (`parent_id`),
    KEY `idx_permission_type` (`permission_type`),
    KEY `idx_status` (`status`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'Permission table';

-- =============================================
-- User-Role Relation Table
-- =============================================
DROP TABLE IF EXISTS `sys_user_role`;
CREATE TABLE `sys_user_role`
(
    `id`          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT 'Primary key',
    `user_id`     BIGINT UNSIGNED NOT NULL COMMENT 'User ID',
    `role_id`     BIGINT UNSIGNED NOT NULL COMMENT 'Role ID',
    `created_by`  BIGINT UNSIGNED          DEFAULT NULL COMMENT 'Creator ID',
    `created_at`  DATETIME         NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'Creation time',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_role` (`user_id`, `role_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_role_id` (`role_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'User-role relation table';

-- =============================================
-- Role-Permission Relation Table
-- =============================================
DROP TABLE IF EXISTS `sys_role_permission`;
CREATE TABLE `sys_role_permission`
(
    `id`            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT 'Primary key',
    `role_id`       BIGINT UNSIGNED NOT NULL COMMENT 'Role ID',
    `permission_id` BIGINT UNSIGNED NOT NULL COMMENT 'Permission ID',
    `created_by`    BIGINT UNSIGNED          DEFAULT NULL COMMENT 'Creator ID',
    `created_at`    DATETIME         NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'Creation time',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_role_permission` (`role_id`, `permission_id`),
    KEY `idx_role_id` (`role_id`),
    KEY `idx_permission_id` (`permission_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'Role-permission relation table';

-- =============================================
-- Role Data Scope Table (for custom data permissions)
-- =============================================
DROP TABLE IF EXISTS `sys_role_data_scope`;
CREATE TABLE `sys_role_data_scope`
(
    `id`            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT 'Primary key',
    `role_id`       BIGINT UNSIGNED NOT NULL COMMENT 'Role ID',
    `department_id` BIGINT UNSIGNED NOT NULL COMMENT 'Department ID',
    `created_by`    BIGINT UNSIGNED          DEFAULT NULL COMMENT 'Creator ID',
    `created_at`    DATETIME         NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'Creation time',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_role_dept` (`role_id`, `department_id`),
    KEY `idx_role_id` (`role_id`),
    KEY `idx_department_id` (`department_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'Role data scope table';

-- =============================================
-- Audit Log Table
-- =============================================
DROP TABLE IF EXISTS `sys_audit_log`;
CREATE TABLE `sys_audit_log`
(
    `id`            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT 'Primary key',
    `module`        VARCHAR(50)     NOT NULL COMMENT 'Module name (user, role, permission, etc.)',
    `operation`     VARCHAR(50)     NOT NULL COMMENT 'Operation type (create, update, delete, query, login, logout)',
    `business_type` VARCHAR(50)              DEFAULT NULL COMMENT 'Business type',
    `method`        VARCHAR(200)             DEFAULT NULL COMMENT 'Java method name',
    `request_url`   VARCHAR(500)             DEFAULT NULL COMMENT 'Request URL',
    `request_method` VARCHAR(10)             DEFAULT NULL COMMENT 'HTTP method',
    `request_params` TEXT                    DEFAULT NULL COMMENT 'Request parameters',
    `response_data` TEXT                    DEFAULT NULL COMMENT 'Response data',
    `operator_id`   BIGINT UNSIGNED          DEFAULT NULL COMMENT 'Operator ID',
    `operator_name` VARCHAR(100)             DEFAULT NULL COMMENT 'Operator name',
    `dept_id`       BIGINT UNSIGNED          DEFAULT NULL COMMENT 'Operator department ID',
    `dept_name`     VARCHAR(100)             DEFAULT NULL COMMENT 'Operator department name',
    `operator_ip`   VARCHAR(50)              DEFAULT NULL COMMENT 'Operator IP address',
    `status`        TINYINT(1)      NOT NULL DEFAULT 1 COMMENT 'Operation status (0: failed, 1: success)',
    `error_msg`     TEXT                    DEFAULT NULL COMMENT 'Error message',
    `execute_time`   BIGINT                  DEFAULT NULL COMMENT 'Execution time (milliseconds)',
    `created_at`    DATETIME         NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'Operation time',
    PRIMARY KEY (`id`),
    KEY `idx_module` (`module`),
    KEY `idx_operation` (`operation`),
    KEY `idx_operator_id` (`operator_id`),
    KEY `idx_created_at` (`created_at`),
    KEY `idx_status` (`status`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'Audit log table';

-- =============================================
-- Operation Log Table (separate from audit log)
-- =============================================
DROP TABLE IF EXISTS `sys_operation_log`;
CREATE TABLE `sys_operation_log`
(
    `id`             BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT 'Primary key',
    `log_type`       VARCHAR(20)     NOT NULL COMMENT 'Log type (login, operation, exception)',
    `title`          VARCHAR(100)    NOT NULL COMMENT 'Log title',
    `business_type`  VARCHAR(50)              DEFAULT NULL COMMENT 'Business type',
    `method`         VARCHAR(200)             DEFAULT NULL COMMENT 'Java method name',
    `request_url`    VARCHAR(500)             DEFAULT NULL COMMENT 'Request URL',
    `request_method` VARCHAR(10)              DEFAULT NULL COMMENT 'HTTP method',
    `request_params` TEXT                     DEFAULT NULL COMMENT 'Request parameters',
    `response_data`  TEXT                     DEFAULT NULL COMMENT 'Response data',
    `operator_id`    BIGINT UNSIGNED          DEFAULT NULL COMMENT 'Operator ID',
    `operator_name`  VARCHAR(100)             DEFAULT NULL COMMENT 'Operator name',
    `dept_name`      VARCHAR(100)             DEFAULT NULL COMMENT 'Department name',
    `operator_ip`    VARCHAR(50)              DEFAULT NULL COMMENT 'Operator IP address',
    `operator_location` VARCHAR(255)          DEFAULT NULL COMMENT 'Operator location',
    `browser`        VARCHAR(100)             DEFAULT NULL COMMENT 'Browser',
    `os`             VARCHAR(100)             DEFAULT NULL COMMENT 'Operating system',
    `status`         TINYINT(1)      NOT NULL DEFAULT 1 COMMENT 'Operation status (0: failed, 1: success)',
    `error_msg`      TEXT                     DEFAULT NULL COMMENT 'Error message',
    `execute_time`    BIGINT                   DEFAULT NULL COMMENT 'Execution time (milliseconds)',
    `created_at`     DATETIME         NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'Operation time',
    PRIMARY KEY (`id`),
    KEY `idx_log_type` (`log_type`),
    KEY `idx_operator_id` (`operator_id`),
    KEY `idx_created_at` (`created_at`),
    KEY `idx_status` (`status`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'Operation log table';

-- =============================================
-- Login Log Table
-- =============================================
DROP TABLE IF EXISTS `sys_login_log`;
CREATE TABLE `sys_login_log`
(
    `id`            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT 'Primary key',
    `username`      VARCHAR(100)    NOT NULL COMMENT 'Username',
    `login_type`    VARCHAR(20)     NOT NULL DEFAULT 'web' COMMENT 'Login type (web, app, api)',
    `operator_id`   BIGINT UNSIGNED          DEFAULT NULL COMMENT 'User ID',
    `operator_name` VARCHAR(100)             DEFAULT NULL COMMENT 'User name',
    `dept_name`     VARCHAR(100)             DEFAULT NULL COMMENT 'Department name',
    `login_ip`      VARCHAR(50)              DEFAULT NULL COMMENT 'Login IP',
    `login_location` VARCHAR(255)            DEFAULT NULL COMMENT 'Login location',
    `browser`       VARCHAR(100)             DEFAULT NULL COMMENT 'Browser',
    `os`            VARCHAR(100)             DEFAULT NULL COMMENT 'Operating system',
    `status`        TINYINT(1)      NOT NULL DEFAULT 1 COMMENT 'Login status (0: failed, 1: success)',
    `msg`           VARCHAR(500)             DEFAULT NULL COMMENT 'Message',
    `login_time`    DATETIME         NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'Login time',
    PRIMARY KEY (`id`),
    KEY `idx_username` (`username`),
    KEY `idx_operator_id` (`operator_id`),
    KEY `idx_login_time` (`login_time`),
    KEY `idx_status` (`status`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'Login log table';

-- =============================================
-- User Online Session Table
-- =============================================
DROP TABLE IF EXISTS `sys_user_online`;
CREATE TABLE `sys_user_online`
(
    `id`            VARCHAR(50)     NOT NULL COMMENT 'Session ID',
    `user_id`       BIGINT UNSIGNED          DEFAULT NULL COMMENT 'User ID',
    `username`      VARCHAR(100)    NOT NULL COMMENT 'Username',
    `dept_name`     VARCHAR(100)             DEFAULT NULL COMMENT 'Department name',
    `login_ip`      VARCHAR(50)              DEFAULT NULL COMMENT 'Login IP',
    `login_location` VARCHAR(255)            DEFAULT NULL COMMENT 'Login location',
    `browser`       VARCHAR(100)             DEFAULT NULL COMMENT 'Browser',
    `os`            VARCHAR(100)             DEFAULT NULL COMMENT 'Operating system',
    `status`        VARCHAR(20)     NOT NULL DEFAULT 'online' COMMENT 'Status (online, offline)',
    `login_time`    DATETIME         NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'Login time',
    `last_access_time` DATETIME               DEFAULT NULL COMMENT 'Last access time',
    `expire_time`   DATETIME         NOT NULL COMMENT 'Expire time',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_status` (`status`),
    KEY `idx_expire_time` (`expire_time`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'User online session table';

-- =============================================
-- Message Notification Table
-- =============================================
DROP TABLE IF EXISTS `sys_notification`;
CREATE TABLE `sys_notification`
(
    `id`            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT 'Primary key',
    `title`         VARCHAR(200)    NOT NULL COMMENT 'Notification title',
    `content`       TEXT            NOT NULL COMMENT 'Notification content',
    `type`          VARCHAR(20)     NOT NULL COMMENT 'Notification type (system, message, announcement)',
    `priority`      TINYINT(1)      NOT NULL DEFAULT 1 COMMENT 'Priority (1: low, 2: medium, 3: high)',
    `target_type`   VARCHAR(20)     NOT NULL COMMENT 'Target type (all, user, role, department)',
    `target_id`     BIGINT UNSIGNED          DEFAULT NULL COMMENT 'Target ID (user_id/role_id/department_id)',
    `publisher_id`  BIGINT UNSIGNED          DEFAULT NULL COMMENT 'Publisher ID',
    `publisher_name` VARCHAR(100)           DEFAULT NULL COMMENT 'Publisher name',
    `publish_time`   DATETIME         NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'Publish time',
    `status`        TINYINT(1)      NOT NULL DEFAULT 1 COMMENT 'Status (0: draft, 1: published, 2: closed)',
    `created_at`    DATETIME         NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'Creation time',
    `updated_at`    DATETIME         NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'Update time',
    `deleted`       TINYINT(1)      NOT NULL DEFAULT 0 COMMENT 'Logical delete flag',
    PRIMARY KEY (`id`),
    KEY `idx_type` (`type`),
    KEY `idx_target_type` (`target_type`),
    KEY `idx_status` (`status`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'Message notification table';

-- =============================================
-- User Notification Relation Table
-- =============================================
DROP TABLE IF EXISTS `sys_user_notification`;
CREATE TABLE `sys_user_notification`
(
    `id`              BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT 'Primary key',
    `notification_id` BIGINT UNSIGNED NOT NULL COMMENT 'Notification ID',
    `user_id`         BIGINT UNSIGNED NOT NULL COMMENT 'User ID',
    `is_read`         TINYINT(1)      NOT NULL DEFAULT 0 COMMENT 'Is read (0: unread, 1: read)',
    `read_time`       DATETIME                 DEFAULT NULL COMMENT 'Read time',
    `created_at`      DATETIME         NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'Creation time',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_notification_user` (`notification_id`, `user_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_is_read` (`is_read`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'User notification relation table';
