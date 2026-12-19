<template>
  <div class="dash">
    <header class="dash-head">
      <div class="head-copy">
        <p class="eyebrow">DASHBOARD · 创作台</p>
        <h1>{{ auth.user?.nickname || '创作者' }}，欢迎回来</h1>
        <p class="sub">把角色、关系与时间轴，收进一个世界。最近的世界与创作入口都在这里。</p>
        <LevelRing
          v-if="account"
          class="head-gamify"
          :level="progress.level"
          :title="progress.title"
          :current="progress.current"
          :need="progress.need"
          :percent="progress.percent"
        />
      </div>
      <div class="head-actions">
        <el-button type="primary" @click="$router.push('/worlds')">我的世界观</el-button>
        <el-button @click="$router.push('/pricing')">点数与权益</el-button>
      </div>
    </header>

    <div class="dash-grid">
      <main class="feed">
        <div class="section-head">
          <div>
            <h2>创作动态</h2>
            <p>最近编辑的世界 · 继续上一次的创作</p>
          </div>
          <span class="section-count">{{ worlds.length }} 个世界</span>
        </div>

        <div v-if="loading" class="loading">
          <span class="loading-spinner" />
          <span>正在读取创作台…</span>
        </div>

        <el-empty v-else-if="!worlds.length" description="还没有世界，先创建第一个世界观">
          <el-button type="primary" @click="$router.push('/worlds')">去创建</el-button>
        </el-empty>

        <template v-else>
          <article
            v-for="world in worlds"
            :key="world.id"
            class="feed-card"
            @click="openWorld(world)"
          >
            <div class="feed-meta">
              <span class="feed-avatar" :style="{ background: world.themeColor || 'var(--el-color-primary)' }">
                {{ (world.name || '世').slice(0, 1) }}
              </span>
              <span class="feed-author">{{ auth.user?.nickname || '创作者' }}</span>
              <span class="feed-dot">·</span>
              <span>{{ formatWhen(world.updateTime || world.createTime) }}</span>
              <span class="feed-type">WORLD_UPDATED</span>
            </div>
            <h3>更新了《{{ world.name }}》</h3>
            <p class="feed-summary">{{ world.tagline || '世界简介还没有填写。' }}</p>
            <div class="feed-foot">
              <span>{{ world.era || world.calendarName || '未设定纪元' }}</span>
              <span v-if="world.genreTags?.length">{{ world.genreTags.slice(0, 3).join(' · ') }}</span>
              <span class="feed-go">查看世界 →</span>
            </div>
          </article>
        </template>
      </main>

      <aside class="side">
        <section class="panel">
          <div class="panel-head">
            <h2>我的世界</h2>
            <button class="text-action" @click="$router.push('/worlds')">＋ 新建</button>
          </div>
          <div class="quick-worlds">
            <button
              v-for="world in worlds"
              :key="world.id"
              class="quick-world"
              @click="openWorld(world)"
            >
              <span class="quick-dot" :style="{ background: world.themeColor || 'var(--el-color-primary)' }" />
              <span class="quick-name">{{ world.name }}</span>
              <span class="quick-era">{{ world.era || '未设定' }}</span>
            </button>
            <button class="quick-world add" @click="$router.push('/worlds')">＋ 新建世界</button>
          </div>
        </section>

        <section class="panel">
          <div class="panel-head">
            <h2>创作旅程</h2>
            <span class="panel-hint">从设定到成品</span>
          </div>
          <ol class="journey">
            <li v-for="(step, index) in journey" :key="step.title" :class="step.status">
              <span class="journey-dot">{{ index + 1 }}</span>
              <span class="journey-body">
                <b>{{ step.title }}</b>
                <i>{{ step.desc }}</i>
              </span>
            </li>
          </ol>
        </section>

        <section class="panel account-panel">
          <div class="panel-head">
            <h2>账户概览</h2>
            <span class="panel-hint">{{ account?.planCode === 'LIFETIME' ? '买断版' : '免费版' }}</span>
          </div>
          <div class="account-stats">
            <div><b>{{ worlds.length }}</b><span>世界</span></div>
            <div><b>{{ formatStorage(account?.storageUsed) }}</b><span>已用存储</span></div>
            <div><b>{{ creditBalance }}</b><span>点数</span></div>
          </div>
          <button class="account-link" @click="$router.push('/account')">进入账户中心 →</button>
        </section>
      </aside>
    </div>

    <AchievementWall v-if="account" :items="achievements" />
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { getAccount } from '@/api/account'
import { pageWorlds } from '@/api/world'
import LevelRing from '@/components/gamify/LevelRing.vue'
import AchievementWall from '@/components/gamify/AchievementWall.vue'
import { accountAchievements, accountProgress } from '@/utils/gamify'

const auth = useAuthStore()
const router = useRouter()
const worlds = ref([])
const account = ref(null)
const loading = ref(true)

