<template>
  <el-container class="admin-layout">
    <el-aside width="220px" class="aside">
      <div class="brand">
        <img class="brand-logo" src="/logo-mark.png" alt="OCREATE" />
        <div>
          <div class="brand-name">OCREATE</div>
          <div class="brand-sub">管理端</div>
        </div>
      </div>
      <el-menu :default-active="$route.path" router class="menu">
        <el-menu-item index="/dashboard">数据看板</el-menu-item>
        <el-menu-item index="/users">用户管理</el-menu-item>
        <el-menu-item index="/orders">订单管理</el-menu-item>
      </el-menu>
      <div class="aside-footer">Spring Boot 3.2 · M0</div>
    </el-aside>

    <el-container>
      <el-header class="header">
        <div class="title">{{ $route.meta.title || '管理端' }}</div>
        <div class="right">
          <span class="user">{{ auth.user?.nickname || '管理员' }}</span>
          <el-button link type="primary" @click="logout">退出登录</el-button>
        </div>
      </el-header>
      <el-main class="main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

const auth = useAuthStore()
const router = useRouter()

function logout() {
  auth.logout()
  router.push('/login')
}
</script>

<style scoped>
.admin-layout {
  height: 100vh;
}

.aside {
  display: flex;
  flex-direction: column;
  border-right: 1px solid var(--line);
  background: rgba(10, 8, 24, 0.86);
  backdrop-filter: blur(14px);
  -webkit-backdrop-filter: blur(14px);
}

.brand {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 18px 20px;
  border-bottom: 1px solid var(--line);
}

.brand-logo {
  width: 34px;
  height: 34px;
  object-fit: contain;
}

.brand-name {
  color: var(--gold-2);
  font-family: var(--serif);
  font-size: 15px;
  font-weight: 600;
  letter-spacing: 0.08em;
}

.brand-sub {
  margin-top: 2px;
  color: var(--tx-4);
  font-size: 11px;
}

.menu {
  flex: 1;
  padding: 12px 8px;
  border-right: none;
  background: transparent;
  --el-menu-bg-color: transparent;
  --el-menu-text-color: var(--tx-2);
  --el-menu-hover-bg-color: var(--gold-soft);
  --el-menu-active-color: var(--gold-2);
  --el-menu-item-height: 40px;
}

.menu :deep(.el-menu-item) {
  margin-bottom: 4px;
  border-radius: var(--r-s);
}

.menu :deep(.el-menu-item:hover) {
  background: var(--gold-soft);
  color: var(--gold-2);
}

.menu :deep(.el-menu-item.is-active) {
  background: var(--gold-soft);
  color: var(--gold-2);
  box-shadow: inset 2px 0 0 var(--gold);
}

.aside-footer {
  padding: 14px 20px;
  border-top: 1px solid var(--line);
  color: var(--tx-4);
  font-family: var(--mono);
  font-size: 10px;
  letter-spacing: 0.08em;
}

.header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  border-bottom: 1px solid var(--line);
  background: rgba(10, 8, 24, 0.7);
  backdrop-filter: blur(14px);
  -webkit-backdrop-filter: blur(14px);
}

.title {
  color: var(--tx-1);
  font-family: var(--serif);
  font-size: 16px;
  font-weight: 600;
}

.right {
  display: flex;
  align-items: center;
  gap: 12px;
}

.user {
  color: var(--tx-3);
  font-size: 13px;
}

.main {
  padding: 20px;
  overflow-y: auto;
  background: transparent;
}

/* —— 窄屏：侧栏改为顶部横向导航，内容区占满宽度 —— */
@media (max-width: 900px) {
  .admin-layout {
    flex-direction: column;
    height: auto;
    min-height: 100vh;
  }

  .aside {
    flex-direction: row;
    align-items: center;
    flex-wrap: wrap;
    width: 100% !important;
    border-right: 0;
    border-bottom: 1px solid var(--line);
  }

  .brand {
    padding: 12px 16px;
    border-bottom: 0;
  }

  .menu {
    display: flex;
    flex: 1 1 100%;
    padding: 4px 8px 10px;
  }

  .menu :deep(.el-menu-item) {
    flex: 1;
    justify-content: center;
    margin-bottom: 0;
  }

  .aside-footer {
    display: none;
  }

  .header {
    height: 48px;
    padding: 0 16px;
  }

  .main {
    padding: 16px;
  }
}
</style>
