# Easy Campus Link · 校园互助平台

> 让同校同学的小需求和小技能，快速找到彼此。

Easy Campus Link 是一个面向高校的校园互助平台。大厅用「Ta需要」和「Ta能帮」组织内容：有人发布需求，有人发布自己能提供的帮助，双方通过申请、匹配、开始、提交、确认、评价完成一次完整的互助。平台不接线上支付，悬赏积分只做站内激励，实际费用线下结算。

界面采用清新绿与暖黄的渐变主题，管理端和小程序端保持一致的轻盈校园感。

![同校同学在校园里交接快递](docs/illustrations/hero-campus-crop.jpg)

[![Easy Campus Link Landing](docs/screenshots/landing-home.png)](https://siborne.top/easy-campus-link/)

> 想看完整的产品介绍、互助流程和界面展示？访问 **[Easy Campus Link 在线介绍页 →](https://siborne.top/easy-campus-link/)**

[![Java](https://img.shields.io/badge/Java-21-2ea44f?logo=openjdk&logoColor=white)](https://openjdk.org/projects/jdk/21/)
[![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.4-6db33f?logo=springboot&logoColor=white)](https://spring.io/projects/spring-boot)
[![Vue](https://img.shields.io/badge/Vue-3-42b883?logo=vuedotjs&logoColor=white)](https://vuejs.org/)
[![uni-app](https://img.shields.io/badge/uni--app-3-2b9939)](https://uniapp.dcloud.net.cn/)
[![License](https://img.shields.io/badge/License-MIT-2aa866)](./LICENSE)

## 项目介绍

Easy Campus Link 把校园里的需求与能力放进同一个大厅：同学可以发布「Ta需要」，也可以发布「Ta能帮」。平台负责匹配、沟通、积分与评价，不介入线上支付，让线下互助更简单、更有信任感。

项目由三部分组成：面向同学的 **微信小程序**、面向校园大使和平台运营的 **管理端**，以及提供鉴权、任务、积分和消息能力的 **Java 后端**。当前已覆盖完整任务生命周期、学生认证、积分账本、排行榜、私信通知与学校级权限隔离。

![校园中的取快递、交换教材与学习互助场景](docs/illustrations/campus-flow-crop.jpg)

**[打开在线产品介绍页 →](https://siborne.top/easy-campus-link/)** ｜ [查看技术架构](#技术架构) ｜ [快速启动](#快速启动)

## 产品定位

| 维度 | 说明 |
|---|---|
| 面向用户 | 同校学生、校园大使、平台运营人员 |
| 核心场景 | 取快递、借教材、技能互助、临时搭把手等校园日常协作 |
| 内容组织 | `Ta需要` 发布具体需求，`Ta能帮` 展示可提供的帮助 |
| 平台边界 | 不接线上支付，悬赏积分只做站内激励，实际费用线下结算 |
| 信任机制 | 学生认证、申请列表认证标识、双向评价、完整积分账本 |
| 运营目标 | 用低门槛互助连接同校同学，用认证与治理维持可信的校园环境 |

## 三端分工

| 端 | 面向对象 | 主要职责 |
|---|---|---|
| 微信小程序 | 学生 | 浏览大厅、发布任务、申请匹配、私信沟通、学生认证、评价与榜单 |
| 管理端 | 校园大使 / 平台运营 | 数据看板、内容审核、举报处理、学校与权限管理、业务配置、审计留痕 |
| 后端服务 | 平台基础设施 | 鉴权、任务状态机、积分账本、通知投递、文件存储、定时任务与水平扩展 |

小程序端负责“让互助发生”，管理端负责“让社区可信”，后端负责“让规则一致且可扩展”。三端共享同一套任务状态与积分规则，避免流程分叉。

## 界面预览

### 管理端

![校园运营人员查看数据看板](docs/illustrations/admin-work-crop.jpg)

| 登录与看板 | 社区运营 | 审核与治理 |
|---|---|---|
| ![管理端登录](docs/screenshots/admin-login.png)<br>账号密码 + 图形验证码 | ![管理端数据看板](docs/screenshots/admin-dashboard.png)<br>ECharts 真实运营指标 | ![管理端用户管理](docs/screenshots/admin-users.png)<br>用户与积分管理 |
| ![管理端任务管理](docs/screenshots/admin-tasks.png)<br>任务状态与强制关闭 | ![管理端学生认证](docs/screenshots/admin-certifications.png)<br>学生认证审核 | ![管理端举报处理](docs/screenshots/admin-reports.png)<br>举报处理 |
| ![管理端公告管理](docs/screenshots/admin-announcements.png)<br>校园公告 | ![管理端榜单管理](docs/screenshots/admin-rankings.png)<br>多维度榜单 | ![管理端学校管理](docs/screenshots/admin-schools.png)<br>学校与校园大使 |
| ![管理端分类管理](docs/screenshots/admin-categories.png)<br>大厅分类配置 | ![管理端系统配置](docs/screenshots/admin-configs.png)<br>业务参数配置 | ![管理端审计日志](docs/screenshots/admin-audit.png)<br>关键操作留痕 |

看板包含近 7 天发布趋势、任务状态分布、完成率和 `Ta需要 / Ta能帮` 数量，数据来自 `GET /api/v1/admin/dashboard/metrics`。学校管理员登录时自动只统计本校数据。

### 小程序端

| 登录与首页 | 大厅与详情 | 申请与发布 |
|---|---|---|
| ![小程序登录](docs/screenshots/miniapp-login.png)<br>账号登录、注册与微信登录 | ![小程序首页](docs/screenshots/miniapp-home.png)<br>公告、最新任务与快捷发布 | ![小程序大厅](docs/screenshots/miniapp-hall.png)<br>Ta需要 / Ta能帮双分类 |
| ![小程序任务详情](docs/screenshots/miniapp-task-detail.png)<br>悬赏、期限与申请入口 | ![小程序申请列表](docs/screenshots/miniapp-applications.png)<br>申请人认证标识 | ![小程序发布](docs/screenshots/miniapp-publish.png)<br>发布需求或帮助 |
| ![小程序榜单](docs/screenshots/miniapp-ranking.png)<br>积分 / 完成 / 好评榜 | ![小程序消息](docs/screenshots/miniapp-messages.png)<br>文字与图片私信 | ![小程序个人中心](docs/screenshots/miniapp-profile.png)<br>积分、认证与设置 |
| ![小程序学生认证](docs/screenshots/miniapp-certification.png)<br>学号与凭证提交 | ![小程序我的任务](docs/screenshots/miniapp-my-tasks.png)<br>发布、帮助与申请 | ![小程序通知](docs/screenshots/miniapp-notifications.png)<br>站内通知与未读状态 |

未认证学生可以正常浏览、发布和接单，仅在申请列表中展示「未认证」标识：

| 未认证学生主页 |
|---|
| ![小程序未认证主页](docs/screenshots/miniapp-unverified.png) |

## 功能清单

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

## 技术架构

### 总架构

![Easy Campus Link 总技术架构](docs/architecture/overall.svg)

采用模块化单体 + 独立网关。客户端统一通过 Spring Cloud Gateway 访问 `/api/**` 与 `/ws/**`，Server 不保存登录会话，可部署多个实例；验证码、分布式锁与 WebSocket 广播状态由 Redis 共享，图片进入 S3 兼容对象存储。

### 后端架构

![Easy Campus Link 后端技术架构](docs/architecture/backend.svg)

| 模块 | 职责 |
|---|---|
| `easy-campus-link-common` | 统一响应、异常、分页、通用工具 |
| `easy-campus-link-core` | 领域实体、Mapper、任务状态机、积分、消息等核心业务 |
| `easy-campus-link-security` | JWT、Spring Security、验证码、当前用户上下文 |
| `easy-campus-link-storage` | S3 / MinIO / SeaweedFS 对象存储抽象 |
| `easy-campus-link-server` | HTTP / WebSocket 入口、Flyway、定时任务、集成测试 |
| `easy-campus-link-gateway` | Spring Cloud Gateway 统一入口与 WebSocket 转发 |

### 管理端架构

![Easy Campus Link 管理端技术架构](docs/architecture/admin.svg)

管理端使用 Vue 3 + TypeScript + Element Plus，Pinia 管理登录态，Vue Router 负责角色菜单与路由守卫，Axios 统一注入 JWT。运营看板通过 ECharts 展示近 7 天发布趋势、任务状态分布、完成率和任务类型分布，数据来自真实管理 API。

### 小程序端架构

![Easy Campus Link 小程序端技术架构](docs/architecture/miniapp.svg)

小程序端使用 uni-app + Vue 3 + TypeScript，同一套代码构建微信小程序与 H5 调试端。请求层统一处理 JWT、错误提示与文件上传；私信通过 WebSocket 接收实时推送，学生认证支持可选凭证图片上传。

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
├── landing/                   # 静态产品介绍页
└── scripts/                   # 本地启动脚本
```

### Landing 页

`landing/index.html` 是独立静态页面，无需构建。推送到 `main` 后由 GitHub Actions 自动发布到 GitHub Pages：

https://siborne.top/easy-campus-link/

工作流位于 `.github/workflows/pages.yml`，只发布 `landing/`、`docs/screenshots/`、`docs/illustrations/` 和 `docs/architecture/`，不会暴露后端配置或源码构建产物。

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

Compose 项目名为 `easy-campus-link`，Docker Desktop 会把 MySQL、Redis、SeaweedFS、MailHog 显示为一组。首次启动会自动创建数据库、桶 `campus`，并配置公开读取策略。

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

集成测试覆盖：NEED 全流程、OFFER 全流程、积分冻结/解冻/转移、非法状态、取消、双端评价、评论软删除、管理员配置与审计、学校管理员跨校隔离、图片消息、验证码。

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

## 项目文档

- [产品范围与业务规则](docs/product-scope.md)
- [技术架构](docs/architecture.md)
- [DDL 审查与修正](docs/ddl-review.md)
- [ER 图](docs/er-diagram.md)
