<template>
  <div class="page-container">
    <NavBar />
    <main class="page-content">
      <!-- Header -->
      <div class="page-header">
        <div>
          <h1 class="page-title">仪表盘</h1>
          <p class="page-subtitle">管理你的 GitHub 仓库翻译任务</p>
        </div>
        <button class="btn-primary" @click="showImport = true">
          <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5">
            <line x1="12" y1="5" x2="12" y2="19"/><line x1="5" y1="12" x2="19" y2="12"/>
          </svg>
          导入仓库
        </button>
      </div>

      <!-- Import Modal -->
      <div v-if="showImport" class="modal-overlay" @click.self="showImport = false">
        <div class="modal-card">
          <div class="modal-header">
            <h3>导入 GitHub 仓库</h3>
            <button class="btn-ghost icon-btn" @click="showImport = false">
              <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <line x1="18" y1="6" x2="6" y2="18"/><line x1="6" y1="6" x2="18" y2="18"/>
              </svg>
            </button>
          </div>
          <div class="modal-body">
            <label class="form-label">仓库地址</label>
            <input
              v-model="importUrl"
              class="input-field"
              placeholder="https://github.com/owner/repo-name"
              @keydown.enter="handleImport"
            />
            <p class="form-hint">输入完整的 GitHub 仓库 URL</p>
            <div v-if="importError" class="alert alert-error" style="margin-top:12px">
              <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><circle cx="12" cy="12" r="10"/><line x1="12" y1="8" x2="12" y2="12"/><line x1="12" y1="16" x2="12.01" y2="16"/></svg>
              {{ importError }}
            </div>
          </div>
          <div class="modal-footer">
            <button class="btn-secondary" @click="showImport = false">取消</button>
            <button class="btn-primary" @click="handleImport" :disabled="importLoading || !importUrl">
              <span v-if="importLoading" class="spinner"></span>
              导入
            </button>
          </div>
        </div>
      </div>

      <!-- Loading -->
      <div v-if="loading" class="loading-center">
        <div class="spinner-large"></div>
        <p>加载中...</p>
      </div>

      <!-- Empty State -->
      <div v-else-if="repos.length === 0" class="empty-state">
        <svg width="56" height="56" viewBox="0 0 24 24" fill="none" stroke="#334155" stroke-width="1.5">
          <path d="M3 9l9-7 9 7v11a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2z"/><polyline points="9 22 9 12 15 12 15 22"/>
        </svg>
        <h3>还没有导入仓库</h3>
        <p>点击"导入仓库"，粘贴 GitHub URL 开始翻译之旅</p>
        <button class="btn-primary" @click="showImport = true" style="margin-top:16px">
          <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5"><line x1="12" y1="5" x2="12" y2="19"/><line x1="5" y1="12" x2="19" y2="12"/></svg>
          导入第一个仓库
        </button>
      </div>

      <!-- Repo Grid -->
      <div v-else class="repo-grid">
        <div
          v-for="repo in repos"
          :key="repo.id"
          class="repo-card"
          @click="goToRepo(repo.id)"
          tabindex="0"
          @keydown.enter="goToRepo(repo.id)"
        >
          <div class="repo-card-header">
            <div class="repo-icon">
              <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M3 9l9-7 9 7v11a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2z"/><polyline points="9 22 9 12 15 12 15 22"/>
              </svg>
            </div>
            <div class="repo-meta">
              <h3 class="repo-name">{{ repo.repoFullName }}</h3>
              <p class="repo-desc">{{ repo.description || '暂无描述' }}</p>
            </div>
          </div>

          <div class="repo-langs" v-if="repo.targetLanguages?.length">
            <span class="tag" v-for="lang in repo.targetLanguages.slice(0,5)" :key="lang">{{ lang }}</span>
            <span v-if="repo.targetLanguages.length > 5" class="tag">+{{ repo.targetLanguages.length - 5 }}</span>
          </div>
          <div v-else class="repo-langs">
            <span class="badge badge-default">未配置语言</span>
          </div>

          <div class="repo-card-footer">
            <div class="repo-time" v-if="repo.lastTranslateTime">
              <svg width="13" height="13" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <circle cx="12" cy="12" r="10"/><polyline points="12 6 12 12 16 14"/>
              </svg>
              最近翻译：{{ formatTime(repo.lastTranslateTime) }}
            </div>
            <div class="repo-time" v-else style="color:var(--color-text-subtle)">尚未翻译</div>
            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" style="color:var(--color-text-subtle)">
              <polyline points="9 18 15 12 9 6"/>
            </svg>
          </div>
        </div>
      </div>

      <!-- Pagination -->
      <div v-if="total > pageSize" class="pagination">
        <button class="btn-secondary" :disabled="currentPage === 1" @click="changePage(currentPage - 1)">上一页</button>
        <span class="page-info">第 {{ currentPage }} 页 / 共 {{ Math.ceil(total / pageSize) }} 页</span>
        <button class="btn-secondary" :disabled="currentPage >= Math.ceil(total / pageSize)" @click="changePage(currentPage + 1)">下一页</button>
      </div>
    </main>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import NavBar from '@/components/NavBar.vue'
