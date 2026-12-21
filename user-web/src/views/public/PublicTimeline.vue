<template>
  <div class="public-timeline">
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
      <div class="oc-page-head">
        <div>
          <div class="oc-mini-label">CHRONICLE OF FATE · {{ data.worldName }}</div>
          <h2>{{ data.title }}</h2>
          <p v-if="data.subtitle">{{ data.subtitle }}</p>
          <p v-else-if="data.worldTagline">{{ data.worldName }} · {{ data.worldTagline }}</p>
        </div>
        <div class="oc-filters">
          <span class="oc-chip gold">✦ {{ worldInitial }} · {{ data.worldName }}</span>
          <span v-if="data.calendarName" class="oc-chip">{{ data.calendarName }}</span>
          <span class="oc-chip">{{ publicEvents.length }} 个事件</span>
          <span class="oc-chip">{{ data.eras?.length || 0 }} 个纪元</span>
          <span v-if="data.watermark" class="oc-chip mint">由 OCREATE 生成</span>
        </div>
      </div>

      <div class="public-body oc-panel">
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
          <aside class="public-index oc-panel">
            <div class="public-index-title oc-mini-label">纪年索引 / INDEX</div>
            <div v-for="group in indexGroups" :key="group.key" class="public-index-era">
              <div class="public-era-name">
                <i />
                {{ group.era.name }}
              </div>
              <button
                v-for="year in group.years"
                :key="year.key"
                type="button"
                :class="{ active: activeKey === year.key }"
                @click="scrollToYear(year)"
              >
                <span>{{ year.year }}</span>
                <em>{{ year.events.length }}</em>
              </button>
            </div>
          </aside>

          <div class="public-chronicle">
            <div class="oc-timeline">
              <section v-for="group in timelineGroups" :key="group.key" class="public-era-section">
                <div class="oc-era">
                  <span>{{ group.era.name }}</span>
                  <i />
                  <small v-if="group.era.id">{{ group.era.startYear }} — {{ group.era.endYear }}</small>
                </div>
                <p v-if="group.era.description" class="era-desc">{{ group.era.description }}</p>

                <template v-for="year in group.years" :key="year.key">
                  <div v-if="year.gapYears > 0" class="public-gap">{{ year.gapYears }} 年空白</div>
                  <section :id="`public-year-${year.key}`" class="public-year-section" :data-public-key="year.key">
                    <header class="public-year-head">
                      <span class="public-year-dot" />
                      <b>{{ year.year }}</b>
                      <span class="public-year-caption">{{ data.calendarName || '纪年' }}</span>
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
      || { id: null, name: '其他纪事', color: '#d9b778', startYear: 0, endYear: 0, description: '' }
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
  background: transparent;
  color: var(--tx-2);
}

.public-top {
  position: relative;
  z-index: 2;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  max-width: 1180px;
  margin: 0 auto;
  padding: 20px 24px;
}

.brand {
  display: flex;
  align-items: center;
  gap: 9px;
  color: var(--tx-1);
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
  border: 1px solid var(--gold-line);
  border-radius: 8px;
  background: linear-gradient(135deg, var(--gold-2), var(--nebula));
  color: #0a0818;
  font-size: 11px;
  font-weight: 800;
}

.top-right {
  display: flex;
  align-items: center;
  gap: 16px;
  color: var(--tx-4);
  font-family: var(--mono);
  font-size: 10px;
}

.home-link {
  color: var(--gold-2);
  transition: color 0.2s var(--ease);
}

.home-link:hover {
  color: #fff3d0;
}

.public-main {
  max-width: 1180px;
  margin: 0 auto;
  padding: 8px 24px 40px;
}

.public-loading {
  display: grid;
  place-items: center;
  gap: 10px;
  min-height: 70vh;
  color: var(--tx-3);
  font-size: 12px;
}

.loading-pulse {
  width: 46px;
  height: 46px;
  border: 2px solid var(--line-2);
  border-top-color: var(--gold);
  border-radius: 50%;
  animation: spin 0.9s linear infinite;
}

@keyframes spin {
  to {
    transform: rotate(360deg);
  }
}

.public-error {
  display: grid;
  place-items: center;
  min-height: 70vh;
}

.public-body {
  position: relative;
  padding: 24px 26px 30px;
}

.public-toolbar {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 8px;
  margin-bottom: 22px;
  padding-bottom: 16px;
  border-bottom: 1px solid var(--line);
}

