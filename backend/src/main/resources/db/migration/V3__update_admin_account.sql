-- V3__update_admin_account.sql
-- 作者: hwquiet
-- 日期: 2026-12-2
-- 描述: 更新管理员账号为 admin/admin123

UPDATE sys_user
SET username = 'admin',
    password = '$2a$10$22maFysStaKsSqNQfuFQl.EFlcW6wXYdletLD56TCv56.yazQuAoe',
    real_name = 'admin'
WHERE id = 1;
