<template>
  <div class="dash">
    <!-- ========== 英雄区 ========== -->
    <section class="oc-hero">
      <span class="oc-corner tl"></span>
      <span class="oc-corner br"></span>

      <div class="hero-copy">
        <div class="oc-mini-label">欢迎回来，{{ auth.user?.nickname || '观星者' }} · {{ greeting }}</div>
        <h1>你的星河，<em>等待被书写</em></h1>
        <p>每一张塔罗牌，都是一个尚未诞生的角色。从一张牌开始，铺开属于你的世界观星图。</p>

        <div class="cta">
          <el-button type="primary" @click="continueCreate">继续创作</el-button>
          <el-button @click="$router.push('/worlds')">新建世界</el-button>
        </div>

        <div class="stat-row">
          <div class="stat">
            <b>{{ pad(account?.worldCount ?? worlds.length) }}</b>
            <span>世界星域</span>
          </div>
          <div class="stat">
            <b>{{ pad(account?.characterCount ?? 0) }}</b>
            <span>角色之牌</span>
          </div>
          <div class="stat">
            <b>{{ pad(account?.workspaceCount ?? 0) }}</b>
            <span>工作区</span>
          </div>
          <div class="stat">
            <b>{{ creditBalance }}</b>
            <span>点数 ✦</span>
          </div>
        </div>

        <LevelRing
          v-if="account"
          class="hero-level"
          :level="progress.level"
          :title="progress.title"
          :current="progress.current"
          :need="progress.need"
          :percent="progress.percent"
        />
      </div>

      <svg class="hero-decor oc-orbit-ring" viewBox="0 0 200 200" fill="none" stroke="var(--gold)" aria-hidden="true">
        <circle cx="100" cy="100" r="90" stroke-dasharray="1 6" />
        <path d="M100 20l8 22 22 8-22 8-8 22-8-22-22-8 22-8 8-22z" fill="var(--gold)" stroke="none" opacity=".8" />
        <circle cx="100" cy="100" r="40" stroke="var(--nebula-2)" />
      </svg>
    </section>

    <!-- ========== 创作闭环 + 最近凝望 ========== -->
    <div class="grid-2">
      <section class="oc-panel oc-pad">
        <h3>
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round">
            <path d="M12 2l1.8 5.2L19 9l-5.2 1.8L12 16l-1.8-5.2L5 9l5.2-1.8L12 2zM19 15l.8 2.2L22 18l-2.2.8L19 21l-.8-2.2L16 18l2.2-.8L19 15z" />
          </svg>
          创作闭环 · 五步成星
        </h3>
        <p class="oc-muted">从第一缕星光，到一张完整的塔罗牌阵</p>

        <div
          v-for="(step, index) in journey"
          :key="step.title"
          class="oc-step is-clickable"
          :class="{ done: step.status === 'done' }"
          @click="goStep(step)"
        >
          <span class="sn">{{ step.status === 'done' ? '✓' : ROMAN[index] }}</span>
          <div class="st">
            <b>{{ pad(index + 1) }} · {{ step.title }}</b>
            <span>{{ step.desc }}</span>
          </div>
          <span class="go">{{ stepLabel(step.status) }}</span>
        </div>

        <div class="oc-progress-mini">
          <i :style="{ width: progressPercent + '%' }" />
        </div>
      </section>

      <section class="oc-panel oc-pad">
        <h3>
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round">
            <path d="M20 14.5A8.5 8.5 0 019.5 4 8.5 8.5 0 1020 14.5z" />
          </svg>
          最近凝望
        </h3>
        <p class="oc-muted">上次停留的星域</p>

        <div v-if="loading" class="loading">
          <span class="loading-spinner" />
          <span>正在读取星图…</span>
        </div>

        <el-empty v-else-if="!worlds.length" description="还没有星域，先抽出第一个世界">
          <el-button type="primary" @click="$router.push('/worlds')">去创建</el-button>
        </el-empty>

        <template v-else>
          <div
            v-for="(world, index) in recentWorlds"
            :key="world.id"
            class="oc-world-mini"
            @click="openWorld(world)"
          >
            <div class="cover" :style="coverStyle(world, index)" />
            <div class="mini-text">
              <b>{{ world.name }}</b>
              <span>{{ world.era || world.calendarName || '未设定纪元' }} · 更新于 {{ formatWhen(world.updateTime || world.createTime) }}</span>
            </div>
          </div>
          <button class="see-all" @click="$router.push('/worlds')">查看全部星域 →</button>
        </template>
      </section>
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
import { listRelations } from '@/api/relation'
import LevelRing from '@/components/gamify/LevelRing.vue'
import AchievementWall from '@/components/gamify/AchievementWall.vue'
import { accountAchievements, accountProgress } from '@/utils/gamify'

const ROMAN = ['I', 'II', 'III', 'IV', 'V']
const COVERS = [
  'linear-gradient(135deg, var(--nebula), var(--cyan))',
  'linear-gradient(135deg, var(--rose), var(--nebula))',
  'linear-gradient(135deg, var(--gold-3), var(--cyan))',
  'linear-gradient(135deg, var(--mint), var(--nebula))',
  'linear-gradient(135deg, var(--amber), var(--rose))'
]

const auth = useAuthStore()
const router = useRouter()
const worlds = ref([])
const account = ref(null)
const loading = ref(true)
const latestRelations = ref(0)

