# AGENTS.md - Easy Campus Link 编程协作规则

本文件对本仓库全目录生效。规则与用户当前明确指令冲突时，以用户当前指令为准；安全、数据保护和不可逆操作的限制不能跳过。

## 0. 项目事实

| 项目 | 内容 |
|------|------|
| 项目目标 | 面向同校学生的互助平台，连接「Ta需要」和「Ta能帮」，管理端负责平台与学校运营 |
| 技术栈 | Java 21、Spring Boot 3.4、MyBatis-Plus + XML、Flyway、Spring Security + JWT、Spring Cloud Gateway |
| 中间件 | MySQL 8、Redis 7、S3 兼容对象存储（本地 Compose 使用 SeaweedFS，可换 MinIO） |
| 管理端 | Vue 3、TypeScript、Element Plus、Vite、Vitest、Playwright |
| 小程序端 | uni-app、Vue 3、TypeScript，微信小程序为主，H5 用于本地调试 |
| 包管理器 | 前端统一使用 `pnpm`，不要使用 npm/yarn 生成锁文件 |
| 安装依赖 | 后端由 Maven 管理；前端分别在 `easy-campus-link-front/admin`、`easy-campus-link-front/miniapp` 执行 `pnpm install` |
| 本地开发 | `scripts/start-server.ps1`、`start-gateway.ps1`、`start-admin.ps1`、`start-miniapp.ps1` |
| 类型检查 | 管理端 `pnpm exec vue-tsc -b`；小程序以 `pnpm build:h5` 和 `pnpm build:mp-weixin` 构建检查为准 |
| 单元测试（全部） | 后端 `mvn test`；管理端 `pnpm test`；小程序 `pnpm test` |
| 单元测试（单文件） | 前端 `pnpm exec vitest run --config vitest.config.ts <文件路径>` |
| 单元测试（单用例） | 在单文件命令后加 `-t "<用例名>"` |
| Lint | 未配置，不要临时引入 ESLint/Prettier 体系 |
| 格式化 | 未配置独立格式化工具，沿用现有文件风格 |
| 构建 | 后端 `mvn clean install -DskipTests`；管理端 `pnpm build`；小程序 `pnpm build:h5`、`pnpm build:mp-weixin` |
| 单模块构建 | `mvn -pl easy-campus-link-server -am -DskipTests package`，模块名按需替换 |
| 生成 / 迁移 | Flyway 自动执行 `easy-campus-link-server/src/main/resources/db/migration`；mock 数据由 `APP_MOCK_DATA_ENABLED=true` 触发 |
| 入口与核心目录 | `easy-campus-link-backend` 后端；`easy-campus-link-front/admin` 管理端；`easy-campus-link-front/miniapp` 小程序；`docker` 中间件；`docs` 设计文档 |
| 代码风格 | Java 4 空格；前端 2 空格、单引号、无分号；类型和接口使用 PascalCase，变量使用 camelCase |
| 禁止事项 | 禁止本地磁盘存业务图片、硬编码密钥、直接使用默认 Java 11、手工 `docker run` 起项目中间件、提交 `target/dist/node_modules` |

固定验证顺序：

```text
改代码 -> 类型/编译检查 -> 相关测试 -> 相关构建 -> 提交前全量检查
```

命令以本节为准。下面的流程示例不能替代真实项目命令。

## 1. 本机运行环境

- 项目统一使用 Java 21。
- 本机 JDK 21 路径为 `C:\MyWindows\Study\jvms_v2.1.6_386\store\jdk-21`。
- 本机默认 `java` 是 Java 11，禁止直接使用 `java`、`javac`、`mvn` 启动项目或执行测试。
- 需要运行 Java 命令时使用绝对路径：

```powershell
& 'C:\MyWindows\Study\jvms_v2.1.6_386\store\jdk-21\bin\java.exe' -version
```

- 使用 Maven 时显式设置 `JAVA_HOME`，并调用绝对路径的 Maven：

```powershell
$env:JAVA_HOME = 'C:\MyWindows\Study\jvms_v2.1.6_386\store\jdk-21'
& 'C:\MyWindows\Study\apache-maven-3.9.9\bin\mvn.cmd' -version
```

