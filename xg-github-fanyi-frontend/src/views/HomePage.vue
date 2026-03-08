<template>
  <div class="home-page">
    <!-- Hero Section -->
    <header class="hero">
      <div class="hero-inner">
        <div class="logo-wrap">
          <svg width="48" height="48" viewBox="0 0 48 48" fill="none">
            <rect width="48" height="48" rx="12" fill="#C8102E"/>
            <path d="M24 10L27.5 19H37L29.5 24.5L32 34L24 29L16 34L18.5 24.5L11 19H20.5L24 10Z" fill="white"/>
          </svg>
          <span class="logo-text">GitHub Global</span>
        </div>
        <h1 class="hero-title">让你的 GitHub 项目<br /><span class="text-red">走向全球</span></h1>
        <p class="hero-desc">
          一站式 GitHub 仓库多语言翻译平台。零配置，一键翻译，<br class="pc-only"/>
          自动将 Markdown 文档翻译成 20+ 种语言，扩大国际影响力。
        </p>
        <div class="hero-actions">
          <button class="btn-primary btn-large" @click="handleLogin" :disabled="loginLoading">
            <span v-if="loginLoading" class="spinner"></span>
            <svg v-else width="20" height="20" viewBox="0 0 24 24" fill="currentColor">
              <path d="M12 0C5.374 0 0 5.373 0 12c0 5.302 3.438 9.8 8.207 11.387.599.111.793-.261.793-.577v-2.234c-3.338.726-4.033-1.416-4.033-1.416-.546-1.387-1.333-1.756-1.333-1.756-1.089-.745.083-.729.083-.729 1.205.084 1.839 1.237 1.839 1.237 1.07 1.834 2.807 1.304 3.492.997.107-.775.418-1.305.762-1.604-2.665-.305-5.467-1.334-5.467-5.931 0-1.311.469-2.381 1.236-3.221-.124-.303-.535-1.524.117-3.176 0 0 1.008-.322 3.301 1.23A11.509 11.509 0 0 1 12 5.803c1.02.005 2.047.138 3.006.404 2.291-1.552 3.297-1.23 3.297-1.23.653 1.653.242 2.874.118 3.176.77.84 1.235 1.911 1.235 3.221 0 4.609-2.807 5.624-5.479 5.921.43.372.823 1.102.823 2.222v3.293c0 .319.192.694.801.576C20.566 21.797 24 17.3 24 12c0-6.627-5.373-12-12-12z"/>
            </svg>
            使用 GitHub 账号登录
          </button>
          <a href="https://github.com" target="_blank" class="btn-secondary btn-large">
            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M18 13v6a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V8a2 2 0 0 1 2-2h6M15 3h6v6M10 14L21 3"/>
            </svg>
            查看示例
          </a>
        </div>
        <p v-if="errorMsg" class="error-tip">{{ errorMsg }}</p>
      </div>
    </header>

    <!-- Features Section -->
    <section class="features-section">
      <div class="features-inner">
        <h2 class="section-title">核心功能</h2>
        <div class="features-grid">
          <div class="feature-card" v-for="f in features" :key="f.title">
            <div class="feature-icon" v-html="f.icon"></div>
            <h3 class="feature-title">{{ f.title }}</h3>
            <p class="feature-desc">{{ f.desc }}</p>
          </div>
        </div>
      </div>
    </section>

    <!-- How it works -->
    <section class="steps-section">
      <div class="steps-inner">
        <h2 class="section-title">三步完成翻译</h2>
        <div class="steps">
          <div class="step" v-for="(s, i) in steps" :key="s.title">
            <div class="step-num">{{ i + 1 }}</div>
            <h3 class="step-title">{{ s.title }}</h3>
            <p class="step-desc">{{ s.desc }}</p>
          </div>
        </div>
      </div>
    </section>

    <!-- Footer -->
    <footer class="footer">
      <div class="footer-inner">
        <span>© 2026 GitHub Global · 零配置多语言翻译平台</span>
      </div>
    </footer>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { authApi } from '@/api'

const loginLoading = ref(false)
const errorMsg = ref('')

async function handleLogin() {
  loginLoading.value = true
  errorMsg.value = ''
  try {
    const res = await authApi.getLoginUrl()
    if (res.code === 200 && res.data.redirectUrl) {
      window.location.href = res.data.redirectUrl
    } else {
      errorMsg.value = res.message || '获取登录链接失败'
    }
  } catch {
    errorMsg.value = '网络错误，请稍后重试'
  } finally {
    loginLoading.value = false
  }
}

