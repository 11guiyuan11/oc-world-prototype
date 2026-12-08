<template>
  <el-container class="user-layout" :style="themeStyle">
    <el-header class="topbar">
      <div class="brand" @click="$router.push('/')">
        <span class="logo">OC</span>
        <span class="brand-text">
          <span class="name">OCREATE</span>
          <span class="tagline">OC 世界观创作平台</span>
        </span>
      </div>

      <nav class="nav">
        <router-link to="/" class="nav-link">项目首页</router-link>
        <router-link to="/pricing" class="nav-link">定价</router-link>
        <router-link to="/team" class="nav-link">团队</router-link>
        <router-link to="/account" class="nav-link">账户</router-link>
      </nav>

      <div class="right">
        <template v-if="auth.user">
          <span class="credit-badge">
            <span class="credit-dot" />
            点数 {{ creditBalance }}
          </span>
          <span class="user-chip">
            <span class="avatar">{{ (auth.user.nickname || 'OC').slice(0, 1) }}</span>
            <span class="nickname">{{ auth.user.nickname }}</span>
          </span>
          <el-button link class="logout" @click="logout">退出</el-button>
        </template>
        <template v-else>
          <router-link to="/login"><el-button link type="primary">登录</el-button></router-link>
          <router-link to="/register"><el-button type="primary" size="small">注册</el-button></router-link>
        </template>
      </div>
    </el-header>

    <el-container class="body">
      <el-aside width="236px" class="aside">
        <p class="side-label">工作区</p>
        <nav class="side-nav">
          <a
            v-for="item in sideItems"
            :key="item.path"
            class="side-item"
            :class="{ active: isActive(item.path) }"
            @click="$router.push(item.path)"
          >
            <span class="side-icon" v-html="item.icon" />
            <span class="side-text">{{ item.label }}</span>
            <span v-if="item.badge" class="side-badge">{{ item.badge }}</span>
          </a>
        </nav>

        <div class="side-foot">
          <div class="plan-name">{{ planLabel }}</div>
          <div class="plan-desc">点用于 AI 检查与灵感追问</div>
        </div>
      </el-aside>

      <el-main class="main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed, onMounted, ref, watchEffect } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { getAccount, getCredits } from '@/api/account'
import { getToken } from '@/utils/auth'
import { themeVars } from '@/utils/theme'

const auth = useAuthStore()
const route = useRoute()
const router = useRouter()
const creditBalance = ref(0)
const planCode = ref('')
const themeStyle = computed(() => themeVars(auth.user?.themeColor || '#7c3aed'))

const icon = (paths) =>
  `<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round">${paths}</svg>`

const sideItems = computed(() => [
  { path: '/', label: '项目首页', icon: icon('<path d="M3 10.5 12 3l9 7.5"/><path d="M5.5 9.5V20h13V9.5"/><path d="M9.5 20v-6h5v6"/>') },
  { path: '/worlds', label: '我的世界观', icon: icon('<circle cx="12" cy="12" r="8.5"/><path d="M3.5 12h17"/><path d="M12 3.5c2.4 2.4 3.6 5.3 3.6 8.5S14.4 18.1 12 20.5c-2.4-2.4-3.6-5.3-3.6-8.5S9.6 5.9 12 3.5Z"/>') },
  { path: '/team', label: '团队协作', icon: icon('<circle cx="9" cy="8.5" r="3.2"/><path d="M3.5 19.5c0-3 2.5-5 5.5-5s5.5 2 5.5 5"/><path d="M16 6.2a3 3 0 0 1 0 5.8"/><path d="M17.5 14.9c2 .7 3 2.2 3 4.6"/>') },
  { path: '/account', label: '账户中心', icon: icon('<circle cx="12" cy="8.5" r="3.6"/><path d="M4.5 20c0-3.6 3.2-6 7.5-6s7.5 2.4 7.5 6"/>') },
  { path: '/pricing', label: '定价与点数', icon: icon('<path d="M12 3.5 14.3 9l5.9.4-4.6 3.9 1.5 5.8L12 15.8 7 19.1l1.5-5.8L3.9 9.4 9.8 9Z"/>') }
])

