# 房屋租赁全流程管理系统

基于 **Spring Boot + MyBatis-Plus + MySQL + Vue 3** 的前后端分离租赁平台，面向高校周边租房场景，覆盖租客、房东、管理员三类角色。系统将找房、咨询、预约、申请、审核、签约、支付、履约和评价串成可追踪的业务闭环，并接入 OpenAI 兼容接口实现自然语言找房。

![系统前台首页](docs/screenshots/home.jpg)

## 项目亮点

| 方向 | 实现 |
| --- | --- |
| 租赁业务闭环 | 为预约、订单、合同、评价分别建模，在服务层统一校验状态迁移；订单审核通过后生成合同并锁定房源，支付成功转为已租，履约结束恢复可租 |
| 事务与并发控制 | 审核、签约、支付等写操作使用 `@Transactional`，配合行锁与条件更新，处理重复支付、一房多租和并发状态跳转 |
| 重复预约拦截 | 从租客、房源、时间三个维度校验重复预约，并对同一房源的占用状态进行联动校验 |
| 认证与资源授权 | Shiro + Token 登录认证，拦截器结合 `@IgnoreAuth` 放行白名单；服务层再次校验角色与资源归属，房东只能操作本人房源、订单与合同 |
| 密码安全 | 使用 BCrypt 存储密码，兼容旧数据登录后自动升级；`@RestControllerAdvice` 统一处理业务异常 |
| AI 自然语言找房 | 两步调用兼容 Chat Completions 的模型：先解析固定 JSON 筛选条件并由数据库按硬条件过滤，再对最多 30 条候选房源排序并生成推荐理由 |
| AI 可靠性与评测 | 密钥缺失、超时、非 2xx 或非法 JSON 时降级为关键词搜索；按 IP 限流，并提供 30 条标注查询集与 Precision@5、硬条件满足率、响应时间、降级率评测脚本 |

> 支付模块为模拟支付，用于验证订单、合同和房源状态的联动，不涉及真实资金交易。

## 系统架构

```mermaid
flowchart LR
    User[租客 / 房东 / 管理员] --> UI[用户端与 Vue 3 管理端]
    UI -->|HTTP JSON + Token| API[Spring Boot REST API]
    API --> Auth[认证拦截器与统一异常处理]
    Auth --> Service[业务服务层]
    Service --> Flow[预约 / 订单 / 合同 / 评价]
    Service --> Chat[在线咨询与数据看板]
    Service --> AI[AI 自然语言找房]
    Flow --> ORM[MyBatis-Plus / Mapper]
    Chat --> ORM
    ORM --> DB[(MySQL 8)]
    AI -->|参数化 SQL 硬条件过滤| DB
    AI -->|候选房源排序| LLM[OpenAI 兼容模型]
```

AI 模块只负责理解查询与候选排序，最终结果仍由数据库中的真实房源产生，模型不会直接生成或执行 SQL。

## 技术栈

| 层次 | 技术 |
| --- | --- |
| 后端 | Java、Spring Boot 2.7、Spring MVC、MyBatis-Plus、Maven |
| 数据库 | MySQL 8、事务、行锁、条件更新、索引与多表关联查询 |
| 认证与安全 | Apache Shiro、Token、拦截器、自定义注解、BCrypt |
| 管理端 | Vue 3、Vue Router、Element Plus、Axios、ECharts、Vite |
| 用户端 | HTML、CSS、JavaScript、LayUI、jQuery |
| AI 应用 | OpenAI 兼容 Chat Completions、固定 JSON 输出约束、异常降级、评测脚本 |

## 主要功能

### 租赁业务

- 房源信息浏览、条件检索、收藏与租房申请
- 看房预约、审核、完成与取消
- 租赁申请审核、合同生成、双方确认、签约与终止
- 模拟支付、租金与押金记录、支付幂等校验
- 合同完成后的房源恢复与租赁评价

### 沟通与运营

- 以房源、租客、房东唯一确定咨询会话
- 历史消息分页、未读数量与已读清理、参与者校验
- 管理员统计出租情况、预约与订单转化、合同完成、评价、热门位置及 AI 调用情况
- 关键业务操作写入留痕表，便于追踪状态变化

### AI 找房

- 自然语言解析为租金、位置、户型、租期、设施等条件
- 数据库硬条件过滤，保证候选房源真实、可用
- 在限定候选集中排序并生成推荐理由
- 密钥缺失或上游异常时自动降级，前端可识别降级状态
- 可重复运行的 30 条查询评测脚本

## 项目结构

```text
.
├─ backend/                         Spring Boot 后端
│  ├─ src/main/java/com/           控制器、服务、实体、Mapper、拦截器
│  ├─ src/main/resources/
│  │  ├─ mapper/                   MyBatis XML
│  │  ├─ admin/admin/              Vue 3 + Element Plus 管理端源码
│  │  └─ application.yml           数据库与 AI 环境变量配置
│  ├─ src/test/                    单元测试
│  ├─ mvnw / mvnw.cmd              Maven Wrapper
│  └─ pom.xml
├─ sql/init.sql                     表结构与脱敏演示数据
├─ tools/                           AI 找房评测脚本与示例查询集
├─ docs/screenshots/                README 截图
└─ .env.example                     环境变量示例
```

