<template>
  <el-container class="atlas" :style="themeStyle">
    <!-- ========== 指挥条 ========== -->
    <el-header class="cmdbar" height="54px">
      <div class="cmd-left">
        <div class="brand" @click="$router.push('/')">
          <span class="logo">OC</span>
          <span class="brand-text">
            <span class="name">OCREATE</span>
            <span class="tagline">OC 世界观创作平台</span>
          </span>
        </div>

        <div v-if="auth.user" class="ws-switch">
          <span class="ws-avatar">
            <img v-if="auth.user.avatarUrl" :src="auth.user.avatarUrl" :alt="auth.user.nickname || 'avatar'" />
            <template v-else>{{ initial }}</template>
          </span>
          <span class="ws-text">
            <b>{{ auth.user.nickname || '创作者' }}</b>
            <i>{{ planLabel }} · 个人空间</i>
          </span>
          <span class="chev" v-html="ICON_CHEV" />
        </div>
      </div>

      <div class="cmd-center">
        <div class="search" :class="{ focus: searchFocused }" @click="focusSearch">
          <span class="s-ico" v-html="ICON_SEARCH" />
          <input
            ref="searchInput"
            v-model="keyword"
            class="search-input"
            placeholder="搜索角色、关系、事件、世界…"
            @focus="searchFocused = true"
            @blur="searchFocused = false"
            @keyup.enter="doSearch"
          />
          <kbd>⌘ K</kbd>
        </div>
      </div>

      <div class="cmd-right">
        <router-link to="/pricing" class="cmd-link">定价与点数</router-link>
        <router-link to="/team" class="cmd-link">团队</router-link>
        <template v-if="auth.user">
          <span class="credit-badge">
            <span class="credit-dot" />
            点数 {{ creditBalance }}
          </span>
          <span class="user-chip">
            <span class="avatar">
              <img v-if="auth.user.avatarUrl" :src="auth.user.avatarUrl" :alt="auth.user.nickname || 'avatar'" />
              <template v-else>{{ initial }}</template>
            </span>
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
      <!-- ========== 上下文导航 ========== -->
      <el-aside width="210px" class="ctx">
        <div class="ctx-scroll">
          <p class="ctx-label">工作区</p>
          <a
            v-for="item in workspaceItems"
            :key="item.path"
            class="ctx-item"
            :class="{ active: isActive(item.path) }"
            @click="go(item.path)"
          >
            <span class="ctx-icon" v-html="item.icon" />
            <span class="ctx-text">{{ item.label }}</span>
            <span v-if="item.badge" class="ctx-badge">{{ item.badge }}</span>
          </a>

          <p class="ctx-label ctx-label-mt">资产树</p>
          <div v-if="worlds.length" class="world-tree">
            <div v-for="world in worlds" :key="world.id" class="world-node">
              <button
                class="tree-world"
                :class="{ active: String(world.id) === worldId }"
                @click="openWorld(world)"
              >
                <span class="tree-caret">{{ String(world.id) === worldId ? '▾' : '▸' }}</span>
                <span class="tree-name">{{ world.name }}</span>
                <span class="tree-dot" :style="{ background: world.themeColor || 'var(--el-color-primary)' }" />
              </button>
              <div v-if="String(world.id) === worldId" class="ctx-sub">
                <a
                  v-for="sec in worldSections"
                  :key="sec.name"
                  class="ctx-item ctx-sub-item"
                  :class="{ active: activeSection === sec.name }"
                  @click="go(sec.path)"
                >
                  <span class="ctx-icon" v-html="sec.icon" />
                  <span class="ctx-text">{{ sec.label }}</span>
                  <span v-if="sec.badge !== null" class="ctx-badge">{{ sec.badge }}</span>
                </a>
              </div>
            </div>
          </div>
          <template v-else-if="currentWorld">
            <div class="tree-world active">
              <span class="tree-caret">▾</span>
              <span class="tree-name">{{ currentWorld.name }}</span>
            </div>
            <div class="ctx-sub">
              <a
                v-for="sec in worldSections"
                :key="sec.name"
                class="ctx-item ctx-sub-item"
                :class="{ active: activeSection === sec.name }"
                @click="go(sec.path)"
              >
                <span class="ctx-icon" v-html="sec.icon" />
                <span class="ctx-text">{{ sec.label }}</span>
                <span v-if="sec.badge !== null" class="ctx-badge">{{ sec.badge }}</span>
              </a>
            </div>
          </template>
        </div>

        <div class="ctx-foot">
          <a class="ctx-item" :class="{ active: isActive('/account') }" @click="go('/account')">
            <span class="ctx-icon" v-html="ICON_ACCOUNT" />
            <span class="ctx-text">账户中心</span>
          </a>
          <div class="plan">
            <b>{{ planLabel }} · {{ planCode || 'FREE' }}</b>
            <i>点用于 AI 检查与灵感追问</i>
          </div>
        </div>
      </el-aside>

      <!-- ========== 画布 ========== -->
      <el-main class="main">
        <router-view />
      </el-main>

      <!-- ========== 检查器 ========== -->
      <el-aside v-if="showInspector" width="280px" class="inspector">
        <div class="insp-head">
          <b>检查器</b>
          <span class="insp-sub">{{ currentWorld.name }}</span>
        </div>
        <div class="insp-body">
          <section class="insp-card">
            <div class="insp-hero">
              <div class="insp-avatar">{{ initial2 }}</div>
              <div class="insp-hero-t">
                <b>{{ currentWorld.name }}</b>
                <i>{{ currentWorld.tagline || '还没有一句话简介' }}</i>
              </div>
            </div>
            <div class="insp-kv">
              <div class="kv"><span>时代</span><b>{{ currentWorld.calendarName || '—' }}</b></div>
              <div class="kv"><span>纪元</span><b>{{ currentWorld.era || '—' }}</b></div>
              <div class="kv"><span>可见性</span><b>{{ visibilityLabel }}</b></div>
            </div>
          </section>

          <section class="insp-card">
            <div class="insp-card-h"><b>创作统计</b></div>
            <div class="insp-stats">
              <div class="st"><b>{{ countOf('characters') }}</b><i>角色</i></div>
              <div class="st"><b>{{ countOf('relations') }}</b><i>关系</i></div>
              <div class="st"><b>{{ countOf('events') }}</b><i>事件</i></div>
              <div class="st"><b>{{ countOf('codex') }}</b><i>图鉴</i></div>
            </div>
          </section>

          <section v-if="recentCharacters.length" class="insp-card">
            <div class="insp-card-h"><b>最近角色</b><span>{{ recentCharacters.length }} 人</span></div>
            <div class="insp-list">
              <button
                v-for="c in recentCharacters"
                :key="c.id"
                class="insp-row"
                @click="go('/worlds/' + worldId)"
              >
                <span class="row-dot" :style="{ background: c.themeColor || 'var(--el-color-primary)' }" />
                <span class="row-name">{{ c.name }}</span>
                <span class="row-meta">{{ c.identity || '—' }}</span>
              </button>
            </div>
          </section>

          <section class="insp-card">
            <div class="insp-card-h"><b>快速入口</b></div>
            <div class="insp-links">
              <button class="quick" @click="go('/worlds/' + worldId)">概览与角色</button>
              <button class="quick" @click="go('/worlds/' + worldId + '/relations')">关系图</button>
              <button class="quick" @click="go('/worlds/' + worldId + '/timeline')">时间轴</button>
              <button class="quick" @click="go('/worlds/' + worldId + '/ai')">AI 检查</button>
            </div>
          </section>
        </div>
      </el-aside>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed, nextTick, onBeforeUnmount, onMounted, ref, watch, watchEffect } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { getAccount, getCredits } from '@/api/account'
