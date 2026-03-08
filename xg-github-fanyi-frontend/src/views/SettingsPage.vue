<template>
  <div class="page-container">
    <NavBar />
    <main class="page-content">
      <div class="page-header">
        <h1 class="page-title">账户设置</h1>
        <p class="page-subtitle">配置 OpenRouter API Key 和默认翻译模型</p>
      </div>

      <div v-if="loading" class="loading-center">
        <div class="spinner-large"></div>
        <p>加载用户信息...</p>
      </div>

      <div v-else class="settings-layout">
        <!-- User Info -->
        <div class="card settings-section">
          <h2 class="settings-title">账户信息</h2>
          <div class="user-profile" v-if="user">
            <img :src="user.avatarUrl" :alt="user.username" class="profile-avatar" />
            <div class="profile-info">
              <div class="profile-name">{{ user.username }}</div>
              <div class="profile-id">GitHub ID: {{ user.githubId }}</div>
              <div class="profile-time">注册时间：{{ formatTime(user.createTime) }}</div>
            </div>
          </div>
        </div>

        <!-- API Key Config -->
        <div class="card settings-section">
          <h2 class="settings-title">OpenRouter API Key</h2>
          <p class="settings-desc">
            配置你自己的 OpenRouter API Key，翻译时将优先使用你的 Key（避免消耗平台配额）。
            <a href="https://openrouter.ai/keys" target="_blank" class="link">获取 API Key</a>
          </p>

          <div class="field-group">
            <label class="form-label">API Key</label>
            <div class="input-wrap">
              <input
                v-model="form.openrouterApiKey"
                :type="showKey ? 'text' : 'password'"
                class="input-field"
                placeholder="sk-or-v1-xxxxxxxx"
              />
              <button class="toggle-btn" @click="showKey = !showKey" type="button">
                <svg v-if="showKey" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <path d="M17.94 17.94A10.07 10.07 0 0 1 12 20c-7 0-11-8-11-8a18.45 18.45 0 0 1 5.06-5.94M9.9 4.24A9.12 9.12 0 0 1 12 4c7 0 11 8 11 8a18.5 18.5 0 0 1-2.16 3.19m-6.72-1.07a3 3 0 1 1-4.24-4.24"/>
                  <line x1="1" y1="1" x2="23" y2="23"/>
                </svg>
                <svg v-else width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z"/><circle cx="12" cy="12" r="3"/>
                </svg>
              </button>
            </div>
            <p v-if="user?.openrouterApiKey" class="field-hint">
              当前：{{ user.openrouterApiKey }}（输入新值以覆盖）
            </p>
          </div>

          <div class="field-group">
            <label class="form-label">默认 AI 模型</label>
            <div class="model-select-grid">
              <div
                v-for="m in AI_MODELS"
                :key="m.id"
                class="model-card"
                :class="{selected: form.defaultModel === m.id}"
                @click="form.defaultModel = m.id"
                tabindex="0"
                @keydown.enter="form.defaultModel = m.id"
              >
                <div class="model-radio-sm"><div v-if="form.defaultModel === m.id" class="radio-dot"></div></div>
                <div class="model-info">
                  <div class="model-name">{{ m.name }}</div>
                  <div class="model-desc">{{ m.desc }}</div>
                </div>
              </div>
            </div>
          </div>

          <div class="settings-action">
            <button class="btn-primary" @click="handleSave" :disabled="saving">
              <span v-if="saving" class="spinner"></span>
              保存设置
            </button>
          </div>

          <div v-if="saveMsg" class="alert" :class="saveSuccess ? 'alert-success' : 'alert-error'" style="margin-top:16px">
            <svg v-if="saveSuccess" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <polyline points="20 6 9 17 4 12"/>
            </svg>
            <svg v-else width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <circle cx="12" cy="12" r="10"/>
            </svg>
            {{ saveMsg }}
          </div>
        </div>

        <!-- Tips -->
        <div class="card tips-card">
          <h3 class="tips-title">
            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <circle cx="12" cy="12" r="10"/><line x1="12" y1="8" x2="12" y2="12"/><line x1="12" y1="16" x2="12.01" y2="16"/>
            </svg>
            使用说明
          </h3>
          <ul class="tips-list">
            <li>不配置 API Key 时，平台将使用自带配额（可能有限制）</li>
            <li>配置自己的 Key 可无限制使用，费用由你的 OpenRouter 账户承担</li>
            <li>API Key 存储在服务端数据库中（加密），展示时会做脱敏处理</li>
            <li>推荐使用 GPT-4o mini，性价比最高适合批量翻译</li>
          </ul>
        </div>
      </div>
    </main>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import NavBar from '@/components/NavBar.vue'
import { authApi } from '@/api'
import { useAuthStore } from '@/stores/auth'
import { storeToRefs } from 'pinia'

const authStore = useAuthStore()
const { user } = storeToRefs(authStore)
const loading = ref(true)
const saving = ref(false)
const saveMsg = ref('')
const saveSuccess = ref(false)
const showKey = ref(false)

const form = ref({
  openrouterApiKey: '',
  defaultModel: 'openai/gpt-4o-mini'
})

const AI_MODELS = [
  { id: 'openai/gpt-4o-mini', name: 'GPT-4o mini', desc: '推荐，性价比最高' },
  { id: 'openai/gpt-4o', name: 'GPT-4o', desc: '效果最佳，费用较高' },
  { id: 'anthropic/claude-3.5-sonnet', name: 'Claude 3.5 Sonnet', desc: 'Anthropic 旗舰' },
  { id: 'google/gemini-flash-1.5', name: 'Gemini Flash 1.5', desc: 'Google 快速模型' }
]

