<template>
  <div class="callback-page">
    <div class="callback-card">
      <div v-if="status === 'loading'" class="status-wrap">
        <div class="spinner-large"></div>
        <h2>正在登录...</h2>
        <p>正在处理 GitHub 授权，请稍候</p>
      </div>
      <div v-else-if="status === 'success'" class="status-wrap">
        <div class="icon-success">
          <svg width="32" height="32" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5">
            <polyline points="20 6 9 17 4 12"/>
          </svg>
        </div>
        <h2>登录成功</h2>
        <p>正在跳转到仪表盘...</p>
      </div>
      <div v-else class="status-wrap">
        <div class="icon-error">
          <svg width="32" height="32" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5">
            <line x1="18" y1="6" x2="6" y2="18"/><line x1="6" y1="6" x2="18" y2="18"/>
          </svg>
        </div>
        <h2>登录失败</h2>
        <p>{{ errorMsg }}</p>
        <RouterLink to="/" class="btn-primary" style="margin-top:16px">返回首页</RouterLink>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { RouterLink, useRouter } from 'vue-router'

const router = useRouter()
const status = ref<'loading' | 'success' | 'error'>('loading')
const errorMsg = ref('')

onMounted(() => {
  const params = new URLSearchParams(location.search)
  const token = params.get('token')
  if (token) {
    localStorage.setItem('satoken', token)
    status.value = 'success'
    setTimeout(() => router.push('/dashboard'), 1200)
  } else {
    status.value = 'error'
    errorMsg.value = '未获取到授权 Token，请重试'
  }
})
</script>

<style scoped>
.callback-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 24px;
  background: radial-gradient(ellipse at center, rgba(200,16,46,0.06) 0%, transparent 60%);
}

.callback-card {
  background: var(--color-bg-card);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-xl);
  padding: 56px 48px;
  text-align: center;
  min-width: 320px;
}

.status-wrap {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12px;
}

.status-wrap h2 {
  font-size: 22px;
  font-weight: 700;
  color: var(--color-text);
}

.status-wrap p {
  font-size: 14px;
  color: var(--color-text-muted);
}

.spinner-large {
  width: 48px;
  height: 48px;
  border: 3px solid rgba(200,16,46,0.2);
  border-top-color: var(--color-primary);
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
  margin-bottom: 8px;
}

@keyframes spin { to { transform: rotate(360deg); } }

.icon-success {
  width: 56px;
  height: 56px;
  border-radius: 50%;
  background: rgba(34,197,94,0.15);
  border: 2px solid rgba(34,197,94,0.4);
  color: #22C55E;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 8px;
}

.icon-error {
  width: 56px;
  height: 56px;
  border-radius: 50%;
  background: rgba(239,68,68,0.15);
  border: 2px solid rgba(239,68,68,0.4);
  color: #EF4444;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 8px;
}
</style>