const progress = computed(() => accountProgress(account.value))
const achievements = computed(() => accountAchievements(account.value))

const creditBalance = computed(() => {
  const value = account.value?.credits
  if (typeof value === 'number') return value
  return Number(value?.balance || 0)
})

const journey = computed(() => {
  const hasWorld = worlds.value.length > 0
  return [
    { title: '建地基', desc: '创建世界，定下时代与规则', status: hasWorld ? 'done' : 'current' },
    { title: '捏泥人', desc: '角色档案、相册与关系', status: hasWorld ? 'current' : '' },
    { title: '连关系', desc: '关系图、时间轴与图鉴地图', status: '' },
    { title: '出成品', desc: '展示卡、公开分享与导出', status: '' },
    { title: '做检查', desc: 'AI 一致性检查与灵感追问', status: '' }
  ]
})

function openWorld(world) {
  router.push(`/worlds/${world.id}`)
}

function formatWhen(value) {
  if (!value) return '刚刚'
  const date = new Date(String(value).replace(' ', 'T'))
  if (Number.isNaN(date.getTime())) return '最近'
  const diff = Date.now() - date.getTime()
  if (diff < 60 * 1000) return '刚刚'
  if (diff < 60 * 60 * 1000) return `${Math.floor(diff / 60000)} 分钟前`
  if (diff < 24 * 60 * 60 * 1000) return `${Math.floor(diff / 3600000)} 小时前`
  if (diff < 7 * 24 * 60 * 60 * 1000) return `${Math.floor(diff / 86400000)} 天前`
  return date.toLocaleDateString('zh-CN', { month: 'numeric', day: 'numeric' })
}

function formatStorage(bytes) {
  if (!bytes) return '0 MB'
  const mb = bytes / 1024 / 1024
  return mb >= 1024 ? `${(mb / 1024).toFixed(1)} GB` : `${mb.toFixed(1)} MB`
}