const features = [
  {
    title: '即开即用',
    desc: '无需配置 GitHub Actions，无需本地环境，直接在网页上操作，几分钟完成翻译。',
    icon: `<svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="#C8102E" stroke-width="2"><path d="M13 2L3 14h9l-1 8 10-12h-9l1-8z"/></svg>`
  },
  {
    title: '多模型支持',
    desc: '通过 OpenRouter 统一接入 GPT-4o、Claude 3.5、Gemini Flash 等多种 AI 模型。',
    icon: `<svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="#C8102E" stroke-width="2"><circle cx="12" cy="12" r="10"/><path d="M12 8v4l3 3"/></svg>`
  },
  {
    title: '20+ 语言',
    desc: '支持英语、日语、韩语、法语、德语等 20 余种主流语言，覆盖全球主要用户群体。',
    icon: `<svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="#C8102E" stroke-width="2"><circle cx="12" cy="12" r="10"/><line x1="2" y1="12" x2="22" y2="12"/><path d="M12 2a15.3 15.3 0 0 1 4 10 15.3 15.3 0 0 1-4 10 15.3 15.3 0 0 1-4-10 15.3 15.3 0 0 1 4-10z"/></svg>`
  },
  {
    title: '增量翻译',
    desc: '自动检测 GitHub Commits 变更文件，只翻译发生变更的内容，节省时间和 API 费用。',
    icon: `<svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="#C8102E" stroke-width="2"><polyline points="22 12 18 12 15 21 9 3 6 12 2 12"/></svg>`
  },
  {
    title: '实时进度',
    desc: '通过 SSE 长连接实时推送翻译进度，文件级进度可见，让你随时掌握翻译状态。',
    icon: `<svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="#C8102E" stroke-width="2"><rect x="2" y="3" width="20" height="14" rx="2"/><line x1="8" y1="21" x2="16" y2="21"/><line x1="12" y1="17" x2="12" y2="21"/></svg>`
  },
  {
    title: '自动提交',
    desc: '翻译完成后自动将结果提交到你的 GitHub 仓库，自动更新 README 多语言切换链接。',
    icon: `<svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="#C8102E" stroke-width="2"><path d="M12 2L2 7l10 5 10-5-10-5zM2 17l10 5 10-5M2 12l10 5 10-5"/></svg>`
  }
]

const steps = [
  {
    title: '导入仓库',
    desc: '粘贴 GitHub 仓库 URL，平台自动读取仓库信息'
  },
  {
    title: '配置翻译',
    desc: '选择基准语言、目标语言和翻译范围'
  },
  {
    title: '一键翻译',
    desc: '点击开始翻译，实时查看进度，完成后自动提交到 GitHub'
  }
]
</script>

<style scoped>
.home-page {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

/* Hero */
.hero {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 80px 24px 60px;
  background: radial-gradient(ellipse at 60% 30%, rgba(200,16,46,0.08) 0%, transparent 60%);
}

.hero-inner {
  max-width: 680px;
  text-align: center;
}

.logo-wrap {
  display: inline-flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 32px;
}

.logo-text {
  font-family: var(--font-heading);
  font-size: 22px;
  font-weight: 700;
  color: var(--color-text);
}

.hero-title {
  font-family: var(--font-heading);
  font-size: 52px;
  font-weight: 700;
  line-height: 1.2;
  margin-bottom: 20px;
  color: var(--color-text);
}

.text-red { color: #C8102E; }

.hero-desc {
  font-size: 18px;
  color: var(--color-text-muted);
  line-height: 1.7;
  margin-bottom: 40px;
}

.hero-actions {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 16px;
  flex-wrap: wrap;
}

.btn-large {
  padding: 14px 28px;
  font-size: 16px;
  border-radius: var(--radius-lg);
}

.error-tip {
  margin-top: 16px;
  color: var(--color-error);
  font-size: 14px;
}

.pc-only { display: inline; }

/* Features */
.features-section,
.steps-section {
  padding: 80px 24px;
  border-top: 1px solid var(--color-border);
}

.features-inner,
.steps-inner {
  max-width: 1100px;
  margin: 0 auto;
}

.section-title {
  font-family: var(--font-heading);
  font-size: 32px;
  font-weight: 700;
  text-align: center;
  margin-bottom: 48px;
  color: var(--color-text);
}

.features-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 24px;
}

.feature-card {
  background: var(--color-bg-card);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-lg);
  padding: 28px;
  transition: border-color var(--transition-base), background var(--transition-base);
  cursor: default;
}

.feature-card:hover {
  border-color: rgba(200,16,46,0.4);
  background: var(--color-bg-card-hover);
}

.feature-icon {
  margin-bottom: 16px;
}

.feature-title {
  font-size: 16px;
  font-weight: 600;
  margin-bottom: 8px;
  color: var(--color-text);
}

.feature-desc {
  font-size: 14px;
  color: var(--color-text-muted);
  line-height: 1.6;
}

/* Steps */
.steps {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 24px;
  position: relative;
}

.step {
  background: var(--color-bg-card);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-lg);
  padding: 28px;
  text-align: center;
}

.step-num {
  width: 44px;
  height: 44px;
  border-radius: 50%;
  background: var(--color-primary-light);
  border: 2px solid rgba(200,16,46,0.4);
  color: #F9A8B4;
  font-family: var(--font-heading);
  font-size: 20px;
  font-weight: 700;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 16px;
}

.step-title {
  font-size: 16px;
  font-weight: 600;
  margin-bottom: 8px;
  color: var(--color-text);
}

.step-desc {
  font-size: 14px;
  color: var(--color-text-muted);
  line-height: 1.6;
}

/* Footer */
.footer {
  border-top: 1px solid var(--color-border);
  padding: 24px;
}

.footer-inner {
  max-width: 1200px;
  margin: 0 auto;
  text-align: center;
  color: var(--color-text-subtle);
  font-size: 14px;
}

@media (max-width: 768px) {
  .hero-title { font-size: 36px; }
  .hero-desc { font-size: 15px; }
  .features-grid, .steps { grid-template-columns: 1fr; }
  .pc-only { display: none; }
}
</style>
