-- Mock 数据密码均为 Campus@123
INSERT INTO app_user (id, school_id, account, password_hash, nickname, avatar_url,
                      gender, certification_status, status, rating_avg, rating_count,
                      completed_count, deleted)
VALUES
    (1, 1, 'admin', '$2a$12$wvH9TPL48yb7gp7JQR3lFeox1hrW/osH2YMAgNOZckHRmivibBaoO',
     '平台管理员', NULL, 'UNKNOWN', 'APPROVED', 'ACTIVE', 5.00, 0, 0, 0),
    (2, 1, 'student01', '$2a$12$wvH9TPL48yb7gp7JQR3lFeox1hrW/osH2YMAgNOZckHRmivibBaoO',
     '林同学', NULL, 'FEMALE', 'APPROVED', 'ACTIVE', 4.90, 12, 15, 0),
    (3, 1, 'student02', '$2a$12$wvH9TPL48yb7gp7JQR3lFeox1hrW/osH2YMAgNOZckHRmivibBaoO',
     '陈同学', NULL, 'MALE', 'NONE', 'ACTIVE', 4.80, 8, 9, 0),
    (4, 1, 'student03', '$2a$12$wvH9TPL48yb7gp7JQR3lFeox1hrW/osH2YMAgNOZckHRmivibBaoO',
     '周同学', NULL, 'FEMALE', 'APPROVED', 'ACTIVE', 4.95, 21, 28, 0),
    (5, 1, 'student04', '$2a$12$wvH9TPL48yb7gp7JQR3lFeox1hrW/osH2YMAgNOZckHRmivibBaoO',
     '赵同学', NULL, 'MALE', 'APPROVED', 'ACTIVE', 4.70, 6, 8, 0),
    (6, 1, 'student05', '$2a$12$wvH9TPL48yb7gp7JQR3lFeox1hrW/osH2YMAgNOZckHRmivibBaoO',
     '孙同学', NULL, 'FEMALE', 'NONE', 'ACTIVE', 5.00, 0, 0, 0),
    (7, 1, 'student06', '$2a$12$wvH9TPL48yb7gp7JQR3lFeox1hrW/osH2YMAgNOZckHRmivibBaoO',
     '吴同学', NULL, 'MALE', 'NONE', 'ACTIVE', 5.00, 0, 0, 0),
    (8, 1, 'student07', '$2a$12$wvH9TPL48yb7gp7JQR3lFeox1hrW/osH2YMAgNOZckHRmivibBaoO',
     '郑同学', NULL, 'FEMALE', 'APPROVED', 'ACTIVE', 4.85, 10, 12, 0),
    (9, 1, 'schooladmin', '$2a$12$wvH9TPL48yb7gp7JQR3lFeox1hrW/osH2YMAgNOZckHRmivibBaoO',
     '校园大使', NULL, 'UNKNOWN', 'APPROVED', 'ACTIVE', 5.00, 0, 0, 0)
ON DUPLICATE KEY UPDATE nickname = VALUES(nickname);

INSERT INTO user_role (user_id, role_id) VALUES
    (1, 3), (2, 1), (3, 1), (4, 1), (5, 1), (6, 1), (7, 1), (8, 1), (9, 2)
ON DUPLICATE KEY UPDATE user_id = VALUES(user_id);

INSERT INTO points_account (user_id, balance, frozen, total_earned, total_spent) VALUES
    (1, 100, 0, 100, 0),
    (2, 165, 15, 230, 50),
    (3, 100, 0, 100, 0),
    (4, 220, 0, 220, 0),
    (5, 135, 0, 135, 0),
    (6, 100, 0, 100, 0),
    (7, 100, 0, 100, 0),
    (8, 190, 0, 190, 0),
    (9, 100, 0, 100, 0)
ON DUPLICATE KEY UPDATE balance = VALUES(balance), frozen = VALUES(frozen);

INSERT INTO task (id, school_id, publisher_id, task_type, category_id, title, content,
                  reward_points, status, duration_type, expires_at, auto_confirm_hours,
                  view_count, deleted, created_at, updated_at, payer_user_id, points_frozen,
                  submitted_at, completed_at, cancelled_at, cancel_reason)
