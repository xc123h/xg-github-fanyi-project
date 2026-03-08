<template>
  <div class="page-container">
    <NavBar />
    <main class="page-content">
      <!-- Breadcrumb -->
      <div class="breadcrumb">
        <RouterLink to="/dashboard" class="bc-link">仪表盘</RouterLink>
        <span class="bc-sep">›</span>
        <RouterLink :to="`/repo/${repoId}`" class="bc-link">{{ repoName }}</RouterLink>
        <span class="bc-sep">›</span>
        <span class="bc-current">翻译配置</span>
      </div>

      <h1 class="page-title">翻译配置</h1>

      <div v-if="loading" class="loading-center">
        <div class="spinner-large"></div>
        <p>加载配置...</p>
      </div>

      <div v-else class="config-layout">
        <!-- Left: Language Config -->
        <div class="config-main">

          <!-- Source Language -->
          <div class="card config-section">
            <h2 class="config-section-title">基准语言（原文语言）</h2>
            <p class="config-section-desc">仓库文档当前使用的语言</p>
            <div class="lang-select-grid">
              <div
                v-for="lang in LANGUAGES"
                :key="lang.code"
                class="lang-option"
                :class="{selected: form.sourceLanguage === lang.code}"
                @click="form.sourceLanguage = lang.code"
                tabindex="0"
                @keydown.enter="form.sourceLanguage = lang.code"
              >
                <span class="lang-code">{{ lang.code }}</span>
                <span class="lang-zh">{{ lang.zh }}</span>
              </div>
            </div>
          </div>

          <!-- Target Languages -->
          <div class="card config-section">
            <div class="section-row">
              <div>
                <h2 class="config-section-title">目标语言</h2>
                <p class="config-section-desc">选择要翻译成的语言（至少一个）</p>
              </div>
              <div class="section-row-actions">
                <button class="btn-ghost" @click="selectAll">全选</button>
                <button class="btn-ghost" @click="clearAll">清空</button>
              </div>
            </div>
            <div class="lang-select-grid">
              <div
                v-for="lang in LANGUAGES"
                :key="lang.code"
                class="lang-option"
                :class="{selected: form.targetLanguages.includes(lang.code), disabled: form.sourceLanguage === lang.code}"
                @click="toggleLang(lang.code)"
                tabindex="0"
                @keydown.enter="toggleLang(lang.code)"
              >
                <svg v-if="form.targetLanguages.includes(lang.code)" class="check-icon" width="12" height="12" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="3">
                  <polyline points="20 6 9 17 4 12"/>
                </svg>
                <span class="lang-code">{{ lang.code }}</span>
                <span class="lang-zh">{{ lang.zh }}</span>
              </div>
            </div>
          </div>

          <!-- AI Model -->
          <div class="card config-section">
            <h2 class="config-section-title">AI 模型</h2>
            <p class="config-section-desc">用于翻译的 AI 模型（不填则使用账户默认模型）</p>
            <div class="model-options">
              <div
                v-for="m in AI_MODELS"
                :key="m.id"
                class="model-option"
                :class="{selected: form.aiModel === m.id}"
                @click="form.aiModel = m.id"
                tabindex="0"
                @keydown.enter="form.aiModel = m.id"
              >
                <div class="model-radio"><div v-if="form.aiModel === m.id" class="model-radio-dot"></div></div>
                <div>
                  <div class="model-name">{{ m.name }}</div>
                  <div class="model-desc">{{ m.desc }}</div>
                </div>
              </div>
            </div>
          </div>

          <!-- Ignore Paths -->
          <div class="card config-section">
            <h2 class="config-section-title">忽略路径</h2>
            <p class="config-section-desc">不需要翻译的文件或目录，每行一条规则</p>
            <textarea
              v-model="ignoreText"
              class="input-field ignore-textarea"
              placeholder="node_modules/&#10;CHANGELOG.md&#10;docs/internal/"
            ></textarea>
          </div>

          <!-- Actions -->
          <div class="action-bar">
            <RouterLink :to="`/repo/${repoId}`" class="btn-secondary">取消</RouterLink>
            <button class="btn-primary" @click="handleSave" :disabled="saving || form.targetLanguages.length === 0">
              <span v-if="saving" class="spinner"></span>
              保存配置
            </button>
          </div>

          <div v-if="saveMsg" class="alert" :class="saveSuccess ? 'alert-success' : 'alert-error'" style="margin-top:12px">
            <svg v-if="saveSuccess" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <polyline points="20 6 9 17 4 12"/>
            </svg>
            <svg v-else width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <circle cx="12" cy="12" r="10"/><line x1="12" y1="8" x2="12" y2="12"/><line x1="12" y1="16" x2="12.01" y2="16"/>
            </svg>
            {{ saveMsg }}
          </div>
        </div>

        <!-- Right: File Tree -->
        <div class="config-side">
          <div class="card">
            <div class="side-header">
              <h3>仓库文件树</h3>
              <button class="btn-ghost" style="font-size:12px;padding:4px 8px" @click="loadFileTree">
                <svg width="13" height="13" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <polyline points="1 4 1 10 7 10"/><path d="M3.51 15a9 9 0 1 0 .49-3.51"/>
                </svg>
                刷新
              </button>
            </div>
            <div v-if="treeLoading" class="loading-mini">
              <div class="spinner"></div> 加载中...
            </div>
            <div v-else-if="fileTree.length === 0" class="empty-mini">
              暂无文件（点击刷新加载）
            </div>
            <div v-else class="file-tree">
              <div
                v-for="item in fileTree"
                :key="item.path"
                class="tree-item"
                :class="item.type"
              >
                <svg v-if="item.type === 'dir'" width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <path d="M22 19a2 2 0 0 1-2 2H4a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h5l2 3h9a2 2 0 0 1 2 2z"/>
                </svg>
                <svg v-else width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/><polyline points="14 2 14 8 20 8"/>
                </svg>
                <span>{{ item.path }}</span>
                <span v-if="item.type === 'file' && item.size" class="file-size">{{ formatSize(item.size) }}</span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </main>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { RouterLink, useRoute } from 'vue-router'
