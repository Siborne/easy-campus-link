INSERT INTO school (id, name, city, address, status, max_task_days, auto_certification, deleted)
VALUES (1, '示例大学', '杭州', '杭州市大学路 1 号', 'ENABLED', 30, 0, 0)
ON DUPLICATE KEY UPDATE name = VALUES(name);

INSERT INTO role (id, code, name, description) VALUES
    (1, 'USER', '普通用户', '普通用户'),
    (2, 'SCHOOL_ADMIN', '学校管理员', '校园大使'),
    (3, 'PLATFORM_ADMIN', '平台管理员', '平台运营')
ON DUPLICATE KEY UPDATE name = VALUES(name);

INSERT INTO permission (id, code, name) VALUES
    (1, 'USER_MANAGE', '用户管理'),
    (2, 'TASK_MANAGE', '任务管理'),
    (3, 'CERTIFICATION_REVIEW', '认证审核'),
    (4, 'REPORT_HANDLE', '举报处理'),
    (5, 'ANNOUNCEMENT_MANAGE', '公告管理'),
    (6, 'SYSTEM_CONFIG', '系统配置')
ON DUPLICATE KEY UPDATE name = VALUES(name);

INSERT INTO role_permission (role_id, permission_id) VALUES
    (2, 1), (2, 2), (2, 3), (2, 4), (2, 5),
    (3, 1), (3, 2), (3, 3), (3, 4), (3, 5), (3, 6)
ON DUPLICATE KEY UPDATE role_id = VALUES(role_id);

INSERT INTO category (id, school_id, parent_id, name, task_type, sort_no, enabled, deleted) VALUES
    (1, NULL, NULL, '跑腿代办', 'BOTH', 10, 1, 0),
    (2, NULL, NULL, '学习互助', 'BOTH', 20, 1, 0),
    (3, NULL, NULL, '物品交换', 'BOTH', 30, 1, 0),
    (4, NULL, NULL, '生活服务', 'BOTH', 40, 1, 0),
    (5, 1, 1, '取快递', 'BOTH', 11, 1, 0),
    (6, 1, 1, '代买代送', 'BOTH', 12, 1, 0),
    (7, 1, 2, '课程辅导', 'BOTH', 21, 1, 0),
    (8, 1, 2, '资料共享', 'BOTH', 22, 1, 0),
    (9, 1, 3, '二手书', 'BOTH', 31, 1, 0),
    (10, 1, 3, '闲置物品', 'BOTH', 32, 1, 0),
    (11, 1, 4, '拼车同行', 'BOTH', 41, 1, 0),
    (12, 1, 4, '临时陪伴', 'BOTH', 42, 1, 0)
ON DUPLICATE KEY UPDATE name = VALUES(name);

INSERT INTO system_config (config_key, config_value, description) VALUES
    ('task.max_days', '30', '平台最大任务期限（天）'),
    ('task.auto_confirm_hours', '48', '提交完成后自动确认小时数'),
    ('task.max_reward_points', '50', '单次任务最大悬赏积分'),
    ('user.initial_points', '100', '新用户初始积分')
ON DUPLICATE KEY UPDATE config_value = VALUES(config_value);
