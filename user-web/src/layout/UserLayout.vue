<template>
  <div class="workbench">
    <!-- ========== 顶栏 ========== -->
    <header class="topbar">
      <div class="brand" @click="$router.push('/')">
        <img class="brand-logo" src="/logo-mark.png" alt="OCREATE" />
        <span class="brand-name">OCREATE</span>
      </div>

      <div v-if="auth.user" class="world-switch" @click="$router.push('/account')">
        <span class="ws-avatar">
          <img v-if="auth.user.avatarUrl" :src="auth.user.avatarUrl" :alt="auth.user.nickname || 'avatar'" />
          <template v-else>{{ initial }}</template>
        </span>
        <span class="ws-name">{{ auth.user.nickname || '创作者' }}</span>
        <span class="ws-plan">{{ planLabel }}</span>
      </div>

      <div class="searchbox" :class="{ focus: searchFocused }" @click="focusSearch">
        <span class="s-ico" v-html="ICON_SEARCH" />
        <input
          ref="searchInput"
          v-model="keyword"
          class="search-input"
          placeholder="搜索星域中的一切"
          @focus="searchFocused = true"
          @blur="searchFocused = false"
          @keyup.enter="doSearch"
        />
        <kbd>⌘ K</kbd>
      </div>

      <nav class="top-links">
        <router-link to="/pricing" class="top-link">定价与点数</router-link>
        <router-link to="/team" class="top-link">团队</router-link>
      </nav>

      <template v-if="auth.user">
        <span class="credit">
          <span class="credit-ico" v-html="ICON_SPARK" />
          {{ creditBalance }} ✦
        </span>
        <span class="avatar">
          <img v-if="auth.user.avatarUrl" :src="auth.user.avatarUrl" :alt="auth.user.nickname || 'avatar'" />
          <template v-else>{{ initial }}</template>
        </span>
        <button class="logout" @click="logout">退出</button>
      </template>
      <template v-else>
        <router-link to="/login"><el-button link>登录</el-button></router-link>
        <router-link to="/register"><el-button type="primary" size="small">注册</el-button></router-link>
      </template>
    </header>

    <div class="wb-grid">
      <!-- ========== 导航栏 ========== -->
      <aside class="navrail">
        <div class="nav-scroll">
          <div class="grp">观测台</div>
          <a
            v-for="item in workspaceItems"
            :key="item.path"
            class="navitem"
            :class="{ on: isActive(item.path) }"
            @click="go(item.path)"
          >
            <span class="nav-ico" v-html="item.icon" />
            <span class="nav-text">{{ item.label }}</span>
            <span v-if="item.badge" class="cnt">{{ item.badge }}</span>
          </a>

          <div class="grp grp-mt">创作台 · 星域</div>
          <div v-if="worlds.length" class="world-tree">
            <div v-for="world in worlds" :key="world.id" class="world-node">
              <button
                class="tree-world"
                :class="{ on: String(world.id) === worldId }"
                @click="openWorld(world)"
              >
                <span class="tree-caret">{{ String(world.id) === worldId ? '▾' : '▸' }}</span>
                <span class="tree-name">{{ world.name }}</span>
                <span class="tree-dot" />
              </button>
              <div v-if="String(world.id) === worldId" class="nav-sub">
                <a
                  v-for="sec in worldSections"
                  :key="sec.name"
                  class="navitem nav-sub-item"
                  :class="{ on: activeSection === sec.name }"
                  @click="go(sec.path)"
                >
                  <span class="nav-ico" v-html="sec.icon" />
                  <span class="nav-text">{{ sec.label }}</span>
                  <span v-if="sec.badge !== null" class="cnt">{{ sec.badge }}</span>
                </a>
              </div>
            </div>
          </div>
          <template v-else-if="currentWorld">
            <div class="tree-world on">
              <span class="tree-caret">▾</span>
              <span class="tree-name">{{ currentWorld.name }}</span>
            </div>
            <div class="nav-sub">
              <a
                v-for="sec in worldSections"
                :key="sec.name"
                class="navitem nav-sub-item"
                :class="{ on: activeSection === sec.name }"
                @click="go(sec.path)"
              >
                <span class="nav-ico" v-html="sec.icon" />
                <span class="nav-text">{{ sec.label }}</span>
                <span v-if="sec.badge !== null" class="cnt">{{ sec.badge }}</span>
              </a>
            </div>
          </template>
          <div v-else class="nav-empty">还没有星域，去世界星域抽一张</div>
        </div>

        <div class="nav-foot">
          <a class="navitem" :class="{ on: isActive('/account') }" @click="go('/account')">
            <span class="nav-ico" v-html="ICON_ACCOUNT" />
            <span class="nav-text">账户中心</span>
          </a>
          <div class="plan">
            <b>{{ planLabel }} · {{ planCode || 'FREE' }}</b>
            <i>点数用于 AI 占卜与灵感追问</i>
          </div>
        </div>
      </aside>

      <!-- ========== 画布 ========== -->
      <main class="canvas">
        <router-view />
      </main>
    </div>
  </div>
