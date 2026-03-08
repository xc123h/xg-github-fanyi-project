# GitHub Global — 前端快速启动说明

> 前端技术栈：Vue 3 + TypeScript + Vite 5 + Vue Router 4 + Pinia

---

## 1. 环境要求

| 工具 | 最低版本 | 说明 |
|------|----------|------|
| Node.js | 18.x+ | 推荐 20.x LTS |
| npm | 9.x+ | 随 Node.js 附带 |

验证环境：
```bash
node --version   # 应 >= 18.0.0
npm --version    # 应 >= 9.0.0
```

---

## 2. 安装依赖

```bash
# 进入前端目录
cd xg-github-fanyi-frontend

# 安装依赖
npm install
```

---

## 3. 启动开发服务器

```bash
npm run dev
```

启动后访问：**http://localhost:5173**

> 开发服务器已配置 **反向代理**，所有 `/auth`、`/repo`、`/task` 路径的请求会自动转发到 `http://localhost:8080`（后端网关）。

---

## 4. 前提：后端服务必须先启动

前端依赖后端 API，必须先确保以下服务全部运行：

| 服务 | 端口 | 说明 |
|------|------|------|
| Nacos | 8848 | 服务注册与配置中心 |
| Redis | 6379 | Token 存储 |
| MySQL | 3306 | 数据库 |
| Kafka | 9092 | 消息队列 |
| gateway-service | 8080 | API 网关（前端唯一对接点） |
| auth-service | 8081 | 认证服务 |
| github-translation-service | 8000 | 翻译核心服务 |

**检查网关是否就绪：**
```bash
curl http://localhost:8080/auth/github/login
# 应返回 {"code":200,"data":{"redirectUrl":"..."},"message":"ok"}
```

---

## 5. 完整操作流程

```
1. 打开 http://localhost:5173
   ↓
2. 点击"使用 GitHub 账号登录"
   ↓
3. 在 GitHub 授权页面点击"Authorize"
   ↓（GitHub 回调到 /oauth/callback，前端自动保存 token）
4. 自动跳转到仪表盘 /dashboard
   ↓
5. 点击"导入仓库"，粘贴 GitHub 仓库 URL
   ↓
6. 点击仓库卡片 → 进入仓库详情页
   ↓
7. 点击"翻译配置" → 选择目标语言 → 保存配置
   ↓
8. 回到仓库详情页，点击"开始翻译"
   ↓
9. 跳转到任务详情页，实时查看 SSE 进度推送
   ↓
10. 翻译完成后，结果自动提交到 GitHub 仓库
```

---

## 6. 页面路由说明

| 路径 | 页面 | 说明 |
|------|------|------|
| `/` | 首页 | 产品介绍 + GitHub 登录入口 |
| `/oauth/callback` | OAuth 回调 | GitHub 授权后自动跳转，读取 token |
| `/dashboard` | 仪表盘 | 仓库列表 + 导入新仓库 |
| `/repo/:id` | 仓库详情 | 查看配置摘要、触发翻译、历史记录 |
| `/repo/:id/config` | 翻译配置 | 选择语言、AI 模型、忽略路径 |
| `/task/:id` | 任务详情 | 实时 SSE 进度、翻译结果摘要 |
| `/settings` | 账户设置 | 配置 OpenRouter API Key |

---

## 7. 认证机制说明

- 登录后 token 存储在 `localStorage` 的 `satoken` 字段
- 所有接口请求自动在 Header 中携带 `satoken: <token>`
- Token 失效时自动清除并跳转首页

---

## 8. 构建生产版本

```bash
npm run build
```

产物输出到 `dist/` 目录，可用 Nginx 等 Web 服务器部署。

**Nginx 配置参考（解决 History 路由模式 404）：**
```nginx
server {
    listen 80;
    root /path/to/dist;
    index index.html;

    location / {
        try_files $uri $uri/ /index.html;
    }

    # 代理后端 API
    location /auth/ {
        proxy_pass http://localhost:8080;
    }
    location /repo/ {
        proxy_pass http://localhost:8080;
    }
    location /task/ {
        proxy_pass http://localhost:8080;
    }
}
```

---

## 9. 常见问题

### Q: 登录后一直转圈，无法跳转到仪表盘
- 检查 gateway-service 是否正常运行（端口 8080）
- 检查 Nacos 是否启动（服务注册中心）
- 打开浏览器开发者工具查看 Network 错误

### Q: 点击"GitHub 登录"没有反应
- 检查 `GET http://localhost:8080/auth/github/login` 接口是否返回正常
- 检查 auth-service 配置的 GitHub OAuth Client ID 是否正确

### Q: SSE 进度不更新
- Kafka 可能还未消费队列，等待几秒后进度会开始推送
- 检查 github-translation-service 是否正常连接 Kafka

### Q: 构建时 TypeScript 报错
- 确认 Node.js 版本 >= 18
- 删除 `node_modules` 后重新 `npm install`

---

## 10. 项目目录结构

```
xg-github-fanyi-frontend/
├── index.html              # HTML 入口
├── vite.config.ts          # Vite 配置（含反向代理）
├── tsconfig.json           # TypeScript 配置
├── package.json            # 依赖管理
├── public/
│   └── favicon.svg         # 网站图标
└── src/
    ├── main.ts             # 应用入口
    ├── App.vue             # 根组件
    ├── assets/
    │   └── main.css        # 全局样式（设计系统变量）
    ├── api/
    │   └── index.ts        # API 封装（axios + 所有接口）
    ├── stores/
    │   └── auth.ts         # Pinia 用户状态管理
    ├── router/
    │   └── index.ts        # Vue Router 路由配置
    ├── components/
    │   └── NavBar.vue      # 导航栏组件
    └── views/
        ├── HomePage.vue        # 首页
        ├── OAuthCallbackPage.vue   # OAuth 回调页
        ├── DashboardPage.vue   # 仪表盘
        ├── RepoDetailPage.vue  # 仓库详情
        ├── RepoConfigPage.vue  # 翻译配置
        ├── TaskDetailPage.vue  # 任务详情（含 SSE）
        └── SettingsPage.vue    # 账户设置
```

---

*文档版本 v1.0.0 — 2026-03-08*