.public-search {
  width: 270px;
}

.public-select {
  width: 140px;
}

.public-count {
  margin-left: auto;
  color: var(--tx-4);
  font-family: var(--mono);
  font-size: 10px;
}

.public-empty {
  padding: 24px;
}

.public-layout {
  display: grid;
  grid-template-columns: 190px minmax(0, 1fr);
  gap: 28px;
  align-items: start;
}

.public-index {
  position: sticky;
  top: 24px;
  padding: 14px 12px;
  border-radius: 14px;
}

.public-index-title {
  padding: 0 5px 9px;
  border-bottom: 1px solid var(--line);
}

.public-index-era {
  margin-top: 10px;
}

.public-era-name {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 0 5px 5px;
  color: var(--gold-2);
  font-family: var(--serif);
  font-size: 11px;
}

.public-era-name i {
  width: 5px;
  height: 11px;
  border-radius: 2px;
  background: var(--gold);
}

.public-index button {
  display: flex;
  align-items: center;
  width: 100%;
  padding: 6px;
  border: 0;
  border-radius: 6px;
  background: transparent;
  color: var(--tx-3);
  font-family: var(--mono);
  font-size: 10px;
  font-variant-numeric: tabular-nums;
  cursor: pointer;
  transition: all 0.2s var(--ease);
}

.public-index button em {
  margin-left: auto;
  color: var(--tx-4);
  font-size: 9px;
  font-style: normal;
}

.public-index button:hover {
  background: rgba(255, 255, 255, 0.04);
  color: var(--tx-1);
}

.public-index button.active {
  background: var(--gold-soft);
  color: var(--gold-2);
}

.public-index button.active em {
  color: var(--gold-2);
}

.public-chronicle {
  min-width: 0;
}

.public-era-section {
  margin-bottom: 28px;
}

.public-era-section .oc-era small {
  color: var(--tx-4);
  font-family: var(--mono);
  font-size: 10px;
  white-space: nowrap;
}

.era-desc {
  margin: -8px 0 16px;
  color: var(--tx-3);
  font-size: 11px;
  line-height: 1.7;
}

.public-year-section {
  scroll-margin-top: 24px;
}

.public-year-head {
  position: relative;
  display: flex;
  align-items: baseline;
  gap: 8px;
  padding: 14px 0 10px;
}

.public-year-dot {
  position: absolute;
  top: 20px;
  left: -38px;
  width: 9px;
  height: 9px;
  border: 2px solid var(--gold);
  border-radius: 50%;
  background: var(--bg-deep);
  box-shadow: 0 0 12px rgba(217, 183, 120, 0.6);
}

.public-year-head b {
  color: var(--tx-1);
  font-family: var(--serif);
  font-size: 18px;
  font-variant-numeric: tabular-nums;
}

.public-year-caption {
  color: var(--tx-4);
  font-family: var(--mono);
  font-size: 9px;
  letter-spacing: 0.08em;
}

.public-event-list {
  display: grid;
  gap: 0;
}

.public-event-row {
  min-width: 0;
}

/* 年号已由 .public-year-head 展示，避免卡片内 .yr 在窄栏中向左溢出 */
.public-event-list :deep(.oc-tevent .yr) {
  display: none;
}

.public-gap {
  display: flex;
  align-items: center;
  gap: 10px;
  margin: 4px 0 8px;
  color: var(--tx-4);
  font-family: var(--mono);
  font-size: 9px;
}

.public-gap::before,
.public-gap::after {
  content: '';
  flex: 1;
  height: 1px;
  background: var(--line);
}

.public-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  max-width: 1180px;
  margin: 24px auto 0;
  padding: 16px 24px 0;
  border-top: 1px solid var(--line);
  color: var(--tx-4);
  font-family: var(--mono);
  font-size: 9.5px;
}

.public-footer a {
  color: var(--gold-2);
}

@media (max-width: 900px) {
  .public-layout {
    grid-template-columns: 1fr;
  }

  .public-index {
    display: none;
  }

  .public-body {
    padding: 20px 18px;
  }
}

@media (max-width: 700px) {
  .public-top {
    padding: 14px 16px;
  }

  .top-right > span {
    display: none;
  }

  .public-main {
    padding: 4px 14px 30px;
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

  .public-footer {
    align-items: flex-start;
    flex-direction: column;
    padding: 14px 16px 0;
  }
}
</style>