import { getWorld, pageWorlds } from '@/api/world'
import { pageCharacters } from '@/api/character'
import { listRelations } from '@/api/relation'
import { listTimeline } from '@/api/timeline'
import { listCodex } from '@/api/codex'
import { getToken } from '@/utils/auth'
import { themeVars } from '@/utils/theme'

const auth = useAuthStore()
const route = useRoute()
const router = useRouter()

const creditBalance = ref(0)
const planCode = ref('')
const keyword = ref('')
const searchFocused = ref(false)
const searchInput = ref(null)
const currentWorld = ref(null)
const worlds = ref([])
const recentCharacters = ref([])
const counts = ref({})
const loadingCounts = new Set()

const themeStyle = computed(() => themeVars(auth.user?.themeColor || '#7c3aed'))
const initial = computed(() => (auth.user?.nickname || 'OC').slice(0, 1))
const initial2 = computed(() => (currentWorld.value?.name || 'OC').slice(0, 1))

const icon = (paths) =>
  `<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round">${paths}</svg>`

// 模板里直接内联引号会打断属性解析，这里统一走常量
const ICON_CHEV = icon('<path d="m6 9.5 6 6 6-6"/>')
const ICON_SEARCH = icon('<circle cx="11" cy="11" r="6.8"/><path d="m16.2 16.2 4 4"/>')
const ICON_ACCOUNT = icon('<circle cx="12" cy="8.5" r="3.6"/><path d="M4.5 20c0-3.6 3.2-6 7.5-6s7.5 2.4 7.5 6"/>')

