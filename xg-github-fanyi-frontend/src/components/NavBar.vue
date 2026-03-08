<template>
  <nav class="navbar">
    <div class="navbar-inner">
      <RouterLink to="/dashboard" class="navbar-logo">
        <svg width="28" height="28" viewBox="0 0 28 28" fill="none">
          <rect width="28" height="28" rx="7" fill="#C8102E"/>
          <path d="M8 14C8 10.686 10.686 8 14 8C17.314 8 20 10.686 20 14C20 17.314 17.314 20 14 20C10.686 20 8 17.314 8 14Z" fill="white" opacity="0.3"/>
          <path d="M14 9L15.5 12.5H19L16.25 14.5L17.25 18L14 16L10.75 18L11.75 14.5L9 12.5H12.5L14 9Z" fill="white"/>
        </svg>
        <span class="navbar-brand">GitHub Global</span>
      </RouterLink>

      <div class="navbar-links">
        <RouterLink to="/dashboard" class="nav-link" active-class="nav-link-active">
          <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <rect x="3" y="3" width="7" height="7" rx="1"/><rect x="14" y="3" width="7" height="7" rx="1"/>
            <rect x="3" y="14" width="7" height="7" rx="1"/><rect x="14" y="14" width="7" height="7" rx="1"/>
          </svg>
          仪表盘
        </RouterLink>
        <RouterLink to="/settings" class="nav-link" active-class="nav-link-active">
          <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <circle cx="12" cy="12" r="3"/><path d="M19.07 4.93A10 10 0 0 0 4.93 19.07M4.93 4.93a10 10 0 0 1 14.14 14.14"/>
          </svg>
          设置
        </RouterLink>
      </div>

      <div class="navbar-user">
        <div v-if="user" class="user-info">
          <img
            :src="user.avatarUrl"
            :alt="user.username"
            class="user-avatar"
          />
          <span class="user-name">{{ user.username }}</span>
        </div>
        <button class="btn-ghost" @click="handleLogout">
          <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4M16 17l5-5-5-5M21 12H9"/>
          </svg>
          退出
        </button>
      </div>
    </div>
  </nav>
</template>

<script setup lang="ts">
import { RouterLink, useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { storeToRefs } from 'pinia'

const authStore = useAuthStore()
const { user } = storeToRefs(authStore)
const router = useRouter()

async function handleLogout() {
  await authStore.logout()
  router.push('/')
}
</script>

<style scoped>
.navbar {
  position: sticky;
  top: 0;
  z-index: 100;
  background: rgba(15, 23, 42, 0.9);
  backdrop-filter: blur(12px);
  border-bottom: 1px solid var(--color-border);
}

.navbar-inner {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 24px;
  height: 60px;
  display: flex;
  align-items: center;
  gap: 32px;
}

.navbar-logo {
  display: flex;
  align-items: center;
  gap: 10px;
  text-decoration: none;
  flex-shrink: 0;
}

.navbar-brand {
  font-family: var(--font-heading);
  font-weight: 700;
  font-size: 18px;
  color: var(--color-text);
}

.navbar-links {
  display: flex;
  align-items: center;
  gap: 4px;
  flex: 1;
}

.nav-link {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 6px 12px;
  border-radius: var(--radius-md);
  font-size: 14px;
  font-weight: 500;
  color: var(--color-text-muted);
  text-decoration: none;
  transition: background var(--transition-fast), color var(--transition-fast);
  cursor: pointer;
}

.nav-link:hover {
  background: var(--color-bg-card);
  color: var(--color-text);
}

.nav-link-active {
  background: var(--color-primary-light);
  color: #F9A8B4;
}

.navbar-user {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-left: auto;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
}

.user-avatar {
  width: 30px;
  height: 30px;
  border-radius: 50%;
  border: 2px solid var(--color-border);
}

.user-name {
  font-size: 14px;
  font-weight: 500;
  color: var(--color-text-muted);
}

@media (max-width: 640px) {
  .user-name { display: none; }
  .navbar-inner { padding: 0 16px; }
}
</style>
