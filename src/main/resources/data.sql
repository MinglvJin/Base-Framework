-- Seed data for dev/test (BCrypt hash of "admin123")
INSERT INTO sys_user (username, password, nickname, enabled)
SELECT 'admin', '$2a$10$gLaXko1j7MXw1mfB1V/fUe9uZ9eLu8oQta72RmrnSevDAZ9ZoX63y', 'Administrator', TRUE
WHERE NOT EXISTS (SELECT 1 FROM sys_user WHERE username = 'admin');

INSERT INTO sys_role (name, code)
SELECT 'Administrator', 'ADMIN'
WHERE NOT EXISTS (SELECT 1 FROM sys_role WHERE code = 'ADMIN');

INSERT INTO sys_permission (name, code)
SELECT 'User Create', 'USER:CREATE'
WHERE NOT EXISTS (SELECT 1 FROM sys_permission WHERE code = 'USER:CREATE');

INSERT INTO sys_permission (name, code)
SELECT 'User Read', 'USER:READ'
WHERE NOT EXISTS (SELECT 1 FROM sys_permission WHERE code = 'USER:READ');

INSERT INTO sys_permission (name, code)
SELECT 'User Update', 'USER:UPDATE'
WHERE NOT EXISTS (SELECT 1 FROM sys_permission WHERE code = 'USER:UPDATE');

INSERT INTO sys_permission (name, code)
SELECT 'User Delete', 'USER:DELETE'
WHERE NOT EXISTS (SELECT 1 FROM sys_permission WHERE code = 'USER:DELETE');

INSERT INTO sys_user_role (user_id, role_id)
SELECT 1, 1
WHERE NOT EXISTS (SELECT 1 FROM sys_user_role WHERE user_id = 1 AND role_id = 1);

INSERT INTO sys_role_permission (role_id, permission_id)
SELECT 1, 1
WHERE NOT EXISTS (SELECT 1 FROM sys_role_permission WHERE role_id = 1 AND permission_id = 1);

INSERT INTO sys_role_permission (role_id, permission_id)
SELECT 1, 2
WHERE NOT EXISTS (SELECT 1 FROM sys_role_permission WHERE role_id = 1 AND permission_id = 2);

INSERT INTO sys_role_permission (role_id, permission_id)
SELECT 1, 3
WHERE NOT EXISTS (SELECT 1 FROM sys_role_permission WHERE role_id = 1 AND permission_id = 3);

INSERT INTO sys_role_permission (role_id, permission_id)
SELECT 1, 4
WHERE NOT EXISTS (SELECT 1 FROM sys_role_permission WHERE role_id = 1 AND permission_id = 4);

-- Product permissions (example module)
INSERT INTO sys_permission (name, code)
SELECT 'Product Create', 'PRODUCT:CREATE'
WHERE NOT EXISTS (SELECT 1 FROM sys_permission WHERE code = 'PRODUCT:CREATE');

INSERT INTO sys_permission (name, code)
SELECT 'Product Read', 'PRODUCT:READ'
WHERE NOT EXISTS (SELECT 1 FROM sys_permission WHERE code = 'PRODUCT:READ');

INSERT INTO sys_permission (name, code)
SELECT 'Product Update', 'PRODUCT:UPDATE'
WHERE NOT EXISTS (SELECT 1 FROM sys_permission WHERE code = 'PRODUCT:UPDATE');

INSERT INTO sys_permission (name, code)
SELECT 'Product Delete', 'PRODUCT:DELETE'
WHERE NOT EXISTS (SELECT 1 FROM sys_permission WHERE code = 'PRODUCT:DELETE');

-- Assign product permissions to admin role (role_id=1, permission_ids 5-8)
INSERT INTO sys_role_permission (role_id, permission_id)
SELECT 1, 5 WHERE NOT EXISTS (SELECT 1 FROM sys_role_permission WHERE role_id = 1 AND permission_id = 5);

INSERT INTO sys_role_permission (role_id, permission_id)
SELECT 1, 6 WHERE NOT EXISTS (SELECT 1 FROM sys_role_permission WHERE role_id = 1 AND permission_id = 6);

INSERT INTO sys_role_permission (role_id, permission_id)
SELECT 1, 7 WHERE NOT EXISTS (SELECT 1 FROM sys_role_permission WHERE role_id = 1 AND permission_id = 7);

INSERT INTO sys_role_permission (role_id, permission_id)
SELECT 1, 8 WHERE NOT EXISTS (SELECT 1 FROM sys_role_permission WHERE role_id = 1 AND permission_id = 8);
