-- V5__fix_role_menu_ancestors.sql
-- 作者: hwquiet
-- 日期: 2026-12-01
-- 描述: 修复角色只分配按钮权限时缺少上级菜单，导致菜单树断裂、页面权限丢失的问题

-- =============================================
-- 说明:
-- 权限树中勾选按钮时只会提交按钮ID，若角色菜单中缺少按钮所属的
-- 菜单(页面)和目录，用户登录后将无法构建出完整的菜单树，
-- 表现为整个模块的菜单权限丢失。
--
-- 这里为已有数据补全所有上级菜单。每执行一次补全一层父级，
-- 连续执行多次以覆盖任意层级 (通常为 目录 -> 菜单 -> 按钮 三层)。
-- 使用 INSERT IGNORE 依赖 sys_role_menu 上的唯一键 (role_id, menu_id) 去重。
-- =============================================

-- 第 1 层: 补全按钮/菜单的直接父级
INSERT IGNORE INTO sys_role_menu (role_id, menu_id)
SELECT DISTINCT rm.role_id, m.parent_id
FROM sys_role_menu rm
INNER JOIN sys_menu m ON m.id = rm.menu_id
WHERE m.parent_id IS NOT NULL
  AND m.parent_id <> 0;

-- 第 2 层: 补全父级的父级
INSERT IGNORE INTO sys_role_menu (role_id, menu_id)
SELECT DISTINCT rm.role_id, m.parent_id
FROM sys_role_menu rm
INNER JOIN sys_menu m ON m.id = rm.menu_id
WHERE m.parent_id IS NOT NULL
  AND m.parent_id <> 0;

-- 第 3 层
INSERT IGNORE INTO sys_role_menu (role_id, menu_id)
SELECT DISTINCT rm.role_id, m.parent_id
FROM sys_role_menu rm
INNER JOIN sys_menu m ON m.id = rm.menu_id
WHERE m.parent_id IS NOT NULL
  AND m.parent_id <> 0;

-- 第 4 层
INSERT IGNORE INTO sys_role_menu (role_id, menu_id)
SELECT DISTINCT rm.role_id, m.parent_id
FROM sys_role_menu rm
INNER JOIN sys_menu m ON m.id = rm.menu_id
WHERE m.parent_id IS NOT NULL
  AND m.parent_id <> 0;

-- 第 5 层 (兜底)
INSERT IGNORE INTO sys_role_menu (role_id, menu_id)
SELECT DISTINCT rm.role_id, m.parent_id
FROM sys_role_menu rm
INNER JOIN sys_menu m ON m.id = rm.menu_id
WHERE m.parent_id IS NOT NULL
  AND m.parent_id <> 0;
