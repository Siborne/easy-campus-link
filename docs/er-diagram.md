# 核心 ER 设计

```text
school 1 ── N app_user
school 1 ── N student_certification
school 1 ── N category
school 1 ── N task

app_user 1 ── N task (publisher)
app_user 1 ── N task_application
task 1 ── N task_application
task 1 ── N task_attachment
task 1 ── N task_comment
task 1 ── N review
task 1 ── N points_ledger

app_user 1 ── 1 points_account
points_account 1 ── N points_ledger

app_user N ── N conversation (user_low / user_high)
conversation 1 ── N message
message 1 ── N message_attachment

app_user 1 ── N notification
app_user 1 ── N report
app_user N ── N role (user_role)
role N ── N permission (role_permission)
```

## 关键约束

- `task_application(task_id, applicant_id)` 唯一。
- `review(task_id, rater_id)` 唯一。
- `conversation(user_low_id, user_high_id)` 唯一，且 `user_low_id < user_high_id`。
- `student_certification(school_id, student_no)` 仅建普通索引，不设唯一约束；同一用户只能存在一条 `PENDING` 或 `APPROVED` 认证，驳回后允许重新提交。
- 任务悬赏、积分余额、冻结积分均使用非负约束。
- 任务、申请、评价、积分账本均保留创建时间和状态变更记录。