const planLabel = computed(() => {
  const plan = planCode.value || auth.user?.planCode
  return plan === 'LIFETIME' ? '买断版' : '免费版'
})

function isActive(path) {
  if (path === '/') return route.path === '/'
  if (path === '/worlds') return route.path.startsWith('/worlds')
  return route.path.startsWith(path)
}

watchEffect(() => {
  const vars = themeVars(auth.user?.themeColor || '#7c3aed')
  Object.entries(vars).forEach(([key, value]) => {
    document.documentElement.style.setProperty(key, value)
  })
})

onMounted(async () => {
  if (!auth.user && getToken()) {
    try {
      await auth.fetchMe()
    } catch {
      return
    }
  }
  if (!auth.user) return
  try {
    const [account, data] = await Promise.all([getAccount(), getCredits()])
    planCode.value = account.planCode || 'FREE'
    creditBalance.value = data.balance
  } catch {
    creditBalance.value = 0
  }
})

function logout() {
  auth.logout()
  router.push('/login')
}
</script>

<style scoped>
.user-layout {
  width: 100%;
  max-width: 100vw;
  min-height: 100vh;
  overflow-x: clip;
}

/* ---------- 顶栏 ---------- */
.topbar {
  display: flex;
  align-items: center;
  gap: 26px;
  height: 62px;
  padding: 0 22px;
  background: rgba(255, 255, 255, 0.78);
  backdrop-filter: saturate(180%) blur(16px);
  -webkit-backdrop-filter: saturate(180%) blur(16px);
  border-bottom: 1px solid var(--oc-border);
  position: sticky;
  top: 0;
  z-index: 20;
}

.brand {
  display: flex;
  align-items: center;
  gap: 11px;
  cursor: pointer;
}

