-- =============================================
-- User Management System Initial Data
-- Version: 1.0.0
-- =============================================

USE `user_management`;

-- =============================================
-- Insert System Configuration
-- =============================================
INSERT INTO `sys_config` (`config_key`, `config_value`, `config_type`, `category`, `description`, `is_system`)
VALUES
    ('system.name', 'User Management System', 'string', 'system', 'System name', 1),
    ('system.version', '1.0.0', 'string', 'system', 'System version', 1),
    ('user.password.expire.days', '90', 'number', 'security', 'Password expiration days (0: never expire)', 1),
    ('user.password.history', '5', 'number', 'security', 'Number of historical passwords to check', 1),
    ('user.login.max.retry', '5', 'number', 'security', 'Maximum login retry times', 1),
    ('user.session.timeout', '30', 'number', 'security', 'Session timeout (minutes)', 1),
    ('user.register.enabled', 'false', 'boolean', 'user', 'Enable user self-registration', 1),
    ('file.upload.max.size', '10485760', 'number', 'file', 'Maximum file upload size (bytes)', 1);

-- =============================================
-- Insert Default Departments
-- =============================================
INSERT INTO `sys_department` (`id`, `parent_id`, `department_name`, `department_code`, `department_path`, `level`, `sort_order`, `description`, `created_by`, `updated_by`)
VALUES
    (1, 0, 'Headquarters', 'HQ', '/1', 1, 1, 'Company Headquarters', 1, 1),
    (2, 1, 'Technology Department', 'TECH', '/1/2', 2, 1, 'Responsible for technology R&D', 1, 1),
    (3, 1, 'Human Resources', 'HR', '/1/3', 2, 2, 'Responsible for HR management', 1, 1),
    (4, 1, 'Finance Department', 'FINANCE', '/1/4', 2, 3, 'Responsible for financial management', 1, 1),
    (5, 1, 'Marketing Department', 'MARKETING', '/1/5', 2, 4, 'Responsible for marketing', 1, 1),
    (6, 2, 'Development Team', 'DEV', '/1/2/6', 3, 1, 'Software Development Team', 1, 1),
    (7, 2, 'Testing Team', 'QA', '/1/2/7', 3, 2, 'Software Testing Team', 1, 1),
    (8, 2, 'Operations Team', 'OPS', '/1/2/8', 3, 3, 'System Operations Team', 1, 1);

-- =============================================
-- Insert Default Permissions
-- =============================================
-- User Management Permissions
INSERT INTO `sys_permission` (`id`, `parent_id`, `permission_name`, `permission_code`, `permission_type`, `menu_path`, `component_path`, `api_path`, `api_method`, `icon`, `sort_order`, `visible`, `status`, `is_system`)
VALUES
    (1, 0, 'User Management', 'user:management', 'menu', '/system/user', 'system/user/index', NULL, NULL, 'User', 1, 1, 1, 1),
    (2, 1, 'User Query', 'user:query', 'button', NULL, NULL, '/api/user', 'GET', NULL, 1, 1, 1, 1),
    (3, 1, 'User Create', 'user:create', 'button', NULL, NULL, '/api/user', 'POST', NULL, 2, 1, 1, 1),
    (4, 1, 'User Update', 'user:update', 'button', NULL, NULL, '/api/user/*', 'PUT', NULL, 3, 1, 1, 1),
    (5, 1, 'User Delete', 'user:delete', 'button', NULL, NULL, '/api/user/*', 'DELETE', NULL, 4, 1, 1, 1),
    (6, 1, 'User Export', 'user:export', 'button', NULL, NULL, '/api/user/export', 'POST', NULL, 5, 1, 1, 1),
    (7, 1, 'User Import', 'user:import', 'button', NULL, NULL, '/api/user/import', 'POST', NULL, 6, 1, 1, 1),
    (8, 1, 'Reset Password', 'user:reset-password', 'button', NULL, NULL, '/api/user/*/reset-password', 'PUT', NULL, 7, 1, 1, 1),

    -- Role Management Permissions
    (10, 0, 'Role Management', 'role:management', 'menu', '/system/role', 'system/role/index', NULL, NULL, 'UserFilled', 2, 1, 1, 1),
    (11, 10, 'Role Query', 'role:query', 'button', NULL, NULL, '/api/role', 'GET', NULL, 1, 1, 1, 1),
    (12, 10, 'Role Create', 'role:create', 'button', NULL, NULL, '/api/role', 'POST', NULL, 2, 1, 1, 1),
    (13, 10, 'Role Update', 'role:update', 'button', NULL, NULL, '/api/role/*', 'PUT', NULL, 3, 1, 1, 1),
    (14, 10, 'Role Delete', 'role:delete', 'button', NULL, NULL, '/api/role/*', 'DELETE', NULL, 4, 1, 1, 1),
    (15, 10, 'Role Permission Assignment', 'role:assign-permission', 'button', NULL, NULL, '/api/role/*/permissions', 'PUT', NULL, 5, 1, 1, 1),
    (16, 10, 'Role Data Scope', 'role:data-scope', 'button', NULL, NULL, '/api/role/*/data-scope', 'PUT', NULL, 6, 1, 1, 1),

    -- Permission Management Permissions
    (20, 0, 'Permission Management', 'permission:management', 'menu', '/system/permission', 'system/permission/index', NULL, NULL, 'Lock', 3, 1, 1, 1),
    (21, 20, 'Permission Query', 'permission:query', 'button', NULL, NULL, '/api/permission', 'GET', NULL, 1, 1, 1, 1),
    (22, 20, 'Permission Create', 'permission:create', 'button', NULL, NULL, '/api/permission', 'POST', NULL, 2, 1, 1, 1),
    (23, 20, 'Permission Update', 'permission:update', 'button', NULL, NULL, '/api/permission/*', 'PUT', NULL, 3, 1, 1, 1),
    (24, 20, 'Permission Delete', 'permission:delete', 'button', NULL, NULL, '/api/permission/*', 'DELETE', NULL, 4, 1, 1, 1),

    -- Department Management Permissions
    (30, 0, 'Department Management', 'dept:management', 'menu', '/system/dept', 'system/dept/index', NULL, NULL, 'OfficeBuilding', 4, 1, 1, 1),
    (31, 30, 'Department Query', 'dept:query', 'button', NULL, NULL, '/api/dept', 'GET', NULL, 1, 1, 1, 1),
    (32, 30, 'Department Create', 'dept:create', 'button', NULL, NULL, '/api/dept', 'POST', NULL, 2, 1, 1, 1),
    (33, 30, 'Department Update', 'dept:update', 'button', NULL, NULL, '/api/dept/*', 'PUT', NULL, 3, 1, 1, 1),
    (34, 30, 'Department Delete', 'dept:delete', 'button', NULL, NULL, '/api/dept/*', 'DELETE', NULL, 4, 1, 1, 1),

    -- Log Management Permissions
    (40, 0, 'Log Management', 'log:management', 'menu', '/system/log', NULL, NULL, NULL, 'Document', 5, 1, 1, 1),
    (41, 40, 'Operation Log', 'log:operation', 'menu', '/system/log/operation', 'system/log/operation', '/api/log/operation', 'GET', NULL, 1, 1, 1, 1),
    (42, 40, 'Login Log', 'log:login', 'menu', '/system/log/login', 'system/log/login', '/api/log/login', 'GET', NULL, 2, 1, 1, 1),
    (43, 40, 'Audit Log', 'log:audit', 'menu', '/system/log/audit', 'system/log/audit', '/api/log/audit', 'GET', NULL, 3, 1, 1, 1);

