<template>
  <div class="page-container">
    <NavBar />
    <main class="page-content" v-if="repo">
      <!-- Breadcrumb -->
      <div class="breadcrumb">
        <RouterLink to="/dashboard" class="bc-link">
          <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <rect x="3" y="3" width="7" height="7" rx="1"/><rect x="14" y="3" width="7" height="7" rx="1"/>
            <rect x="3" y="14" width="7" height="7" rx="1"/><rect x="14" y="14" width="7" height="7" rx="1"/>
          </svg>
          仪表盘
        </RouterLink>
        <span class="bc-sep">›</span>
        <span class="bc-current">{{ repo.repoFullName }}</span>
      </div>

      <!-- Repo Header -->
      <div class="repo-header card">
        <div class="repo-header-left">
          <div class="repo-icon-lg">
            <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M12 0C5.374 0 0 5.373 0 12c0 5.302 3.438 9.8 8.207 11.387.599.111.793-.261.793-.577v-2.234c-3.338.726-4.033-1.416-4.033-1.416-.546-1.387-1.333-1.756-1.333-1.756-1.089-.745.083-.729.083-.729 1.205.084 1.839 1.237 1.839 1.237 1.07 1.834 2.807 1.304 3.492.997.107-.775.418-1.305.762-1.604-2.665-.305-5.467-1.334-5.467-5.931 0-1.311.469-2.381 1.236-3.221-.124-.303-.535-1.524.117-3.176 0 0 1.008-.322 3.301 1.23A11.509 11.509 0 0 1 12 5.803c1.02.005 2.047.138 3.006.404 2.291-1.552 3.297-1.23 3.297-1.23.653 1.653.242 2.874.118 3.176.77.84 1.235 1.911 1.235 3.221 0 4.609-2.807 5.624-5.479 5.921.43.372.823 1.102.823 2.222v3.293c0 .319.192.694.801.576C20.566 21.797 24 17.3 24 12c0-6.627-5.373-12-12-12z"/>
            </svg>
          </div>
          <div>
            <h1 class="repo-full-name">{{ repo.repoFullName }}</h1>
            <p class="repo-desc">{{ repo.description || '暂无描述' }}</p>
            <a :href="repo.repoUrl" target="_blank" class="repo-url-link">
              {{ repo.repoUrl }}
              <svg width="12" height="12" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M18 13v6a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V8a2 2 0 0 1 2-2h6M15 3h6v6M10 14L21 3"/>
              </svg>
            </a>
          </div>
        </div>
        <div class="repo-header-actions">
          <RouterLink :to="`/repo/${repo.id}/config`" class="btn-secondary">
            <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <circle cx="12" cy="12" r="3"/><path d="M19.07 4.93A10 10 0 0 0 4.93 19.07M4.93 4.93a10 10 0 0 1 14.14 14.14"/>
            </svg>
            翻译配置
          </RouterLink>
          <button class="btn-primary" @click="showStartModal = true" :disabled="!canTranslate">
            <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <polygon points="5 3 19 12 5 21 5 3"/>
            </svg>
            开始翻译
          </button>
        </div>
      </div>

      <!-- Config Summary -->
      <div class="config-summary">
        <div class="config-item">
          <span class="config-label">基准语言</span>
          <span class="config-value">{{ langName(repo.sourceLanguage) }}</span>
        </div>
        <div class="config-item">
          <span class="config-label">目标语言</span>
          <div class="config-value">
            <template v-if="repo.targetLanguages?.length">
              <span class="tag" v-for="l in repo.targetLanguages" :key="l">{{ l }}</span>
            </template>
            <span v-else class="badge badge-default">未配置</span>
          </div>
        </div>
        <div class="config-item">
          <span class="config-label">AI 模型</span>
          <span class="config-value code-text">{{ repo.aiModel || '默认模型' }}</span>
        </div>
        <div class="config-item">
          <span class="config-label">最近翻译</span>
          <span class="config-value">{{ repo.lastTranslateTime ? formatTime(repo.lastTranslateTime) : '尚未翻译' }}</span>
        </div>
      </div>

      <!-- Warning if not configured -->
      <div v-if="!canTranslate" class="alert alert-info" style="margin-bottom:24px">
        <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><circle cx="12" cy="12" r="10"/><line x1="12" y1="8" x2="12" y2="12"/><line x1="12" y1="16" x2="12.01" y2="16"/></svg>
        请先前往"翻译配置"页面设置至少一个目标语言，才能触发翻译。
      </div>

      <!-- Task History -->
      <div class="section-card">
        <div class="section-header">
          <h2 class="section-title">翻译历史</h2>
        </div>
        <div v-if="tasksLoading" class="loading-mini">
          <div class="spinner"></div> 加载中...
        </div>
        <div v-else-if="tasks.length === 0" class="empty-mini">
          暂无翻译记录
        </div>
        <table v-else class="table">
          <thead>
            <tr>
              <th>任务 ID</th>
              <th>类型</th>
              <th>状态</th>
              <th>进度</th>
              <th>开始时间</th>
              <th>完成时间</th>
              <th>操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="task in tasks" :key="task.id">
              <td class="code-text">#{{ task.id }}</td>
              <td>
                <span class="badge" :class="task.taskType === 0 ? 'badge-info' : 'badge-default'">
                  {{ task.taskType === 0 ? '全量' : '增量' }}
                </span>
              </td>
              <td>
                <span class="badge" :class="statusClass(task.status)">{{ statusText(task.status) }}</span>
              </td>
              <td>
                <div class="progress-mini">
                  <div class="progress-bar-wrap" style="width:100px">
                    <div class="progress-bar-fill" :style="{width: progressPct(task) + '%'}"></div>
                  </div>
                  <span class="progress-text">{{ task.translatedFiles }}/{{ task.totalFiles }}</span>
                </div>
              </td>
              <td class="text-muted">{{ formatTime(task.startedAt) }}</td>
              <td class="text-muted">{{ task.finishedAt ? formatTime(task.finishedAt) : '-' }}</td>
              <td>
                <RouterLink :to="`/task/${task.id}`" class="btn-ghost" style="font-size:13px;padding:4px 10px">
                  详情
                </RouterLink>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </main>

    <!-- Loading page -->
    <div v-else-if="pageLoading" class="loading-center">
      <div class="spinner-large"></div>
      <p>加载仓库信息...</p>
    </div>

    <!-- Start Task Modal -->
    <div v-if="showStartModal" class="modal-overlay" @click.self="showStartModal = false">
      <div class="modal-card">
        <div class="modal-header">
          <h3>触发翻译任务</h3>
          <button class="btn-ghost icon-btn" @click="showStartModal = false">
            <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <line x1="18" y1="6" x2="6" y2="18"/><line x1="6" y1="6" x2="18" y2="18"/>
            </svg>
          </button>
        </div>
        <div class="modal-body">
          <div class="task-type-options">
            <label class="type-option" :class="{active: taskType === 0}" @click="taskType = 0">
              <div class="type-radio"><div v-if="taskType === 0" class="type-radio-dot"></div></div>
              <div>
                <div class="type-name">全量翻译</div>
                <div class="type-desc">翻译仓库中所有 Markdown 文件（适合首次翻译）</div>
              </div>
            </label>
            <label class="type-option" :class="{active: taskType === 1}" @click="taskType = 1">
              <div class="type-radio"><div v-if="taskType === 1" class="type-radio-dot"></div></div>
              <div>
                <div class="type-name">增量翻译</div>
                <div class="type-desc">只翻译自上次翻译以来有变更的文件（节省费用）</div>
              </div>
            </label>
          </div>
          <div v-if="startError" class="alert alert-error" style="margin-top:12px">
            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><circle cx="12" cy="12" r="10"/><line x1="12" y1="8" x2="12" y2="12"/><line x1="12" y1="16" x2="12.01" y2="16"/></svg>
            {{ startError }}
          </div>
        </div>
        <div class="modal-footer">
          <button class="btn-secondary" @click="showStartModal = false">取消</button>
          <button class="btn-primary" @click="handleStartTask" :disabled="startLoading">
            <span v-if="startLoading" class="spinner"></span>
            开始翻译
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { RouterLink, useRoute, useRouter } from 'vue-router'
import NavBar from '@/components/NavBar.vue'
import { repoApi, taskApi, type RepoVO, type TaskVO } from '@/api'
import { useAuthStore } from '@/stores/auth'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()
const repoId = Number(route.params.id)