import NavBar from '@/components/NavBar.vue'
import { repoApi, type FileTreeItem } from '@/api'
import { useAuthStore } from '@/stores/auth'

const route = useRoute()
const authStore = useAuthStore()
const repoId = Number(route.params.id)
const repoName = ref('')

const LANGUAGES = [
  { code: 'en', zh: '英语' }, { code: 'zh-CN', zh: '简体中文' }, { code: 'zh-TW', zh: '繁体中文' },
  { code: 'ja', zh: '日语' }, { code: 'ko', zh: '韩语' }, { code: 'es', zh: '西班牙语' },
  { code: 'fr', zh: '法语' }, { code: 'de', zh: '德语' }, { code: 'pt', zh: '葡萄牙语' },
  { code: 'ru', zh: '俄语' }, { code: 'ar', zh: '阿拉伯语' }, { code: 'hi', zh: '印地语' },
  { code: 'it', zh: '意大利语' }, { code: 'nl', zh: '荷兰语' }, { code: 'pl', zh: '波兰语' },
  { code: 'tr', zh: '土耳其语' }, { code: 'vi', zh: '越南语' }, { code: 'th', zh: '泰语' },
  { code: 'id', zh: '印尼语' }, { code: 'ms', zh: '马来语' }
]

const AI_MODELS = [
  { id: 'openai/gpt-4o-mini', name: 'GPT-4o mini', desc: '默认推荐，性价比最高' },
  { id: 'openai/gpt-4o', name: 'GPT-4o', desc: '效果最佳，费用较高' },
  { id: 'anthropic/claude-3.5-sonnet', name: 'Claude 3.5 Sonnet', desc: 'Anthropic 旗舰模型' },
  { id: 'google/gemini-flash-1.5', name: 'Gemini Flash 1.5', desc: 'Google 快速模型' }
]

const loading = ref(true)
const saving = ref(false)
const saveMsg = ref('')
const saveSuccess = ref(false)
const treeLoading = ref(false)
const fileTree = ref<FileTreeItem[]>([])
const ignoreText = ref('')

const form = ref({
  sourceLanguage: 'zh-CN',
  targetLanguages: [] as string[],
  aiModel: 'openai/gpt-4o-mini'
})

onMounted(async () => {
  await authStore.fetchMe()
  await loadConfig()
})

async function loadConfig() {
  loading.value = true
  try {
    const res = await repoApi.getDetail(repoId)
    if (res.code === 200) {
      const d = res.data
      repoName.value = d.repoFullName
      form.value.sourceLanguage = d.sourceLanguage || 'zh-CN'
      form.value.targetLanguages = d.targetLanguages || []
      form.value.aiModel = d.aiModel || 'openai/gpt-4o-mini'
      ignoreText.value = (d.ignorePaths || []).join('\n')
    }
  } finally {
    loading.value = false
  }
}

async function loadFileTree() {
  treeLoading.value = true
  try {
    const res = await repoApi.getFileTree(repoId)
    if (res.code === 200) fileTree.value = res.data
  } finally {
    treeLoading.value = false
  }
}

