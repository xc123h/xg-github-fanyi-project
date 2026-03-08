# ui-ux-pro-max

面向 Web 和移动应用的综合设计指南。涵盖 67 种风格、96 套配色方案、57 种字体搭配、99 条 UX 指南，以及 13 种技术栈中的 25 种图表类型。支持可搜索数据库，并提供基于优先级的设计建议。

## 前提条件

检查是否已安装 Python：

```bash
python3 --version || python --version
```

如果未安装 Python，请根据操作系统进行安装：

**macOS：**
```bash
brew install python3
```

**Ubuntu/Debian：**
```bash
sudo apt update && sudo apt install python3
```

**Windows：**
```powershell
winget install Python.Python.3.12
```

---

## 如何使用本技能

当用户请求 UI/UX 相关工作（设计、构建、创建、实现、审查、修复、改进）时，请遵循以下工作流程：

### 第一步：分析用户需求

从用户请求中提取关键信息：
- **产品类型**：SaaS、电商、作品集、仪表盘、落地页等
- **风格关键词**：简约、活泼、专业、优雅、深色模式等
- **行业**：医疗、金融科技、游戏、教育等
- **技术栈**：React、Vue、Next.js，或默认使用 `html-tailwind`

### 第二步：生成设计系统（必须执行）

**始终以 `--design-system` 开头**，获取带有推理说明的综合建议：

```bash
python3 skills/ui-ux-pro-max/scripts/search.py "<产品类型> <行业> <关键词>" --design-system [-p "项目名称"]
```

该命令将：
1. 并行搜索 5 个维度（产品、风格、颜色、落地页、排版）
2. 根据 `ui-reasoning.csv` 中的推理规则选择最佳匹配
3. 返回完整设计系统：模式、风格、颜色、排版、视觉效果
4. 包含需要避免的反模式

**示例：**
```bash
python3 skills/ui-ux-pro-max/scripts/search.py "beauty spa wellness service" --design-system -p "Serenity Spa"
```

### 第二步（补充）：持久化设计系统（主文件 + 页面覆盖模式）

若需跨会话分层检索，可添加 `--persist` 保存设计系统：

```bash
python3 skills/ui-ux-pro-max/scripts/search.py "<查询>" --design-system --persist -p "项目名称"
```

这将创建：
- `design-system/MASTER.md` — 全局设计规范源（包含所有设计规则）
- `design-system/pages/` — 页面级覆盖配置目录

**带页面级覆盖：**
```bash
python3 skills/ui-ux-pro-max/scripts/search.py "<查询>" --design-system --persist -p "项目名称" --page "dashboard"
```

同时创建：
- `design-system/pages/dashboard.md` — 针对该页面对主文件的差异规则

**分层检索工作原理：**
1. 构建特定页面（如"结账页"）时，先检查 `design-system/pages/checkout.md`
2. 若该页面文件存在，其规则将**覆盖**主文件
3. 若不存在，则仅使用 `design-system/MASTER.md`

### 第三步：通过详细搜索补充（按需）

获得设计系统后，可使用领域搜索获取更多细节：

```bash
python3 skills/ui-ux-pro-max/scripts/search.py "<关键词>" --domain <领域> [-n <最大结果数>]
```

**何时使用详细搜索：**

| 需求 | 领域 | 示例 |
|------|------|------|
| 更多风格选项 | `style` | `--domain style "glassmorphism dark"` |
| 图表建议 | `chart` | `--domain chart "real-time dashboard"` |
| UX 最佳实践 | `ux` | `--domain ux "animation accessibility"` |
| 备选字体 | `typography` | `--domain typography "elegant luxury"` |
| 落地页结构 | `landing` | `--domain landing "hero social-proof"` |

### 第四步：技术栈指南（默认：html-tailwind）

获取实现层面的最佳实践。若用户未指定技术栈，**默认使用 `html-tailwind`**。

```bash
python3 skills/ui-ux-pro-max/scripts/search.py "<关键词>" --stack html-tailwind
```

