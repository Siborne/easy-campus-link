# DDL 审查与修正记录

本次重构对原参考项目的表结构做了完整梳理，重点修正以下问题。

## 1. 积分账户主键

`points_account` 以 `user_id` 作为主键，但旧代码按自增 `id` 读写，导致：

- 冻结、解冻看似执行成功，实际没有命中正确行；
- 积分余额与冻结值在测试中始终不变化。

修正：

- 实体使用 `@TableId(type = IdType.INPUT)` 映射 `user_id`；
- 冻结、解冻、转移全部改为显式 `user_id` 更新，并校验受影响行数；
- 增加积分账本，所有余额变化必须同时写 `points_ledger`。

## 2. 任务冻结状态

新增 `task.points_frozen`：

- `NEED` 发布时冻结，标记为 1；
- `OFFER` 匹配成功时冻结，标记为 1；
- 取消、过期、管理员强制关闭时只在 1 的情况下解冻；
- 完成转账后置 0。

避免“未冻结的 OFFER 被取消时凭空增加积分”。

## 3. 认证重复提交

原设计 `UNIQUE(school_id, student_no)` 会导致：

- 第一次认证被驳回后，用户无法再次提交同一学号；
- 同一学号被恶意占用。

修正：

- 改为普通索引 `idx_cert_school_student`；
- 服务层限制同一用户只能存在一条 `PENDING` 或 `APPROVED` 认证；
- 驳回后允许重新提交。

## 4. OFFER 角色语义

`task.accepted_user_id` 在两类任务中含义不同：

- `NEED`：帮助者；
- `OFFER`：需求方/申请者。

因此代码统一通过 `helperId(task)` 和 `receiverId(task)` 推导角色，禁止各业务方法自行假设发布者一定是需求方。

## 5. 软删除与审计

- 任务、用户、分类、公告、评论、通知、消息使用 `deleted` 软删除；
- 管理端关键操作写入 `audit_log`；
- 通知写入 `notification` 的同时进入 `notification_outbox`，便于后续接入短信、邮件、微信订阅消息。

## 6. 索引建议

已建立：

- `task(school_id, task_type, status, deleted, created_at)` 大厅查询；
- `task(publisher_id, deleted, created_at)` 我的发布；
- `task(status, expires_at)` 过期扫描；
- `task_application(task_id, status)`、`task_application(applicant_id, created_at)`；
- `points_ledger(user_id, created_at)`、`points_ledger(task_id)`；
- `notification(user_id, deleted, read_at, created_at)`；
- `notification_outbox(status, next_attempt_at)`；
- `audit_log(actor_id, created_at)`、`audit_log(target_type, target_id)`。

## 7. 约束策略

- 外键保留，防止孤儿数据；
- 任务悬赏 `CHECK (reward_points BETWEEN 0 AND 50)`；
- 积分 `CHECK (balance >= 0 AND frozen >= 0)`；
- 会话 `CHECK (user_low_id < user_high_id)`，保证双方唯一；
- 评价 `UNIQUE(task_id, rater_id)`，每单每方只能评价一次。
