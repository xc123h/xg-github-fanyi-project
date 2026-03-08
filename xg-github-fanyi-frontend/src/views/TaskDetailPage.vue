<template>
  <div class="page-container">
    <NavBar />
    <main class="page-content">
      <!-- Breadcrumb -->
      <div class="breadcrumb">
        <RouterLink to="/dashboard" class="bc-link">仪表盘</RouterLink>
        <span class="bc-sep">›</span>
        <RouterLink v-if="task" :to="`/repo/${task.repoId}`" class="bc-link">{{ task.repoFullName }}</RouterLink>
        <span class="bc-sep">›</span>
        <span class="bc-current">任务 #{{ taskId }}</span>
      </div>

      <div v-if="loading" class="loading-center">
        <div class="spinner-large"></div>
        <p>加载任务详情...</p>
      </div>

      <div v-else-if="task" class="task-layout">
        <!-- Task Summary -->
        <div class="task-summary card">
          <div class="task-title-row">
            <div>
              <h1 class="task-title">翻译任务 #{{ task.id }}</h1>
              <p class="task-repo">{{ task.repoFullName }}</p>
            </div>
            <div class="task-badges">
              <span class="badge" :class="task.taskType === 0 ? 'badge-info' : 'badge-default'">
                {{ task.taskType === 0 ? '全量翻译' : '增量翻译' }}
              </span>
              <span class="badge" :class="statusClass(task.status)">{{ statusText(task.status) }}</span>
            </div>
          </div>

          <!-- Progress Bar -->
          <div class="progress-section" v-if="task.status === 1 || task.status === 2">
            <div class="progress-info">
              <span>翻译进度</span>
              <span class="progress-pct">{{ progressPct }}%</span>
            </div>
            <div class="progress-bar-wrap" style="height:8px">
              <div class="progress-bar-fill" :style="{width: progressPct + '%', background: task.status === 2 ? 'var(--color-success)' : 'var(--color-primary)'}"></div>
            </div>
            <div class="progress-detail">
              已完成 {{ task.translatedFiles }} / {{ task.totalFiles }} 个文件
            </div>
          </div>

          <!-- Meta -->
          <div class="task-meta">
            <div class="meta-item">
              <span class="meta-label">目标语言</span>
              <div class="meta-value">
                <span class="tag" v-for="l in task.targetLanguages" :key="l">{{ l }}</span>
              </div>
            </div>
            <div class="meta-item">
              <span class="meta-label">开始时间</span>
              <span class="meta-value">{{ formatTime(task.startedAt) }}</span>
            </div>
            <div class="meta-item">
              <span class="meta-label">完成时间</span>
              <span class="meta-value">{{ task.finishedAt ? formatTime(task.finishedAt) : '-' }}</span>
            </div>
          </div>
        </div>

        <!-- SSE Progress Log -->
        <div class="card progress-log-card">
          <div class="log-header">
            <h2 class="log-title">
              <span class="dot-live" v-if="sseConnected"></span>
              实时进度
              <span class="badge badge-info" v-if="sseConnected" style="font-size:11px;margin-left:8px">实时</span>
            </h2>
            <button v-if="task.status === 0 || task.status === 1" class="btn-ghost" style="font-size:13px" @click="connectSSE">
              <svg width="13" height="13" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <polyline points="1 4 1 10 7 10"/><path d="M3.51 15a9 9 0 1 0 .49-3.51"/>
              </svg>
              重新连接
            </button>
          </div>

          <div class="log-wrap" ref="logWrap">
            <div v-if="logs.length === 0" class="log-empty">
              <span v-if="task.status === 0">任务队列中，等待执行...</span>
              <span v-else-if="task.status === 2">翻译已完成</span>
              <span v-else-if="task.status === 3">任务失败</span>
              <span v-else>等待进度推送...</span>
            </div>
            <div
              v-for="(log, idx) in logs"
              :key="idx"
              class="log-line"
              :class="`log-${log.step}`"
            >
              <span class="log-time">{{ log.time }}</span>
              <span class="log-icon">
                <svg v-if="log.step === 'done'" width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5"><polyline points="20 6 9 17 4 12"/></svg>
                <svg v-else-if="log.step === 'error'" width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5"><line x1="18" y1="6" x2="6" y2="18"/><line x1="6" y1="6" x2="18" y2="18"/></svg>
                <svg v-else-if="log.step === 'committing'" width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><polyline points="16 18 22 12 16 6"/><polyline points="8 6 2 12 8 18"/></svg>
                <svg v-else width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><polygon points="5 3 19 12 5 21 5 3"/></svg>
              </span>
              <span class="log-msg">{{ log.message }}</span>
              <span v-if="log.progress >= 0" class="log-pct">{{ log.progress }}%</span>
            </div>
          </div>
        </div>

        <!-- Error Message -->
        <div v-if="task.errorMessage" class="alert alert-error">
          <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><circle cx="12" cy="12" r="10"/><line x1="12" y1="8" x2="12" y2="12"/><line x1="12" y1="16" x2="12.01" y2="16"/></svg>
          {{ task.errorMessage }}
        </div>

        <!-- Done Actions -->
        <div v-if="task.status === 2" class="done-card card">
          <div class="done-icon">
            <svg width="28" height="28" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5"><polyline points="20 6 9 17 4 12"/></svg>
          </div>
          <div>
            <h3>翻译完成</h3>
            <p>已将翻译结果提交到 GitHub 仓库，共翻译 {{ task.translatedFiles }} 个文件</p>
          </div>
          <RouterLink :to="`/repo/${task.repoId}`" class="btn-primary">查看仓库</RouterLink>
        </div>
      </div>
    </main>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted, nextTick } from 'vue'