可用技术栈：`html-tailwind`、`react`、`nextjs`、`vue`、`svelte`、`swiftui`、`react-native`、`flutter`、`shadcn`、`jetpack-compose`

---

## 搜索参考

### 可用领域

| 领域 | 用途 | 示例关键词 |
|------|------|------------|
| `product` | 产品类型建议 | SaaS、电商、作品集、医疗、美妆、服务 |
| `style` | UI 风格、颜色、视觉效果 | 玻璃拟态、极简主义、深色模式、野兽派 |
| `typography` | 字体搭配、Google Fonts | 优雅、活泼、专业、现代 |
| `color` | 按产品类型的配色方案 | saas、ecommerce、healthcare、beauty、fintech、service |
| `landing` | 页面结构、CTA 策略 | hero、以 hero 为中心、testimonial、pricing、social-proof |
| `chart` | 图表类型、库推荐 | 趋势、对比、时间线、漏斗、饼图 |
| `ux` | 最佳实践、反模式 | 动画、无障碍、z-index、加载 |
| `react` | React/Next.js 性能 | waterfall、bundle、suspense、memo、rerender、cache |
| `web` | Web 界面规范 | aria、焦点、键盘、语义、虚拟化 |
| `prompt` | AI 提示词、CSS 关键词 | （风格名称） |

### 可用技术栈

| 技术栈 | 关注点 |
|--------|--------|
| `html-tailwind` | Tailwind 工具类、响应式、无障碍（默认） |
| `react` | 状态管理、Hooks、性能、模式 |
| `nextjs` | SSR、路由、图片、API 路由 |
| `vue` | 组合式 API、Pinia、Vue Router |
| `svelte` | Runes、stores、SvelteKit |
| `swiftui` | Views、State、Navigation、Animation |
| `react-native` | 组件、导航、列表 |
| `flutter` | Widgets、State、布局、主题 |
| `shadcn` | shadcn/ui 组件、主题、表单、模式 |
| `jetpack-compose` | Composables、Modifiers、状态提升、重组 |

---

## 示例工作流程

**用户请求：**"为专业护肤服务制作一个落地页"

### 第一步：分析需求
- 产品类型：美妆/水疗服务
- 风格关键词：优雅、专业、柔和
- 行业：美妆/健康
- 技术栈：html-tailwind（默认）

### 第二步：生成设计系统（必须执行）

```bash
python3 skills/ui-ux-pro-max/scripts/search.py "beauty spa wellness service elegant" --design-system -p "Serenity Spa"
```

**输出：** 包含模式、风格、颜色、排版、视觉效果和反模式的完整设计系统。

### 第三步：通过详细搜索补充（按需）

```bash
# 获取动画和无障碍的 UX 指南
python3 skills/ui-ux-pro-max/scripts/search.py "animation accessibility" --domain ux

# 如需其他排版选项
python3 skills/ui-ux-pro-max/scripts/search.py "elegant luxury serif" --domain typography
```

### 第四步：技术栈指南

```bash
python3 skills/ui-ux-pro-max/scripts/search.py "layout responsive form" --stack html-tailwind
```

**然后：** 综合设计系统与详细搜索结果，实现设计方案。

---

## 输出格式

`--design-system` 标志支持两种输出格式：

```bash
# ASCII 方框（默认）- 最适合终端显示
python3 skills/ui-ux-pro-max/scripts/search.py "fintech crypto" --design-system

# Markdown - 最适合文档输出
python3 skills/ui-ux-pro-max/scripts/search.py "fintech crypto" --design-system -f markdown
```

---

## 获得更好结果的技巧

1. **使用具体关键词** — "healthcare SaaS dashboard"优于"app"
2. **多次搜索** — 不同关键词会揭示不同的设计洞见
3. **组合多个领域** — 风格 + 排版 + 颜色 = 完整设计系统
4. **始终检查 UX** — 搜索"animation"、"z-index"、"accessibility"以发现常见问题
5. **使用技术栈标志** — 获取特定技术栈的实现最佳实践
6. **持续迭代** — 若第一次搜索不匹配，尝试不同的关键词