VALUES
    (1, 1, 2, 'NEED', 5, '帮忙取一个快递',
     '快递在菜鸟驿站，取件码 2-4-1654，送到 3 号宿舍楼下。', 10, 'OPEN', 'SHORT',
     DATE_ADD(NOW(), INTERVAL 2 DAY), 48, 18, 0, NOW(), NOW(), 2, 1, NULL, NULL, NULL, NULL),
    (2, 1, 3, 'OFFER', 7, '可以辅导 Java 基础',
     '本周三晚上可以在图书馆辅导 Java 基础和课程作业。', 0, 'OPEN', 'LONG_TERM',
     DATE_ADD(NOW(), INTERVAL 30 DAY), 48, 25, 0, NOW(), NOW(), NULL, 0, NULL, NULL, NULL, NULL),
    (3, 1, 2, 'NEED', 9, '求一本二手数据结构教材',
     '需要一本数据结构教材，价格可以商量。', 5, 'OPEN', 'SHORT',
     DATE_ADD(NOW(), INTERVAL 7 DAY), 48, 9, 0, NOW(), NOW(), 2, 1, NULL, NULL, NULL, NULL),
    (4, 1, 2, 'NEED', 6, '代取图书馆预约的书',
     '书已经预约好了，今晚八点前帮我从图书馆一楼自助机取一下。', 10, 'COMPLETED', 'SHORT',
     DATE_SUB(NOW(), INTERVAL 1 DAY), 48, 42, 0, DATE_SUB(NOW(), INTERVAL 6 DAY),
     DATE_SUB(NOW(), INTERVAL 2 DAY), 2, 0, DATE_SUB(NOW(), INTERVAL 3 DAY),
     DATE_SUB(NOW(), INTERVAL 2 DAY), NULL, NULL),
    (5, 1, 3, 'OFFER', 8, '帮忙整理一份 Java 笔记',
     '可以把这学期 Java 基础的课堂笔记整理成电子版，适合期末复习。', 15, 'COMPLETED', 'SHORT',
     DATE_SUB(NOW(), INTERVAL 2 DAY), 48, 31, 0, DATE_SUB(NOW(), INTERVAL 8 DAY),
     DATE_SUB(NOW(), INTERVAL 3 DAY), 2, 0, DATE_SUB(NOW(), INTERVAL 4 DAY),
     DATE_SUB(NOW(), INTERVAL 3 DAY), NULL, NULL),
    (6, 1, 4, 'NEED', 1, '周末帮搬两箱书到宿舍',
     '两箱教材从图书馆搬到 6 号宿舍楼，有电梯，大概半小时。', 20, 'IN_PROGRESS', 'SHORT',
     DATE_ADD(NOW(), INTERVAL 3 DAY), 48, 17, 0, DATE_SUB(NOW(), INTERVAL 1 DAY),
     NOW(), 4, 1, NULL, NULL, NULL, NULL),
    (7, 1, 5, 'OFFER', 10, '可以顺路带一份早餐',
     '每天早上从一食堂经过，可以帮带豆浆和包子，送到教学楼。', 8, 'MATCHED', 'LONG_TERM',
     DATE_ADD(NOW(), INTERVAL 20 DAY), 48, 12, 0, DATE_SUB(NOW(), INTERVAL 2 DAY),
     NOW(), 6, 1, NULL, NULL, NULL, NULL),
    (8, 1, 6, 'NEED', 11, '求推荐一门轻松的通识课',
     '下学期想选一门有趣、作业不多的通识课，欢迎分享经验。', 0, 'CANCELLED', 'SHORT',
     DATE_SUB(NOW(), INTERVAL 1 DAY), 48, 6, 0, DATE_SUB(NOW(), INTERVAL 5 DAY),
     DATE_SUB(NOW(), INTERVAL 4 DAY), NULL, 0, NULL, NULL,
     DATE_SUB(NOW(), INTERVAL 4 DAY), '已经选到合适的课程')
