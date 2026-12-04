# 技术架构

## 总体形态

![总技术架构](architecture/overall.svg)

采用模块化单体 + 独立网关。管理端与小程序端统一通过 Spring Cloud Gateway 访问 `/api/**` 与 `/ws/**`；Server 不保存登录会话，可部署多个实例。

共享状态分布如下：

- MySQL：业务数据、积分账本、任务事件、通知 Outbox。
- Redis：验证码、分布式锁、WebSocket Pub/Sub。
- SeaweedFS（S3 兼容）：任务图片与学生认证凭证，不依赖实例本地磁盘。
- SMTP：通知 Outbox 的邮件投递；短信通道保留扩展点。

首版不拆微服务。业务模块在代码层保持边界，部署时仍是一个 Server 应用，便于本地开发和联调。

## 后端架构

![后端技术架构](architecture/backend.svg)

`server` 提供 REST、WebSocket、Flyway 与定时任务入口，调用 `core` 中的领域服务。`security` 负责 JWT、Spring Security、验证码与当前用户上下文；`storage` 封装 S3 兼容对象存储；`common` 提供统一响应、异常与工具。

关键后台任务：

- `TaskLifecycleScheduler`：每分钟检查开放任务是否过期、提交任务是否到达自动确认时间，使用 Redis 分布式锁避免多实例重复执行。
- `OutboxWorker`：扫描 `notification_outbox`，投递邮件并记录成功或失败状态。
- WebSocket 会话保存在当前实例，消息通过 Redis Pub/Sub 广播到所有实例。

## 后端模块

```text
easy-campus-link-backend/
├─ pom.xml
├─ easy-campus-link-common/      # 通用响应、异常、工具、常量
├─ easy-campus-link-core/        # 领域模型、业务用例、状态机
├─ easy-campus-link-security/    # JWT、权限、登录上下文
├─ easy-campus-link-storage/     # SeaweedFS / S3 兼容存储抽象
├─ easy-campus-link-server/      # Controller、配置、启动类
└─ easy-campus-link-gateway/     # Spring Cloud Gateway
```

`server` 内按业务包组织：

```text
org.bytefly.server
├─ auth/
├─ user/
├─ school/
├─ category/
├─ task/
├─ application/
├─ review/
├─ message/
├─ notification/
├─ report/
├─ admin/
└─ common/
```

每个业务包内部按 `controller`、`application`、`domain`、`mapper`、`dto`、`vo` 分层。

## 前端

```text
easy-campus-link-front/
├─ admin/    # 管理端：Vue 3 + TypeScript + Element Plus + ECharts
└─ miniapp/  # 小程序端：uni-app + Vue 3 + TypeScript
```

两端分别维护依赖、构建和发布流程。

## 管理端架构

![管理端技术架构](architecture/admin.svg)

- Vue 3 + TypeScript + Vite。
- Element Plus 提供表格、表单、弹窗等运营组件。
- Pinia 保存登录态与用户信息，Vue Router 负责角色菜单和路由守卫。
- Axios 统一注入 JWT、处理超时与错误响应。
- ECharts 渲染真实运营指标：近 7 天发布趋势、任务状态分布、完成率和任务类型分布。
- Vitest 覆盖组件与逻辑，Playwright 覆盖登录和关键运营流程。

## 小程序端架构

![小程序端技术架构](architecture/miniapp.svg)

- uni-app + Vue 3 + TypeScript，同一套代码构建 `mp-weixin` 与 H5。
- 微信小程序为主发布目标，H5 用于本地调试和 Playwright 冒烟测试。
- Pinia 管理登录态；`request.ts` 统一 baseURL、JWT 和错误提示；`upload.ts` 处理任务图片与认证凭证。
- WebSocket 连接 `/ws/chat?token=<JWT>`，接收私信实时推送。
- 微信登录 `appid` / `secret` 通过配置注入，首版允许 mock。

## 水平扩展约束

- JWT 无状态鉴权，服务端不保存登录会话。
- 验证码、刷新令牌、限流计数放 Redis。
- 文件通过 SeaweedFS / S3 兼容对象存储共享，不使用实例本地磁盘。
- WebSocket 消息通过 Redis Pub/Sub 或 MQ 广播到所有实例。
- 定时任务使用分布式锁，避免多实例重复执行。
- 数据库操作使用事务和唯一约束保证幂等。

## 本地基础设施

使用 Docker Compose 启动：

- MySQL 8
- Redis 7
- SeaweedFS（S3 兼容对象存储）
- MailHog（本地邮件测试）
- 可选：Prometheus、Grafana

管理端看板使用 ECharts 渲染真实运营指标，包括近 7 天发布趋势、任务状态分布、完成率和任务类型分布；接口为 `GET /api/v1/admin/dashboard/metrics`。

## 数据库迁移与 mock

```text
server/src/main/resources/db/migration/
├─ V1__schema.sql
├─ V2__seed_reference_data.sql
└─ V3__mock_data.sql
```

- Flyway 负责版本化迁移。
- mock 数据使用固定业务键和幂等写入，可重复执行。
- 提供 `MockDataRunner` 或脚本工具，支持按环境执行和清理。
- 邮件通知通过 `notification_outbox` 投递到 SMTP；本地 Compose 的 MailHog 可直接查看邮件，短信通道保留 outbox 与日志占位。