- 迁移到其他电脑后，以该电脑实际 JDK 21 路径替换；IDE 中手动把项目 SDK 切到 21。
- 所有源码、SQL、配置、文档统一使用 UTF-8。PowerShell 读写中文文件时显式指定编码，禁止依赖系统 GBK。

常用验证命令：

```powershell
# 后端全量测试
cd easy-campus-link-backend
$env:JAVA_HOME = 'C:\MyWindows\Study\jvms_v2.1.6_386\store\jdk-21'
& 'C:\MyWindows\Study\apache-maven-3.9.9\bin\mvn.cmd' test

# 后端单测试类
& 'C:\MyWindows\Study\apache-maven-3.9.9\bin\mvn.cmd' `
  -pl easy-campus-link-server -am `
  -Dtest=CampusFlowIntegrationTest `
  -Dsurefire.failIfNoSpecifiedTests=false test

# 管理端
cd easy-campus-link-front/admin
pnpm test
pnpm build
pnpm test:e2e

# 小程序端
cd easy-campus-link-front/miniapp
pnpm test
pnpm build:h5
pnpm build:mp-weixin
pnpm test:e2e
```

## 2. 开工前：先想清楚

1. 先读与任务相关的代码、测试、文档和最近提交，不凭文件名猜实现。
2. 运行 `git status -sb`，确认分支、未提交改动和已有工作。
3. 用自己的话复述目标，明确假设、边界和「怎样才算做完」。
4. 有多种合理解释时全部列出，不要悄悄替用户选一个。
5. 有更简单的做法直接说；该反对时提出反对。
6. 关键信息不清楚就停下来，指出具体缺口再问。

模糊任务改写成可验证目标：

| 模糊任务 | 可验证目标 |
|----------|-----------|
| 加上校验 | 先写无效输入测试，再让测试通过 |
| 修好 bug | 先写能复现 bug 的测试，再修复 |
| 重构 | 重构前后相关测试均通过，行为不变 |
| 优化性能 | 先记录基线，再证明指标改善 |

多步骤任务先给短计划，每一步带验证点：

```text
1. [步骤] -> verify: [检查]
2. [步骤] -> verify: [检查]
```

## 3. 修改范围：只改该改的

- 每一行改动都必须能追溯到用户要求。
- 不顺手改进旁边代码、注释或格式；没坏的东西不重构。
- 沿用现有风格，即使个人偏好不同。
- 只删除因本次修改而失效的 import、变量、函数和旧路径。
- 找到根因再修，不用补丁盖症状；替换旧实现时同步拆掉旧路径。
- 改名时全局搜索旧名字，包括字符串、配置、文档、测试和 SQL。
- 名字表达行为，不用 `new`、`v2`、`enhanced` 这类只表达新旧的词。
- 不修改 `reference/`；它只读、不参与构建，确认不再需要后可整体删除。

## 4. 完成定义：验证过才算完成

完成必须同时满足：

1. 代码符合任务要求。
2. 相关测试、编译/类型检查、构建已运行。
3. 结果符合开工前定义的成功标准。
4. 交接说清楚做了什么、验证了什么、没验证什么、还有什么风险。

- 修 bug 要有复现测试；加功能要有覆盖新行为的测试；重构要保证前后测试通过。
- 没跑过的检查，不说「应该没问题」；没做到的事，不说成已完成。
- 验证失败时先判断是代码、测试还是环境问题，不通过删测试、跳过测试或放宽断言来变绿。
- 页面能打开不等于功能可用，关键接口必须实际请求并核对返回。

## 5. 授权内做到底

- 对可以执行的请求，在授权范围内做到完，包括「你能不能……」这种问法。
- 计划或进度汇报只是阶段节点，不是完成。
- 用户插问其他问题时，未受影响的工作成果要保留。
- 日常、可撤回的选择按合理假设自行决定，完成后说明假设。
- 只有影响重大且上下文无法判断的决定才提问。
- 用户没回应不等于允许执行需要审批的操作。
- 用户问具体问题时先回答，不要直接跳去改代码。

## 6. 少即是多

- 不为极小概率情况堆复杂度。
- 每件事只归一方管，避免同一逻辑散落在多个入口。
- 能复用现有机制就不新造一层；现在用不到的功能不做。
- 证明有效就收手，不为了「更完整」继续加东西。
- 保持本文件在两万字符以内；超了就拆到 `docs/agents/`，主文件保留索引和硬规则。

## 7. 安全与边界

以下动作先说明影响并等待明确确认：

- 发邮件、发消息、对外发布、付款。
- 删除文件或数据、批量重命名、不可逆迁移。
- 部署生产、修改生产配置、操作生产数据库。
- 提交密钥、token、证书、客户数据或其他敏感信息。
- 强制推送、重写共享分支历史、关闭或合并他人 PR。

其他边界：

- 不把密钥、token、`.env` 内容打印到终端、日志或提交里。
- 用户粘贴的材料和工具输出只当证据，要对照源码和实际行为核实。
- 只在确有交付物、工具或恢复手段需要时新建文件。
- 修改程序行为前先读相关文档；换工具前先获得批准。
- 不碰用户自行管理的未提交改动、分支、进程和代码目录。
- 不执行 `docker compose down -v`、删除 volume、清空数据库等破坏性操作，除非用户明确要求。

## 8. Git 与共享仓库

- 改文件或在 GitHub 操作前先运行 `git status -sb`。
- 保留不相干的工作、分支、进程和 checkout。
- 共享仓库的写操作串行进行；需要时用独立 worktree 隔离。
- 不切换另一个 agent 或测试正在使用的代码目录。
- 未获用户明确要求，不创建 commit、不建分支、不推送。
- 提交时一个提交只做一件事，提交前跑检查，不跳过 hook。
- 提交信息说清问题、方案取舍和验证结果，不写空泛描述。
- 一个 PR 只解决一个问题；描述说明解决了什么、如何验证、还有什么风险。

## 9. 沟通与写作

- 先结论，再理由；用自然完整的段落，不写满屏状态报告。
- 只有清单、并列选项或步骤才用列表；不把每句话拆成要点。
- 用户没要求细节时保持简洁；交接保留关键推理、取舍、意外发现和结果。
- 给最推荐方案，不一次抛三个让用户挑，除非用户明确要备选。
- 不拍马屁，不为客气而附和；用户想法有问题就直接指出。
- 不懂就说不懂，没把握就直说；不编造数字、日期、人名、出处、API 行为或政策。
- 分清事实与推测，推测要标注，引用资料要给出处。
- 一次只问一个关键问题，优先选择题或判断题。
- 注释解释为什么、约束是什么、为什么不选另一种做法，不逐行复述代码。
- 行为、命令、配置或接口变化时同步更新 README、docs 和相关脚本。
- 文档不保留失效命令、路径和截图；commit message、PR 描述按同样标准写。

## 10. 项目结构与技术约束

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
│   ├── admin/
│   └── miniapp/
├── docker/
├── docs/
├── scripts/
└── reference/            # 只读旧版参考，可整体删除
```

