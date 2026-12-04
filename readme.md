# Easy Campus Link · 校园互助平台

> 让同校同学的小需求和小技能，快速找到彼此。

Easy Campus Link 是一个面向高校的校园互助平台。大厅用「Ta需要」和「Ta能帮」组织内容：有人发布需求，有人发布自己能提供的帮助，双方通过申请、匹配、开始、提交、确认、评价完成一次完整的互助。平台不接线上支付，悬赏积分只做站内激励，实际费用线下结算。界面采用清新绿与暖黄的渐变主题，管理端和小程序端保持一致的轻盈校园感。

项目为全量重构版本，包含 **后端 + 管理端 + 微信小程序（H5 调试）**，不是旧版原型。旧版仅保留在 `reference/` 作为只读参考。

![小程序首页](docs/screenshots/miniapp-home.png)

## 已实现功能

| 模块 | 能力 |
|---|---|
| 校园大厅 | `Ta需要` / `Ta能帮` 双分类、搜索、分页、任务详情、图片展示 |
| 完整交易流 | 申请、选中、开始、提交、确认、拒绝提交、取消、超时过期、自动确认 |
| 积分体系 | 新用户 100 分、悬赏 0–50 分、冻结/解冻/转移、完整积分账本 |
| 学生认证 | 登录后提交学号/姓名/班级，可选上传学信网或学生证图片；人工审核与自动认证开关 |
| 认证展示 | 申请列表展示申请人昵称和「已认证 / 未认证」标识，便于发布者优先选择 |
| 消息通知 | 任务私信（文字 + 图片）、WebSocket 实时推送、站内通知、未读数 |
| 榜单激励 | 积分榜 / 完成榜 / 好评榜，均支持周榜、月榜、总榜 |
| 管理后台 | ECharts 运营看板、用户、任务、认证、举报、公告、学校、分类、榜单、配置、审计日志 |
| 权限模型 | `USER`、`SCHOOL_ADMIN`、`PLATFORM_ADMIN`，学校管理员只能操作本校数据 |
| 水平扩展 | 无状态 JWT、Redis 共享验证码、WebSocket Redis Pub/Sub、定时任务分布式锁 |
| 文件存储 | SeaweedFS（本地默认）或任意 S3 兼容对象存储，不落本地磁盘 |

### 两类任务的角色差异

- `Ta需要`：发布者是需求方，发布时冻结悬赏积分；申请人成为帮助方，完成后收款。
- `Ta能帮`：发布者是帮助方；申请人成为需求方，匹配时冻结悬赏积分，完成后帮助方收款。

两类任务共用同一个状态机，避免两套流程分叉：

```text
OPEN → MATCHED → IN_PROGRESS → SUBMITTED → COMPLETED
  ├─ OPEN 可取消 / 到期变为 EXPIRED
  ├─ SUBMITTED 可被需求方拒绝，退回 IN_PROGRESS
  └─ SUBMITTED 超过自动确认时长后自动 COMPLETED
```

## 界面预览

### 管理端

登录页（账号密码 + 图形验证码）：

![管理端登录](docs/screenshots/admin-login.png)

数据看板（ECharts 真实指标）：

![管理端数据看板](docs/screenshots/admin-dashboard.png)

看板包含近 7 天发布趋势、任务状态分布、完成率和 `Ta需要 / Ta能帮` 数量，数据来自 `GET /api/v1/admin/dashboard/metrics`。学校管理员登录时自动只统计本校数据。

用户、任务与认证审核：

![管理端用户管理](docs/screenshots/admin-users.png)

![管理端任务管理](docs/screenshots/admin-tasks.png)

![管理端学生认证](docs/screenshots/admin-certifications.png)

举报、公告、学校、分类、榜单、配置与审计：

![管理端举报处理](docs/screenshots/admin-reports.png)

![管理端公告管理](docs/screenshots/admin-announcements.png)

![管理端学校管理](docs/screenshots/admin-schools.png)

![管理端分类管理](docs/screenshots/admin-categories.png)

![管理端榜单管理](docs/screenshots/admin-rankings.png)

![管理端系统配置](docs/screenshots/admin-configs.png)

![管理端审计日志](docs/screenshots/admin-audit.png)

### 小程序端

登录 / 注册：

![小程序登录](docs/screenshots/miniapp-login.png)

首页与大厅：

![小程序首页](docs/screenshots/miniapp-home.png)

![小程序大厅](docs/screenshots/miniapp-hall.png)

任务详情与申请列表（含认证标识）：

![小程序任务详情](docs/screenshots/miniapp-task-detail.png)

![小程序申请列表](docs/screenshots/miniapp-applications.png)

发布、榜单、消息与个人中心：

