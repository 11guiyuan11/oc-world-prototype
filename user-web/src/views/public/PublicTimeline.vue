<template>
  <div class="public-timeline" :style="{ '--public-theme': data?.themeColor || '#7c3aed' }">
    <header class="public-top">
      <div class="brand" @click="$router.push('/')">
        <span class="logo">OC</span>
        <span>OCREATE</span>
      </div>
      <div class="top-right">
        <span v-if="data">浏览 {{ data.viewCount }} 次</span>
        <router-link to="/" class="home-link">进入创作平台 →</router-link>
      </div>
    </header>

    <div v-if="loading" class="public-loading">
      <div class="loading-pulse" />
      <p>正在展开这本编年史…</p>
    </div>

    <div v-else-if="error" class="public-error">
      <el-result icon="warning" title="编年史不存在" :sub-title="error">
        <template #extra>
          <el-button type="primary" @click="$router.push('/')">返回 OCREATE</el-button>
        </template>
      </el-result>
    </div>

    <main v-else-if="data" class="public-main">
      <section class="hero">
        <div class="hero-grid" />
        <div class="hero-content">
          <div class="hero-kicker">OCREATE · CHRONICLE</div>
          <p class="hero-world">{{ data.worldName }} <span v-if="data.worldTagline">· {{ data.worldTagline }}</span></p>
          <h1>{{ data.title }}</h1>
          <p v-if="data.subtitle" class="hero-subtitle">{{ data.subtitle }}</p>
          <div class="hero-meta">
            <span v-if="data.calendarName">{{ data.calendarName }}</span>
            <span>{{ publicEvents.length }} 个事件</span>
            <span>{{ data.eras?.length || 0 }} 个纪元</span>
            <span v-if="data.watermark">由 OCREATE 生成</span>
          </div>
        </div>
        <div class="hero-emblem">
          <span>{{ worldInitial }}</span>
        </div>
      </section>

      <div class="public-body">
        <div class="public-toolbar">
          <el-input v-model="keyword" clearable placeholder="搜索标题、描述、角色" class="public-search" />
          <el-select v-model="eventType" clearable placeholder="全部类型" class="public-select">
            <el-option v-for="type in EVENT_TYPES" :key="type.value" :label="`${type.icon} ${type.label}`" :value="type.value" />
          </el-select>
          <el-select v-model="eraId" clearable placeholder="全部纪元" class="public-select">
            <el-option v-for="era in data.eras || []" :key="era.id" :label="era.name" :value="era.id" />
          </el-select>
          <span class="public-count">{{ filteredEvents.length }} / {{ publicEvents.length }}</span>
        </div>

        <div v-if="!filteredEvents.length" class="public-empty">
          <el-empty description="当前筛选下没有事件" />
        </div>

        <div v-else class="public-layout">
          <aside class="public-index">
            <div class="public-index-title">纪年索引</div>
            <div v-for="group in indexGroups" :key="group.key" class="public-index-era">
              <div class="public-era-name" :style="{ color: group.era.color }">
                <i :style="{ background: group.era.color }" />
                {{ group.era.name }}
              </div>
              <button
                v-for="year in group.years"
                :key="year.key"
                :class="{ active: activeKey === year.key }"
                @click="scrollToYear(year)"
              >
                <span>{{ year.year }}</span>
                <em>{{ year.events.length }}</em>
              </button>
            </div>
          </aside>

          <div class="public-chronicle">
            <section v-for="group in timelineGroups" :key="group.key" class="public-era-section">
              <div class="public-era-banner" :style="{ '--era-color': group.era.color }">
                <div>
                  <div class="public-era-kicker">ERA · 纪元</div>
                  <h2>{{ group.era.name }}</h2>
                  <p v-if="group.era.description">{{ group.era.description }}</p>
                </div>
                <span v-if="group.era.id" class="public-era-range">{{ group.era.startYear }} — {{ group.era.endYear }}</span>
              </div>

              <template v-for="year in group.years" :key="year.key">
                <div v-if="year.gapYears > 0" class="public-gap">{{ year.gapYears }} 年空白</div>
                <section :id="`public-year-${year.key}`" class="public-year-section" :data-public-key="year.key">
                  <header class="public-year-head">
                    <span class="public-year-dot" :style="{ borderColor: group.era.color }" />
                    <b>{{ year.year }}</b>
                    <span>{{ data.calendarName || '纪年' }}</span>
                  </header>
                  <div class="public-event-list">
                    <div v-for="event in year.events" :key="event.id" class="public-event-row">
                      <TimelineEventCard
                        :event="event"
                        :characters="allCharacters"
                        :era="group.era"
                        :marker-name="event.locationName"
                        density="comfortable"
                        readonly
                        @open="openEvent"
                      />
                    </div>
                  </div>
                </section>
              </template>
            </section>
          </div>
        </div>
      </div>

      <footer class="public-footer">
        <span>{{ data.worldName }} · {{ data.title }}</span>
        <span>由 OCREATE 生成 · 只读分享</span>
        <router-link to="/">创建你的世界观 →</router-link>
      </footer>
    </main>

    <TimelineEventDrawer
      v-model="drawerVisible"
      :event="selectedEvent"
      :world="null"
      :characters="allCharacters"
      :eras="data?.eras || []"
      :all-events="publicEvents"
      :codex-list="[]"
      :markers="[]"
      :prev="prevEvent"
      :next="nextEvent"
      readonly
      @prev="goRelative(-1)"
      @next="goRelative(1)"
    />
  </div>