const workspaceItems = computed(() => [
  { path: '/', label: '项目首页', icon: icon('<path d="M3 10.5 12 3l9 7.5"/><path d="M5.5 9.5V20h13V9.5"/><path d="M9.5 20v-6h5v6"/>') },
  { path: '/worlds', label: '我的世界观', icon: icon('<circle cx="12" cy="12" r="8.5"/><path d="M3.5 12h17"/><path d="M12 3.5c2.4 2.4 3.6 5.3 3.6 8.5S14.4 18.1 12 20.5c-2.4-2.4-3.6-5.3-3.6-8.5S9.6 5.9 12 3.5Z"/>') },
  { path: '/team', label: '团队协作', icon: icon('<circle cx="9" cy="8.5" r="3.2"/><path d="M3.5 19.5c0-3 2.5-5 5.5-5s5.5 2 5.5 5"/><path d="M16 6.2a3 3 0 0 1 0 5.8"/><path d="M17.5 14.9c2 .7 3 2.2 3 4.6"/>') },
  { path: '/pricing', label: '定价与点数', icon: icon('<path d="M12 3.5 14.3 9l5.9.4-4.6 3.9 1.5 5.8L12 15.8 7 19.1l1.5-5.8L3.9 9.4 9.8 9Z"/>') }
])

const worldId = computed(() => {
  const m = route.path.match(/^\/worlds\/(\d+)/)
  return m ? m[1] : ''
})

const activeSection = computed(() => {
  if (!worldId.value) return ''
  if (route.path === `/worlds/${worldId.value}`) return 'overview'
  if (route.path.includes('/relations')) return 'relations'
  if (route.path.includes('/timeline')) return 'timeline'
  if (route.path.includes('/codex')) return 'codex'
  if (route.path.includes('/share-card')) return 'share'
  if (route.path.includes('/ai')) return 'ai'
  return ''
})