-- =============================================
-- Insert Default Roles
-- =============================================
INSERT INTO `sys_role` (`id`, `role_name`, `role_code`, `data_scope`, `status`, `sort_order`, `is_system`, `description`, `created_by`, `updated_by`)
VALUES
    (1, 'Super Administrator', 'ROLE_SUPER_ADMIN', 1, 1, 1, 1, 'Super administrator, has all permissions', 1, 1),
    (2, 'Administrator', 'ROLE_ADMIN', 2, 1, 2, 1, 'System administrator', 1, 1),
    (3, 'Ordinary User', 'ROLE_USER', 4, 1, 3, 1, 'Ordinary system user', 1, 1),
    (4, 'Guest', 'ROLE_GUEST', 5, 1, 4, 1, 'Guest user, limited permissions', 1, 1);

-- =============================================
-- Insert Default Users
-- =============================================
-- Password is: admin123 (BCrypt encrypted)
INSERT INTO `sys_user` (`id`, `username`, `password`, `real_name`, `nickname`, `email`, `phone`, `gender`, `department_id`, `position`, `employee_no`, `status`, `type`, `is_admin`, `created_by`, `updated_by`)
VALUES
    (1, 'admin', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE/T/14p8qEm7e', 'System Administrator', 'Admin', 'admin@example.com', '13800138000', 'M', 2, 'System Administrator', 'EMP001', 1, 1, 1, 1, 1),
    (2, 'user', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE/T/14p8qEm7e', 'Test User', 'User', 'user@example.com', '13800138001', 'M', 6, 'Developer', 'EMP002', 1, 1, 0, 1, 1);

-- =============================================
-- Insert User-Role Relations
-- =============================================
INSERT INTO `sys_user_role` (`user_id`, `role_id`, `created_by`)
VALUES
    (1, 1, 1),
    (1, 2, 1),
    (2, 3, 1);

-- =============================================
-- Insert Role-Permission Relations
-- =============================================
-- Super Administrator has all permissions
INSERT INTO `sys_role_permission` (`role_id`, `permission_id`, `created_by`)
SELECT 1, id, 1 FROM `sys_permission`;

-- Administrator has basic management permissions (excluding some sensitive operations)
INSERT INTO `sys_role_permission` (`role_id`, `permission_id`, `created_by`)
VALUES
    (2, 1, 1), (2, 2, 1), (2, 3, 1), (2, 4, 1), (2, 6, 1), (2, 7, 1),  -- User management
    (2, 10, 1), (2, 11, 1), (2, 12, 1), (2, 13, 1),                      -- Role management
    (2, 20, 1), (2, 21, 1),                                                -- Permission management
    (2, 30, 1), (2, 31, 1), (2, 32, 1), (2, 33, 1),                      -- Department management
    (2, 40, 1), (2, 41, 1), (2, 42, 1), (2, 43, 1);                      -- Log management

-- Ordinary User has basic query permissions
INSERT INTO `sys_role_permission` (`role_id`, `permission_id`, `created_by`)
VALUES
    (3, 2, 1),  -- User query
    (3, 11, 1), -- Role query
    (3, 21, 1), -- Permission query
    (3, 31, 1); -- Department query

-- Guest has minimal permissions
INSERT INTO `sys_role_permission` (`role_id`, `permission_id`, `created_by`)
VALUES
    (4, 2, 1);
