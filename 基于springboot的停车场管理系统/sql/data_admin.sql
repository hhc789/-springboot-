-- 初始化管理员账号（执行 schema.sql 后执行本文件）
-- 密码: 123456（明文存储）
USE `parking_management`;

INSERT INTO `sys_user` (username, password, nickname, status, deleted) VALUES
('admin', '123456', '系统管理员', 1, 0);

INSERT INTO `sys_user_role` (user_id, role_id)
SELECT u.id, r.id FROM sys_user u CROSS JOIN sys_role r
WHERE u.username = 'admin' AND u.deleted = 0 AND r.role_code = 'SUPER_ADMIN'
LIMIT 1;
