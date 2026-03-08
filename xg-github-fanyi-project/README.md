# 后端微服务架构说明

## 项目结构总览

```
backend/
├── pom.xml                             # 父工程（聚合所有模块，统一版本管理）
│
├── common/                             # 公共基础模块（聚合，按职责拆分为 5 个子模块）
│   ├── pom.xml
│   ├── common-core/                    # 核心：统一响应体、异常、分页工具（无框架依赖）
│   ├── common-entity/                  # 实体基类：BaseEntity（含 MyBatis-Plus 注解）
│   ├── common-log/                     # 日志工具：TraceId MDC 链路追踪
│   ├── common-aop/                     # AOP 切面：Controller 请求日志自动记录
│   └── common-redis/                   # Redis 工具：封装 RedisTemplate 常用操作
│
├── open-feign-api/                     # OpenFeign API 契约模块（聚合）
│   ├── pom.xml
│   ├── auth-feign-api/                 # auth-service 的 Feign 客户端 + DTO + 熔断降级
│   └── repo-feign-api/                 # repo-service 的 Feign 客户端 + DTO + 熔断降级
│
├── gateway-service/                    # 网关服务（端口：8080）
├── auth-service/                       # 认证服务（端口：8081）
├── repo-service/                       # 仓库服务（端口：8082）
└── github-translation-service/         # 翻译调度服务（端口：8084）
```

---

## 各模块职责说明

### `common` 公共基础模块

> 按职责拆分，各服务按需引入，避免依赖膨胀。

| 子模块           | 职责                                          | 常用类                            |
|-----------------|-----------------------------------------------|-----------------------------------|
| `common-core`   | 统一响应体、错误码枚举、全局异常、分页结果     | `Result<T>`, `ResultCode`, `BusinessException`, `PageResult<T>` |
| `common-entity` | 数据库实体基类（含 MyBatis-Plus 公共字段）     | `BaseEntity`（id/createTime/updateTime/isDeleted）|
| `common-log`    | MDC 链路追踪工具，分布式日志 traceId 注入      | `TraceIdUtil`                     |
| `common-aop`    | AOP 切面，自动记录所有 Controller 请求日志     | `LogAspect`                       |
| `common-redis`  | 封装 RedisTemplate 常用操作（注入即用）        | `RedisUtil`                       |

**依赖关系：**
```
common-core（最基础，无依赖）
common-entity → common-core
common-log    → common-core
common-aop    → common-core + common-log
common-redis  → common-core
```

---

### `open-feign-api` OpenFeign API 契约模块

> **设计理念**：每个对外提供接口的微服务，在此建立对应子模块。
> 调用方只需引入对应子模块 jar，即可像调用本地方法一样调用远程服务，
> 同时自动获得 Sentinel 熔断降级保护。

| 子模块             | 职责                                                    |
|-------------------|---------------------------------------------------------|
| `auth-feign-api`  | auth-service Feign 接口 + UserInfoDTO + UserCredentialsDTO + 熔断降级 |
| `repo-feign-api`  | repo-service Feign 接口 + RepoConfigDTO + 熔断降级       |

**目录规范：**
```
auth-feign-api/
└── src/main/java/com/github/global/feign/auth/
    ├── AuthFeignClient.java            # @FeignClient 接口定义
    ├── dto/
    │   ├── UserInfoDTO.java            # 用户基本信息
    │   └── UserCredentialsDTO.java     # 用户凭证（Token + API Key）
    └── fallback/
        └── AuthFeignClientFallbackFactory.java  # Sentinel 熔断降级
```

**熔断触发条件（Sentinel + Feign 自动生效）：**
- 远程服务连接超时或读取超时
- Nacos 摘除不健康实例后负载均衡失败
- Sentinel 规则触发（错误率 > 阈值 / 慢调用比例 > 阈值）

---

### `gateway-service` 网关服务（端口：8080）

**职责：**
- 统一路由：将前端请求转发到对应微服务
- 全局鉴权：基于 Sa-Token（Reactor 版）检查登录态
- 白名单放行：GitHub OAuth 回调、健康检查等接口无需登录
- 用户 ID 注入：解析 Session 获取 `userId`，写入 `X-User-Id` 请求头下发给下游服务

**目录规范：**
```
gateway-service/src/main/java/com/github/global/gateway/
├── GatewayApplication.java
├── config/
│   └── SaTokenConfig.java              # Sa-Token Reactor 全局过滤器配置
└── filter/
    └── GlobalAuthFilter.java           # 鉴权 + X-User-Id 注入
```

---

### `auth-service` 认证服务（端口：8081）

