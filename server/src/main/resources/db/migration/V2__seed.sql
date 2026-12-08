-- 初始管理员与演示用户；密码哈希在首次启动前由 PasswordHashTool 生成后替换
INSERT INTO sys_user (email, password, nickname, role, status, mfa_enabled, token_version, failed_attempts)
VALUES ('admin@ocreate.local', '$2a$10$ev2xeldGGm0I.MH3EU/3YOPVaK780u.O.usn8Do2SNWm4sTpS4oDe', '平台管理员', 'ADMIN', 1, 0, 0, 0);

INSERT INTO sys_user (email, password, nickname, role, status, mfa_enabled, token_version, failed_attempts)
VALUES ('demo@ocreate.local', '$2a$10$/hOwPwxGFKAsPI4XXPE4J.Gpppv0tRs5X2YoITqnPEEaT8z.L08DC', '演示创作者', 'USER', 1, 0, 0, 0);

SET @demo_id = LAST_INSERT_ID();

INSERT INTO oc_workspace (type, owner_user_id, name, plan_code, storage_used, storage_limit)
VALUES ('PERSONAL', @demo_id, '演示创作者的工作区', 'FREE', 0, 524288000);

SET @demo_ws_id = LAST_INSERT_ID();

INSERT INTO oc_workspace_member (workspace_id, user_id, role)
VALUES (@demo_ws_id, @demo_id, 'OWNER');

INSERT INTO oc_plan (code, name, type, price, entitlements_json, active, sort)
VALUES
('FREE', '免费版', 'FREE', 0.00,
 '{"maxWorlds":1,"maxCharacters":5,"storageBytes":524288000,"watermark":true}', 1, 1),
('LIFETIME', '买断版', 'LIFETIME', 68.00,
 '{"maxWorlds":-1,"maxCharacters":-1,"storageBytes":5368709120,"watermark":false,"team":true,"commercial":true}', 1, 2);

INSERT INTO oc_credit_pack (code, name, price, points, active, sort)
VALUES
('CREDIT_60', '体验包', 6.00, 60, 1, 1),
('CREDIT_330', '标准包', 30.00, 330, 1, 2),
('CREDIT_1200', '创作包', 98.00, 1200, 1, 3);