const worldSections = computed(() => {
  const id = worldId.value
  if (!id) return []
  const c = counts.value[id] || {}
  const mk = (name, label, path, badge, ico) => ({ name, label, path, badge, icon: icon(ico) })
  return [
    mk('overview', '概览与角色', `/worlds/${id}`, c.characters ?? null, '<circle cx="9" cy="8.5" r="3.2"/><path d="M3.5 19.5c0-3 2.5-5 5.5-5s5.5 2 5.5 5"/><path d="M16 6.2a3 3 0 0 1 0 5.8"/><path d="M17.5 14.9c2 .7 3 2.2 3 4.6"/>'),
    mk('relations', '关系图', `/worlds/${id}/relations`, c.relations ?? null, '<circle cx="6" cy="6.5" r="2.4"/><circle cx="18" cy="6.5" r="2.4"/><circle cx="12" cy="17.5" r="2.4"/><path d="M7.7 8.3 10.6 15.4"/><path d="M16.3 8.3 13.4 15.4"/><path d="M8.4 6.5h7.2"/>'),
    mk('timeline', '时间轴', `/worlds/${id}/timeline`, c.events ?? null, '<circle cx="12" cy="12" r="8.5"/><path d="M12 7v5.2l3.4 2"/>'),
    mk('codex', '图鉴地图', `/worlds/${id}/codex`, c.codex ?? null, '<path d="M4 5.5A1.5 1.5 0 0 1 5.5 4H10a2 2 0 0 1 2 2 2 2 0 0 1 2-2h4.5A1.5 1.5 0 0 1 20 5.5v13a1.5 1.5 0 0 1-1.5 1.5H14a2 2 0 0 0-2 2 2 2 0 0 0-2-2H5.5A1.5 1.5 0 0 1 4 18.5Z"/><path d="M12 6v14"/>'),
    mk('share', '展示卡', `/worlds/${id}/share-card`, null, '<rect x="3.5" y="5" width="17" height="14" rx="2.5"/><circle cx="9" cy="10" r="1.8"/><path d="M4.5 17.5 10 12l3.5 3.5L16 13l3.5 4"/>'),
    mk('ai', 'AI 检查', `/worlds/${id}/ai`, null, '<path d="M12 3.5 14.3 9l5.9.4-4.6 3.9 1.5 5.8L12 15.8 7 19.1l1.5-5.8L3.9 9.4 9.8 9Z"/>')
  ]
})

const planLabel = computed(() => {
  const plan = planCode.value || auth.user?.planCode
  return plan === 'LIFETIME' ? '买断版' : '免费版'
})

const visibilityLabel = computed(() => {
  const v = currentWorld.value?.visibility
  return v === 'PUBLIC' ? '公开' : v === 'TEAM' ? '团队可见' : '私密'
})// 关系图页保持整幅画布，不挂右侧检查器
const showInspector = computed(() => !!currentWorld.value && activeSection.value !== 'relations')

function countOf(key) {
  const c = counts.value[worldId.value]
  return c ? c[key] : 0
}

function isActive(path) {
  if (path === '/') return route.path === '/'
  if (path === '/worlds') return route.path.startsWith('/worlds')
  return route.path.startsWith(path)
}

function go(path) {
  if (path && path !== route.path) router.push(path)
}

async function loadWorlds() {
  try {
    const result = await pageWorlds({ current: 1, size: 50 })
    worlds.value = Array.isArray(result?.records) ? result.records : []
  } catch {
    worlds.value = []
  }
}

function openWorld(world) {
  if (String(world.id) === worldId.value) return
  router.push(`/worlds/${world.id}`)
}

function focusSearch() {
  nextTick(() => searchInput.value?.focus())
}

function doSearch() {
  const q = keyword.value.trim()
  if (!q) return
  router.push({ path: '/worlds', query: { keyword: q } })
}

function onKeydown(event) {
  if ((event.metaKey || event.ctrlKey) && event.key.toLowerCase() === 'k') {
    event.preventDefault()
    focusSearch()
  }
}

function pickTotal(res) {
  if (!res) return 0
  if (Array.isArray(res)) return res.length
  if (typeof res.total === 'number') return res.total
  if (Array.isArray(res.records)) return res.records.length
  return 0
}

async function loadWorld(id) {
  if (!id) {
    currentWorld.value = null
    recentCharacters.value = []
    return
  }
  try {
    const [world, chars] = await Promise.all([
      getWorld(id),
      pageCharacters(id, { page: 1, size: 5 }).catch(() => null)
    ])
    currentWorld.value = world
    recentCharacters.value = Array.isArray(chars?.records) ? chars.records : []
  } catch {
    currentWorld.value = null
  }
}

async function loadCounts(id) {
  if (!id || loadingCounts.has(id)) return
  loadingCounts.add(id)
  try {
    const [chars, relations, events, codex] = await Promise.allSettled([
      pageCharacters(id, { page: 1, size: 1 }),
      listRelations(id),
      listTimeline(id, { page: 1, size: 1 }),
      listCodex(id, { page: 1, size: 1 })
    ])
    counts.value = {
      ...counts.value,
      [id]: {
        characters: pickTotal(chars.value),
        relations: pickTotal(relations.value),
        events: pickTotal(events.value),
        codex: pickTotal(codex.value)
      }
    }
  } catch {
    /* 计数失败不阻塞导航 */
  } finally {
    loadingCounts.delete(id)
  }
}

