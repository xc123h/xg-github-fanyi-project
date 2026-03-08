# GitHub Global — 后端 API 接口文档

> 版本：v1.0.0  
> 日期：2026-03-08  
> 状态：待确认

---

## 基础说明

| 项目 | 说明 |
|---|---|
| 基础地址 | `http://localhost:8080`（所有请求经网关转发） |
| 认证方式 | 请求头 `satoken: <token>`（白名单接口除外） |
| 成功状态码 | `200` |
| 失败状态码 | `500` |

**统一响应格式：**

```json
// 成功
{ "code": 200, "data": {}, "message": "ok" }

// 失败
{ "code": 500, "data": null, "message": "错误描述" }
```

---

## 一、认证模块（auth-service）

> 路由前缀：`/auth/**`，网关转发至 `auth-service`

### 1.1 发起 GitHub OAuth 登录

```
GET /auth/github/login
```

- **白名单（无需 Token）**
- **说明：** 后端返回 GitHub 授权页跳转 URL，前端自行重定向。

**响应示例（200）：**

```json
{
  "code": 200,
  "data": {
    "redirectUrl": "https://github.com/login/oauth/authorize?client_id=xxx&redirect_uri=xxx&state=xxx&scope=read:user,repo"
  },
  "message": "ok"
}
```

---

### 1.2 GitHub OAuth 回调

```
GET /auth/github/callback?code={code}&state={state}
```

- **白名单（无需 Token）**
- **说明：** GitHub 回调此地址，后端用 `code` 换取 Access Token，查询或注册用户，签发 satoken，最终**302 重定向**到前端页面并携带 token。

**重定向目标（302）：**

```
http://localhost:5173/oauth/callback?token=xxxxxxxx-xxxx-xxxx-xxxx-xxxxxxxxxxxx
```

> 前端在 `/oauth/callback` 页面读取 URL 参数中的 `token`，存入本地后跳转到仪表盘。

---

### 1.3 获取当前用户信息

```
GET /auth/me
```

**请求头：** `satoken: <token>`

**响应示例（200）：**

```json
{
  "code": 200,
  "data": {
    "id": 1,
    "githubId": 12345678,
    "username": "octocat",
    "avatarUrl": "https://avatars.githubusercontent.com/u/12345678",
    "openrouterApiKey": "sk-or-v1-***",
    "defaultModel": "openai/gpt-4o-mini",
    "createTime": "2026-03-08T10:00:00"
  },
  "message": "ok"
}
```

> `openrouterApiKey` 仅返回脱敏后的值（前 12 位 + `***`）。

---

### 1.4 更新用户配置

```
PUT /auth/settings
```

**请求头：** `satoken: <token>`

**请求 Body：**

```json
{
  "openrouterApiKey": "sk-or-v1-xxxxxxxx",
  "defaultModel": "openai/gpt-4o-mini"
}
```

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| openrouterApiKey | String | 否 | OpenRouter API Key |
| defaultModel | String | 否 | 默认 AI 模型 ID |

**响应示例（200）：**

```json
{ "code": 200, "data": true, "message": "ok" }
```

---

### 1.5 退出登录

```
POST /auth/logout
```

**请求头：** `satoken: <token>`

**响应示例（200）：**

```json
{ "code": 200, "data": "退出成功", "message": "ok" }
```

---

## 二、仓库管理（github-translation-service）

> 路由前缀：`/repo/**`，网关转发至 `github-translation-service`  
> 所有接口均需携带 `satoken`

### 2.1 导入仓库

```
POST /repo/import
```

**请求 Body：**

```json
{ "repoUrl": "https://github.com/owner/repo-name" }
```

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| repoUrl | String | 是 | GitHub 仓库完整 URL |

**响应示例（200）：**

```json
{
  "code": 200,
  "data": {
    "id": 1,
    "repoFullName": "owner/repo-name",
    "repoUrl": "https://github.com/owner/repo-name",
    "description": "A cool project",
    "sourceLanguage": "zh-CN",
    "targetLanguages": [],
    "status": 0,
    "createTime": "2026-03-08T10:00:00"
  },
  "message": "ok"
}
```