![小程序发布](docs/screenshots/miniapp-publish.png)

![小程序榜单](docs/screenshots/miniapp-ranking.png)

![小程序消息](docs/screenshots/miniapp-messages.png)

![小程序个人中心](docs/screenshots/miniapp-profile.png)

学生认证、我的任务与通知：

![小程序学生认证](docs/screenshots/miniapp-certification.png)

![小程序我的任务](docs/screenshots/miniapp-my-tasks.png)

![小程序通知](docs/screenshots/miniapp-notifications.png)

未认证学生主页（可正常浏览和接单，仅展示「未认证」标识）：

![小程序未认证主页](docs/screenshots/miniapp-unverified.png)

## 技术架构

```text
微信小程序 ─┐
            ├─> Spring Cloud Gateway :8088 ─> Server 实例 1
管理端 ─────┘                               └─> Server 实例 2
                                                     │
                              MySQL 8 / Redis 7 / SeaweedFS(S3)
```

采用模块化单体 + 独立网关。业务代码保留清晰边界，但首版不拆成微服务，方便本地开发与联调。

### 后端模块

| 模块 | 职责 |
|---|---|
| `easy-campus-link-common` | 统一响应、异常、分页、通用工具 |
| `easy-campus-link-core` | 领域实体、Mapper、任务状态机、积分、消息等核心业务 |
| `easy-campus-link-security` | JWT、Spring Security、验证码、当前用户上下文 |
| `easy-campus-link-storage` | S3 / MinIO / SeaweedFS 对象存储抽象 |
| `easy-campus-link-server` | HTTP / WebSocket 入口、Flyway、定时任务、集成测试 |
| `easy-campus-link-gateway` | Spring Cloud Gateway 统一入口与 WebSocket 转发 |

### 目录结构

```text
easy-campus-link/
├── easy-campus-link-backend/
│   ├── easy-campus-link-common/
│   ├── easy-campus-link-core/
│   ├── easy-campus-link-security/
│   ├── easy-campus-link-storage/
│   ├── easy-campus-link-server/
│   └── easy-campus-link-gateway/
├── easy-campus-link-front/
│   ├── admin/                 # Vue 3 + TypeScript + Element Plus
│   └── miniapp/               # uni-app + Vue 3 + TypeScript
├── docker/                    # MySQL / Redis / SeaweedFS / MailHog
├── docs/                      # 产品范围、架构、DDL 审查、截图
├── scripts/                   # 本地启动脚本
└── reference/                 # 旧版只读参考，可整体删除
```

## 快速启动

### 前置条件

- Windows PowerShell
- JDK 21（本项目必须用 21）
- Maven 3.9+
- Node.js 20+ 与 `pnpm`
- Docker Desktop
- 微信开发者工具（仅构建小程序时需要）

本机 JDK 21 路径为 `C:\MyWindows\Study\jvms_v2.1.6_386\store\jdk-21`。默认 `java` 是 11，禁止直接使用。

```powershell
$env:JAVA_HOME = 'C:\MyWindows\Study\jvms_v2.1.6_386\store\jdk-21'
& 'C:\MyWindows\Study\apache-maven-3.9.9\bin\mvn.cmd' -version
```

### 1. 启动中间件

```powershell
.\scripts\start-infra.ps1
```

Compose 项目名为 `easy-campus-link`，Docker Desktop 会把 MySQL、Redis、SeaweedFS 显示为一组。首次启动会自动创建数据库、桶 `campus`，并配置公开读取策略。

| 服务 | 地址 | 账号 |
|---|---|---|
| MySQL | `localhost:3308` | `root` / `123456` |
| Redis | `localhost:6379` | 无密码 |
| SeaweedFS S3 | `127.0.0.1:9000` | `campus` / `campus-secret` |
| MailHog SMTP | `localhost:1025` | 无认证 |
| MailHog Web UI | `http://localhost:8025` | 本地查看测试邮件 |

端口冲突时可覆盖：

```powershell
$env:MYSQL_PORT='3310'
$env:REDIS_PORT='6380'
$env:S3_PORT='9002'
$env:MAILHOG_SMTP_PORT='1026'
$env:MAILHOG_UI_PORT='8026'
.\scripts\start-infra.ps1
```

停止中间件（保留数据）：

```powershell
.\scripts\stop-infra.ps1
```

不要执行 `docker compose down -v`，除非确认可以删除数据库与对象存储卷。

### 2. 构建并启动后端

```powershell
cd easy-campus-link-backend
$env:JAVA_HOME = 'C:\MyWindows\Study\jvms_v2.1.6_386\store\jdk-21'
& 'C:\MyWindows\Study\apache-maven-3.9.9\bin\mvn.cmd' clean package -DskipTests
cd ..
.\scripts\start-server.ps1
.\scripts\start-gateway.ps1
```