import { RouterLink, useRoute } from 'vue-router'
import NavBar from '@/components/NavBar.vue'
import { taskApi, type TaskVO } from '@/api'
import { useAuthStore } from '@/stores/auth'

const route = useRoute()
const authStore = useAuthStore()
const taskId = Number(route.params.id)

const task = ref<TaskVO | null>(null)
const loading = ref(true)
const sseConnected = ref(false)
const logWrap = ref<HTMLElement | null>(null)

interface LogEntry {
  step: string
  message: string
  time: string
  progress: number
}

const logs = ref<LogEntry[]>([])
let eventSource: EventSource | null = null
let pollTimer: ReturnType<typeof setInterval> | null = null

const progressPct = computed(() => {
  if (!task.value) return 0
  if (task.value.status === 2) return 100
  if (!task.value.totalFiles) return 0
  return Math.round((task.value.translatedFiles / task.value.totalFiles) * 100)
})

onMounted(async () => {
  await authStore.fetchMe()
  await loadTask()
  if (task.value && (task.value.status === 0 || task.value.status === 1)) {
    connectSSE()
  }
})

onUnmounted(() => {
  eventSource?.close()
  if (pollTimer) clearInterval(pollTimer)
})

async function loadTask() {
  loading.value = true
  try {
    const res = await taskApi.getDetail(taskId)
    if (res.code === 200) task.value = res.data
  } finally {
    loading.value = false
  }
}

function connectSSE() {
  if (eventSource) eventSource.close()
  const token = localStorage.getItem('satoken') || ''
  const url = `/task/${taskId}/progress`

  // EventSource doesn't support custom headers natively
  // We use a workaround by appending token as query param via URL
  // Note: actual implementation depends on backend support
  eventSource = new EventSource(`${url}?satoken=${encodeURIComponent(token)}`)
  sseConnected.value = true

  eventSource.onmessage = (e) => {
    try {
      const data = JSON.parse(e.data) as { step: string; message: string; progress: number }
      const entry: LogEntry = {
        step: data.step,
        message: data.message,
        time: new Date().toLocaleTimeString(),
        progress: data.progress
      }
      logs.value.push(entry)

      // Auto scroll
      nextTick(() => {
        if (logWrap.value) {
          logWrap.value.scrollTop = logWrap.value.scrollHeight
        }
      })

      if (data.step === 'done') {
        sseConnected.value = false
        eventSource?.close()
        loadTask()
      } else if (data.step === 'error') {
        // Update progress without closing
        loadTask()
      }
    } catch {
      // ignore parse error
    }
  }

  eventSource.onerror = () => {
    sseConnected.value = false
    eventSource?.close()
    // poll task status after SSE error
    if (!pollTimer) {
      pollTimer = setInterval(() => {
        loadTask().then(() => {
          if (task.value?.status === 2 || task.value?.status === 3) {
            if (pollTimer) clearInterval(pollTimer)
            pollTimer = null
          }
        })
      }, 3000)
    }
  }
}