watch(
  worldId,
  (id) => {
    loadWorld(id)
    loadCounts(id)
    if (!worlds.value.length) loadWorlds()
  },
  { immediate: true }
)

watchEffect(() => {
  const vars = themeVars(auth.user?.themeColor || '#7c3aed')
  Object.entries(vars).forEach(([key, value]) => {
    document.documentElement.style.setProperty(key, value)
  })
})

onMounted(async () => {
  window.addEventListener('keydown', onKeydown)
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
  await loadWorlds()
})

onBeforeUnmount(() => {
  window.removeEventListener('keydown', onKeydown)
})

function logout() {
  auth.logout()
  router.push('/login')
}
</script>

<style scoped>
.atlas {
  width: 100%;
  max-width: 100vw;
  min-height: 100vh;
  overflow-x: clip;
  background: transparent;
}

/* ---------- 指挥条 ---------- */
.cmdbar {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 0 14px 0 16px;
  background: rgba(255, 255, 255, 0.82);
  backdrop-filter: saturate(180%) blur(16px);
  -webkit-backdrop-filter: saturate(180%) blur(16px);
  border-bottom: 1px solid var(--oc-border);
  position: sticky;
  top: 0;
  z-index: 30;
}

.cmd-left {
  display: flex;
  align-items: center;
  gap: 12px;
  flex: none;
}

.brand {
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: pointer;
}