onMounted(async () => {
  try {
    const [page, accountData] = await Promise.all([
      pageWorlds({ current: 1, size: 20 }),
      getAccount().catch(() => null)
    ])
    worlds.value = Array.isArray(page?.records) ? page.records : []
    account.value = accountData
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.dash {
  container-type: inline-size;
  max-width: 1180px;
  margin: 0 auto;
  padding: 8px 4px 48px;
}

.dash-head {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 22px;
  margin-bottom: 24px;
  flex-wrap: wrap;
}

.eyebrow {
  margin: 0 0 8px;
  color: var(--el-color-primary);
  font-size: 10px;
  font-weight: 750;
  letter-spacing: 0.14em;
}

.dash-head h1 {
  margin: 0;
  color: var(--oc-text);
  font-size: 28px;
  line-height: 1.2;
  letter-spacing: -0.04em;
}

.sub {
  max-width: 560px;
  margin: 10px 0 0;
  color: var(--oc-text-2);
  font-size: 12px;
  line-height: 1.8;
}

.head-gamify {
  margin-top: 16px;
}

.head-actions {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.dash-grid {
  display: grid;
  grid-template-columns: minmax(0, 1.55fr) minmax(250px, 0.82fr);
  gap: 18px;
  align-items: start;
}

.feed,
.side {
  min-width: 0;
}

.section-head,
.panel-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 12px;
}

.section-head {
  margin-bottom: 12px;
}

.section-head h2,
.panel-head h2 {
  margin: 0;
  color: var(--oc-text);
  font-size: 15px;
  letter-spacing: -0.02em;
}

.section-head p,
.panel-hint {
  margin: 4px 0 0;
  color: var(--oc-text-3);
  font-size: 10.5px;
}

.section-count {
  color: var(--oc-text-3);
  font-family: var(--mono, ui-monospace, monospace);
  font-size: 10px;
  white-space: nowrap;
}

.loading {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 32px;
  color: var(--oc-text-3);
  font-size: 12px;
}

.loading-spinner {
  width: 13px;
  height: 13px;
  border: 2px solid var(--oc-border-strong);
  border-top-color: var(--el-color-primary);
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.feed-card {
  margin-bottom: 10px;
  padding: 16px 17px;
  border: 1px solid var(--oc-border);
  border-radius: 13px;
  background: #fff;
  box-shadow: var(--oc-shadow-xs);
  cursor: pointer;
  transition: transform 0.2s var(--ease), box-shadow 0.2s var(--ease), border-color 0.2s var(--ease);
}

.feed-card:hover {
  transform: translateY(-2px);
  border-color: color-mix(in srgb, var(--el-color-primary) 32%, transparent);
  box-shadow: var(--oc-shadow);
}

.feed-meta {
  display: flex;
  align-items: center;
  gap: 7px;
  color: var(--oc-text-3);
  font-size: 10px;
}

.feed-avatar {
  display: grid;
  width: 21px;
  height: 21px;
  place-items: center;
  border-radius: 50%;
  color: #fff;
  font-size: 9px;
  font-weight: 800;
}

.feed-author {
  color: var(--oc-text-2);
  font-weight: 650;
}

.feed-type {
  margin-left: auto;
  padding: 3px 7px;
  border-radius: 5px;
  background: color-mix(in srgb, var(--el-color-primary) 8%, transparent);
  color: var(--el-color-primary);
  font-family: var(--mono, ui-monospace, monospace);
  font-size: 8px;
}

.feed-card h3 {
  margin: 11px 0 0;
  color: var(--oc-text);
  font-size: 14px;
  letter-spacing: -0.02em;
}

.feed-summary {
  margin: 6px 0 0;
  color: var(--oc-text-2);
  font-size: 11px;
  line-height: 1.7;
}

.feed-foot {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-top: 12px;
  color: var(--oc-text-3);
  font-size: 9.5px;
}

.feed-go {
  margin-left: auto;
  color: var(--el-color-primary);
  font-weight: 700;
}

.panel {
  margin-bottom: 12px;
  padding: 15px;
  border: 1px solid var(--oc-border);
  border-radius: 13px;
  background: #fff;
  box-shadow: var(--oc-shadow-xs);
}

.panel-head {
  align-items: center;
  margin-bottom: 10px;
}

.text-action {
  border: 0;
  background: transparent;
  color: var(--el-color-primary);
  font: inherit;
  font-size: 10px;
  font-weight: 700;
  cursor: pointer;
}

.quick-worlds {
  display: grid;
  gap: 4px;
}

.quick-world {
  display: flex;
  align-items: center;
  gap: 8px;
  width: 100%;
  padding: 8px 9px;
  border: 0;
  border-radius: 8px;
  background: var(--oc-surface-soft);
  color: var(--oc-text-2);
  font: inherit;
  font-size: 10.5px;
  text-align: left;
  cursor: pointer;
}

.quick-world:hover {
  background: color-mix(in srgb, var(--el-color-primary) 7%, transparent);
}

.quick-dot {
  width: 7px;
  height: 7px;
  border-radius: 50%;
  flex: none;
}

.quick-name {
  flex: 1;
  min-width: 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.quick-era {
  color: var(--oc-text-3);
  font-size: 9px;
}

.quick-world.add {
  justify-content: center;
  border: 1px dashed var(--oc-border-strong);
  background: transparent;
  color: var(--el-color-primary);
  font-weight: 650;
}

.journey {
  display: grid;
  gap: 0;
  margin: 0;
  padding: 0;
  list-style: none;
}

.journey li {
  display: flex;
  align-items: flex-start;
  gap: 9px;
  padding: 8px 0;
  color: var(--oc-text-3);
  font-size: 10.5px;
}

.journey-dot {
  display: grid;
  width: 18px;
  height: 18px;
  place-items: center;
  flex: none;
  border: 1px solid var(--oc-border-strong);
  border-radius: 50%;
  background: #fff;
  color: var(--oc-text-3);
  font-size: 8px;
  font-weight: 700;
}

.journey-body {
  display: grid;
  gap: 2px;
}

.journey-body b {
  color: var(--oc-text-2);
  font-size: 10.5px;
}

.journey-body i {
  color: var(--oc-text-3);
  font-size: 9.5px;
  font-style: normal;
}

.journey li.done .journey-dot,
.journey li.current .journey-dot {
  border-color: var(--el-color-primary);
  background: var(--el-color-primary);
  color: #fff;
}

.journey li.current .journey-body b {
  color: var(--el-color-primary);
}

.journey li.current .journey-dot {
  box-shadow: 0 0 0 3px color-mix(in srgb, var(--el-color-primary) 16%, transparent);
}

.account-stats {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 6px;
  padding: 4px 0 10px;
  text-align: center;
}

.account-stats div {
  display: grid;
  gap: 2px;
}

.account-stats b {
  color: var(--oc-text);
  font-family: var(--mono, ui-monospace, monospace);
  font-size: 15px;
}

.account-stats span {
  color: var(--oc-text-3);
  font-size: 9px;
}

.account-link {
  border: 0;
  background: transparent;
  color: var(--el-color-primary);
  font: inherit;
  font-size: 10px;
  font-weight: 700;
  cursor: pointer;
}

/* 断点跟随内容区实际宽度：ATLAS 外壳会吃掉约 490px，视口断点不再准确 */
@container (max-width: 820px) {
  .dash-grid {
    grid-template-columns: minmax(0, 1fr);
  }

  .side {
    display: grid;
    grid-template-columns: 1fr 1fr;
    gap: 12px;
  }

  .panel {
    margin-bottom: 0;
  }
}

@container (max-width: 520px) {
  .dash-head h1 {
    font-size: 23px;
  }

  .side {
    grid-template-columns: 1fr;
  }
}
</style>