function statusText(s: number) {
  return ['待执行', '执行中', '已完成', '失败'][s] ?? '未知'
}

function statusClass(s: number) {
  return ['badge-default', 'badge-info', 'badge-success', 'badge-error'][s] ?? 'badge-default'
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
  color: var(--color-text-muted);
  text-decoration: none;
  transition: color var(--transition-fast);
}
.bc-link:hover { color: var(--color-text); }
.bc-sep { color: var(--color-text-subtle); }
.bc-current { color: var(--color-text); font-weight: 500; }

.task-layout {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.task-summary {
  padding: 24px;
}

.task-title-row {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 20px;
  flex-wrap: wrap;
}

.task-title {
  font-size: 22px;
  font-weight: 700;
  margin-bottom: 4px;
}

.task-repo {
  font-size: 14px;
  color: var(--color-text-muted);
}

.task-badges {
  display: flex;
  gap: 8px;
  flex-shrink: 0;
}

/* Progress */
.progress-section {
  margin-bottom: 20px;
}

.progress-info {
  display: flex;
  justify-content: space-between;
  font-size: 13px;
  color: var(--color-text-muted);
  margin-bottom: 8px;
}

.progress-pct {
  font-weight: 600;
  color: var(--color-primary);
}

.progress-detail {
  margin-top: 6px;
  font-size: 12px;
  color: var(--color-text-subtle);
}

/* Meta */
.task-meta {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 16px;
  padding-top: 16px;
  border-top: 1px solid var(--color-border);
}

.meta-item {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.meta-label {
  font-size: 12px;
  color: var(--color-text-muted);
  text-transform: uppercase;
  letter-spacing: 0.05em;
}

.meta-value {
  font-size: 14px;
  color: var(--color-text);
  font-weight: 500;
  display: flex;
  flex-wrap: wrap;
  gap: 4px;
}

/* Log */
.progress-log-card {
  padding: 0;
  overflow: hidden;
}

.log-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px 20px;
  border-bottom: 1px solid var(--color-border);
}

.log-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 15px;
  font-weight: 600;
}

.dot-live {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: var(--color-success);
  animation: pulse 1.5s infinite;
}

@keyframes pulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.3; }
}

.log-wrap {
  max-height: 360px;
  overflow-y: auto;
  padding: 12px;
  font-family: 'Courier New', monospace;
  font-size: 12px;
}

.log-empty {
  padding: 32px;
  text-align: center;
  color: var(--color-text-subtle);
  font-family: var(--font-body);
}

.log-line {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  padding: 5px 8px;
  border-radius: var(--radius-sm);
  line-height: 1.5;
}

.log-line:hover { background: var(--color-bg-card-hover); }

.log-translating { color: var(--color-text-muted); }
.log-committing { color: var(--color-info); }
.log-done { color: var(--color-success); }
.log-error { color: var(--color-error); }

.log-time {
  color: var(--color-text-subtle);
  font-size: 11px;
  flex-shrink: 0;
  padding-top: 1px;
}

.log-icon {
  flex-shrink: 0;
  padding-top: 1px;
}

.log-msg { flex: 1; }

.log-pct {
  font-size: 11px;
  color: var(--color-text-subtle);
  flex-shrink: 0;
}

/* Done */
.done-card {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 20px 24px;
  flex-wrap: wrap;
}

.done-icon {
  width: 52px;
  height: 52px;
  border-radius: 50%;
  background: rgba(34,197,94,0.15);
  border: 2px solid rgba(34,197,94,0.4);
  color: var(--color-success);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.done-card h3 {
  font-size: 16px;
  font-weight: 600;
  margin-bottom: 4px;
}

.done-card p {
  font-size: 13px;
  color: var(--color-text-muted);
}

.done-card .btn-primary {
  margin-left: auto;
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
  .task-meta { grid-template-columns: 1fr; }
  .done-card { flex-direction: column; }
  .done-card .btn-primary { margin-left: 0; }
}
</style>