import { repoApi, type RepoVO } from '@/api'
import { useAuthStore } from '@/stores/auth'

const router = useRouter()
const authStore = useAuthStore()

const repos = ref<RepoVO[]>([])
const loading = ref(false)
const total = ref(0)
const currentPage = ref(1)
const pageSize = 10

const showImport = ref(false)
const importUrl = ref('')
const importLoading = ref(false)
const importError = ref('')

onMounted(async () => {
  await authStore.fetchMe()
  await loadRepos()
})

async function loadRepos() {
  loading.value = true
  try {
    const res = await repoApi.getList(currentPage.value, pageSize)
    if (res.code === 200) {
      repos.value = res.data.list
      total.value = res.data.total
    }
  } catch {
    // ignore
  } finally {
    loading.value = false
  }
}

async function handleImport() {
  if (!importUrl.value.trim()) return
  importLoading.value = true
  importError.value = ''
  try {
    const res = await repoApi.importRepo(importUrl.value.trim())
    if (res.code === 200) {
      showImport.value = false
      importUrl.value = ''
      await loadRepos()
    } else {
      importError.value = res.message || '导入失败'
    }
  } catch (e: unknown) {
    const err = e as { message?: string }
    importError.value = err?.message || '网络错误'
  } finally {
    importLoading.value = false
  }
}

function goToRepo(id: number) {
  router.push(`/repo/${id}`)
}

function changePage(page: number) {
  currentPage.value = page
  loadRepos()
}

function formatTime(iso: string) {
  const d = new Date(iso)
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`
}
</script>

<style scoped>
.page-header {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  margin-bottom: 32px;
  gap: 16px;
}

.page-title {
  font-size: 28px;
  font-weight: 700;
  color: var(--color-text);
  margin-bottom: 4px;
}

.page-subtitle {
  font-size: 14px;
  color: var(--color-text-muted);
}

/* Modal */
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

.modal-header h3 {
  font-size: 16px;
  font-weight: 600;
}

.modal-body {
  padding: 24px;
}

.modal-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  padding: 16px 24px;
  border-top: 1px solid var(--color-border);
}

.form-label {
  display: block;
  font-size: 13px;
  font-weight: 500;
  color: var(--color-text-muted);
  margin-bottom: 8px;
}

.form-hint {
  font-size: 12px;
  color: var(--color-text-subtle);
  margin-top: 6px;
}

.icon-btn {
  padding: 6px;
  border-radius: var(--radius-sm);
}

/* Loading */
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

/* Empty */
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 80px 24px;
  gap: 12px;
  text-align: center;
}

.empty-state h3 {
  font-size: 18px;
  font-weight: 600;
  color: var(--color-text);
}

.empty-state p {
  font-size: 14px;
  color: var(--color-text-muted);
}

/* Repo Grid */
.repo-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
  gap: 20px;
}

.repo-card {
  background: var(--color-bg-card);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-lg);
  padding: 20px;
  cursor: pointer;
  transition: border-color var(--transition-base), background var(--transition-base);
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.repo-card:hover {
  border-color: rgba(200,16,46,0.5);
  background: var(--color-bg-card-hover);
}

.repo-card-header {
  display: flex;
  align-items: flex-start;
  gap: 12px;
}

.repo-icon {
  width: 38px;
  height: 38px;
  border-radius: var(--radius-md);
  background: var(--color-primary-light);
  border: 1px solid rgba(200,16,46,0.3);
  color: #F9A8B4;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.repo-meta {
  flex: 1;
  min-width: 0;
}

.repo-name {
  font-size: 15px;
  font-weight: 600;
  color: var(--color-text);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.repo-desc {
  font-size: 12px;
  color: var(--color-text-muted);
  margin-top: 2px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.repo-langs {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
}

.repo-card-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding-top: 12px;
  border-top: 1px solid var(--color-border-light);
}

.repo-time {
  display: flex;
  align-items: center;
  gap: 5px;
  font-size: 12px;
  color: var(--color-text-muted);
}

/* Pagination */
.pagination {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 16px;
  margin-top: 32px;
}

.page-info {
  font-size: 14px;
  color: var(--color-text-muted);
}
</style>