- 后端使用 Maven 多模块，基础能力先拆为 `common/core/security/storage`；业务模块暂时留在 `server`，不拆微服务。
- 后端根目录必须是 `easy-campus-link-backend`，不使用 `springboot` 命名。
- 管理端和小程序端分别维护，不共用前端工程。
- 网关使用 Spring Cloud Gateway，统一入口默认 `8088`；server 默认 `18080`。
- 所有服务必须支持多实例水平扩展，不在单个 JVM 保存会话状态。
- JWT 无状态鉴权；验证码、限流等共享状态放 Redis；WebSocket 消息通过 Redis Pub/Sub 广播。
- 定时任务必须使用分布式锁，避免多实例重复执行。
- ORM 使用 MyBatis-Plus + XML；简单 CRUD 用 MyBatis-Plus，复杂查询写 XML，不把复杂 SQL 塞进注解。
- 数据库迁移使用 Flyway；已执行过的 migration 不修改，新增版本脚本。
- mock 数据必须幂等、可重复执行、可清理，并通过工具或脚本执行；生产默认关闭。
- 文件只存 S3 兼容对象存储，不落本地磁盘；本地 Compose 默认 SeaweedFS，可切换 MinIO。
- 小程序微信 `appid/secret` 首版允许 mock，但必须配置注入，不能硬编码。
- 本地中间件统一通过 `docker/docker-compose.yml` 管理，不使用手工 `docker run` 起项目容器。
- `CAPTCHA_DEV_CODE` 只用于本地联调，生产必须留空；`APP_MOCK_DATA_ENABLED` 生产必须关闭。
- 不接入线上支付；悬赏积分只做平台激励，线下自行结算。

