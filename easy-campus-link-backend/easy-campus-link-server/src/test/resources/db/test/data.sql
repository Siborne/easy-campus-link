INSERT INTO school (id, name, city, address, status, max_task_days, auto_certification, deleted)
VALUES (1, '测试大学', '杭州', '测试地址', 'ENABLED', 30, FALSE, FALSE);

INSERT INTO category (id, school_id, parent_id, name, task_type, sort_no, enabled, deleted)
VALUES (1, 1, NULL, '跑腿代办', 'BOTH', 1, TRUE, FALSE),
       (2, 1, NULL, '学习互助', 'BOTH', 2, TRUE, FALSE);

INSERT INTO role (id, code, name) VALUES
    (1, 'USER', '普通用户'),
    (2, 'SCHOOL_ADMIN', '学校管理员'),
    (3, 'PLATFORM_ADMIN', '平台管理员');

INSERT INTO system_config (config_key, config_value, description) VALUES
    ('task.max_days', '30', '平台最大任务期限（天）'),
    ('task.auto_confirm_hours', '48', '提交完成后自动确认小时数'),
    ('task.max_reward_points', '50', '单次任务最大悬赏积分'),
    ('user.initial_points', '100', '新用户初始积分');
