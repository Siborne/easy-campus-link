# 技术架构

## 总体形态

采用模块化单体 + 独立网关：

```text
微信小程序 ─┐
            ├─> Spring Cloud Gateway ─> Server 实例 1
管理端 ─────┘                         └─> Server 实例 2
                                              │
                         MySQL / Redis / SeaweedFS(S3) / 可选 MQ
```

首版不拆微服务。业务模块在代码层保持边界，部署时仍是一个 Server 应用，便于本地开发和联调。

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