默认端口：

- 网关：`http://localhost:8088`
- Server：`http://localhost:18080`

`start-server.ps1` 已配置本地数据库、Redis、SeaweedFS、MailHog、mock 数据和验证码开发码。邮件通知通过 MailHog 接收，可在 `http://localhost:8025` 查看。生产环境必须关闭 `CAPTCHA_DEV_CODE` 与 `APP_MOCK_DATA_ENABLED`。

### 3. 启动管理端

```powershell
cd easy-campus-link-front/admin
pnpm install
pnpm dev
```

访问 `http://localhost:5173`。

### 4. 启动小程序 H5

```powershell
cd easy-campus-link-front/miniapp
pnpm install
pnpm dev:h5
```

访问 `http://localhost:5180`。

微信小程序构建：

```powershell
pnpm build:mp-weixin
```

用微信开发者工具导入 `easy-campus-link-front/miniapp/dist/build/mp-weixin`。真实发布前在 `src/manifest.json` 和 `WECHAT_APPID` / `WECHAT_SECRET` 中替换 mock 配置。

## 演示账号

启动时设置 `APP_MOCK_DATA_ENABLED=true` 会执行 `db/mock/V3__mock_data.sql`。脚本可重复执行，不会重复插入业务数据。

| 账号 | 密码 | 角色 | 用途 |
|---|---|---|---|
| `admin` | `password123` | 平台管理员 | 全平台运营、学校、配置、审计 |
| `schooladmin` | `password123` | 学校管理员 | 本校范围运营与权限隔离 |
| `student01` | `password123` | 已认证学生 | 发布/申请/私信主流程 |
| `student02` | `password123` | 未认证学生 | 验证未认证可浏览、接单和认证引导 |
| `student03` | `password123` | 已认证学生 | 榜单与已完成任务展示 |
| `student04` | `password123` | 已认证学生 | 进行中任务展示 |

管理端验证码：图片中的字符可直接登录，且不区分大小写；本地开发码 `1234` 也可直接使用，方便自动化测试。

小程序演示数据包含：8 个任务（开放、匹配、进行中、已完成、已取消）、2 条待审核认证、2 条待处理举报、任务申请、留言、评价、私信、通知和审计记录。

## 验收路径

建议按以下顺序实际点一遍，覆盖主要业务流程。

### 小程序端

1. 用 `student01` 登录，首页能看到公告、开放任务和本周积分榜。
2. 进入大厅，切换「Ta需要 / Ta能帮」，搜索任务，打开详情。
3. 打开「帮忙取一个快递」详情，能看到申请人的昵称与「已认证 / 未认证」标识。
4. 用 `student02` 申请一个开放任务，再用发布者账号选中该申请。
5. 帮助方开始任务 → 提交完成；需求方确认完成 → 双方评价。
6. 发布一个「Ta需要」，设置悬赏和截止时间；确认积分被冻结。
7. 发布一个「Ta能帮」，由另一账号申请；匹配时确认申请人积分被冻结。
8. 进入「我的」→「学生认证」，提交学号、姓名、班级和可选图片。
9. 查看榜单的积分/完成/好评三个维度和周/月/总榜。
10. 在任务详情发起私信，发送文字和图片；查看消息与站内通知。

### 管理端

1. 用 `admin` + 验证码 `1234` 登录，确认看板统计非 0，并检查趋势图、状态分布图和完成率。
2. 用户管理：搜索用户、查看积分账本、调整积分、禁用/启用用户。
3. 任务管理：按状态筛选、查看留言、强制关闭任务。
4. 学生认证：查看待审核记录、通过或驳回，并检查用户认证状态变化。
5. 举报处理：处理举报并查看通知。
6. 公告、学校、分类：新增/编辑，确认列表即时更新。
7. 榜单管理：切换维度和周期，确认数据与小程序一致。
8. 系统配置：修改自动确认时长或最大任务期限并保存。
9. 审计日志：确认配置、学校、用户等操作有记录。
10. 用 `schooladmin` 登录，确认只能看到本校数据，且不能修改全局配置。

## 核心业务规则

- 新用户初始 100 分，单次悬赏 0–50 分，不允许充值或提现。
- 所有积分变化写 `points_ledger`，禁止只改余额。
- `NEED` 发布时冻结；`OFFER` 匹配时冻结；取消、过期、管理员关闭时只在已冻结的情况下解冻。
- 提交完成后默认 48 小时自动确认；平台可改全局时长，学校可设本校上限，用户可在上限内缩短期限。
- 支持长期任务，但必须有明确截止时间，不允许无限期。
- 未认证用户可以浏览、发布、申请和接单，但会展示「未认证」标识。
- 同一用户只能存在一条 `PENDING` 或 `APPROVED` 认证；驳回后允许重新提交。
- 评价按 `task_id + rater_id` 唯一，每单每方只能评价一次。
- 会话按双方用户唯一，且 `user_low_id < user_high_id`。
- 业务数据使用软删除；关键管理操作写审计日志。