.logo {
  width: 36px;
  height: 36px;
  border-radius: 11px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-weight: 800;
  font-size: 13px;
  letter-spacing: 0.04em;
  background: linear-gradient(135deg, var(--el-color-primary, #7c3aed), #4f46e5);
  box-shadow: 0 8px 18px color-mix(in srgb, var(--el-color-primary, #7c3aed) 34%, transparent);
}

.brand-text {
  display: flex;
  flex-direction: column;
  line-height: 1.25;
}

.name {
  font-weight: 800;
  font-size: 15px;
  letter-spacing: 0.1em;
  color: var(--oc-text);
}

.tagline {
  font-size: 10.5px;
  color: var(--oc-text-3);
  letter-spacing: 0.04em;
}

.nav {
  display: flex;
  gap: 4px;
  font-size: 13.5px;
  color: var(--oc-text-2);
  flex: 1;
}

.nav-link {
  padding: 7px 13px;
  border-radius: 999px;
  font-weight: 600;
  transition: background-color 0.18s ease, color 0.18s ease;
}

.nav-link:hover {
  background: color-mix(in srgb, var(--el-color-primary) 8%, transparent);
  color: var(--el-color-primary);
}

.nav-link.router-link-active {
  background: color-mix(in srgb, var(--el-color-primary) 12%, transparent);
  color: var(--el-color-primary);
}

.right {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: nowrap;
  white-space: nowrap;
}

.credit-badge {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  white-space: nowrap;
  font-size: 12px;
  font-weight: 600;
  color: color-mix(in srgb, var(--el-color-primary, #7c3aed) 82%, #1e1b4b);
  background: color-mix(in srgb, var(--el-color-primary, #7c3aed) 10%, transparent);
  border: 1px solid color-mix(in srgb, var(--el-color-primary, #7c3aed) 22%, transparent);
  border-radius: 999px;
  padding: 4px 11px;
}

.credit-dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: var(--el-color-primary, #7c3aed);
  box-shadow: 0 0 8px var(--el-color-primary, #7c3aed);
}

.user-chip {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  white-space: nowrap;
}

.avatar {
  width: 28px;
  height: 28px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  font-weight: 700;
  color: #fff;
  background: linear-gradient(135deg, var(--el-color-primary, #7c3aed), #0891b2);
}

.nickname {
  font-size: 13px;
  font-weight: 600;
  color: var(--oc-text-2);
}

.logout {
  font-weight: 600;
  color: var(--oc-text-3);
}

.logout:hover {
  color: #ef4444;
}

/* ---------- 侧栏 ---------- */
.body {
  align-items: stretch;
  width: 100%;
  min-width: 0;
}

.aside {
  background: rgba(255, 255, 255, 0.62);
  backdrop-filter: saturate(180%) blur(12px);
  -webkit-backdrop-filter: saturate(180%) blur(12px);
  border-right: 1px solid var(--oc-border);
  padding: 22px 14px 18px;
  display: flex;
  flex-direction: column;
  position: sticky;
  top: 62px;
  height: calc(100vh - 62px);
  overflow-y: auto;
}

.side-label {
  margin: 0 0 10px 10px;
  font-size: 10.5px;
  font-weight: 700;
  letter-spacing: 0.14em;
  color: var(--oc-text-3);
  text-transform: uppercase;
}

.side-nav {
  display: flex;
  flex-direction: column;
  gap: 3px;
}

.side-item {
  display: flex;
  align-items: center;
  gap: 11px;
  padding: 10px 12px;
  border-radius: 12px;
  font-size: 13.5px;
  font-weight: 600;
  color: var(--oc-text-2);
  cursor: pointer;
  position: relative;
  transition: background-color 0.18s ease, color 0.18s ease, transform 0.16s ease;
}

.side-item:hover {
  background: color-mix(in srgb, var(--el-color-primary) 7%, transparent);
  color: var(--oc-text);
  transform: translateX(2px);
}

.side-item.active {
  color: var(--el-color-primary);
  background: color-mix(in srgb, var(--el-color-primary) 11%, transparent);
}

.side-item.active::before {
  content: '';
  position: absolute;
  left: -14px;
  top: 50%;
  transform: translateY(-50%);
  width: 3px;
  height: 20px;
  border-radius: 0 3px 3px 0;
  background: var(--el-color-primary);
  box-shadow: 0 0 12px var(--el-color-primary);
}

.side-icon {
  width: 18px;
  height: 18px;
  display: inline-flex;
  flex: 0 0 auto;
}

.side-icon :deep(svg) {
  width: 100%;
  height: 100%;
}

.side-text {
  flex: 1;
}

.side-badge {
  font-size: 10px;
  font-weight: 700;
  padding: 1px 7px;
  border-radius: 999px;
  color: #fff;
  background: var(--el-color-primary);
}

.side-foot {
  margin-top: auto;
  padding: 14px;
  border-radius: 14px;
  background: linear-gradient(
    140deg,
    color-mix(in srgb, var(--el-color-primary) 14%, transparent),
    rgba(8, 145, 178, 0.1)
  );
  border: 1px solid var(--oc-border);
}

.plan-name {
  font-size: 13px;
  font-weight: 800;
  color: var(--oc-text);
}

.plan-desc {
  margin-top: 4px;
  font-size: 11px;
  line-height: 1.6;
  color: var(--oc-text-3);
}

/* ---------- 主区 ---------- */
.main {
  background: transparent;
  width: 100%;
  max-width: 100%;
  padding: 26px 30px 40px;
  min-width: 0;
  min-height: calc(100vh - 62px);
  overflow-x: clip;
  overflow-y: visible;
}

@media (max-width: 1080px) {
  .tagline {
    display: none;
  }
}

@media (max-width: 900px) {
  .aside {
    display: none;
  }

  .main {
    padding: 18px 16px 32px;
  }

  .topbar {
    gap: 12px;
    padding: 0 14px;
  }
}

@media (max-width: 700px) {
  .nav {
    display: none;
  }

  .right {
    margin-left: auto;
  }

  .nickname {
    display: none;
  }
}

@media (max-width: 430px) {
  .credit-badge {
    display: none;
  }
}
</style>