.logo {
  width: 32px;
  height: 32px;
  border-radius: 9px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-weight: 800;
  font-size: 12px;
  letter-spacing: 0.04em;
  background: linear-gradient(140deg, var(--el-color-primary, #7c3aed), #0891b2);
  box-shadow: 0 6px 14px color-mix(in srgb, var(--el-color-primary, #7c3aed) 30%, transparent);
}

.brand-text {
  display: flex;
  flex-direction: column;
  line-height: 1.25;
}

.name {
  font-weight: 800;
  font-size: 14px;
  letter-spacing: 0.1em;
  color: var(--oc-text);
}

.tagline {
  font-size: 10px;
  color: var(--oc-text-3);
  letter-spacing: 0.04em;
}

.ws-switch {
  display: flex;
  align-items: center;
  gap: 9px;
  padding: 4px 8px 4px 5px;
  border: 1px solid var(--oc-border);
  border-radius: 11px;
  background: #fff;
  box-shadow: var(--oc-shadow-xs);
}

.ws-avatar {
  width: 24px;
  height: 24px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 11px;
  font-weight: 700;
  background: linear-gradient(140deg, #5975b1, #43608f);
  overflow: hidden;
  flex: none;
}

.ws-avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  display: block;
}

.ws-text {
  display: flex;
  flex-direction: column;
  line-height: 1.25;
  text-align: left;
}

.ws-text b {
  font-size: 12px;
  font-weight: 700;
  color: var(--oc-text);
}

.ws-text i {
  font-style: normal;
  font-size: 10px;
  color: var(--oc-text-3);
}

.chev {
  width: 13px;
  height: 13px;
  color: var(--oc-text-3);
}

.chev :deep(svg) {
  width: 100%;
  height: 100%;
}

.cmd-center {
  flex: 1;
  display: flex;
  justify-content: center;
  min-width: 0;
}

.search {
  width: min(420px, 100%);
  height: 34px;
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 0 10px;
  border: 1px solid var(--oc-border-strong);
  border-radius: 11px;
  background: var(--oc-surface-soft);
  transition: box-shadow 0.2s ease, background-color 0.2s ease, border-color 0.2s ease;
}

.search.focus {
  border-color: color-mix(in srgb, var(--el-color-primary) 45%, transparent);
  background: #fff;
  box-shadow: 0 0 0 3px color-mix(in srgb, var(--el-color-primary) 14%, transparent);
}

.s-ico {
  width: 15px;
  height: 15px;
  flex: none;
  color: var(--oc-text-3);
}

.s-ico :deep(svg) {
  width: 100%;
  height: 100%;
}

.search-input {
  flex: 1;
  min-width: 0;
  border: 0;
  outline: none;
  background: transparent;
  font-family: inherit;
  font-size: 12.5px;
  color: var(--oc-text);
}

.search-input::placeholder {
  color: var(--oc-text-3);
}

.search kbd {
  font-family: inherit;
  font-size: 10px;
  padding: 2px 6px;
  border: 1px solid var(--oc-border-strong);
  border-bottom-width: 2px;
  border-radius: 6px;
  background: #fff;
  color: var(--oc-text-3);
  white-space: nowrap;
}

.cmd-right {
  display: flex;
  align-items: center;
  gap: 10px;
  flex: none;
  white-space: nowrap;
}

.cmd-link {
  font-size: 12.5px;
  font-weight: 600;
  color: var(--oc-text-2);
  padding: 6px 10px;
  border-radius: 999px;
  transition: background-color 0.18s ease, color 0.18s ease;
}

.cmd-link:hover {
  background: color-mix(in srgb, var(--el-color-primary) 8%, transparent);
  color: var(--el-color-primary);
}

.credit-badge {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  white-space: nowrap;
  font-size: 11.5px;
  font-weight: 700;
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
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  font-weight: 700;
  color: #fff;
  background: linear-gradient(140deg, #5975b1, #43608f);
  overflow: hidden;
  flex: none;
}

.avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  display: block;
}

.nickname {
  font-size: 12.5px;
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

/* ---------- 主体 ---------- */
.body {
  align-items: stretch;
  width: 100%;
  min-width: 0;
}

/* ---------- 上下文导航 ---------- */
.ctx {
  flex: none;
  background: rgba(255, 255, 255, 0.62);
  backdrop-filter: saturate(180%) blur(12px);
  -webkit-backdrop-filter: saturate(180%) blur(12px);
  border-right: 1px solid var(--oc-border);
  display: flex;
  flex-direction: column;
  position: sticky;
  top: 54px;
  height: calc(100vh - 54px);
  overflow: hidden;
}

.ctx-scroll {
  flex: 1;
  overflow-y: auto;
  padding: 14px 12px 8px;
}

.ctx-label {
  margin: 2px 8px 7px;
  font-size: 10px;
  font-weight: 750;
  letter-spacing: 0.14em;
  color: var(--oc-text-3);
  text-transform: uppercase;
}

.ctx-label-mt {
  margin-top: 16px;
}

.ctx-item {
  display: flex;
  align-items: center;
  gap: 9px;
  height: 33px;
  padding: 0 9px;
  border-radius: 9px;
  font-size: 12.5px;
  font-weight: 600;
  color: var(--oc-text-2);
  cursor: pointer;
  position: relative;
  transition: background-color 0.18s ease, color 0.18s ease;
}

.ctx-item + .ctx-item {
  margin-top: 1px;
}

.ctx-item:hover {
  background: color-mix(in srgb, var(--el-color-primary) 7%, transparent);
  color: var(--oc-text);
}

.ctx-item.active {
  background: color-mix(in srgb, var(--el-color-primary) 11%, transparent);
  color: var(--el-color-primary);
  font-weight: 750;
}

.ctx-item.active::before {
  content: '';
  position: absolute;
  left: -12px;
  top: 8px;
  width: 3px;
  height: 17px;
  border-radius: 0 3px 3px 0;
  background: linear-gradient(180deg, var(--el-color-primary), #0891b2);
  box-shadow: 0 0 10px var(--el-color-primary);
}

.ctx-icon {
  width: 16px;
  height: 16px;
  flex: none;
  color: var(--oc-text-3);
}

.ctx-icon :deep(svg) {
  width: 100%;
  height: 100%;
}

.ctx-item.active .ctx-icon {
  color: var(--el-color-primary);
}

.ctx-text {
  flex: 1;
  min-width: 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.ctx-badge {
  font-size: 10px;
  font-weight: 700;
  color: var(--oc-text-3);
  background: var(--oc-surface-soft);
  border: 1px solid var(--oc-border);
  border-radius: 6px;
  padding: 1px 6px;
}

.ctx-item.active .ctx-badge {
  background: #fff;
  border-color: color-mix(in srgb, var(--el-color-primary) 22%, transparent);
  color: var(--el-color-primary);
}

.world-card {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 9px;
  border: 1px solid var(--oc-border);
  border-radius: 13px;
  background: #fff;
  box-shadow: var(--oc-shadow-xs);
}

.world-thumb {
  width: 36px;
  height: 36px;
  border-radius: 9px;
  flex: none;
  background: linear-gradient(150deg, #0b1c33, #1e3a5f 55%, #0891b2);
}

.world-meta {
  display: flex;
  flex-direction: column;
  line-height: 1.35;
  min-width: 0;
}

.world-meta b {
  font-size: 12.5px;
  font-weight: 750;
  color: var(--oc-text);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.world-meta i {
  font-style: normal;
  font-size: 10px;
  color: var(--oc-text-3);
}

.ctx-sub {
  margin: 4px 0 0 14px;
  padding-left: 8px;
  border-left: 1px dashed var(--oc-border-strong);
}

.world-tree {
  display: grid;
  gap: 2px;
}

.tree-world {
  width: 100%;
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 7px 8px;
  border: 0;
  border-radius: 8px;
  background: transparent;
  color: var(--oc-text-2);
  font-family: inherit;
  font-size: 11.5px;
  font-weight: 650;
  text-align: left;
  cursor: pointer;
  transition: all 0.18s var(--ease);
}

.tree-world:hover {
  background: color-mix(in srgb, var(--el-color-primary) 7%, transparent);
  color: var(--oc-text);
}

.tree-world.active {
  color: var(--el-color-primary);
  background: color-mix(in srgb, var(--el-color-primary) 10%, transparent);
}

.tree-caret {
  width: 10px;
  flex: none;
  font-size: 9px;
  color: var(--oc-text-3);
}

.tree-name {
  flex: 1;
  min-width: 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.tree-dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  flex: none;
  opacity: 0.7;
}

.ctx-sub-item {
  height: 31px;
  font-size: 12px;
}

.ctx-foot {
  flex: none;
  padding: 8px 12px 12px;
  border-top: 1px solid var(--oc-border);
}

.plan {
  margin-top: 8px;
  padding: 10px 11px;
  border-radius: 12px;
  background: linear-gradient(145deg, #1e1b4b, #312e81);
  color: #e0e7ff;
  box-shadow: 0 8px 20px rgba(49, 46, 129, 0.26);
}

.plan b {
  display: block;
  font-size: 11.5px;
  font-weight: 750;
}

.plan i {
  display: block;
  font-style: normal;
  font-size: 10px;
  opacity: 0.66;
  margin-top: 2px;
}

/* ---------- 画布 ---------- */
.main {
  background: transparent;
  flex: 1 1 auto;
  width: auto;
  max-width: none;
  padding: 22px 26px 36px;
  min-width: 0;
  min-height: calc(100vh - 54px);
  overflow-x: clip;
  overflow-y: visible;
}

/* ---------- 检查器 ---------- */
.inspector {
  flex: none;
  background: rgba(255, 255, 255, 0.72);
  backdrop-filter: saturate(180%) blur(12px);
  -webkit-backdrop-filter: saturate(180%) blur(12px);
  border-left: 1px solid var(--oc-border);
  display: flex;
  flex-direction: column;
  position: sticky;
  top: 54px;
  height: calc(100vh - 54px);
  overflow: hidden;
}

.insp-head {
  flex: none;
  height: 46px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 14px;
  border-bottom: 1px solid var(--oc-border);
}

.insp-head b {
  font-size: 11px;
  font-weight: 750;
  letter-spacing: 0.12em;
  color: var(--oc-text-3);
  text-transform: uppercase;
}

.insp-sub {
  font-size: 11px;
  color: var(--oc-text-3);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  max-width: 130px;
}

.insp-body {
  flex: 1;
  overflow-y: auto;
  padding: 14px;
}

.insp-card {
  border: 1px solid var(--oc-border);
  border-radius: 13px;
  background: #fff;
  box-shadow: var(--oc-shadow-xs);
  margin-bottom: 11px;
  overflow: hidden;
}

.insp-hero {
  display: flex;
  align-items: center;
  gap: 11px;
  padding: 12px;
}

.insp-avatar {
  width: 42px;
  height: 42px;
  border-radius: 13px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 17px;
  font-weight: 800;
  background: linear-gradient(145deg, var(--el-color-primary, #7c3aed), #0891b2);
  box-shadow: 0 8px 18px color-mix(in srgb, var(--el-color-primary, #7c3aed) 28%, transparent);
  flex: none;
}

.insp-hero-t {
  min-width: 0;
}

.insp-hero-t b {
  display: block;
  font-size: 13.5px;
  font-weight: 780;
  color: var(--oc-text);
}

.insp-hero-t i {
  display: block;
  font-style: normal;
  font-size: 11px;
  color: var(--oc-text-3);
  margin-top: 2px;
  line-height: 1.5;
}

.insp-kv {
  padding: 0 12px 10px;
}

.kv {
  display: flex;
  justify-content: space-between;
  gap: 10px;
  padding: 5px 0;
  font-size: 11.5px;
}

.kv + .kv {
  border-top: 1px dashed var(--oc-border);
}

.kv span {
  color: var(--oc-text-3);
  flex: none;
}

.kv b {
  font-weight: 650;
  color: var(--oc-text);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.insp-card-h {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 9px 12px;
  border-bottom: 1px solid var(--oc-border);
  background: var(--oc-surface-soft);
}

.insp-card-h b {
  font-size: 11.5px;
  font-weight: 750;
  color: var(--oc-text);
}

.insp-card-h span {
  font-size: 10px;
  color: var(--oc-text-3);
}

.insp-stats {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  padding: 11px 8px;
}

.st {
  text-align: center;
}

.st b {
  display: block;
  font-size: 17px;
  font-weight: 820;
  color: var(--oc-text);
}

.st i {
  display: block;
  font-style: normal;
  font-size: 10px;
  color: var(--oc-text-3);
  margin-top: 1px;
}

.insp-list {
  padding: 4px 0;
}

.insp-row {
  width: 100%;
  display: flex;
  align-items: center;
  gap: 9px;
  padding: 7px 12px;
  border: 0;
  background: transparent;
  font-family: inherit;
  text-align: left;
  cursor: pointer;
}

.insp-row:hover {
  background: var(--oc-surface-soft);
}

.row-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  flex: none;
}

.row-name {
  font-size: 12px;
  font-weight: 650;
  color: var(--oc-text);
  flex: none;
}

.row-meta {
  margin-left: auto;
  font-size: 10px;
  color: var(--oc-text-3);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  max-width: 120px;
}

.insp-links {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 6px;
  padding: 10px;
}

.quick {
  padding: 8px 6px;
  border: 1px solid var(--oc-border);
  border-radius: 9px;
  background: var(--oc-surface-soft);
  font-family: inherit;
  font-size: 11px;
  font-weight: 650;
  color: var(--oc-text-2);
  cursor: pointer;
  transition: border-color 0.18s ease, color 0.18s ease, background-color 0.18s ease;
}

.quick:hover {
  border-color: color-mix(in srgb, var(--el-color-primary) 32%, transparent);
  color: var(--el-color-primary);
  background: color-mix(in srgb, var(--el-color-primary) 6%, transparent);
}

/* ---------- 响应式 ---------- */
@media (max-width: 1279px) {
  .inspector {
    display: none;
  }
}

@media (max-width: 1080px) {
  .tagline,
  .ws-text,
  .cmd-link {
    display: none;
  }
}

@media (max-width: 900px) {
  .ctx {
    display: none;
  }

  .main {
    padding: 18px 16px 32px;
  }

  .cmdbar {
    gap: 10px;
    padding: 0 12px;
  }
}

@media (max-width: 700px) {
  .nickname {
    display: none;
  }

  .search kbd {
    display: none;
  }
}

@media (max-width: 430px) {
  .credit-badge {
    display: none;
  }
}
</style>