## 数据与 DDL

数据库由 Flyway 管理：

```text
easy-campus-link-server/src/main/resources/db/
├── migration/
│   ├── V1__schema.sql
│   └── V2__seed_reference_data.sql
└── mock/
    └── V3__mock_data.sql
```

`V3__mock_data.sql` 由 `MockDataRunner` 在 `app.mock-data.enabled=true` 时执行，使用固定主键和 `ON DUPLICATE KEY UPDATE`，可重复运行。

DDL 审查与修正记录见 [docs/ddl-review.md](docs/ddl-review.md)，产品范围见 [docs/product-scope.md](docs/product-scope.md)，架构说明见 [docs/architecture.md](docs/architecture.md)。

## API 概览

- 小程序端：`/api/v1/app/**`
- 管理端：`/api/v1/admin/**`
- 文件上传：`/api/v1/files`
- WebSocket：`/ws/chat?token=<JWT>`

```text
POST /api/v1/app/auth/register|login|wechat
GET  /api/v1/app/tasks?schoolId=1&taskType=NEED
POST /api/v1/app/tasks
POST /api/v1/app/tasks/{id}/applications
POST /api/v1/app/tasks/{id}/applications/{applicationId}/accept
POST /api/v1/app/tasks/{id}/start|submit|confirm|reject-submission|cancel
GET  /api/v1/app/tasks/{id}/comments
GET  /api/v1/app/tasks/mine/published|helping|applications
GET  /api/v1/app/messages/conversations
GET  /api/v1/app/notifications
GET  /api/v1/app/rankings/points|completion|rating?period=WEEK

GET  /api/v1/admin/auth/captcha
POST /api/v1/admin/auth/login
GET  /api/v1/admin/dashboard
GET  /api/v1/admin/dashboard/metrics
GET  /api/v1/admin/users|tasks|certifications|reports|announcements
GET  /api/v1/admin/schools|categories|configs|audit-logs
GET  /api/v1/admin/rankings/points|completion|rating
```

## 测试与验证

### 后端

```powershell
cd easy-campus-link-backend
$env:JAVA_HOME='C:\MyWindows\Study\jvms_v2.1.6_386\store\jdk-21'
& 'C:\MyWindows\Study\apache-maven-3.9.9\bin\mvn.cmd' test
```

集成测试覆盖：NEED 全流程、OFFER 全流程、积分冻结/解冻/转移、非法状态、取消、双端评价、评论软删除、管理员配置与审计、学校管理员跨校隔离、图片消息。

### 管理端

```powershell
cd easy-campus-link-front/admin
pnpm test
pnpm build
pnpm test:e2e
```

`pnpm test:e2e` 同时生成 `docs/screenshots/admin-*.png`。

### 小程序端

```powershell
cd easy-campus-link-front/miniapp
pnpm test
pnpm build:h5
pnpm build:mp-weixin
pnpm test:e2e
```

`pnpm test:e2e` 同时生成 `docs/screenshots/miniapp-*.png`。

端到端脚本依赖已启动的 gateway、server 和对应前端 dev server。截图前会等待真实接口内容出现，避免截到空数据或登录提示。

## 水平扩展

- JWT 无状态鉴权，server 实例不保存登录会话。
- 验证码等共享状态放 Redis。
- 定时任务（任务过期、自动确认、通知 outbox）使用 Redis 分布式锁。
- WebSocket 会话保存在本实例，消息通过 Redis Pub/Sub 广播到所有实例。
- 网关统一入口，可部署多个 server 实例并做负载均衡。
- 文件通过 S3 兼容对象存储共享，不依赖实例本地磁盘。

## 生产注意事项

- 修改 `JWT_SECRET`、数据库密码和对象存储密钥。
- 关闭 `APP_MOCK_DATA_ENABLED` 与 `CAPTCHA_DEV_CODE`。
- 配置真实微信 `appid` / `secret`，替换 `manifest.json` 中的空 appid。
- 邮件已通过 `notification_outbox` 接入 Spring Mail；短信仍是 outbox / 日志占位，需接入真实供应商。
- 为微信订阅消息接入真实模板和发送通道。
- 建议在网关增加限流、HTTPS、访问日志和健康检查。

## 旧版参考

`reference/` 仅作只读参考，不参与构建、测试和运行；确认不再需要后可整体删除。