ON DUPLICATE KEY UPDATE title = VALUES(title);

INSERT INTO task_application (id, task_id, applicant_id, message, status, created_at, updated_at)
VALUES
    (1, 1, 3, '我下午正好去驿站，可以帮你带回来。', 'PENDING', NOW(), NOW()),
    (2, 4, 3, '我今晚在图书馆，可以顺路取书。', 'ACCEPTED', DATE_SUB(NOW(), INTERVAL 6 DAY),
     DATE_SUB(NOW(), INTERVAL 5 DAY)),
    (3, 5, 2, '我正在准备 Java 期末，想要这份笔记。', 'ACCEPTED', DATE_SUB(NOW(), INTERVAL 8 DAY),
     DATE_SUB(NOW(), INTERVAL 7 DAY)),
    (4, 6, 5, '我周六下午有空，可以帮忙搬。', 'ACCEPTED', DATE_SUB(NOW(), INTERVAL 1 DAY),
     NOW()),
    (5, 7, 6, '我早上有课，正好可以顺路带早餐。', 'ACCEPTED', DATE_SUB(NOW(), INTERVAL 2 DAY),
     NOW()),
    (6, 1, 4, '我也可以帮忙，下午三点后都有空。', 'PENDING', DATE_SUB(NOW(), INTERVAL 2 HOUR),
     DATE_SUB(NOW(), INTERVAL 2 HOUR)),
    (7, 2, 2, '想请教一下 Java 集合和异常处理。', 'PENDING', DATE_SUB(NOW(), INTERVAL 1 HOUR),
     DATE_SUB(NOW(), INTERVAL 1 HOUR))
ON DUPLICATE KEY UPDATE message = VALUES(message);

UPDATE task SET accepted_application_id = 2, accepted_user_id = 3
WHERE id = 4;
UPDATE task SET accepted_application_id = 3, accepted_user_id = 2
WHERE id = 5;
UPDATE task SET accepted_application_id = 4, accepted_user_id = 5
WHERE id = 6;
UPDATE task SET accepted_application_id = 5, accepted_user_id = 6
WHERE id = 7;

INSERT INTO points_ledger (id, user_id, task_id, entry_type, amount, balance_after,
                           frozen_after, note, created_at)
VALUES
    (1, 1, NULL, 'INITIAL', 100, 100, 0, '新用户初始积分', DATE_SUB(NOW(), INTERVAL 20 DAY)),
    (2, 2, NULL, 'INITIAL', 100, 100, 0, '新用户初始积分', DATE_SUB(NOW(), INTERVAL 20 DAY)),
    (3, 2, 4, 'TRANSFER_IN', 65, 165, 15, '完成任务获得积分', DATE_SUB(NOW(), INTERVAL 2 DAY)),
    (4, 3, NULL, 'INITIAL', 100, 100, 0, '新用户初始积分', DATE_SUB(NOW(), INTERVAL 20 DAY)),
    (5, 4, NULL, 'INITIAL', 100, 100, 0, '新用户初始积分', DATE_SUB(NOW(), INTERVAL 18 DAY)),
    (6, 4, 6, 'TRANSFER_IN', 120, 220, 0, '完成任务获得积分', DATE_SUB(NOW(), INTERVAL 1 DAY)),
    (7, 5, NULL, 'INITIAL', 100, 100, 0, '新用户初始积分', DATE_SUB(NOW(), INTERVAL 16 DAY)),
    (8, 5, 7, 'TRANSFER_IN', 35, 135, 0, '完成任务获得积分', DATE_SUB(NOW(), INTERVAL 1 DAY)),
    (9, 6, NULL, 'INITIAL', 100, 100, 0, '新用户初始积分', DATE_SUB(NOW(), INTERVAL 12 DAY)),
    (10, 7, NULL, 'INITIAL', 100, 100, 0, '新用户初始积分', DATE_SUB(NOW(), INTERVAL 10 DAY)),
    (11, 8, NULL, 'INITIAL', 100, 100, 0, '新用户初始积分', DATE_SUB(NOW(), INTERVAL 9 DAY)),
    (12, 8, 8, 'TRANSFER_IN', 90, 190, 0, '完成任务获得积分', DATE_SUB(NOW(), INTERVAL 1 DAY)),
    (13, 9, NULL, 'INITIAL', 100, 100, 0, '新用户初始积分', DATE_SUB(NOW(), INTERVAL 30 DAY))