onMounted(async () => {
  await authStore.fetchMe()
  if (user.value) {
    form.value.defaultModel = user.value.defaultModel || 'openai/gpt-4o-mini'
  }
  loading.value = false
})

async function handleSave() {
  saving.value = true
  saveMsg.value = ''
  try {
    const payload: { openrouterApiKey?: string; defaultModel?: string } = {
      defaultModel: form.value.defaultModel
    }
    if (form.value.openrouterApiKey.trim()) {
      payload.openrouterApiKey = form.value.openrouterApiKey.trim()
    }
    const res = await authApi.updateSettings(payload)
    if (res.code === 200) {
      saveSuccess.value = true
      saveMsg.value = '设置已保存'
      form.value.openrouterApiKey = ''
      await authStore.fetchMe()
    } else {
      saveSuccess.value = false
      saveMsg.value = res.message || '保存失败'
    }
  } catch (e: unknown) {
    saveSuccess.value = false
    const err = e as { message?: string }
    saveMsg.value = err?.message || '网络错误'
  } finally {
    saving.value = false
    setTimeout(() => { saveMsg.value = '' }, 3000)
  }
}

function formatTime(iso: string) {
  if (!iso) return '-'
  return new Date(iso).toLocaleDateString('zh-CN')
}
</script>

<style scoped>
.page-header {
  margin-bottom: 32px;
}

.page-title {
  font-size: 26px;
  font-weight: 700;
  margin-bottom: 6px;
}

.page-subtitle {
  font-size: 14px;
  color: var(--color-text-muted);
}

.settings-layout {
  display: flex;
  flex-direction: column;
  gap: 20px;
  max-width: 720px;
}

.settings-section {
  padding: 28px;
}

.settings-title {
  font-size: 16px;
  font-weight: 600;
  margin-bottom: 16px;
  padding-bottom: 12px;
  border-bottom: 1px solid var(--color-border);
}

.settings-desc {
  font-size: 14px;
  color: var(--color-text-muted);
  margin-bottom: 20px;
  line-height: 1.6;
}

.link {
  color: var(--color-primary);
  text-decoration: none;
  transition: opacity var(--transition-fast);
}
.link:hover { opacity: 0.8; }

/* User profile */
.user-profile {
  display: flex;
  align-items: center;
  gap: 16px;
}

.profile-avatar {
  width: 64px;
  height: 64px;
  border-radius: 50%;
  border: 2px solid var(--color-border);
}

.profile-name {
  font-size: 18px;
  font-weight: 600;
  margin-bottom: 4px;
}

.profile-id,
.profile-time {
  font-size: 13px;
  color: var(--color-text-muted);
}

/* Fields */
.field-group {
  margin-bottom: 20px;
}

.form-label {
  display: block;
  font-size: 13px;
  font-weight: 500;
  color: var(--color-text-muted);
  margin-bottom: 8px;
}

.input-wrap {
  position: relative;
}

.input-wrap .input-field {
  padding-right: 44px;
}

.toggle-btn {
  position: absolute;
  right: 12px;
  top: 50%;
  transform: translateY(-50%);
  background: none;
  border: none;
  color: var(--color-text-subtle);
  cursor: pointer;
  padding: 2px;
  transition: color var(--transition-fast);
}
.toggle-btn:hover { color: var(--color-text-muted); }

.field-hint {
  font-size: 12px;
  color: var(--color-text-subtle);
  margin-top: 6px;
  font-family: monospace;
}

/* Model select */
.model-select-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 10px;
}

.model-card {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 14px;
  border: 1px solid var(--color-border);
  border-radius: var(--radius-md);
  cursor: pointer;
  transition: border-color var(--transition-fast), background var(--transition-fast);
}

.model-card:hover {
  border-color: rgba(200,16,46,0.4);
}

.model-card.selected {
  border-color: var(--color-primary);
  background: var(--color-primary-light);
}

.model-radio-sm {
  width: 16px;
  height: 16px;
  border-radius: 50%;
  border: 2px solid var(--color-border);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  transition: border-color var(--transition-fast);
}

.model-card.selected .model-radio-sm { border-color: var(--color-primary); }

.radio-dot {
  width: 7px;
  height: 7px;
  border-radius: 50%;
  background: var(--color-primary);
}

.model-info { flex: 1; }

.model-name {
  font-size: 13px;
  font-weight: 600;
  color: var(--color-text);
  margin-bottom: 2px;
}

.model-desc {
  font-size: 11px;
  color: var(--color-text-muted);
}

/* Settings action */
.settings-action {
  display: flex;
  justify-content: flex-start;
  margin-top: 4px;
}

/* Tips */
.tips-card {
  padding: 20px 24px;
  background: rgba(56,189,248,0.05);
  border-color: rgba(56,189,248,0.2);
}

.tips-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  font-weight: 600;
  color: var(--color-info);
  margin-bottom: 12px;
}

.tips-list {
  list-style: none;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.tips-list li {
  font-size: 13px;
  color: var(--color-text-muted);
  padding-left: 16px;
  position: relative;
  line-height: 1.5;
}

.tips-list li::before {
  content: '•';
  position: absolute;
  left: 0;
  color: var(--color-info);
}

.loading-center {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12px;
  padding: 80px 0;
  color: var(--color-text-muted);
}

.spinner-large {
  width: 36px;
  height: 36px;
  border: 3px solid rgba(200,16,46,0.2);
  border-top-color: var(--color-primary);
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
}

@keyframes spin { to { transform: rotate(360deg); } }

@media (max-width: 640px) {
  .model-select-grid { grid-template-columns: 1fr; }
}
</style>