</template>

<script setup>
import { computed, nextTick, onBeforeUnmount, onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { getAccount, getCredits } from '@/api/account'
import { getWorld, pageWorlds } from '@/api/world'
import { pageCharacters } from '@/api/character'
import { listRelations } from '@/api/relation'
import { listTimeline } from '@/api/timeline'
import { listCodex } from '@/api/codex'
import { getToken } from '@/utils/auth'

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
const counts = ref({})
const loadingCounts = new Set()

const initial = computed(() => (auth.user?.nickname || 'OC').slice(0, 1))

const icon = (paths) =>
  `<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round">${paths}</svg>`

// 模板里直接内联引号会打断属性解析，这里统一走常量
const ICON_SEARCH = icon('<circle cx="11" cy="11" r="6.8"/><path d="m16.2 16.2 4 4"/>')
const ICON_ACCOUNT = icon('<circle cx="12" cy="8.5" r="3.6"/><path d="M4.5 20c0-3.6 3.2-6 7.5-6s7.5 2.4 7.5 6"/>')
const ICON_SPARK = icon('<path d="M12 2l1.8 5.2L19 9l-5.2 1.8L12 16l-1.8-5.2L5 9l5.2-1.8L12 2zM19 15l.8 2.2L22 18l-2.2.8L19 21l-.8-2.2L16 18l2.2-.8L19 15z"/>')

const workspaceItems = computed(() => [
  { path: '/', label: '星图首页', icon: icon('<path d="M3 10.5 12 3l9 7.5"/><path d="M5.5 9.5V20h13V9.5"/><path d="M9.5 20v-6h5v6"/>') },
  { path: '/worlds', label: '世界星域', icon: icon('<circle cx="12" cy="12" r="8.5"/><path d="M3.5 12h17"/><path d="M12 3.5c2.4 2.4 3.6 5.3 3.6 8.5S14.4 18.1 12 20.5c-2.4-2.4-3.6-5.3-3.6-8.5S9.6 5.9 12 3.5Z"/>'), badge: worlds.value.length || '' },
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
    mk('overview', '角色牌库', `/worlds/${id}`, c.characters ?? null, '<circle cx="9" cy="8.5" r="3.2"/><path d="M3.5 19.5c0-3 2.5-5 5.5-5s5.5 2 5.5 5"/><path d="M16 6.2a3 3 0 0 1 0 5.8"/><path d="M17.5 14.9c2 .7 3 2.2 3 4.6"/>'),
    mk('relations', '关系星图', `/worlds/${id}/relations`, c.relations ?? null, '<circle cx="6" cy="6.5" r="2.4"/><circle cx="18" cy="6.5" r="2.4"/><circle cx="12" cy="17.5" r="2.4"/><path d="M7.7 8.3 10.6 15.4"/><path d="M16.3 8.3 13.4 15.4"/><path d="M8.4 6.5h7.2"/>'),
    mk('timeline', '命运编年史', `/worlds/${id}/timeline`, c.events ?? null, '<circle cx="12" cy="12" r="8.5"/><path d="M12 7v5.2l3.4 2"/>'),
    mk('codex', '图鉴地图', `/worlds/${id}/codex`, c.codex ?? null, '<path d="M4 5.5A1.5 1.5 0 0 1 5.5 4H10a2 2 0 0 1 2 2 2 2 0 0 1 2-2h4.5A1.5 1.5 0 0 1 20 5.5v13a1.5 1.5 0 0 1-1.5 1.5H14a2 2 0 0 0-2 2 2 2 0 0 0-2-2H5.5A1.5 1.5 0 0 1 4 18.5Z"/><path d="M12 6v14"/>'),
    mk('share', '塔罗展示卡', `/worlds/${id}/share-card`, null, '<rect x="3.5" y="5" width="17" height="14" rx="2.5"/><circle cx="9" cy="10" r="1.8"/><path d="M4.5 17.5 10 12l3.5 3.5L16 13l3.5 4"/>'),
    mk('ai', 'AI 占卜', `/worlds/${id}/ai`, null, '<path d="M12 3.5 14.3 9l5.9.4-4.6 3.9 1.5 5.8L12 15.8 7 19.1l1.5-5.8L3.9 9.4 9.8 9Z"/>')
  ]
})