const repo = ref<RepoVO | null>(null)
const pageLoading = ref(true)
const tasks = ref<TaskVO[]>([])
const tasksLoading = ref(false)
const showStartModal = ref(false)
const taskType = ref<0 | 1>(0)
const startLoading = ref(false)
const startError = ref('')

const canTranslate = computed(() => (repo.value?.targetLanguages?.length ?? 0) > 0)

const LANG_MAP: Record<string, string> = {
  'en': '英语', 'zh-CN': '简体中文', 'zh-TW': '繁体中文', 'ja': '日语', 'ko': '韩语',
  'es': '西班牙语', 'fr': '法语', 'de': '德语', 'pt': '葡萄牙语', 'ru': '俄语',
  'ar': '阿拉伯语', 'hi': '印地语', 'it': '意大利语', 'nl': '荷兰语', 'pl': '波兰语',
  'tr': '土耳其语', 'vi': '越南语', 'th': '泰语', 'id': '印尼语', 'ms': '马来语'
}

function langName(code: string) {
  return LANG_MAP[code] ? `${code} · ${LANG_MAP[code]}` : code
}

onMounted(async () => {
  await authStore.fetchMe()
  await loadRepo()
  await loadTasks()
})

async function loadRepo() {
  pageLoading.value = true
  try {
    const res = await repoApi.getDetail(repoId)
    if (res.code === 200) repo.value = res.data
  } finally {
    pageLoading.value = false
  }
}