const progress = computed(() => accountProgress(account.value))
const achievements = computed(() => accountAchievements(account.value))

const creditBalance = computed(() => {
  const value = account.value?.credits
  if (typeof value === 'number') return value
  return Number(value?.balance || 0)
})

const greeting = computed(() => {
  const hour = new Date().getHours()
  if (hour < 6) return 'GOOD NIGHT'
  if (hour < 12) return 'GOOD MORNING'
  if (hour < 18) return 'GOOD AFTERNOON'
  return 'GOOD EVENING'
})

const latestWorld = computed(() => worlds.value[0] || null)
const recentWorlds = computed(() => worlds.value.slice(0, 6))

const journey = computed(() => {
  const hasWorld = Number(account.value?.worldCount ?? worlds.value.length) > 0
  const hasCharacter = Number(account.value?.characterCount || 0) > 0
  const hasRelation = latestRelations.value > 0
  return [
    { title: '立世界地基', desc: '创建世界，定下时代与规则', status: hasWorld ? 'done' : 'current', to: '/worlds' },
    { title: '抽角色之牌', desc: '为角色赋予档案、头像与灵魂', status: hasCharacter ? 'done' : hasWorld ? 'current' : '', to: worldPath('') },
    { title: '连命运羁绊', desc: '在星图上牵引关系与阵营', status: hasRelation ? 'done' : hasCharacter ? 'current' : '', to: worldPath('/relations') },
    { title: '出塔罗成品', desc: '生成展示卡并公开分享', status: '', to: worldPath('/share-card') },
    { title: '占卜做检查', desc: 'AI 一致性检查与灵感追问', status: '', to: worldPath('/ai') }
  ]
})

const progressPercent = computed(() => {
  const total = journey.value.length
  const done = journey.value.filter((step) => step.status === 'done').length
  const current = journey.value.some((step) => step.status === 'current') ? 0.5 : 0
  return Math.round(((done + current) / total) * 100)
})

function pad(value) {
  return String(value ?? 0).padStart(2, '0')
}

function worldPath(suffix) {
  return latestWorld.value ? `/worlds/${latestWorld.value.id}${suffix}` : '/worlds'
}

function stepLabel(status) {
  if (status === 'done') return '已完成'
  if (status === 'current') return '继续 →'
  return '待解锁'
}

function goStep(step) {
  router.push(step.to)
}

function continueCreate() {
  router.push(latestWorld.value ? `/worlds/${latestWorld.value.id}` : '/worlds')
}

function openWorld(world) {
  router.push(`/worlds/${world.id}`)
}

function coverStyle(world, index) {
  if (world.coverUrl) {
    return {
      backgroundImage: `url(${world.coverUrl})`,
      backgroundSize: 'cover',
      backgroundPosition: 'center'
    }
  }
  return { background: COVERS[index % COVERS.length] }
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

onMounted(async () => {
  try {
    const [page, accountData] = await Promise.all([
      pageWorlds({ current: 1, size: 20 }),
      getAccount().catch(() => null)
    ])
    worlds.value = Array.isArray(page?.records) ? page.records : []
    account.value = accountData
    if (latestWorld.value) {
      const relations = await listRelations(latestWorld.value.id).catch(() => [])
      latestRelations.value = Array.isArray(relations) ? relations.length : Number(relations?.total || 0)
    }
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.dash {
  max-width: 1180px;
  margin: 0 auto;
}

.hero-copy {
  position: relative;
  z-index: 2;
  min-width: 0;
}

.hero-decor {
  position: absolute;
  top: 50%;
  right: 40px;
  width: 220px;
  height: 220px;
  opacity: 0.6;
  transform: translateY(-50%);
  pointer-events: none;
}

.hero-level {
  margin-top: 20px;
}

.grid-2 {
  display: grid;
  grid-template-columns: 1.4fr minmax(0, 1fr);
  gap: 18px;
  align-items: start;
  margin-top: 18px;
}

.oc-step.is-clickable {
  cursor: pointer;
  transition: transform 0.2s var(--ease);
}

.oc-step.is-clickable:hover {
  transform: translateX(3px);
}

.oc-step.is-clickable:hover .go {
  color: #fff3d0;
}

.mini-text {
  min-width: 0;
}

.mini-text b {
  display: block;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.mini-text span {
  display: block;
  margin-top: 2px;
}

.see-all {
  width: 100%;
  margin-top: 14px;
  padding: 9px 12px;
  border: 1px solid var(--line-2);
  border-radius: 10px;
  background: var(--bg-glass);
  color: var(--tx-2);
  font-size: 11px;
  font-weight: 650;
  cursor: pointer;
  transition: all 0.2s var(--ease);
}

.see-all:hover {
  border-color: var(--gold-line);
  color: var(--gold-2);
}

.loading {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 32px 0;
  color: var(--tx-3);
  font-size: 12px;
}

.loading-spinner {
  width: 13px;
  height: 13px;
  border: 2px solid var(--line-2);
  border-top-color: var(--gold);
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
}

@keyframes spin {
  to {
    transform: rotate(360deg);
  }
}

@media (max-width: 1100px) {
  .grid-2 {
    grid-template-columns: minmax(0, 1fr);
  }

  .hero-decor {
    display: none;
  }
}

@media (max-width: 640px) {
  .oc-hero {
    padding: 26px 22px;
  }

  .oc-hero h1 {
    font-size: 26px;
  }
}
</style>