ON DUPLICATE KEY UPDATE amount = VALUES(amount), balance_after = VALUES(balance_after);

INSERT INTO task_comment (id, task_id, user_id, content, created_at, deleted)
VALUES
    (1, 1, 3, '我下午三点左右可以过去，方便吗？', DATE_SUB(NOW(), INTERVAL 1 HOUR), 0),
    (2, 2, 2, '可以带上你的课程作业，我们现场看。', DATE_SUB(NOW(), INTERVAL 2 HOUR), 0),
    (3, 4, 2, '书已经拿到了，谢谢你！', DATE_SUB(NOW(), INTERVAL 2 DAY), 0)
ON DUPLICATE KEY UPDATE content = VALUES(content);

INSERT INTO review (id, task_id, rater_id, rated_user_id, direction, score, content, created_at)
VALUES
    (1, 4, 2, 3, 'PUBLISHER_TO_HELPER', 5, '取书很及时，沟通顺畅。', DATE_SUB(NOW(), INTERVAL 2 DAY)),
    (2, 4, 3, 2, 'HELPER_TO_PUBLISHER', 4, '需求描述清楚，配合很好。', DATE_SUB(NOW(), INTERVAL 2 DAY)),
    (3, 5, 3, 2, 'HELPER_TO_RECEIVER', 5, '笔记整理得很认真，帮了大忙。', DATE_SUB(NOW(), INTERVAL 3 DAY)),
    (4, 5, 2, 3, 'RECEIVER_TO_HELPER', 5, '资料完整，回复也很及时。', DATE_SUB(NOW(), INTERVAL 3 DAY))
ON DUPLICATE KEY UPDATE score = VALUES(score), content = VALUES(content);

INSERT INTO conversation (id, user_low_id, user_high_id, last_message_id, last_message_at,
                          low_unread, high_unread, created_at, updated_at)
VALUES (1, 2, 3, 2, DATE_SUB(NOW(), INTERVAL 30 MINUTE), 0, 1,
        DATE_SUB(NOW(), INTERVAL 2 DAY), DATE_SUB(NOW(), INTERVAL 30 MINUTE))
ON DUPLICATE KEY UPDATE last_message_id = VALUES(last_message_id),
    last_message_at = VALUES(last_message_at), high_unread = VALUES(high_unread);

INSERT INTO message (id, conversation_id, sender_id, receiver_id, message_type, content,
                     read_at, created_at, deleted)
VALUES
    (1, 1, 3, 2, 'TEXT', '你好，快递我已经取到了，放在 3 号宿舍楼下。',
     DATE_SUB(NOW(), INTERVAL 1 HOUR), DATE_SUB(NOW(), INTERVAL 90 MINUTE), 0),
    (2, 1, 2, 3, 'TEXT', '收到，太感谢了！我晚点下来拿。',
     NULL, DATE_SUB(NOW(), INTERVAL 30 MINUTE), 0)
ON DUPLICATE KEY UPDATE content = VALUES(content), read_at = VALUES(read_at);

INSERT INTO student_certification (id, user_id, school_id, student_no, real_name, class_name,
                                   evidence_url, status, review_note, reviewed_by, reviewed_at,
                                   created_at, updated_at)