async function loadTasks() {
  tasksLoading.value = true
  try {
    const res = await taskApi.getList(repoId)
    if (res.code === 200) tasks.value = res.data.list
  } finally {
    tasksLoading.value = false
  }
}

async function handleStartTask() {
  startLoading.value = true
  startError.value = ''
  try {
    const res = await taskApi.startTask(repoId, taskType.value)
    if (res.code === 200) {
      showStartModal.value = false
      router.push(`/task/${res.data.taskId}`)
    } else {
      startError.value = res.message
    }
  } catch (e: unknown) {
    const err = e as { message?: string }
    startError.value = err?.message || '启动失败'
  } finally {
    startLoading.value = false
  }
}

function statusText(s: number) {
  return ['待执行', '执行中', '已完成', '失败'][s] ?? '未知'
}

function statusClass(s: number) {
  return ['badge-default', 'badge-info', 'badge-success', 'badge-error'][s] ?? 'badge-default'
}

function progressPct(task: TaskVO) {
  if (!task.totalFiles) return 0
  return Math.round((task.translatedFiles / task.totalFiles) * 100)
}

function formatTime(iso: string) {
  if (!iso) return '-'
  const d = new Date(iso)
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')} ${String(d.getHours()).padStart(2, '0')}:${String(d.getMinutes()).padStart(2, '0')}`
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
  display: flex;
  align-items: center;
  gap: 5px;
  color: var(--color-text-muted);
  text-decoration: none;
  transition: color var(--transition-fast);
}
.bc-link:hover { color: var(--color-text); }

.bc-sep { color: var(--color-text-subtle); }
.bc-current { color: var(--color-text); font-weight: 500; }

.repo-header {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 24px;
  flex-wrap: wrap;
}

.repo-header-left {
  display: flex;
  align-items: flex-start;
  gap: 16px;
  flex: 1;
}