---

## 专业 UI 通用规范

以下是容易被忽视但会使 UI 显得不专业的常见问题：

### 图标与视觉元素

| 规范 | 应该 | 不应该 |
|------|------|--------|
| **不使用表情符号图标** | 使用 SVG 图标（Heroicons、Lucide、Simple Icons） | 使用 🎨 🚀 ⚙️ 等表情符号作为 UI 图标 |
| **稳定的悬停状态** | 悬停时使用颜色/透明度过渡 | 使用会导致布局偏移的缩放变换 |
| **正确的品牌 Logo** | 从 Simple Icons 获取官方 SVG | 猜测或使用错误的 Logo 路径 |
| **统一的图标尺寸** | 使用固定 viewBox（24x24）配合 w-6 h-6 | 随意混用不同尺寸的图标 |

### 交互与光标

| 规范 | 应该 | 不应该 |
|------|------|--------|
| **手型光标** | 为所有可点击/可悬停的卡片添加 `cursor-pointer` | 在交互元素上保留默认光标 |
| **悬停反馈** | 提供视觉反馈（颜色、阴影、边框） | 没有任何交互提示 |
| **平滑过渡** | 使用 `transition-colors duration-200` | 瞬间状态切换或过渡过慢（>500ms） |

### 亮色/深色模式对比度

| 规范 | 应该 | 不应该 |
|------|------|--------|
| **亮色模式玻璃卡片** | 使用 `bg-white/80` 或更高透明度 | 使用 `bg-white/10`（过于透明） |
| **亮色模式文字对比** | 使用 `#0F172A`（slate-900）作为正文色 | 使用 `#94A3B8`（slate-400）作为正文色 |
| **辅助文字亮色模式** | 至少使用 `#475569`（slate-600） | 使用 gray-400 或更浅的颜色 |
| **边框可见性** | 亮色模式使用 `border-gray-200` | 使用 `border-white/10`（几乎不可见） |

### 布局与间距

| 规范 | 应该 | 不应该 |
|------|------|--------|
| **悬浮导航栏** | 添加 `top-4 left-4 right-4` 间距 | 将导航栏固定到 `top-0 left-0 right-0` |
| **内容内边距** | 考虑固定导航栏的高度 | 让内容被固定元素遮挡 |
| **统一最大宽度** | 使用相同的 `max-w-6xl` 或 `max-w-7xl` | 混用不同的容器宽度 |

---

## 交付前检查清单

交付 UI 代码前，请核查以下项目：

### 视觉质量
- [ ] 未使用表情符号作为图标（使用 SVG 代替）
- [ ] 所有图标来自统一图标集（Heroicons/Lucide）
- [ ] 品牌 Logo 正确（已从 Simple Icons 核实）
- [ ] 悬停状态不导致布局偏移
- [ ] 直接使用主题色（bg-primary），不使用 var() 包装

### 交互
- [ ] 所有可点击元素都有 `cursor-pointer`
- [ ] 悬停状态提供清晰的视觉反馈
- [ ] 过渡动画流畅（150-300ms）
- [ ] 键盘导航的焦点状态可见

### 亮色/深色模式
- [ ] 亮色模式文字对比度足够（最低 4.5:1）
- [ ] 玻璃/透明元素在亮色模式下可见
- [ ] 两种模式下边框均可见
- [ ] 交付前测试两种模式

### 布局
- [ ] 悬浮元素与边缘保持适当间距
- [ ] 内容不被固定导航栏遮挡
- [ ] 在 375px、768px、1024px、1440px 下响应式正常
- [ ] 移动端无横向滚动

### 无障碍
- [ ] 所有图片有 alt 文本
- [ ] 表单输入有对应标签
- [ ] 颜色不是唯一的信息传达方式
- [ ] 遵守 `prefers-reduced-motion` 设置