**失败示例（500）：**

```json
{ "code": 500, "data": null, "message": "仓库已存在或无法访问" }
```

---

### 2.2 仓库列表

```
GET /repo/list?current=1&pageSize=10
```

| 参数 | 类型 | 必填 | 说明 |
|---|---|---|---|
| current | int | 否 | 当前页，默认 1 |
| pageSize | int | 否 | 每页条数，默认 10 |

**响应示例（200）：**

```json
{
  "code": 200,
  "data": {
    "total": 2,
    "list": [
      {
        "id": 1,
        "repoFullName": "owner/repo-name",
        "description": "A cool project",
        "sourceLanguage": "zh-CN",
        "targetLanguages": ["en", "ja"],
        "lastTranslateTime": "2026-03-08T10:00:00",
        "status": 0
      }
    ]
  },
  "message": "ok"
}
```

---

### 2.3 仓库详情

```
GET /repo/{id}
```

| 路径参数 | 类型 | 说明 |
|---|---|---|
| id | Long | 仓库 ID |

**响应示例（200）：**

```json
{
  "code": 200,
  "data": {
    "id": 1,
    "repoFullName": "owner/repo-name",
    "repoUrl": "https://github.com/owner/repo-name",
    "description": "A cool project",
    "sourceLanguage": "zh-CN",
    "targetLanguages": ["en", "ja"],
    "ignorePaths": ["node_modules/", "CHANGELOG.md"],
    "aiModel": "openai/gpt-4o-mini",
    "lastCommitSha": "abc123",
    "lastTranslateTime": "2026-03-08T10:00:00",
    "status": 0,
    "createTime": "2026-03-08T10:00:00"
  },
  "message": "ok"
}
```

---

### 2.4 更新仓库翻译配置

```
PUT /repo/{id}/config
```

**请求 Body：**

```json
{
  "sourceLanguage": "zh-CN",
  "targetLanguages": ["en", "ja", "ko"],
  "ignorePaths": ["node_modules/", "CHANGELOG.md"],
  "aiModel": "openai/gpt-4o-mini"
}
```

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| sourceLanguage | String | 否 | 基准语言代码 |
| targetLanguages | List\<String\> | 否 | 目标语言列表 |
| ignorePaths | List\<String\> | 否 | 忽略的路径列表 |
| aiModel | String | 否 | AI 模型 ID |

**响应示例（200）：**

```json
{ "code": 200, "data": true, "message": "ok" }
```

---

### 2.5 获取仓库文件树

```
GET /repo/{id}/file-tree
```

**说明：** 调用 GitHub API 获取仓库文件树，返回所有 `.md` 文件和目录结构。

**响应示例（200）：**

```json
{
  "code": 200,
  "data": [
    { "path": "README.md", "type": "file", "size": 2048 },
    { "path": "docs/", "type": "dir", "size": 0 },
    { "path": "docs/guide.md", "type": "file", "size": 1024 }
  ],
  "message": "ok"
}
```

---

### 2.6 删除仓库

```
DELETE /repo/{id}
```

**响应示例（200）：**

```json
{ "code": 200, "data": true, "message": "ok" }
```

---

## 三、翻译任务（github-translation-service）

> 路由前缀：`/task/**`，网关转发至 `github-translation-service`  
> 所有接口均需携带 `satoken`

### 3.1 触发翻译

```
POST /task/start
```

**请求 Body：**

```json
{
  "repoId": 1,
  "taskType": 0
}
```

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| repoId | Long | 是 | 仓库 ID |
| taskType | int | 是 | `0`=全量翻译，`1`=增量翻译 |

**响应示例（200）：**

```json
{
  "code": 200,
  "data": { "taskId": 100 },
  "message": "ok"
}
```

**失败示例（500）：**

```json
{ "code": 500, "data": null, "message": "仓库未配置目标语言" }
```

---

### 3.2 任务详情