</template>

<script setup>
import { computed, nextTick, onBeforeUnmount, onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import TimelineEventCard from '@/components/timeline/TimelineEventCard.vue'
import TimelineEventDrawer from '@/components/timeline/TimelineEventDrawer.vue'
import { getPublicTimeline } from '@/api/timeline'
import { EVENT_TYPES } from '@/utils/timeline'

const route = useRoute()
const loading = ref(true)
const error = ref('')
const data = ref(null)
const keyword = ref('')
const eventType = ref('')
const eraId = ref(null)
const drawerVisible = ref(false)
const selectedEvent = ref(null)
const activeKey = ref(null)
let scrollHandler
let scrollFrame

const publicEvents = computed(() =>
  (data.value?.events || []).map((event) => ({
    ...event,
    characterIds: (event.characters || []).map((character) => character.id)
  }))
)

const allCharacters = computed(() => {
  const map = new Map()
  for (const event of publicEvents.value) {
    for (const character of event.characters || []) {
      if (!map.has(character.id)) map.set(character.id, character)
    }
  }
  return [...map.values()]
})

const filteredEvents = computed(() => {
  const query = keyword.value.trim().toLowerCase()
  return publicEvents.value.filter((event) => {
    if (eventType.value && event.eventType !== eventType.value) return false
    if (eraId.value && event.eraId !== eraId.value) return false
    if (query) {
      const text = [
        event.title,
        event.description,
        ...(event.tags || []),
        ...(event.characters || []).map((character) => character.name)
      ]
        .join(' ')
        .toLowerCase()
      if (!text.includes(query)) return false
    }
    return true
  })
})

const timelineGroups = computed(() => {
  const groups = new Map()
  for (const event of filteredEvents.value) {
    const era = (data.value?.eras || []).find((item) => item.id === event.eraId)
      || (data.value?.eras || []).find(
        (item) => event.calendarYear >= item.startYear && event.calendarYear <= item.endYear
      )
      || { id: null, name: '其他纪事', color: '#94a3b8', startYear: 0, endYear: 0, description: '' }
    const key = era.id ? `era-${era.id}` : 'other'
    if (!groups.has(key)) groups.set(key, { key, era, events: [] })
    groups.get(key).events.push(event)
  }
  return [...groups.values()].map((group) => {
    const byYear = new Map()
    for (const event of group.events) {
      if (!byYear.has(event.calendarYear)) byYear.set(event.calendarYear, [])
      byYear.get(event.calendarYear).push(event)
    }
    const years = [...byYear.entries()]
      .sort(([a], [b]) => a - b)
      .map(([year, events], index, list) => {
        const previous = index > 0 ? list[index - 1][0] : null
        return {
          key: `${group.key}-${year}`,
          year,
          events: events.slice().sort((a, b) => (a.sortOrder || 0) - (b.sortOrder || 0) || a.id - b.id),
          gapYears: previous === null ? 0 : Math.max(0, year - previous - 1)
        }
      })
    return { ...group, years }
  })
})

const indexGroups = computed(() =>
  timelineGroups.value.map((group) => ({
    key: group.key,
    era: group.era,
    years: group.years.filter((year) => year.events.length)
  }))
)

const worldInitial = computed(() => (data.value?.worldName || 'OC').slice(0, 1))
const prevEvent = computed(() => relativeEvent(-1))
const nextEvent = computed(() => relativeEvent(1))

function openEvent(event) {
  selectedEvent.value = event
  drawerVisible.value = true
}

function relativeEvent(offset) {
  if (!selectedEvent.value) return null
  const index = filteredEvents.value.findIndex((event) => event.id === selectedEvent.value.id)
  if (index < 0) return null
  return filteredEvents.value[index + offset] || null
}

function goRelative(offset) {
  const event = relativeEvent(offset)
  if (event) openEvent(event)
}

function scrollToYear(entry) {
  const element = document.getElementById(`public-year-${entry.key}`)
  if (element) {
    activeKey.value = entry.key
    element.scrollIntoView({ behavior: 'smooth', block: 'start' })
  }
}

function updateActive() {
  const sections = [...document.querySelectorAll('[data-public-key]')]
  if (!sections.length) return
  const threshold = 150
  let current = sections[0]
  for (const section of sections) {
    if (section.getBoundingClientRect().top <= threshold) current = section
    else break
  }
  if (current?.dataset.publicKey) activeKey.value = current.dataset.publicKey
}

function setupScrollTracking() {
  scrollHandler = () => {
    if (scrollFrame) return
    scrollFrame = requestAnimationFrame(() => {
      scrollFrame = null
      updateActive()
    })
  }
  window.addEventListener('scroll', scrollHandler, { passive: true })
}

onMounted(async () => {
  try {
    data.value = await getPublicTimeline(route.params.slug)
    await nextTick()
    setupScrollTracking()
    updateActive()
  } catch (e) {
    error.value = e?.response?.data?.message || '链接不存在或已关闭'
  } finally {
    loading.value = false
  }
})

onBeforeUnmount(() => {
  if (scrollHandler) window.removeEventListener('scroll', scrollHandler)
  if (scrollFrame) cancelAnimationFrame(scrollFrame)
})
</script>

<style scoped>
.public-timeline {
  min-height: 100vh;
  color: #1e293b;
  background:
    radial-gradient(circle at 12% 0%, rgba(124, 58, 237, 0.06), transparent 34%),
    #f5f2eb;
}

.public-top {
  position: relative;
  z-index: 2;
  display: flex;
  align-items: center;
  justify-content: space-between;
  max-width: 1180px;
  margin: 0 auto;
  padding: 20px 24px;
  color: #78716c;
}

.brand {
  display: flex;
  align-items: center;
  gap: 9px;
  color: #1c1917;
  font-size: 14px;
  font-weight: 800;
  letter-spacing: 0.08em;
  cursor: pointer;
}

.logo {
  display: grid;
  place-items: center;
  width: 30px;
  height: 30px;
  border-radius: 8px;
  background: linear-gradient(135deg, var(--public-theme), #4f46e5);
  font-size: 11px;
}

.top-right {
  display: flex;
  align-items: center;
  gap: 16px;
  font-size: 10px;
  color: #a8a29e;
}

.home-link {
  color: var(--public-theme);
}

.hero {
  position: relative;
  max-width: 1180px;
  min-height: 310px;
  margin: 0 auto;
  padding: 62px 72px 66px;
  overflow: hidden;
  border-radius: 24px;
  color: #fff;
  background:
    radial-gradient(circle at 85% 20%, color-mix(in srgb, var(--public-theme) 40%, transparent), transparent 36%),
    linear-gradient(135deg, #0b1020, #151a33 62%, #1d1535);
}

.hero-grid {
  position: absolute;
  inset: 0;
  opacity: 0.5;
  background-image:
    linear-gradient(rgba(148, 163, 184, 0.1) 1px, transparent 1px),
    linear-gradient(90deg, rgba(148, 163, 184, 0.1) 1px, transparent 1px);
  background-size: 54px 54px;
  mask-image: linear-gradient(90deg, #000, transparent 75%);
}

.hero-content {
  position: relative;
  z-index: 1;
  max-width: 760px;
}

.hero-kicker {
  margin-bottom: 14px;
  color: color-mix(in srgb, var(--public-theme) 72%, #f8fafc);
  font-size: 9px;
  font-weight: 750;
  letter-spacing: 0.2em;
}

.hero-world {
  margin: 0 0 8px;
  color: #a5b4fc;
  font-size: 12px;
}

.hero-world span {
  color: #64748b;
}

.hero h1 {
  margin: 0;
  color: #fff;
  font-size: clamp(30px, 4vw, 48px);
  font-weight: 850;
  letter-spacing: -0.04em;
  line-height: 1.15;
}

.hero-subtitle {
  max-width: 620px;
  margin: 14px 0 0;
  color: #94a3b8;
  font-size: 13px;
  line-height: 1.8;
}

.hero-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 14px;
  margin-top: 24px;
  color: #64748b;
  font-size: 10px;
}

.hero-emblem {
  position: absolute;
  right: 76px;
  bottom: -22px;
  display: grid;
  place-items: center;
  width: 178px;
  height: 178px;
  border: 1px solid rgba(196, 181, 253, 0.25);
  border-radius: 50%;
  color: rgba(255, 255, 255, 0.06);
  font-size: 92px;
  font-weight: 900;
}

.public-main {
  max-width: 1180px;
  margin: 0 auto;
  padding: 0 24px 40px;
}

.public-loading {
  display: grid;
  place-items: center;
  min-height: 70vh;
  color: #94a3b8;
  font-size: 12px;
}

.loading-pulse {
  width: 46px;
  height: 46px;
  border: 2px solid #ddd6fe;
  border-top-color: #7c3aed;
  border-radius: 50%;
  animation: spin 0.9s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.public-error {
  display: grid;
  place-items: center;
  min-height: 70vh;
}

.public-body {
  position: relative;
  margin-top: -24px;
  padding: 30px 24px 36px;
  border: 1px solid #e8e2d7;
  border-radius: 20px;
  background: #fffdf9;
  box-shadow: 0 24px 60px rgba(41, 37, 36, 0.08);
}

.public-toolbar {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 22px;
  padding-bottom: 16px;
  border-bottom: 1px solid #f1eae0;
}

.public-search {
  width: 270px;
}

.public-select {
  width: 140px;
}

.public-count {
  margin-left: auto;
  color: #a8a29e;
  font-size: 10px;
}

.public-layout {
  display: grid;
  grid-template-columns: 190px minmax(0, 1fr);
  gap: 34px;
  align-items: start;
}

.public-index {
  position: sticky;
  top: 24px;
  padding: 13px 11px;
  border: 1px solid #f1eae0;
  border-radius: 12px;
  background: #fff;
}

.public-index-title {
  padding: 0 5px 9px;
  border-bottom: 1px solid #f6f1e9;
  color: #57534e;
  font-size: 10px;
  font-weight: 750;
}

.public-index-era {
  margin-top: 9px;
}

.public-era-name {
  display: flex;
  align-items: center;
  gap: 5px;
  padding: 0 5px 4px;
  font-size: 9px;
  font-weight: 700;
}

.public-era-name i {
  width: 5px;
  height: 11px;
  border-radius: 2px;
}

.public-index button {
  display: flex;
  align-items: center;
  width: 100%;
  padding: 5px 6px;
  border: 0;
  border-radius: 6px;
  color: #78716c;
  background: transparent;
  font-size: 10px;
  font-variant-numeric: tabular-nums;
  cursor: pointer;
}

.public-index button em {
  margin-left: auto;
  color: #d6d3d1;
  font-size: 9px;
  font-style: normal;
}

.public-index button:hover,
.public-index button.active {
  color: var(--public-theme);
  background: color-mix(in srgb, var(--public-theme) 7%, #fff);
}

.public-era-section {
  margin-bottom: 28px;
}

.public-era-banner {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 12px;
  padding: 16px 18px;
  border: 1px solid color-mix(in srgb, var(--era-color) 20%, #e7e0d6);
  border-radius: 12px;
  background:
    radial-gradient(circle at 0% 0%, color-mix(in srgb, var(--era-color) 10%, transparent), transparent 45%),
    #fff;
}

.public-era-kicker {
  color: var(--era-color);
  font-size: 8px;
  font-weight: 750;
  letter-spacing: 0.12em;
}

.public-era-banner h2 {
  margin: 2px 0 3px;
  color: #1c1917;
  font-size: 18px;
  font-weight: 800;
}

.public-era-banner p {
  margin: 0;
  color: #78716c;
  font-size: 10px;
  line-height: 1.6;
}

.public-era-range {
  flex: none;
  color: var(--era-color);
  font-size: 11px;
  font-variant-numeric: tabular-nums;
}

.public-gap {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 34px;
  margin-left: 16px;
  color: #d6d3d1;
  font-size: 9px;
}

.public-year-section {
  scroll-margin-top: 24px;
}

.public-year-head {
  display: flex;
  align-items: baseline;
  gap: 7px;
  padding: 18px 0 7px;
}

.public-year-dot {
  width: 9px;
  height: 9px;
  border: 2px solid;
  border-radius: 50%;
  background: #fff;
}

.public-year-head b {
  color: #1c1917;
  font-size: 19px;
  font-variant-numeric: tabular-nums;
  font-weight: 850;
}

.public-year-head span:last-child {
  color: #a8a29e;
  font-size: 9px;
}

.public-event-list {
  display: grid;
  gap: 9px;
  margin-left: 20px;
  padding-left: 18px;
  border-left: 1px solid #e7e0d6;
}

.public-event-row {
  min-width: 0;
}

.public-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  max-width: 1180px;
  margin: 0 auto;
  padding: 0 24px;
  color: #a8a29e;
  font-size: 9px;
}

.public-footer a {
  color: var(--public-theme);
}

@media (max-width: 900px) {
  .public-layout {
    grid-template-columns: 1fr;
  }

  .public-index {
    display: none;
  }

  .hero {
    padding: 46px 34px 54px;
  }

  .hero-emblem {
    right: 30px;
    width: 130px;
    height: 130px;
    font-size: 70px;
  }

  .public-body {
    padding: 22px 18px;
  }
}

@media (max-width: 600px) {
  .public-top {
    padding: 14px 16px;
  }

  .top-right > span {
    display: none;
  }

  .hero {
    margin: 0 10px;
    padding: 38px 24px 46px;
    border-radius: 18px;
  }

  .hero-emblem {
    display: none;
  }

  .public-main {
    padding: 0 10px 30px;
  }

  .public-body {
    margin-top: -14px;
  }

  .public-toolbar {
    align-items: stretch;
    flex-direction: column;
  }

  .public-search,
  .public-select {
    width: 100%;
  }

  .public-count {
    display: none;
  }

  .public-event-list {
    margin-left: 7px;
    padding-left: 9px;
  }

  .public-footer {
    align-items: flex-start;
    flex-direction: column;
    padding: 0 16px;
  }
}
</style>