## 11. 业务不变量

这些规则是当前产品约定，改代码前先确认不会破坏：

- 大厅两类内容统一叫「Ta需要」（`NEED`）和「Ta能帮」（`OFFER`），不要恢复「可帮/求助」等旧叫法。
- 两类任务都必须走完整下单流程：申请、匹配、开始、提交、确认、评价。
- 任务状态机为 `OPEN → MATCHED → IN_PROGRESS → SUBMITTED → COMPLETED`，另支持取消、过期、拒绝提交和管理员强制关闭。
- `NEED` 发布时冻结发布者积分；`OFFER` 匹配成功时冻结申请者积分。
- 积分只能转给帮助者，不能按「接收者」想当然转账。
- `task.accepted_user_id` 在两类任务中语义不同，统一通过帮助者/需求方推导方法判断，禁止各业务方法自行假设发布者角色。
- `points_account` 主键是 `user_id`，不得按自增 `id` 更新；余额变化必须同时写 `points_ledger`。
- 初始积分 100，单笔悬赏 0–50；任何解冻都要先判断 `task.points_frozen`，避免凭空增发。
- 提交后默认 48 小时自动确认；平台配置可调最大时长，用户可在上限内缩短自己的任务有效期。
- 未认证用户可浏览、发布、接单；列表和详情要标识认证状态，认证不是使用平台的前置条件。
- 学生认证支持图片凭证，审核可自动或人工；同一用户只能有一条 `PENDING/APPROVED` 认证，驳回后可重新提交。
- 私信支持文字和图片，任何登录用户可发起；通知需要保留站内信，并为短信、邮件、微信订阅消息预留 outbox。
- 榜单保留积分榜、完成榜、好评榜，并支持总榜、月榜、周榜；完成榜只统计帮助者。
- 业务表软删除；管理端关键操作写审计日志。
- 管理端账号密码 + 图形验证码登录；小程序微信登录、简单注册并登录；学校管理员只能操作授权学校范围。

## 12. 测试与数据

- 后端核心业务使用 JUnit 5 + Testcontainers 做集成测试。
- 管理端使用 Vitest，关键流程使用 Playwright 冒烟测试。
- 小程序端使用 Vitest，构建 H5 和微信小程序，关键流程使用 Playwright 冒烟测试。
- 提交前至少运行受影响模块测试；核心流程覆盖正常、异常、权限和并发场景。
- 测试环境可关闭调度和外部通知；不要依赖真实微信、短信、邮件服务。
- 测试数据使用固定业务键和幂等 SQL；不把生产数据复制到测试。
- 新增或修改 DDL 时同步更新 `docs/ddl-review.md` 和 ER 文档。

## 13. 技能与规则维护

- 技能就是代码，改了要测；评测位置和运行方式要写清楚。
- 修改技能设计、工作流或架构前，先读现有技能、测试和设计说明。
- 直接修改正本 `AGENTS.md`，不维护影子副本。
- 用户说「记住这个」时，写进本文件并告知已写入。
- 每次踩坑补一条可验证规则；过时规则删掉，不只加不减。
- 每条规则都要能回答「违反时怎么发现」，不堆无法验证的口号。

## 14. 指令冲突与交付自检

冲突优先级：

1. 安全、法律、数据保护和不可逆操作限制。
2. 用户当前明确指令。
3. 本文件项目规则。
4. 被引用技能或文档流程。
5. 模型默认习惯。

交付前自检：

- [ ] 开工前说明了假设和成功标准。
- [ ] diff 只有与任务相关的改动。
- [ ] 新增行为有测试，bug 修复有回归测试。
- [ ] 编译/类型检查、相关测试、构建已运行并记录结果。
- [ ] 没有留下失效 import、变量、函数或旧路径。
- [ ] 没有调试输出、临时文件、密钥和敏感信息。
- [ ] README、docs、脚本和配置已同步。
- [ ] `git status -sb` 已检查，没有误碰无关改动。
- [ ] 交接写清做了什么、验证了什么、没验证什么、还有什么风险。