```
GET /task/{taskId}
```

**响应示例（200）：**

```json
{
  "code": 200,
  "data": {
    "id": 100,
    "repoId": 1,
    "repoFullName": "owner/repo-name",
    "taskType": 0,
    "status": 1,
    "totalFiles": 10,
    "translatedFiles": 3,
    "targetLanguages": ["en", "ja"],
    "errorMessage": null,
    "startedAt": "2026-03-08T10:00:00",
    "finishedAt": null,
    "createTime": "2026-03-08T10:00:00"
  },
  "message": "ok"
}
```

> `status`：`0`=待执行，`1`=执行中，`2`=成功，`3`=失败

---

### 3.3 SSE 实时进度推送

```
GET /task/{taskId}/progress
Accept: text/event-stream
```

- **说明：** SSE 长连接，实时推送翻译进度。前端使用 `EventSource` 监听，无需传 Body。
- **超时时间：** 300 秒

**事件流格式：**

```
data: {"step":"translating","file":"docs/guide.md","lang":"en","progress":30,"message":"正在翻译 docs/guide.md → en"}

data: {"step":"committing","file":null,"lang":null,"progress":90,"message":"正在提交到 GitHub..."}

data: {"step":"done","file":null,"lang":null,"progress":100,"message":"翻译完成"}

data: {"step":"error","file":"README.md","lang":"ja","progress":-1,"message":"翻译失败：API 超时"}
```

| 字段 | 说明 |
|---|---|
| step | `translating` / `committing` / `done` / `error` |
| file | 当前翻译的文件路径（done/committing 时为 null） |
| lang | 当前翻译的目标语言（done/committing 时为 null） |
| progress | 进度 0-100，`-1` 表示出错 |
| message | 展示给用户的描述文字 |

---

### 3.4 任务列表（按仓库）

```
GET /task/list?repoId={repoId}&current=1&pageSize=10
```

| 参数 | 类型 | 必填 | 说明 |
|---|---|---|---|
| repoId | Long | 是 | 仓库 ID |
| current | int | 否 | 当前页，默认 1 |
| pageSize | int | 否 | 每页条数，默认 10 |

**响应示例（200）：**

```json
{
  "code": 200,
  "data": {
    "total": 3,
    "list": [
      {
        "id": 100,
        "taskType": 0,
        "status": 2,
        "totalFiles": 10,
        "translatedFiles": 10,
        "targetLanguages": ["en", "ja"],
        "startedAt": "2026-03-08T10:00:00",
        "finishedAt": "2026-03-08T10:05:30"
      }
    ]
  },
  "message": "ok"
}
```

---

## 四、网关白名单（无需 Token）

| 路径 | 说明 |
|---|---|
| `GET /auth/github/login` | 发起 OAuth 登录 |
| `GET /auth/github/callback` | OAuth 回调 |
| `GET /favicon.ico` | 图标 |

---

## 五、支持的语言代码

| 语言代码 | 语言名称 |
|---|---|
| en | 英语 |
| zh-CN | 简体中文 |
| zh-TW | 繁体中文 |
| ja | 日语 |
| ko | 韩语 |
| es | 西班牙语 |
| fr | 法语 |
| de | 德语 |
| pt | 葡萄牙语 |
| ru | 俄语 |
| ar | 阿拉伯语 |
| hi | 印地语 |
| it | 意大利语 |
| nl | 荷兰语 |
| pl | 波兰语 |
| tr | 土耳其语 |
| vi | 越南语 |
| th | 泰语 |
| id | 印尼语 |
| ms | 马来语 |

---

## 六、支持的 AI 模型（OpenRouter）

| 模型 ID | 说明 |
|---|---|
| openai/gpt-4o-mini | 默认推荐，性价比高 |
| openai/gpt-4o | 效果最佳，费用较高 |
| anthropic/claude-3.5-sonnet | Claude 系列 |
| google/gemini-flash-1.5 | Gemini 系列 |

---

*文档版本 v1.0.0 — 待后端开发确认后锁定*