.repo-icon-lg {
  width: 52px;
  height: 52px;
  border-radius: var(--radius-md);
  background: var(--color-primary-light);
  border: 1px solid rgba(200,16,46,0.3);
  color: #F9A8B4;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.repo-full-name {
  font-size: 22px;
  font-weight: 700;
  color: var(--color-text);
  margin-bottom: 4px;
}

.repo-desc {
  font-size: 14px;
  color: var(--color-text-muted);
  margin-bottom: 6px;
}

.repo-url-link {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  color: var(--color-text-subtle);
  text-decoration: none;
  transition: color var(--transition-fast);
}
.repo-url-link:hover { color: var(--color-primary); }

.repo-header-actions {
  display: flex;
  gap: 12px;
  align-items: flex-start;
  flex-shrink: 0;
}

/* Config summary */
.config-summary {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
  margin-bottom: 24px;
}

.config-item {
  background: var(--color-bg-card);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-md);
  padding: 16px;
}

.config-label {
  display: block;
  font-size: 12px;
  color: var(--color-text-muted);
  margin-bottom: 6px;
  font-weight: 500;
  text-transform: uppercase;
  letter-spacing: 0.05em;
}

.config-value {
  font-size: 14px;
  color: var(--color-text);
  font-weight: 500;
  display: flex;
  flex-wrap: wrap;
  gap: 4px;
}

.code-text {
  font-family: 'Courier New', monospace;
  font-size: 12px;
  color: #93C5FD;
}

/* Section */
.section-card {
  background: var(--color-bg-card);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-lg);
  overflow: hidden;
}

.section-header {
  padding: 18px 24px;
  border-bottom: 1px solid var(--color-border);
}

.section-title {
  font-size: 16px;
  font-weight: 600;
}

.loading-mini {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 32px 24px;
  color: var(--color-text-muted);
  font-size: 14px;
}

.empty-mini {
  padding: 40px 24px;
  text-align: center;
  color: var(--color-text-muted);
  font-size: 14px;
}

.text-muted { color: var(--color-text-muted); font-size: 13px; }

.progress-mini {
  display: flex;
  align-items: center;
  gap: 8px;
}

.progress-text {
  font-size: 12px;
  color: var(--color-text-muted);
  white-space: nowrap;
}

/* Start Modal */
.modal-overlay {
  position: fixed;
  inset: 0;
  background: rgba(0,0,0,0.6);
  z-index: 200;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 24px;
}

.modal-card {
  background: var(--color-bg-card);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-xl);
  width: 100%;
  max-width: 480px;
}

.modal-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 20px 24px;
  border-bottom: 1px solid var(--color-border);
}
.modal-header h3 { font-size: 16px; font-weight: 600; }
.modal-body { padding: 24px; }
.modal-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  padding: 16px 24px;
  border-top: 1px solid var(--color-border);
}

.task-type-options {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.type-option {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  padding: 16px;
  border: 1px solid var(--color-border);
  border-radius: var(--radius-md);
  cursor: pointer;
  transition: border-color var(--transition-fast), background var(--transition-fast);
}

.type-option.active {
  border-color: var(--color-primary);
  background: var(--color-primary-light);
}

.type-radio {
  width: 18px;
  height: 18px;
  border-radius: 50%;
  border: 2px solid var(--color-border);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  margin-top: 2px;
  transition: border-color var(--transition-fast);
}

.type-option.active .type-radio {
  border-color: var(--color-primary);
}

.type-radio-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: var(--color-primary);
}

.type-name {
  font-size: 15px;
  font-weight: 600;
  color: var(--color-text);
  margin-bottom: 4px;
}

.type-desc {
  font-size: 13px;
  color: var(--color-text-muted);
}

.icon-btn { padding: 6px; border-radius: var(--radius-sm); }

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

@media (max-width: 768px) {
  .config-summary { grid-template-columns: repeat(2, 1fr); }
  .repo-header { flex-direction: column; }
  .repo-header-actions { width: 100%; }
}
</style>