VALUES
    (1, 3, 1, '20230002', '陈同学', '软件2344', NULL, 'PENDING', NULL, NULL, NULL,
     DATE_SUB(NOW(), INTERVAL 1 DAY), DATE_SUB(NOW(), INTERVAL 1 DAY)),
    (2, 6, 1, '20230005', '孙同学', '软件2345', NULL, 'PENDING', NULL, NULL, NULL,
     DATE_SUB(NOW(), INTERVAL 3 HOUR), DATE_SUB(NOW(), INTERVAL 3 HOUR)),
    (3, 4, 1, '20230003', '周同学', '计算机2301', NULL, 'APPROVED', '资料完整', 1,
     DATE_SUB(NOW(), INTERVAL 8 DAY), DATE_SUB(NOW(), INTERVAL 9 DAY),
     DATE_SUB(NOW(), INTERVAL 8 DAY))
ON DUPLICATE KEY UPDATE status = VALUES(status), review_note = VALUES(review_note);

INSERT INTO report (id, reporter_id, target_type, target_id, reason, evidence_urls, status,
                    handled_by, handled_at, handle_result, created_at, updated_at)
VALUES
    (1, 3, 'TASK', 2, '描述与实际提供的帮助不一致，希望管理员核实。', NULL, 'PENDING',
     NULL, NULL, NULL, DATE_SUB(NOW(), INTERVAL 2 HOUR), DATE_SUB(NOW(), INTERVAL 2 HOUR)),
    (2, 5, 'USER', 6, '沟通中使用不礼貌用语。', NULL, 'PENDING',
     NULL, NULL, NULL, DATE_SUB(NOW(), INTERVAL 5 HOUR), DATE_SUB(NOW(), INTERVAL 5 HOUR))
ON DUPLICATE KEY UPDATE reason = VALUES(reason), status = VALUES(status);

INSERT INTO notification (id, user_id, type, title, content, business_type, business_id,
                          read_at, created_at, deleted)
VALUES
    (1, 2, 'APPLICATION', '收到新的申请', '你的任务收到一条申请', 'TASK', 1, NULL,
     DATE_SUB(NOW(), INTERVAL 10 MINUTE), 0),
    (2, 2, 'TASK_COMPLETED', '任务已完成', '代取图书馆预约的书已完成，悬赏积分已到账',
     'TASK', 4, NULL, DATE_SUB(NOW(), INTERVAL 2 DAY), 0),
    (3, 3, 'APPLICATION_ACCEPTED', '申请已通过', '你申请的任务已被选中', 'TASK', 4,
     DATE_SUB(NOW(), INTERVAL 1 DAY), DATE_SUB(NOW(), INTERVAL 2 DAY), 0)
ON DUPLICATE KEY UPDATE title = VALUES(title), content = VALUES(content);

INSERT INTO audit_log (id, actor_id, action, target_type, target_id, before_json, after_json,
                       ip, created_at)
VALUES
    (1, 1, 'CONFIG_UPDATE', 'CONFIG', NULL, '{"task.max_days":"30"}', '{"task.max_days":"30"}',
     '127.0.0.1', DATE_SUB(NOW(), INTERVAL 2 HOUR)),
    (2, 1, 'SCHOOL_UPDATE', 'SCHOOL', 1, NULL, '{"name":"示例大学"}', '127.0.0.1',
     DATE_SUB(NOW(), INTERVAL 1 DAY)),
    (3, 1, 'USER_ENABLE', 'USER', 3, NULL, NULL, '127.0.0.1',
     DATE_SUB(NOW(), INTERVAL 2 DAY))
ON DUPLICATE KEY UPDATE action = VALUES(action), target_type = VALUES(target_type);

INSERT INTO announcement (id, school_id, title, content, status, published_at,
                          created_by, created_at, updated_at, deleted)
VALUES (1, 1, '欢迎使用校园互助', '大厅中的 Ta需要 / Ta能帮 都可以直接申请，完成后再评价。',
        'PUBLISHED', NOW(), 1, NOW(), NOW(), 0),
       (2, 1, '本周校园互助小贴士', '发布任务时写清楚时间和地点，完成体验会更好。',
        'PUBLISHED', DATE_SUB(NOW(), INTERVAL 1 DAY), 1, DATE_SUB(NOW(), INTERVAL 1 DAY),
        DATE_SUB(NOW(), INTERVAL 1 DAY), 0)
ON DUPLICATE KEY UPDATE title = VALUES(title);