async function handleSave() {
  if (form.value.targetLanguages.length === 0) return
  saving.value = true
  saveMsg.value = ''
  try {
    const ignorePaths = ignoreText.value.split('\n').map(s => s.trim()).filter(Boolean)
    const res = await repoApi.updateConfig(repoId, {
      sourceLanguage: form.value.sourceLanguage,
      targetLanguages: form.value.targetLanguages,
      aiModel: form.value.aiModel,
      ignorePaths
    })
    if (res.code === 200) {
      saveSuccess.value = true
      saveMsg.value = '配置已保存'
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

function toggleLang(code: string) {
  if (form.value.sourceLanguage === code) return
  const idx = form.value.targetLanguages.indexOf(code)
  if (idx >= 0) form.value.targetLanguages.splice(idx, 1)
  else form.value.targetLanguages.push(code)
}

function selectAll() {
  form.value.targetLanguages = LANGUAGES.map(l => l.code).filter(c => c !== form.value.sourceLanguage)
}

function clearAll() {
  form.value.targetLanguages = []
}

function formatSize(bytes: number) {
  if (bytes < 1024) return `${bytes}B`
  return `${(bytes / 1024).toFixed(1)}KB`
}
</script>

<style scoped>
.breadcrumb {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 24px;
  font-size: 13px;
  color: var(--color-text-muted);
}
.bc-link {
  color: var(--color-text-muted);
  text-decoration: none;
  transition: color var(--transition-fast);
}
.bc-link:hover { color: var(--color-text); }
.bc-sep { color: var(--color-text-subtle); }
.bc-current { color: var(--color-text); font-weight: 500; }

.page-title {
  font-size: 26px;
  font-weight: 700;
  margin-bottom: 28px;
}

.config-layout {
  display: grid;
  grid-template-columns: 1fr 280px;
  gap: 24px;
  align-items: start;
}

.config-main {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.config-section {
  padding: 24px;
}

.config-section-title {
  font-size: 16px;
  font-weight: 600;
  margin-bottom: 4px;
}

.config-section-desc {
  font-size: 13px;
  color: var(--color-text-muted);
  margin-bottom: 16px;
}

.section-row {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  margin-bottom: 16px;
}

.section-row-actions {
  display: flex;
  gap: 4px;
}

/* Language grid */
.lang-select-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(120px, 1fr));
  gap: 8px;
}

.lang-option {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 3px;
  padding: 10px 8px;
  border: 1px solid var(--color-border);
  border-radius: var(--radius-md);
  cursor: pointer;
  transition: border-color var(--transition-fast), background var(--transition-fast);
  position: relative;
  text-align: center;
}

.lang-option:hover:not(.disabled) {
  border-color: rgba(200,16,46,0.5);
  background: var(--color-primary-light);
}

.lang-option.selected {
  border-color: var(--color-primary);
  background: var(--color-primary-light);
}

.lang-option.disabled {
  opacity: 0.4;
  cursor: not-allowed;
}

.check-icon {
  position: absolute;
  top: 6px;
  right: 6px;
  color: var(--color-primary);
}

.lang-code {
  font-size: 12px;
  font-weight: 600;
  color: var(--color-text);
  font-family: monospace;
}

.lang-zh {
  font-size: 11px;
  color: var(--color-text-muted);
}

/* AI Models */
.model-options {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.model-option {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 14px 16px;
  border: 1px solid var(--color-border);
  border-radius: var(--radius-md);
  cursor: pointer;
  transition: border-color var(--transition-fast), background var(--transition-fast);
}

.model-option:hover {
  border-color: rgba(200,16,46,0.4);
}

.model-option.selected {
  border-color: var(--color-primary);
  background: var(--color-primary-light);
}

.model-radio {
  width: 18px;
  height: 18px;
  border-radius: 50%;
  border: 2px solid var(--color-border);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  transition: border-color var(--transition-fast);
}

.model-option.selected .model-radio {
  border-color: var(--color-primary);
}

.model-radio-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: var(--color-primary);
}

.model-name {
  font-size: 14px;
  font-weight: 600;
  color: var(--color-text);
  margin-bottom: 2px;
}

.model-desc {
  font-size: 12px;
  color: var(--color-text-muted);
}

/* Ignore textarea */
.ignore-textarea {
  height: 120px;
  resize: vertical;
  font-family: 'Courier New', monospace;
  font-size: 13px;
  line-height: 1.6;
}

/* Action bar */
.action-bar {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}

/* Side */
.config-side { position: sticky; top: 80px; }

.side-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16px;
}

.side-header h3 {
  font-size: 14px;
  font-weight: 600;
}

/* File tree */
.file-tree {
  max-height: 500px;
  overflow-y: auto;
}

.tree-item {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 6px 8px;
  border-radius: var(--radius-sm);
  font-size: 12px;
  transition: background var(--transition-fast);
}

.tree-item:hover {
  background: var(--color-bg-card-hover);
}

.tree-item.dir {
  color: var(--color-info);
  font-weight: 500;
}

.tree-item.file {
  color: var(--color-text-muted);
}

.file-size {
  margin-left: auto;
  font-size: 11px;
  color: var(--color-text-subtle);
}

.loading-mini {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 24px 0;
  color: var(--color-text-muted);
  font-size: 14px;
}

.empty-mini {
  padding: 24px 0;
  text-align: center;
  color: var(--color-text-subtle);
  font-size: 13px;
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

@media (max-width: 900px) {
  .config-layout { grid-template-columns: 1fr; }
  .config-side { position: static; }
}
</style>
