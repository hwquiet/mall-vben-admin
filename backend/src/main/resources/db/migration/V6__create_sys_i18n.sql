-- V6__create_sys_i18n.sql
-- 作者: hwquiet
-- 日期: 2026-12-02
-- 描述: 创建统一多语言翻译表，并初始化系统内置菜单/角色/部门的英文翻译
--
-- 设计说明:
-- 1. 业务表原有字段保留默认语言(zh-CN)内容，作为翻译缺失时的兜底；
-- 2. sys_i18n 按 (资源类型, 资源ID, 字段名, 语言) 唯一，存放非默认语言的翻译；
-- 3. 新增语言只需插入数据，无需修改表结构。

-- =============================================
-- 1. 创建多语言翻译表
-- =============================================
CREATE TABLE IF NOT EXISTS sys_i18n (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    resource_type VARCHAR(50)  NOT NULL COMMENT '资源类型: menu/role/dept',
    resource_id   BIGINT       NOT NULL COMMENT '资源ID',
    field_name    VARCHAR(50)  NOT NULL COMMENT '字段名: menu_name/role_name/dept_name',
    locale        VARCHAR(20)  NOT NULL COMMENT '语言: zh-CN/en-US',
    content       VARCHAR(2000) NOT NULL COMMENT '翻译内容',
    create_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_i18n (resource_type, resource_id, field_name, locale),
    KEY idx_i18n_lookup (resource_type, field_name, locale, resource_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='多语言翻译表';

-- =============================================
-- 2. 初始化菜单英文翻译 (按菜单名称匹配，避免依赖固定ID)
-- =============================================
INSERT IGNORE INTO sys_i18n (resource_type, resource_id, field_name, locale, content)
SELECT 'menu', id, 'menu_name', 'en-US',
       CASE menu_name
           WHEN '系统管理' THEN 'System Management'
           WHEN '权限测试' THEN 'Permission Test'
           WHEN '用户管理' THEN 'User Management'
           WHEN '用户新增' THEN 'Add User'
           WHEN '用户编辑' THEN 'Edit User'
           WHEN '用户删除' THEN 'Delete User'
           WHEN '重置密码' THEN 'Reset Password'
           WHEN '角色管理' THEN 'Role Management'
           WHEN '角色新增' THEN 'Add Role'
           WHEN '角色编辑' THEN 'Edit Role'
           WHEN '角色删除' THEN 'Delete Role'
           WHEN '分配权限' THEN 'Assign Permissions'
           WHEN '菜单管理' THEN 'Menu Management'
           WHEN '菜单新增' THEN 'Add Menu'
           WHEN '菜单编辑' THEN 'Edit Menu'
           WHEN '菜单删除' THEN 'Delete Menu'
           WHEN '部门管理' THEN 'Department Management'
           WHEN '部门新增' THEN 'Add Department'
           WHEN '部门编辑' THEN 'Edit Department'
           WHEN '部门删除' THEN 'Delete Department'
           WHEN '数据权限测试' THEN 'Data Scope Test'
           WHEN '新增' THEN 'Add'
           WHEN '编辑' THEN 'Edit'
           WHEN '删除' THEN 'Delete'
           ELSE menu_name
       END
FROM sys_menu
WHERE menu_name IN (
    '系统管理', '权限测试', '用户管理', '用户新增', '用户编辑', '用户删除', '重置密码',
    '角色管理', '角色新增', '角色编辑', '角色删除', '分配权限',
    '菜单管理', '菜单新增', '菜单编辑', '菜单删除',
    '部门管理', '部门新增', '部门编辑', '部门删除',
    '数据权限测试', '新增', '编辑', '删除'
);

-- =============================================
-- 3. 初始化角色英文翻译 (按角色编码匹配)
-- =============================================
INSERT IGNORE INTO sys_i18n (resource_type, resource_id, field_name, locale, content)
SELECT 'role', id, 'role_name', 'en-US',
       CASE role_code
           WHEN 'admin' THEN 'Super Administrator'
           WHEN 'user' THEN 'Normal User'
           WHEN 'test_all' THEN 'All Data'
           WHEN 'test_dept' THEN 'Department Data'
           WHEN 'test_dept_child' THEN 'Department and Children Data'
           WHEN 'test_self' THEN 'Own Data Only'
           WHEN 'test_custom' THEN 'Custom Departments'
           ELSE role_name
       END
FROM sys_role
WHERE role_code IN (
    'admin', 'user', 'test_all', 'test_dept', 'test_dept_child', 'test_self', 'test_custom'
);

-- =============================================
-- 4. 初始化部门英文翻译 (按部门名称匹配)
-- =============================================
INSERT IGNORE INTO sys_i18n (resource_type, resource_id, field_name, locale, content)
SELECT 'dept', id, 'dept_name', 'en-US',
       CASE dept_name
           WHEN '总公司' THEN 'Head Office'
           WHEN '研发部' THEN 'R&D Department'
           WHEN '前端组' THEN 'Frontend Team'
           WHEN '后端组' THEN 'Backend Team'
           WHEN '运营部' THEN 'Operations Department'
           WHEN '市场组' THEN 'Marketing Team'
           WHEN '客服组' THEN 'Customer Service Team'
           WHEN '财务部' THEN 'Finance Department'
           ELSE dept_name
       END
FROM sys_dept
WHERE dept_name IN (
    '总公司', '研发部', '前端组', '后端组', '运营部', '市场组', '客服组', '财务部'
);