const planLabel = computed(() => {
  const plan = planCode.value || auth.user?.planCode
  return plan === 'LIFETIME' ? '买断版' : '免费版'
})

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
    return
  }
  try {
    currentWorld.value = await getWorld(id)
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
.workbench {
  width: 100%;
  max-width: 100vw;
  min-height: 100vh;
  padding: 14px 22px 40px;
  overflow-x: clip;
}

/* ---------- 顶栏 ---------- */
.topbar {
  position: sticky;
  top: 0;
  z-index: 30;
  display: flex;
  align-items: center;
  gap: 14px;
  height: 54px;
  padding: 0 18px;
  border: 1px solid var(--line);
  border-radius: var(--r-m);
  background: var(--bg-panel);
  backdrop-filter: blur(14px);
  -webkit-backdrop-filter: blur(14px);
}

.brand {
  display: flex;
  align-items: center;
  gap: 9px;
  flex: none;
  cursor: pointer;
}

.brand-logo {
  display: block;
  width: 30px;
  height: 30px;
  filter: drop-shadow(0 0 8px rgba(254, 235, 102, 0.35));
}

.brand-name {
  color: var(--tx-1);
  font-family: var(--serif);
  font-size: 16px;
  font-weight: 600;
  letter-spacing: 0.1em;
  white-space: nowrap;
}

.world-switch {
  display: flex;
  align-items: center;
  gap: 8px;
  flex: none;
  padding: 6px 12px 6px 6px;
  border: 1px solid var(--line-2);
  border-radius: 10px;
  background: rgba(0, 0, 0, 0.2);
  color: var(--tx-2);
  font-size: 12px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.2s var(--ease);
}

.world-switch:hover {
  border-color: var(--gold-line);
  color: var(--gold-2);
}

.ws-avatar,
.avatar {
  display: grid;
  place-items: center;
  flex: none;
  border-radius: 50%;
  background: linear-gradient(135deg, var(--gold-2), var(--nebula));
  color: #0a0818;
  font-weight: 700;
  overflow: hidden;
}

.ws-avatar {
  width: 24px;
  height: 24px;
  font-size: 10.5px;
}

.avatar {
  width: 28px;
  height: 28px;
  font-size: 11.5px;
  border: 1px solid rgba(255, 255, 255, 0.2);
}

.ws-avatar img,
.avatar img {
  display: block;
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.ws-name {
  max-width: 120px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.ws-plan {
  padding: 2px 7px;
  border: 1px solid var(--gold-line);
  border-radius: 999px;
  background: var(--gold-soft);
  color: var(--gold-2);
  font-family: var(--mono);
  font-size: 9.5px;
  white-space: nowrap;
}

.searchbox {
  display: flex;
  align-items: center;
  gap: 8px;
  width: 260px;
  margin-left: auto;
  padding: 9px 12px;
  border: 1px solid var(--line);
  border-radius: 10px;
  background: rgba(0, 0, 0, 0.2);
  color: var(--tx-4);
  font-size: 11.5px;
  cursor: text;
  transition: all 0.2s var(--ease);
}

.searchbox.focus {
  border-color: var(--gold);
  box-shadow: 0 0 0 3px var(--gold-soft);
}

.s-ico {
  width: 14px;
  height: 14px;
  flex: none;
  color: var(--tx-3);
}

.s-ico :deep(svg),
.nav-ico :deep(svg),
.credit-ico :deep(svg) {
  display: block;
  width: 100%;
  height: 100%;
}

.search-input {
  flex: 1;
  min-width: 0;
  border: 0;
  outline: none;
  background: transparent;
  color: var(--tx-1);
  font-family: inherit;
  font-size: 11.5px;
}

.search-input::placeholder {
  color: var(--tx-4);
}

.searchbox kbd {
  padding: 2px 6px;
  border: 1px solid var(--line-2);
  border-radius: 5px;
  color: var(--tx-3);
  font-family: var(--mono);
  font-size: 9px;
  white-space: nowrap;
}

.top-links {
  display: flex;
  align-items: center;
  gap: 2px;
  flex: none;
}

.top-link {
  padding: 7px 10px;
  border-radius: 8px;
  color: var(--tx-2);
  font-size: 12px;
  font-weight: 600;
  white-space: nowrap;
  transition: all 0.2s var(--ease);
}

.top-link:hover,
.top-link.router-link-active {
  background: rgba(217, 183, 120, 0.07);
  color: var(--gold-2);
}

.credit {
  display: flex;
  align-items: center;
  gap: 6px;
  flex: none;
  padding: 7px 12px;
  border: 1px solid var(--gold-line);
  border-radius: 999px;
  background: var(--gold-soft);
  color: var(--gold-2);
  font-size: 11px;
  font-weight: 700;
  white-space: nowrap;
}

.credit-ico {
  width: 13px;
  height: 13px;
  flex: none;
}

.logout {
  padding: 6px 8px;
  border: 0;
  border-radius: 8px;
  background: transparent;
  color: var(--tx-3);
  font-size: 12px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.2s var(--ease);
}

.logout:hover {
  background: rgba(244, 114, 182, 0.08);
  color: var(--rose);
}

/* ---------- 主体网格 ---------- */
.wb-grid {
  display: grid;
  grid-template-columns: 232px minmax(0, 1fr);
  gap: 18px;
  align-items: start;
  margin-top: 18px;
}

/* ---------- 导航栏 ---------- */
.navrail {
  position: sticky;
  top: 72px;
  display: flex;
  flex-direction: column;
  max-height: calc(100vh - 90px);
  padding: 16px 12px;
  border: 1px solid var(--line);
  border-radius: var(--r-l);
  background: var(--bg-panel);
  backdrop-filter: blur(14px);
  -webkit-backdrop-filter: blur(14px);
  box-shadow: var(--shadow);
}

.nav-scroll {
  flex: 1;
  min-height: 0;
  overflow-y: auto;
}

.grp {
  margin: 14px 0 8px;
  padding: 0 10px;
  color: var(--tx-4);
  font-family: var(--mono);
  font-size: 9px;
  letter-spacing: 0.14em;
  text-transform: uppercase;
}

.nav-scroll > .grp:first-child {
  margin-top: 0;
}

.navitem {
  position: relative;
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 12px;
  border-radius: 10px;
  color: var(--tx-2);
  font-size: 12px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.2s var(--ease);
}

.navitem:hover {
  background: rgba(124, 92, 246, 0.1);
  color: var(--tx-1);
}

.navitem.on {
  background: linear-gradient(90deg, var(--gold-soft), transparent);
  color: var(--gold-2);
  box-shadow: inset 2px 0 0 var(--gold);
}

.nav-ico {
  width: 16px;
  height: 16px;
  flex: none;
}

.nav-text {
  flex: 1;
  min-width: 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.cnt {
  margin-left: auto;
  color: var(--tx-4);
  font-family: var(--mono);
  font-size: 10px;
}

.navitem.on .cnt {
  color: var(--gold-2);
}

.world-tree {
  display: grid;
  gap: 2px;
}

.tree-world {
  display: flex;
  align-items: center;
  gap: 6px;
  width: 100%;
  padding: 8px 10px;
  border: 0;
  border-radius: 10px;
  background: transparent;
  color: var(--tx-2);
  font-family: inherit;
  font-size: 12px;
  font-weight: 650;
  text-align: left;
  cursor: pointer;
  transition: all 0.2s var(--ease);
}

.tree-world:hover {
  background: rgba(124, 92, 246, 0.1);
  color: var(--tx-1);
}

.tree-world.on {
  color: var(--gold-2);
}

.tree-caret {
  width: 10px;
  flex: none;
  color: var(--tx-4);
  font-size: 9px;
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
  flex: none;
  border-radius: 50%;
  background: var(--gold);
  box-shadow: 0 0 8px var(--gold);
  opacity: 0.7;
}

.tree-world.on .tree-dot {
  opacity: 1;
}

.nav-sub {
  margin: 2px 0 6px 14px;
  padding-left: 8px;
  border-left: 1px dashed var(--line-2);
}

.nav-sub-item {
  padding: 8px 10px;
  font-size: 11.5px;
}

.nav-empty {
  padding: 8px 10px;
  color: var(--tx-4);
  font-size: 11px;
  line-height: 1.6;
}

.nav-foot {
  flex: none;
  margin-top: 12px;
  padding-top: 12px;
  border-top: 1px solid var(--line);
}

.plan {
  margin-top: 10px;
  padding: 11px 12px;
  border: 1px solid var(--gold-line);
  border-radius: 12px;
  background:
    radial-gradient(120px 80px at 100% 0%, rgba(124, 92, 246, 0.25), transparent 70%),
    rgba(0, 0, 0, 0.25);
}

.plan b {
  display: block;
  color: var(--gold-2);
  font-size: 11.5px;
  font-weight: 750;
}

.plan i {
  display: block;
  margin-top: 3px;
  color: var(--tx-3);
  font-size: 10px;
  font-style: normal;
}

/* ---------- 画布 ---------- */
.canvas {
  min-width: 0;
  min-height: calc(100vh - 130px);
  padding: 6px 8px 24px;
}

/* ---------- 响应式 ---------- */
@media (max-width: 1180px) {
  .top-links,
  .ws-plan {
    display: none;
  }
}

@media (max-width: 900px) {
  .workbench {
    padding: 10px 12px 32px;
  }

  .topbar {
    gap: 10px;
    padding: 0 12px;
  }

  .brand-name,
  .ws-name,
  .searchbox kbd {
    display: none;
  }

  .searchbox {
    flex: 1;
    width: auto;
    min-width: 0;
  }

  .wb-grid {
    grid-template-columns: minmax(0, 1fr);
    gap: 12px;
    margin-top: 12px;
  }

  .navrail {
    position: static;
    flex-direction: row;
    align-items: center;
    max-height: none;
    padding: 8px;
    overflow-x: auto;
  }

  .nav-scroll {
    display: flex;
    align-items: center;
    gap: 4px;
    overflow: visible;
  }

  .grp,
  .world-tree,
  .nav-foot,
  .nav-empty {
    display: none;
  }

  .navitem {
    padding: 8px 10px;
    white-space: nowrap;
  }

  .canvas {
    padding: 2px 0 16px;
  }
}

@media (max-width: 560px) {
  .credit,
  .logout {
    display: none;
  }
}
</style>