**职责：**
- 处理 GitHub App OAuth 回调（`/auth/github/callback`），完成用户注册/登录
- 使用 Sa-Token 管理 Session，存储至 Redis（与 gateway 共享，实现 SSO）
- 管理用户设置（默认模型、OpenRouter API Key 加密存储）
- **对内暴露 `/internal/users/**`**：供其他服务通过 Feign 获取用户信息和已解密凭证

**目录规范：**
```
auth-service/src/main/java/com/github/global/auth/
├── AuthApplication.java
├── config/
│   └── MyBatisPlusConfig.java          # 分页插件配置
├── controller/
│   ├── AuthController.java             # OAuth 回调、登录状态查询（对外）
│   ├── UserController.java             # 用户设置（对外，需登录）
│   └── InternalUserController.java     # 内部接口（对内，Feign 调用）
├── service/
│   └── impl/
├── mapper/
└── entity/
```

---

### `repo-service` 仓库服务（端口：8082）

**职责：**
- 仓库导入：通过 GitHub API 拉取用户有权限的仓库列表
- 管理仓库翻译配置（目标语言、源目录、目标目录、提交模板）
- 接收前端触发翻译请求，发布 Kafka 消息 → `github-translation-service` 消费
- **对内暴露 `/internal/repos/**`**：供 github-translation-service 获取仓库配置

**目录规范：**
```
repo-service/src/main/java/com/github/global/repo/
├── RepoApplication.java
├── config/
│   └── MyBatisPlusConfig.java
├── controller/
│   ├── RepoController.java             # 仓库列表、导入、配置（对外，需登录）
│   └── InternalRepoController.java     # 内部接口（对内，Feign 调用）
├── service/
│   └── impl/
├── mapper/
├── entity/
└── mq/
    └── TranslationTaskProducer.java    # Kafka 消息发布
```

---

### `github-translation-service` 翻译调度服务（端口：8084）

**职责：**
- 消费 Kafka 消息（`translation.task.created` 等 Topic），触发翻译流程
- 通过 `auth-feign-api` 获取用户 GitHub Token 和 OpenRouter API Key
- 通过 `repo-feign-api` 获取仓库翻译配置（目标语言、路径规则等）
- 调用 OpenRouter API 完成 AI 翻译（HTTP 流式响应）
- 通过 GitHub API 将翻译结果提交到目标分支
- 通过 SSE（Server-Sent Events）向前端推送实时任务进度

**目录规范：**
```
github-translation-service/src/main/java/com/github/global/translation/
├── GithubTranslationApplication.java
├── config/
│   └── MyBatisPlusConfig.java
├── controller/
│   └── TranslationProgressController.java  # SSE 进度推送（对外）
├── service/
│   └── impl/
├── mapper/
├── entity/
└── mq/
    └── TranslationTaskConsumer.java         # Kafka 消息消费（翻译入口）
```

---

## 服务调用关系

```
前端
  │
  ▼
gateway-service（8080）── Sa-Token 鉴权 ──► auth-service（8081）
  │
  ├──► auth-service（8081）── GitHub OAuth / 用户设置
  │
  ├──► repo-service（8082）── 仓库管理 / 触发翻译
  │       │
  │       ├──[Feign] auth-feign-api ──► auth-service（获取用户信息）
  │       └──[Kafka] translation.task.created ──► github-translation-service
  │
  └──► github-translation-service（8084）── SSE 进度推送
          │
          ├──[Feign] auth-feign-api ──► auth-service（获取用户凭证）
          └──[Feign] repo-feign-api ──► repo-service（获取仓库配置）
```

---

## Kafka Topic 规范

| Topic 名称                   | 生产者              | 消费者                          | 说明                   |
|-----------------------------|---------------------|----------------------------------|------------------------|
| `translation.task.created`  | repo-service        | github-translation-service       | 触发翻译任务           |
| `translation.file.request`  | github-translation-service | github-translation-service | 文件级翻译分发（内部） |
| `translation.file.result`   | github-translation-service | github-translation-service | 文件翻译结果回收（内部）|

---

## 端口快速查阅

| 组件                         | 端口  | 备注                            |
|-----------------------------|-------|---------------------------------|
| Nacos                        | 8848  | 服务注册 & 配置中心             |
| Sentinel Dashboard           | 8080  | 流量控制、熔断规则管理          |
| gateway-service              | 8888  | API 网关（前端统一入口）        |
| auth-service                 | 8081  | 认证服务                        |
| repo-service                 | 8082  | 仓库服务                        |
| github-translation-service   | 8084  | 翻译调度服务                    |
| MySQL                        | 3306  | 关系型数据库                    |
| Redis                        | 6379  | Session 存储 & 缓存             |
| Kafka                        | 9092  | 异步消息队列                    |

---

## 启动顺序

1. **基础设施**：MySQL → Redis → Kafka → Nacos → Sentinel Dashboard
2. **微服务**：auth-service → repo-service → github-translation-service → gateway-service