后端包含 13 个 REST 控制器、140 余处路由映射、16 张业务表，核心状态流转与 AI 找房代码位于：

- ``backend/src/main/java/com/service/RentalFlowService.java``
- ``backend/src/main/java/com/service/AiSearchService.java``
- ``backend/src/main/java/com/controller/RentalFlowController.java``
- ``backend/src/main/java/com/controller/AiSearchController.java``
- ``backend/src/main/java/com/interceptor/AuthorizationInterceptor.java``

## 本地运行

### 1. 环境要求

- JDK 8 或更高版本（项目已在 JDK 21 环境验证）
- MySQL 8.x
- Node.js 18+（仅重新构建 Vue 管理端时需要）
- Python 3.9+（仅运行 AI 评测脚本时需要）

### 2. 初始化数据库

```bash
mysql -u root -p < sql/init.sql
```

脚本会创建 ``springbootjeb55`` 数据库、业务表与脱敏演示账号。演示数据中的手机号和证件号已替换为占位值。

演示账号：

| 角色 | 账号 | 密码 |
| --- | --- | --- |
| 管理员 | ``admin`` | ``123456`` |
| 租客 | ``user1`` | ``123456`` |
| 房东 | ``fangdong1`` | ``123456`` |

以上账号只用于本地演示，请勿用于任何对外部署环境。

### 3. 配置环境变量

根据 ``.env.example`` 设置本地环境变量。公开版本不包含真实数据库密码或 AI 密钥。

PowerShell 示例：

```powershell
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = "your_mysql_password"

# 可选：不配置 AI_API_KEY 时，找房接口自动使用关键词检索降级方案
$env:AI_BASE_URL = "https://api.deepseek.com/v1"
$env:AI_API_KEY = "your_api_key"
$env:AI_MODEL = "deepseek-chat"
```

| 变量 | 是否必需 | 默认值 | 说明 |
| --- | --- | --- | --- |
| ``DB_URL`` | 否 | 本机 ``springbootjeb55`` 数据库 | JDBC 连接串 |
| ``DB_USERNAME`` | 是 | ``root`` | 数据库用户名 |
| ``DB_PASSWORD`` | 是 | 无 | 数据库密码 |
| ``AI_BASE_URL`` | 否 | ``https://api.deepseek.com/v1`` | OpenAI 兼容接口地址 |
| ``AI_API_KEY`` | 否 | 空 | 缺失时自动降级 |
| ``AI_MODEL`` | 否 | ``deepseek-chat`` | 模型名称 |
| ``AI_TIMEOUT_MS`` | 否 | ``10000`` | 请求超时毫秒数 |
| ``AI_MAX_CANDIDATES`` | 否 | ``30`` | 送入模型排序的最大候选数 |
| ``AI_MAX_RESULTS`` | 否 | ``10`` | 最大返回条数 |

### 4. 构建管理端（可选）

仓库保留管理端源代码；若只需体验后端接口或用户端，可跳过此步。

```bash
cd backend/src/main/resources/admin/admin
npm ci
npm run build
```

构建产物输出到该目录下的 ``dist/``，Spring Boot 启动后可访问管理端页面。

### 5. 启动后端

Windows：

```powershell
cd backend
./mvnw.cmd spring-boot:run
```

macOS / Linux：

```bash
cd backend
./mvnw spring-boot:run
```

启动后可访问：

- 用户端：``http://localhost:8080/springbootjeb55/front/index.html``
- 管理端：``http://localhost:8080/springbootjeb55/admin/dist/index.html``
- 后端上下文路径：``http://localhost:8080/springbootjeb55``

## AI 找房接口

```bash
curl -X POST "http://localhost:8080/springbootjeb55/ai/rental-search" -H "Content-Type: application/json" -d '{"query":"1500元以内靠近大学城的合租房","limit":5}'
```

响应中的 ``data.fallback`` 与 ``data.aiUsed`` 可用于判断本次请求是否使用了大模型。未配置密钥时接口仍可返回关键词检索结果。

## 测试与评测

运行后端测试：

```bash
cd backend
./mvnw test
```

启动后端并准备好标注数据后，运行 AI 找房评测：

```bash
python tools/evaluate_ai_search.py --base-url http://localhost:8080/springbootjeb55 --output tools/ai_eval_result.csv
```

脚本逐条调用找房接口，并输出 Precision@5、硬条件满足率、平均响应时间与降级率。仓库附带的示例查询集用于演示评测方法，其中的目标房源编号对应开发阶段的演示数据，复测时可按自己的数据调整 ``expectedIds``。

## 配置与数据安全

- 公开仓库不包含 ``.env.local``、真实 AI 密钥、数据库口令、个人报告或本地备份
- ``application.yml`` 仅读取环境变量，公开版本不提供数据库密码默认值
- ``sql/init.sql`` 只保留脱敏后的演示数据
- 生产部署时应更换演示账号密码，并通过独立环境变量注入数据库与模型凭据

## 项目定位

本项目是面向高校租房场景的个人全栈实践项目，重点展示后端业务建模、状态一致性、认证授权、AI 应用集成与工程化评测。项目中的支付为模拟流程，AI 找房用于辅助筛选与排序，不构成真实租赁建议或交易服务。
