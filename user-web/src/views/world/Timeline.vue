<template>
  <div class="timeline-page">
    <WorldTabs :world-id="worldId" :world-name="world?.name" active="timeline" />

    <svg class="wheel oc-orbit-ring" viewBox="0 0 200 200" fill="none" stroke="var(--gold)" aria-hidden="true">
      <path d="M100 10l12 26 28-4-8 27 25 14-22 18 15 24-28 6 2 28-27-7-14 24-18-22-24 15-5-28-28-1 11-26-19-20 26-11-3-28 28 5 15-24z" />
      <circle cx="100" cy="100" r="50" />
      <circle cx="100" cy="100" r="20" />
    </svg>

    <header class="oc-page-head">
      <div>
        <div class="oc-mini-label">
          CHRONICLE OF FATE<template v-if="world?.name"> · {{ world.name }}</template>
        </div>
        <h2>命运编年史</h2>
        <p>时间在星河上刻下坐标，每一次转折都指向既定的命运。</p>
      </div>
      <div class="oc-filters">
        <el-button type="primary" class="is-violet" @click="aiDialogVisible = true">✦ AI 生成</el-button>
        <el-button @click="shareDialogVisible = true">公开分享</el-button>
        <el-button @click="eraManagerVisible = true">纪元管理</el-button>
        <el-dropdown trigger="click" @command="onExportCommand">
          <el-button :loading="exporting">导出 / 打印</el-button>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="png">导出 PNG</el-dropdown-item>
              <el-dropdown-item command="print">打印编年史</el-dropdown-item>
              <el-dropdown-item command="link" divided>复制页面链接</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
        <el-button type="primary" @click="openCreate()">＋ 新增事件</el-button>
      </div>
    </header>

    <div class="stat-strip">
      <div class="stat-card">
        <b>{{ filteredEvents.length }}</b>
        <span>{{ filteredEvents.length === events.length ? '事件总数' : '当前结果' }}</span>
      </div>
      <div class="stat-card">
        <b>{{ yearSpan }}</b>
        <span>纪年跨度</span>
      </div>
      <div class="stat-card">
        <b>{{ characterCount }}</b>
        <span>关联角色</span>
      </div>
      <div class="stat-card">
        <b>{{ eras.length }}</b>
        <span>已建纪元</span>
      </div>
      <div class="stat-card stat-status">
        <b class="status-dot" :class="syncState" />
        <span>{{ syncLabel }}</span>
      </div>
    </div>

    <div class="filter-bar">
      <el-input v-model="filters.keyword" class="search-input" clearable placeholder="搜索标题、描述、标签" />
      <el-select v-model="filters.characterIds" class="filter-select" multiple collapse-tags collapse-tags-tooltip clearable placeholder="按角色筛选">
        <el-option v-for="character in characters" :key="character.id" :label="character.name" :value="character.id" />
      </el-select>
      <el-select v-model="filters.eventType" class="filter-select" clearable placeholder="事件类型">
        <el-option v-for="type in EVENT_TYPES" :key="type.value" :label="`${type.icon} ${type.label}`" :value="type.value" />
      </el-select>
      <el-select v-model="filters.eraId" class="filter-select" clearable placeholder="全部纪元">
        <el-option v-for="era in eras" :key="era.id" :label="era.name" :value="era.id" />
      </el-select>
      <div class="year-range">
        <el-select v-model="filters.fromYear" clearable placeholder="起始年">
          <el-option v-for="year in yearOptions" :key="year" :label="`${year}`" :value="year" />
        </el-select>
        <span>—</span>
        <el-select v-model="filters.toYear" clearable placeholder="结束年">
          <el-option v-for="year in yearOptions" :key="year" :label="`${year}`" :value="year" />
        </el-select>
      </div>
      <el-switch v-model="filters.hasImage" active-text="只看有图" />
      <el-radio-group v-model="density" size="small" class="density-switch">
        <el-radio-button value="comfortable">舒适</el-radio-button>
        <el-radio-button value="compact">紧凑</el-radio-button>
      </el-radio-group>
      <el-button text class="reset-button" @click="resetFilters">重置</el-button>
    </div>

    <div v-if="indexGroups.length" class="mobile-year-bar">
      <button
        v-for="entry in allYearEntries"
        :key="`m-${entry.key}`"
        :class="{ active: activeKey === entry.key }"
        @click="scrollToYear(entry)"
      >
        {{ entry.year }}
      </button>
      <span v-if="!allYearEntries.length" class="index-empty-inline">还没有年份</span>
    </div>

    <div v-if="indexGroups.length" class="year-overview">
      <div v-for="group in indexGroups" :key="`overview-${group.key}`" class="overview-era">
        <span class="overview-era-label" :style="{ color: group.era.color || '#d9b778' }">{{ group.era.name }}</span>
        <button
          v-for="entry in group.years"
          :key="`overview-year-${entry.key}`"
          class="overview-year"
          :class="{ active: activeKey === entry.key }"
          @click="scrollToYear(entry)"
        >
          <i :style="{ background: group.era.color || '#d9b778' }" />
          {{ entry.year }}
        </button>
      </div>
    </div>

    <div class="timeline-layout">
      <aside v-if="indexGroups.length" class="chronology-index">
        <div class="index-title">
          <b>纪年索引</b>
          <span>{{ allYearEntries.length }} 年</span>
        </div>
        <div v-for="group in indexGroups" :key="group.key" class="index-era">
          <div class="index-era-name" :style="{ color: group.era.color || '#d9b778' }">
            <i :style="{ background: group.era.color || '#d9b778' }" />
            <span>{{ group.era.name }}</span>
            <small v-if="group.era.id">{{ group.era.startYear }}–{{ group.era.endYear }}</small>
          </div>
          <button
            v-for="entry in group.years"
            :key="entry.key"
            class="index-year"
            :class="{ active: activeKey === entry.key }"
            @click="scrollToYear(entry)"
          >
            <span class="index-dot" :style="{ background: activeKey === entry.key ? (group.era.color || '#d9b778') : 'var(--tx-4)' }" />
            <span class="index-year-label">{{ entry.year }}</span>
            <em>{{ entry.events.length }}</em>
          </button>
        </div>
        <button class="back-top" @click="scrollToTop">↑ 回到顶部</button>
      </aside>

      <main ref="chronicleRef" class="chronicle">
        <div v-if="loading" class="skeleton-list">
          <div v-for="n in 3" :key="n" class="skeleton-card">
            <span class="skeleton-date" />
            <div class="skeleton-copy">
              <span class="skeleton-title" />
              <span class="skeleton-line" />
              <span class="skeleton-line short" />
            </div>
          </div>
        </div>

        <el-empty v-else-if="!filteredEvents.length" description="当前条件下还没有时间轴事件" class="empty-state">
          <template #description>
            <p>当前条件下还没有时间轴事件。</p>
            <p class="empty-hint">换一个筛选条件，或从第一条事件开始记录世界。</p>
          </template>
          <el-button type="primary" @click="openCreate()">新增第一个事件</el-button>
        </el-empty>

        <div v-else class="oc-timeline">
          <section v-for="group in timelineGroups" :key="group.key" class="era-section">
            <div class="oc-era">
              <span>
                <em class="era-dot" :style="{ background: group.era.color || '#d9b778' }" />
                {{ group.era.name }}
              </span>
              <i />
            </div>
            <div v-if="group.era.description || group.era.id" class="era-sub">
              <p v-if="group.era.description" class="era-desc">{{ group.era.description }}</p>
              <span class="era-count">
                <template v-if="group.era.id">{{ group.era.startYear }} — {{ group.era.endYear }} · </template>
                {{ group.years.length }} 个年份 · {{ group.events.length }} 个事件
              </span>
            </div>

            <template v-for="year in group.years" :key="year.key">
              <div v-if="year.gapYears > 0" class="time-gap">
                <span>{{ year.gapYears }} 年空白</span>
              </div>
              <section
                :id="`year-${year.key}`"
                :data-timeline-key="year.key"
                class="year-section"
              >
                <header class="year-header">
                  <div class="year-title">
                    <span class="year-number">{{ year.year }}</span>
                    <span class="year-caption">{{ world?.calendarName || '纪年' }}<template v-if="year.events.length > 1"> · {{ year.events.length }} 个事件</template></span>
                  </div>
                  <el-button text class="quick-add" @click="openCreate(year.year)">＋ 在此年新增</el-button>
                </header>
                <div class="event-list">
                  <div
                    v-for="event in year.events"
                    :key="event.id"
                    class="event-drag-row"
                    draggable="true"
                    @dragstart="onDragStart(event)"
                    @dragover.prevent
                    @drop="onDrop(event)"
                    @dragend="draggingEvent = null"
                  >
                    <TimelineEventCard
                      :event="event"
                      :characters="characters"
                      :era="group.era.id ? group.era : null"
                      :marker-name="markerName(event.locationMarkerId)"
                      :calendar-name="world?.calendarName || ''"
                      :density="density"
                      :can-move-up="canMove(event, -1)"
                      :can-move-down="canMove(event, 1)"
                      @open="openEvent"
                      @edit="openEdit"
                      @delete="removeEvent"
                      @move-up="moveEvent($event, -1)"
                      @move-down="moveEvent($event, 1)"
                    />
                  </div>
                </div>
              </section>
            </template>
          </section>
        </div>
      </main>
    </div>

    <TimelineEventDrawer
      v-model="drawerVisible"
      :event="selectedEvent"
      :world="world"
      :characters="characters"
      :eras="eras"
      :all-events="events"
      :codex-list="codexList"
      :markers="markers"
      :prev="prevEvent"
      :next="nextEvent"
      @edit="openEdit"
      @delete="removeEvent"
      @prev="goRelative(-1)"
      @next="goRelative(1)"
      @history="openHistory"
      @open-link="handleLink"
      @open-event="openEvent"
    />

    <el-dialog
      v-model="dialogVisible"
      :title="editingId ? '编辑事件' : '新增事件'"
      width="min(760px, 94vw)"
      destroy-on-close
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-position="top" class="event-form">
        <div class="form-grid two">
          <el-form-item label="纪年" prop="calendarYear">
            <el-input-number v-model="form.calendarYear" :min="0" :max="99999" controls-position="right" />
          </el-form-item>
          <el-form-item label="显示日期">
            <el-input v-model="form.displayDate" maxlength="64" placeholder="例如：302 年 3 月 / 雾月 7 日" />
          </el-form-item>
        </div>
        <el-form-item label="事件标题" prop="title">
          <el-input v-model="form.title" maxlength="120" placeholder="例如：雾港封港" />
        </el-form-item>
        <div class="form-grid three">
          <el-form-item label="事件类型">
            <el-select v-model="form.eventType" style="width: 100%">
              <el-option v-for="type in EVENT_TYPES" :key="type.value" :label="`${type.icon} ${type.label}`" :value="type.value" />
            </el-select>
          </el-form-item>
          <el-form-item label="重要度">
            <el-select v-model="form.importance" style="width: 100%">
              <el-option label="普通" :value="0" />
              <el-option label="重要" :value="1" />
              <el-option label="核心" :value="2" />
            </el-select>
          </el-form-item>
          <el-form-item label="所属纪元">
            <el-select v-model="form.eraId" clearable style="width: 100%" placeholder="未分纪元">
              <el-option v-for="era in eras" :key="era.id" :label="`${era.name}（${era.startYear}–${era.endYear}）`" :value="era.id" />
            </el-select>
          </el-form-item>
        </div>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" :rows="4" maxlength="4000" show-word-limit />
        </el-form-item>
        <div class="form-grid two">
          <el-form-item label="关联角色">
            <el-select v-model="form.characterIds" multiple clearable filterable placeholder="可多选" style="width: 100%">
              <el-option v-for="character in characters" :key="character.id" :label="character.name" :value="character.id" />
            </el-select>
          </el-form-item>
          <el-form-item label="标签">
            <el-input v-model="form.tagsText" placeholder="用逗号分隔，例如：封港、议会" />
          </el-form-item>
        </div>
        <div class="form-grid three">
          <el-form-item label="排序值">
            <el-input-number v-model="form.sortOrder" :min="0" :max="99999" controls-position="right" />
          </el-form-item>
          <el-form-item label="关联地图地点">
            <el-select v-model="form.locationMarkerId" clearable filterable placeholder="不关联" style="width: 100%">
              <el-option v-for="marker in markers" :key="marker.id" :label="marker.name" :value="marker.id" />
            </el-select>
          </el-form-item>
          <el-form-item label="关联图鉴">
            <el-select v-model="form.codexId" clearable filterable placeholder="不关联" style="width: 100%">
              <el-option v-for="entry in codexList" :key="entry.id" :label="entry.title" :value="entry.id" />
            </el-select>
          </el-form-item>
        </div>
        <el-form-item label="相关事件">
          <el-select v-model="form.relatedEventIds" multiple clearable filterable placeholder="可多选" style="width: 100%">
            <el-option
              v-for="event in relatedEventOptions"
              :key="event.id"
              :label="`${event.calendarYear} · ${event.title}`"
              :value="event.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="事件图片">
          <div class="image-upload">
            <el-image v-if="form.imageUrl" :src="form.imageUrl" fit="cover" class="image-preview" />
            <div class="image-actions">
              <el-upload :show-file-list="false" :http-request="uploadImage" accept="image/*">
                <el-button size="small" :loading="uploading">{{ form.imageUrl ? '更换图片' : '上传图片' }}</el-button>
              </el-upload>
              <el-button v-if="form.imageUrl" size="small" text type="danger" @click="form.imageUrl = ''">移除</el-button>
            </div>
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="submit">
          {{ editingId ? '保存' : '创建' }}
        </el-button>
      </template>
    </el-dialog>

    <TimelineEraManager
      v-model="eraManagerVisible"
      :world-id="worldId"
      :eras="eras"
      :default-year="world?.calendarStart || 0"
      @changed="onEraChanged"
    />

    <TimelineShareDialog
      v-model="shareDialogVisible"
      :world-id="worldId"
      :world-name="world?.name || ''"
    />

    <TimelineAiDialog
      v-model="aiDialogVisible"
      :world-id="worldId"
      :eras="eras"
      :characters="characters"
      :default-year="yearOptions[yearOptions.length - 1] || world?.calendarStart || 0"
      @adopt="adoptDraft"
    />

    <el-drawer v-model="historyVisible" title="事件版本历史" size="420px">
      <div v-loading="historyLoading" class="history-body">
        <el-empty v-if="!historyLoading && !historyRows.length" description="还没有历史版本" />
        <div v-for="row in historyRows" :key="row.id" class="history-row">
          <div>
            <b>版本 v{{ row.version }}</b>
            <span>{{ row.createdByName }} · {{ formatTime(row.createTime) }}</span>
          </div>
          <el-button size="small" type="primary" plain @click="restoreHistory(row)">恢复</el-button>
        </div>
      </div>
    </el-drawer>
  </div>
</template>

<script setup>
import { computed, nextTick, onBeforeUnmount, onMounted, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { toPng } from 'html-to-image'
import WorldTabs from '@/components/WorldTabs.vue'
import TimelineEventCard from '@/components/timeline/TimelineEventCard.vue'
import TimelineEventDrawer from '@/components/timeline/TimelineEventDrawer.vue'
import TimelineEraManager from '@/components/timeline/TimelineEraManager.vue'
import TimelineShareDialog from '@/components/timeline/TimelineShareDialog.vue'
import TimelineAiDialog from '@/components/timeline/TimelineAiDialog.vue'
import { getWorld } from '@/api/world'
import { pageCharacters } from '@/api/character'
import { listCodex } from '@/api/codex'
import { getWorldMap } from '@/api/map'
import { uploadAsset } from '@/api/asset'
import {
  createTimelineEvent,
  deleteTimelineEvent,
  getTimelineHistory,
  listTimeline,
  listTimelineEras,
  restoreTimelineHistory,
  updateTimelineEvent
} from '@/api/timeline'
import { EVENT_TYPES } from '@/utils/timeline'
import { useAuthStore } from '@/stores/auth'

const route = useRoute()
const router = useRouter()
const auth = useAuthStore()
const worldId = Number(route.params.id)

const world = ref(null)
const characters = ref([])
const events = ref([])
const eras = ref([])
const codexList = ref([])
const markers = ref([])
const loading = ref(true)
const saving = ref(false)
const uploading = ref(false)
const exporting = ref(false)
const syncState = ref('synced')

const filters = reactive({
  keyword: String(route.query.q || ''),
  characterIds: parseIdArray(route.query.chars),
  eventType: String(route.query.type || ''),
  eraId: route.query.era ? Number(route.query.era) : null,
  fromYear: route.query.from ? Number(route.query.from) : null,
  toYear: route.query.to ? Number(route.query.to) : null,
  hasImage: route.query.image === '1'
})
const density = ref(route.query.density === 'compact' ? 'compact' : 'comfortable')

const selectedEvent = ref(null)
const drawerVisible = ref(false)
const dialogVisible = ref(false)
const editingId = ref(null)
const editingVersion = ref(0)
const formRef = ref()
const eraManagerVisible = ref(false)
const shareDialogVisible = ref(false)
const aiDialogVisible = ref(false)
const historyVisible = ref(false)
const historyLoading = ref(false)
const historyRows = ref([])
const historyEvent = ref(null)
const chronicleRef = ref()
const activeKey = ref(null)
const draggingEvent = ref(null)

const form = reactive({
  calendarYear: 0,
  displayDate: '',
  eventType: 'OTHER',
  importance: 0,
  eraId: null,
  sortOrder: 0,
  title: '',
  description: '',
  characterIds: [],
  tagsText: '',
  imageUrl: '',
  locationMarkerId: null,
  codexId: null,
  relatedEventIds: []
})

const rules = {
  calendarYear: [{ required: true, message: '请输入纪年', trigger: 'blur' }],
  title: [{ required: true, message: '请输入事件标题', trigger: 'blur' }]
}

let scrollHandler
let scrollFrame
let socket
let reconnectTimer
let closedByUser = false

const yearOptions = computed(() => [...new Set(events.value.map((event) => event.calendarYear))].sort((a, b) => a - b))
const characterMap = computed(() => new Map(characters.value.map((item) => [item.id, item])))
const eraMap = computed(() => new Map(eras.value.map((item) => [item.id, item])))

const filteredEvents = computed(() => {
  const keyword = filters.keyword.trim().toLowerCase()
  return events.value
    .filter((event) => {
      if (keyword) {
        const searchable = [
          event.title,
          event.description,
          ...(event.tags || []),
          ...(event.characterIds || []).map((id) => characterMap.value.get(id)?.name || '')
        ]
          .join(' ')
          .toLowerCase()
        if (!searchable.includes(keyword)) return false
      }
      if (filters.characterIds.length) {
        if (!filters.characterIds.some((id) => (event.characterIds || []).includes(id))) return false
      }
      if (filters.eventType && event.eventType !== filters.eventType) return false
      if (filters.eraId && event.eraId !== filters.eraId) return false
      if (filters.fromYear !== null && event.calendarYear < filters.fromYear) return false
      if (filters.toYear !== null && event.calendarYear > filters.toYear) return false
      if (filters.hasImage && !event.imageUrl) return false
      return true
    })
    .slice()
    .sort((a, b) => a.calendarYear - b.calendarYear || (a.sortOrder || 0) - (b.sortOrder || 0) || a.id - b.id)
})

const timelineGroups = computed(() => {
  const groups = new Map()
  for (const event of filteredEvents.value) {
    const era = resolveEra(event)
    const key = era ? `era-${era.id}` : 'unassigned'
    if (!groups.has(key)) {
      groups.set(key, {
        key,
        era: era || { id: null, name: '未归入纪元', color: '#d9b778', startYear: 0, endYear: 0, description: '' },
        events: []
      })
    }
    groups.get(key).events.push(event)
  }

  const ordered = []
  for (const era of eras.value) {
    const group = groups.get(`era-${era.id}`)
    if (group) ordered.push(group)
  }
  if (groups.has('unassigned')) ordered.push(groups.get('unassigned'))

  return ordered.map((group) => {
    const byYear = new Map()
    for (const event of group.events) {
      if (!byYear.has(event.calendarYear)) byYear.set(event.calendarYear, [])
      byYear.get(event.calendarYear).push(event)
    }
    const years = [...byYear.entries()]
      .sort(([a], [b]) => a - b)
      .map(([year, yearEvents], index, list) => {
        const previous = index > 0 ? list[index - 1][0] : null
        return {
          key: `${group.key}-${year}`,
          year,
          events: yearEvents.slice().sort((a, b) => (a.sortOrder || 0) - (b.sortOrder || 0) || a.id - b.id),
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

const allYearEntries = computed(() => indexGroups.value.flatMap((group) => group.years))
const yearSpan = computed(() => {
  if (!events.value.length) return '—'
  const years = events.value.map((event) => event.calendarYear)
  const min = Math.min(...years)
  const max = Math.max(...years)
  return min === max ? `${min}` : `${min}–${max}`
})
const characterCount = computed(() => {
  const ids = new Set()
  events.value.forEach((event) => (event.characterIds || []).forEach((id) => ids.add(id)))
  return ids.size
})
const syncLabel = computed(() => (syncState.value === 'synced' ? '实时同步' : '离线'))
const prevEvent = computed(() => relativeEvent(-1))
const nextEvent = computed(() => relativeEvent(1))
const relatedEventOptions = computed(() => events.value.filter((event) => event.id !== editingId.value))

watch(
  () => [
    filters.keyword,
    filters.characterIds.join(','),
    filters.eventType,
    filters.eraId,
    filters.fromYear,
    filters.toYear,
    filters.hasImage,
    density.value,
    selectedEvent.value?.id
  ],
  () => syncQuery()
)

watch(
  () => timelineGroups.value,
  async () => {
    await nextTick()
    setupObserver()
    if (allYearEntries.value.length && !allYearEntries.value.some((entry) => entry.key === activeKey.value)) {
      activeKey.value = allYearEntries.value[0].key
    }
  }
)

watch(drawerVisible, (visible) => {
  if (!visible && !dialogVisible.value) {
    selectedEvent.value = null
  }
})

function parseIdArray(value) {
  if (!value) return []
  return String(value)
    .split(',')
    .map((item) => Number(item))
    .filter(Boolean)
}

function resolveEra(event) {
  if (event.eraId) {
    const explicit = eraMap.value.get(event.eraId)
    if (explicit) return explicit
  }
  return eras.value.find((era) => event.calendarYear >= era.startYear && event.calendarYear <= era.endYear) || null
}

function syncQuery() {
  const query = {}
  if (filters.keyword.trim()) query.q = filters.keyword.trim()
  if (filters.characterIds.length) query.chars = filters.characterIds.join(',')
  if (filters.eventType) query.type = filters.eventType
  if (filters.eraId) query.era = String(filters.eraId)
  if (filters.fromYear !== null) query.from = String(filters.fromYear)
  if (filters.toYear !== null) query.to = String(filters.toYear)
  if (filters.hasImage) query.image = '1'
  if (density.value === 'compact') query.density = 'compact'
  if (selectedEvent.value) query.event = String(selectedEvent.value.id)
  if (JSON.stringify(query) !== JSON.stringify(route.query)) {
    router.replace({ query })
  }
}

async function loadAll() {
  loading.value = true
  try {
    const [worldData, characterPage, eventList, eraList, codex, map] = await Promise.all([
      getWorld(worldId),
      pageCharacters(worldId, { current: 1, size: 100 }),
      listTimeline(worldId),
      listTimelineEras(worldId),
      listCodex(worldId),
      getWorldMap(worldId).catch(() => null)
    ])
    world.value = worldData
    characters.value = characterPage.records
    events.value = eventList
    eras.value = eraList
    codexList.value = codex
    markers.value = map?.markers || []
    restoreSelectedFromQuery()
    await nextTick()
    setupObserver()
  } catch {
    ElMessage.error('时间轴加载失败，请刷新后重试')
  } finally {
    loading.value = false
  }
}

async function loadEvents() {
  const previousId = selectedEvent.value?.id
  events.value = await listTimeline(worldId)
  if (previousId) {
    selectedEvent.value = events.value.find((event) => event.id === previousId) || null
    if (!selectedEvent.value) drawerVisible.value = false
  }
  await nextTick()
  setupObserver()
}

async function loadEras() {
  eras.value = await listTimelineEras(worldId)
}

function restoreSelectedFromQuery() {
  const id = route.query.event ? Number(route.query.event) : null
  if (!id) return
  const event = events.value.find((item) => item.id === id)
  if (event) {
    selectedEvent.value = event
    drawerVisible.value = true
  }
}

function resetFilters() {
  filters.keyword = ''
  filters.characterIds = []
  filters.eventType = ''
  filters.eraId = null
  filters.fromYear = null
  filters.toYear = null
  filters.hasImage = false
}

function scrollToYear(entry) {
  const element = document.getElementById(`year-${entry.key}`)
  if (element) {
    activeKey.value = entry.key
    element.scrollIntoView({ behavior: 'smooth', block: 'start' })
  }
}

function scrollToTop() {
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

function setupObserver() {
  if (!scrollHandler) {
    scrollHandler = () => {
      if (scrollFrame) return
      scrollFrame = window.requestAnimationFrame(() => {
        scrollFrame = null
        updateActiveYear()
      })
    }
    window.addEventListener('scroll', scrollHandler, { passive: true })
  }
  updateActiveYear()
}

function updateActiveYear() {
  const sections = [...document.querySelectorAll('[data-timeline-key]')]
  if (!sections.length) return
  const threshold = 160
  let current = sections[0]
  for (const section of sections) {
    if (section.getBoundingClientRect().top <= threshold) {
      current = section
    } else {
      break
    }
  }
  const nextKey = current?.dataset.timelineKey
  if (nextKey && nextKey !== activeKey.value) {
    activeKey.value = nextKey
  }
}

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

function openCreate(year = null) {
  editingId.value = null
  editingVersion.value = 0
  const targetYear = year ?? world.value?.calendarStart ?? (yearOptions.value[0] || 0)
  const sameYear = events.value.filter((event) => event.calendarYear === targetYear)
  const matchedEra = eras.value.find((era) => targetYear >= era.startYear && targetYear <= era.endYear) || null
  form.calendarYear = targetYear
  form.displayDate = ''
  form.eventType = 'OTHER'
  form.importance = 0
  form.eraId = matchedEra?.id || null
  form.sortOrder = sameYear.length
  form.title = ''
  form.description = ''
  form.characterIds = []
  form.tagsText = ''
  form.imageUrl = ''
  form.locationMarkerId = null
  form.codexId = null
  form.relatedEventIds = []
  dialogVisible.value = true
}

function adoptDraft(draft) {
  aiDialogVisible.value = false
  openCreate(draft.calendarYear)
  form.displayDate = draft.displayDate || ''
  form.eventType = draft.eventType || 'OTHER'
  form.importance = draft.importance || 0
  form.eraId = draft.eraId || null
  form.title = draft.title || ''
  form.description = draft.description || ''
  form.characterIds = [...(draft.characterIds || [])]
  form.tagsText = (draft.tags || []).join('、')
  ElMessage.success('AI 草稿已载入，请确认后保存')
}

function openEdit(event) {  editingId.value = event.id
  editingVersion.value = event.version
  form.calendarYear = event.calendarYear
  form.displayDate = event.displayDate || ''
  form.eventType = event.eventType || 'OTHER'
  form.importance = event.importance || 0
  form.eraId = event.eraId || null
  form.sortOrder = event.sortOrder || 0
  form.title = event.title
  form.description = event.description || ''
  form.characterIds = [...(event.characterIds || [])]
  form.tagsText = (event.tags || []).join('、')
  form.imageUrl = event.imageUrl || ''
  form.locationMarkerId = event.locationMarkerId || null
  form.codexId = event.codexId || null
  form.relatedEventIds = [...(event.relatedEventIds || [])]
  drawerVisible.value = false
  dialogVisible.value = true
}

function parseTags(text) {
  return text
    .split(/[,，、\s]+/)
    .map((tag) => tag.trim())
    .filter(Boolean)
}

function eventPayload(event, overrides = {}) {
  return {
    calendarYear: event.calendarYear,
    displayDate: event.displayDate,
    eventType: event.eventType || 'OTHER',
    importance: event.importance || 0,
    eraId: event.eraId,
    sortOrder: event.sortOrder || 0,
    title: event.title,
    description: event.description,
    characterIds: event.characterIds || [],
    tags: event.tags || [],
    imageUrl: event.imageUrl,
    locationMarkerId: event.locationMarkerId,
    codexId: event.codexId,
    relatedEventIds: event.relatedEventIds || [],
    version: event.version,
    ...overrides
  }
}

async function submit() {
  try {
    await formRef.value.validate()
  } catch {
    return
  }
  saving.value = true
  try {
    const payload = {
      calendarYear: form.calendarYear,
      displayDate: form.displayDate,
      eventType: form.eventType,
      importance: form.importance,
      eraId: form.eraId,
      sortOrder: form.sortOrder,
      title: form.title,
      description: form.description,
      characterIds: form.characterIds,
      tags: parseTags(form.tagsText),
      imageUrl: form.imageUrl,
      locationMarkerId: form.locationMarkerId,
      codexId: form.codexId,
      relatedEventIds: form.relatedEventIds
    }
    if (editingId.value) {
      const updated = await updateTimelineEvent(editingId.value, {
        ...payload,
        version: editingVersion.value
      })
      ElMessage.success('事件已保存')
      dialogVisible.value = false
      await loadEvents()
      selectedEvent.value = updated
      drawerVisible.value = true
    } else {
      await createTimelineEvent(worldId, payload)
      ElMessage.success('事件已创建')
      dialogVisible.value = false
      await loadEvents()
    }
    await loadEras()
  } catch (error) {
    if (error?.response?.status === 409) {
      ElMessage.warning('事件已被其他成员修改，正在刷新')
      await loadEvents()
    } else {
      ElMessage.error('保存事件失败，请检查关联内容')
    }
  } finally {
    saving.value = false
  }
}

async function uploadImage({ file }) {
  if (!world.value) return
  uploading.value = true
  try {
    const asset = await uploadAsset(file, world.value.workspaceId, 'EVENT')
    form.imageUrl = asset.url
    ElMessage.success('图片上传成功')
  } catch {
    ElMessage.error('图片上传失败')
  } finally {
    uploading.value = false
  }
}

async function removeEvent(event) {
  try {
    await ElMessageBox.confirm(`删除事件「${event.title}」？`, '删除事件', { type: 'warning' })
  } catch {
    return
  }
  try {
    await deleteTimelineEvent(event.id)
    if (selectedEvent.value?.id === event.id) {
      drawerVisible.value = false
      selectedEvent.value = null
    }
    ElMessage.success('事件已删除')
    await loadEvents()
  } catch {
    ElMessage.error('删除事件失败')
  }
}

function sameYearGroup(event) {
  return filteredEvents.value.filter((item) => item.calendarYear === event.calendarYear)
}

function canMove(event, direction) {
  const group = sameYearGroup(event)
  const index = group.findIndex((item) => item.id === event.id)
  return index >= 0 && index + direction >= 0 && index + direction < group.length
}

async function moveEvent(event, direction) {
  const group = sameYearGroup(event)
  const index = group.findIndex((item) => item.id === event.id)
  const targetIndex = index + direction
  if (index < 0 || targetIndex < 0 || targetIndex >= group.length) return
  const ordered = group.slice()
  const [moved] = ordered.splice(index, 1)
  ordered.splice(targetIndex, 0, moved)
  await persistOrder(ordered)
}

function onDragStart(event) {
  draggingEvent.value = event
}

async function onDrop(target) {
  if (!draggingEvent.value || draggingEvent.value.id === target.id) return
  if (draggingEvent.value.calendarYear !== target.calendarYear) {
    draggingEvent.value = null
    return
  }
  const group = sameYearGroup(target)
  const fromIndex = group.findIndex((item) => item.id === draggingEvent.value.id)
  const toIndex = group.findIndex((item) => item.id === target.id)
  if (fromIndex < 0 || toIndex < 0) return
  const ordered = group.slice()
  const [moved] = ordered.splice(fromIndex, 1)
  ordered.splice(toIndex, 0, moved)
  draggingEvent.value = null
  await persistOrder(ordered)
}

async function persistOrder(ordered) {
  try {
    await Promise.all(
      ordered.map((item, position) =>
        updateTimelineEvent(item.id, eventPayload(item, { sortOrder: position }))
      )
    )
    ElMessage.success('排序已更新')
    await loadEvents()
  } catch {
    ElMessage.error('排序失败，正在刷新')
    await loadEvents()
  }
}

function markerName(id) {
  return markers.value.find((marker) => marker.id === id)?.name || ''
}

function onExportCommand(command) {
  if (command === 'png') exportPng()
  else if (command === 'print') printTimeline()
  else if (command === 'link') copyPageLink()
}

async function copyPageLink() {
  try {
    await navigator.clipboard.writeText(window.location.href)
    ElMessage.success('页面链接已复制')
  } catch {
    ElMessage.warning('当前浏览器不允许自动复制，请手动复制地址栏链接')
  }
}

async function exportPng() {
  if (!chronicleRef.value) return
  exporting.value = true
  try {
    const dataUrl = await toPng(chronicleRef.value, {
      backgroundColor: '#0a0818',
      pixelRatio: 2,
      filter: (node) => !(node instanceof HTMLElement && node.classList?.contains('no-export'))
    })
    const link = document.createElement('a')
    link.download = `时间轴-${world.value?.name || worldId}.png`
    link.href = dataUrl
    link.click()
    ElMessage.success('编年史已导出')
  } catch {
    ElMessage.error('导出失败，请稍后重试')
  } finally {
    exporting.value = false
  }
}

function printTimeline() {
  window.print()
}

function openHistory(event) {
  historyEvent.value = event
  historyVisible.value = true
  historyLoading.value = true
  getTimelineHistory(event.id)
    .then((rows) => {
      historyRows.value = rows
    })
    .catch(() => {
      ElMessage.error('历史版本加载失败')
    })
    .finally(() => {
      historyLoading.value = false
    })
}

async function restoreHistory(row) {
  if (!historyEvent.value) return
  try {
    const restored = await restoreTimelineHistory(historyEvent.value.id, row.id)
    historyVisible.value = false
    ElMessage.success('已恢复到历史版本')
    await loadEvents()
    selectedEvent.value = restored
    drawerVisible.value = true
  } catch {
    ElMessage.error('恢复历史版本失败')
  }
}

async function onEraChanged() {
  await loadEras()
  if (filters.eraId && !eras.value.some((era) => era.id === filters.eraId)) {
    filters.eraId = null
  }
  await loadEvents()
}

function handleLink(link) {
  if (link.type === 'map') {
    router.push({ path: `/worlds/${worldId}/codex`, query: { tab: 'map', markerId: String(selectedEvent.value?.locationMarkerId || '') } })
  } else if (link.type === 'codex') {
    router.push({ path: `/worlds/${worldId}/codex`, query: { tab: 'codex', codexId: String(selectedEvent.value?.codexId || '') } })
  }
}

function formatTime(value) {
  return value ? String(value).replace('T', ' ').slice(0, 16) : '-'
}

function onKeydown(event) {
  if (event.key === 'Escape' && drawerVisible.value) {
    drawerVisible.value = false
    return
  }
  if (!drawerVisible.value || dialogVisible.value || historyVisible.value) return
  if (event.target instanceof HTMLElement && event.target.matches('input, textarea, select, [contenteditable="true"]')) return
  if (event.key === 'ArrowLeft') {
    event.preventDefault()
    goRelative(-1)
  } else if (event.key === 'ArrowRight') {
    event.preventDefault()
    goRelative(1)
  }
}

function connectRealtime() {
  if (closedByUser) return
  const token = localStorage.getItem('ocreate_user_token')
  if (!token) return
  try {
    socket = new WebSocket(
      `${location.protocol === 'https:' ? 'wss:' : 'ws:'}//${location.host}/ws/timeline?worldId=${encodeURIComponent(worldId)}&token=${encodeURIComponent(token)}`
    )
  } catch {
    return
  }
  socket.onopen = () => {
    syncState.value = 'synced'
  }
  socket.onmessage = async (event) => {
    try {
      const message = JSON.parse(event.data)
      if (message.type !== 'timeline-changed') return
      if (message.updatedBy && Number(message.updatedBy) === Number(auth.user?.id)) return
      await loadEvents()
      await loadEras()
      ElMessage.info('其他成员更新了时间轴')
    } catch {
      // ignore malformed messages
    }
  }
  socket.onclose = () => {
    if (closedByUser) return
    syncState.value = 'offline'
    reconnectTimer = window.setTimeout(connectRealtime, 3000)
  }
  socket.onerror = () => socket?.close()
}

function closeRealtime() {
  if (reconnectTimer) window.clearTimeout(reconnectTimer)
  if (socket) {
    socket.onclose = null
    socket.close()
    socket = null
  }
}

onMounted(async () => {
  await loadAll()
  connectRealtime()
  window.addEventListener('keydown', onKeydown)
})

onBeforeUnmount(() => {
  closedByUser = true
  closeRealtime()
  window.removeEventListener('keydown', onKeydown)
  if (scrollHandler) window.removeEventListener('scroll', scrollHandler)
  if (scrollFrame) window.cancelAnimationFrame(scrollFrame)
})
</script>

<style scoped>
.timeline-page {
  position: relative;
  isolation: isolate;
  width: 100%;
  max-width: 1240px;
  min-width: 0;
  margin: 0 auto;
  color: var(--tx-2);
}

.wheel {
  position: absolute;
  top: 92px;
  right: 16px;
  z-index: -1;
  width: 200px;
  opacity: 0.18;
  pointer-events: none;
}

.oc-page-head {
  position: relative;
  z-index: 1;
}

.oc-filters :deep(.el-dropdown) {
  display: inline-flex;
}

.stat-strip {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(132px, 1fr));
  gap: 9px;
  margin-bottom: 12px;
}

.stat-card {
  min-height: 62px;
  padding: 11px 14px;
  border: 1px solid var(--line);
  border-radius: var(--r-m);
  background: var(--bg-panel);
}

.stat-card b {
  display: block;
  color: var(--gold-2);
  font-family: var(--serif);
  font-size: 19px;
  font-variant-numeric: tabular-nums;
  line-height: 1.15;
}

.stat-card span {
  display: block;
  margin-top: 4px;
  color: var(--tx-4);
  font-family: var(--mono);
  font-size: 9px;
  letter-spacing: 0.08em;
  text-transform: uppercase;
}

.stat-status {
  display: flex;
  align-items: center;
  gap: 7px;
}

.stat-status b.status-dot {
  width: 8px;
  height: 8px;
  margin: 0;
  border-radius: 50%;
  background: var(--mint);
  box-shadow: 0 0 8px var(--mint);
}

.stat-status b.status-dot.offline {
  background: var(--rose);
  box-shadow: 0 0 8px var(--rose);
}

.stat-status span {
  margin: 0;
}

.filter-bar {
  position: sticky;
  top: 61px;
  z-index: 8;
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 8px;
  padding: 10px 12px;
  border: 1px solid var(--line);
  border-radius: var(--r-m);
  background: rgba(10, 8, 24, 0.84);
  box-shadow: 0 10px 28px rgba(0, 0, 0, 0.22);
  backdrop-filter: blur(14px);
  -webkit-backdrop-filter: blur(14px);
}

.search-input {
  width: 190px;
}

.filter-select {
  width: 122px;
}

.year-range {
  display: flex;
  align-items: center;
  gap: 3px;
  width: 200px;
}

.year-range .el-select {
  flex: 1;
  min-width: 0;
}

.year-range > span {
  color: var(--tx-4);
  font-size: 10px;
}

.density-switch {
  margin-left: auto;
}

.reset-button {
  padding-left: 4px;
  padding-right: 4px;
  color: var(--tx-3);
  font-size: 11px;
}

.mobile-year-bar {
  display: none;
  gap: 5px;
  overflow-x: auto;
  padding: 8px 2px 0;
}

.year-overview {
  display: flex;
  align-items: center;
  gap: 14px;
  margin-top: 10px;
  padding: 8px 2px;
  overflow-x: auto;
}

.overview-era {
  display: flex;
  align-items: center;
  gap: 4px;
  flex: none;
  padding-right: 12px;
  border-right: 1px solid var(--line);
}

.overview-era:last-child {
  padding-right: 0;
  border-right: 0;
}

.overview-era-label {
  margin-right: 2px;
  font-family: var(--mono);
  font-size: 9px;
  font-weight: 600;
  letter-spacing: 0.06em;
  white-space: nowrap;
}

.overview-year {
  display: inline-flex;
  align-items: center;
  gap: 3px;
  padding: 3px 7px;
  border: 1px solid transparent;
  border-radius: 999px;
  color: var(--tx-4);
  background: transparent;
  font-family: var(--mono);
  font-size: 9px;
  font-variant-numeric: tabular-nums;
  cursor: pointer;
}

.overview-year i {
  width: 4px;
  height: 4px;
  border-radius: 50%;
  opacity: 0.7;
}

.overview-year:hover,
.overview-year.active {
  border-color: var(--gold-line);
  color: var(--gold-2);
  background: var(--gold-soft);
}

.mobile-year-bar button {
  flex: none;
  padding: 3px 9px;
  border: 1px solid var(--line);
  border-radius: 999px;
  color: var(--tx-3);
  background: var(--bg-panel);
  font-family: var(--mono);
  font-size: 10px;
  cursor: pointer;
}

.mobile-year-bar button.active {
  border-color: var(--gold-line);
  color: var(--gold-2);
  background: var(--gold-soft);
}

.timeline-layout {
  display: grid;
  grid-template-columns: 210px minmax(0, 1fr);
  gap: 20px;
  align-items: start;
  margin-top: 14px;
}

.chronology-index {
  position: sticky;
  top: 128px;
  max-height: calc(100vh - 150px);
  padding: 14px 12px;
  overflow: auto;
  border: 1px solid var(--line);
  border-radius: var(--r-m);
  background: var(--bg-panel);
  backdrop-filter: blur(14px);
  -webkit-backdrop-filter: blur(14px);
}

.index-title {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 5px 9px;
  border-bottom: 1px solid var(--line);
}

.index-title b {
  color: var(--gold-2);
  font-family: var(--serif);
  font-size: 13px;
  font-weight: 600;
}

.index-title span {
  color: var(--tx-4);
  font-family: var(--mono);
  font-size: 9px;
}

.index-era {
  margin-top: 10px;
}

.index-era-name {
  display: flex;
  align-items: center;
  gap: 5px;
  padding: 0 5px 5px;
  font-size: 10px;
  font-weight: 700;
}

.index-era-name i {
  flex: none;
  width: 5px;
  height: 12px;
  border-radius: 2px;
}

.index-era-name small {
  margin-left: auto;
  color: var(--tx-4);
  font-family: var(--mono);
  font-size: 8px;
  font-weight: 400;
}

.index-year {
  display: flex;
  align-items: center;
  gap: 7px;
  width: 100%;
  padding: 5px 6px;
  border: 0;
  border-radius: 6px;
  color: var(--tx-3);
  background: transparent;
  text-align: left;
  cursor: pointer;
  transition: color 0.16s var(--ease), background 0.16s var(--ease);
}

.index-year:hover,
.index-year.active {
  color: var(--gold-2);
  background: var(--gold-soft);
}

.index-dot {
  width: 6px;
  height: 6px;
  flex: none;
  border-radius: 50%;
}

.index-year-label {
  font-family: var(--mono);
  font-size: 10px;
  font-variant-numeric: tabular-nums;
}

.index-year em {
  margin-left: auto;
  color: var(--tx-4);
  font-family: var(--mono);
  font-size: 9px;
  font-style: normal;
}

.back-top {
  width: 100%;
  margin-top: 10px;
  padding: 7px;
  border: 0;
  border-top: 1px solid var(--line);
  color: var(--tx-3);
  background: transparent;
  font-size: 10px;
  cursor: pointer;
}

.back-top:hover {
  color: var(--gold-2);
}

.chronicle {
  min-width: 0;
  padding-bottom: 60px;
}

.era-section {
  margin-bottom: 28px;
}

.era-banner {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 14px;
  margin-bottom: 6px;
  padding: 16px 18px;
  overflow: hidden;
  border: 1px solid color-mix(in srgb, var(--era-color) 34%, transparent);
  border-radius: var(--r-m);
  background:
    radial-gradient(circle at 0% 0%, color-mix(in srgb, var(--era-color) 18%, transparent), transparent 46%),
    linear-gradient(120deg, var(--bg-panel-solid), var(--bg-deep));
}

.era-kicker {
  color: var(--era-color);
  font-size: 8px;
  font-weight: 750;
  letter-spacing: 0.12em;
}

.era-banner h3 {
  margin: 2px 0 3px;
  color: var(--gold-2);
  font-family: var(--serif);
  font-size: 18px;
  font-weight: 800;
}

.era-banner p {
  max-width: 620px;
  margin: 0;
  color: var(--tx-3);
  font-size: 11px;
  line-height: 1.6;
}

.era-banner-meta {
  flex: none;
  text-align: right;
}

.era-banner-meta b,
.era-banner-meta span {
  display: block;
}

.era-banner-meta b {
  color: var(--era-color);
  font-size: 12px;
  font-variant-numeric: tabular-nums;
}

.era-banner-meta span {
  margin-top: 3px;
  color: var(--tx-4);
  font-size: 9px;
}

.time-gap {
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
  height: 34px;
  margin-left: 22px;
  color: var(--tx-4);
  font-size: 9px;
}

.time-gap::before {
  position: absolute;
  top: 0;
  bottom: 0;
  left: 0;
  width: 1px;
  content: "";
  background: repeating-linear-gradient(to bottom, var(--line-2) 0 4px, transparent 4px 9px);
}

.time-gap span {
  padding: 2px 8px;
  border: 1px dashed var(--line-2);
  border-radius: 999px;
  background: var(--bg-panel-solid);
}

.year-section {
  scroll-margin-top: 138px;
}

.year-header {
  position: sticky;
  top: 118px;
  z-index: 4;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
  padding: 7px 0 7px 20px;
  background: linear-gradient(to bottom, rgba(10, 8, 24, 0.92) 72%, rgba(10, 8, 24, 0));
}

.year-title {
  display: flex;
  align-items: baseline;
  gap: 7px;
}

.year-title::before {
  width: 9px;
  height: 9px;
  margin-right: 2px;
  border: 2px solid var(--gold-line);
  border-radius: 50%;
  content: "";
  background: var(--bg-void);
}

.year-number {
  color: var(--gold-2);
  font-family: var(--serif);
  font-size: 18px;
  font-variant-numeric: tabular-nums;
  font-weight: 850;
}

.year-caption {
  color: var(--tx-4);
  font-size: 9px;
}

.quick-add {
  color: var(--gold-2);
  font-size: 10px;
  opacity: 0;
  transition: opacity 0.16s ease;
}

.year-section:hover .quick-add {
  opacity: 1;
}

.event-list {
  position: relative;
  display: grid;
  gap: 9px;
  margin-left: 24px;
  padding: 2px 0 6px 20px;
  border-left: 1px solid var(--line);
}

.event-drag-row {
  min-width: 0;
}

.event-drag-row:active {
  cursor: grabbing;
}

.skeleton-list {
  display: grid;
  gap: 9px;
}

.skeleton-card {
  display: flex;
  gap: 14px;
  padding: 18px;
  border: 1px solid var(--line);
  border-radius: var(--r-m);
  background: var(--bg-panel);
}

.skeleton-date {
  width: 54px;
  height: 34px;
  border-radius: 6px;
  background: var(--gold-soft);
  animation: shimmer 1.4s infinite;
}

.skeleton-copy {
  flex: 1;
}

.skeleton-title,
.skeleton-line {
  display: block;
  height: 10px;
  margin-bottom: 9px;
  border-radius: 4px;
  background: var(--gold-soft);
  animation: shimmer 1.4s infinite;
}

.skeleton-title {
  width: 38%;
  height: 15px;
}

.skeleton-line {
  width: 86%;
}

.skeleton-line.short {
  width: 60%;
}

@keyframes shimmer {
  50% { opacity: 0.45; }
}

.empty-state {
  padding-top: 80px;
}

.empty-hint {
  color: var(--tx-4);
  font-size: 11px;
}

.history-body {
  min-height: 120px;
}

.history-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
  padding: 12px 0;
  border-bottom: 1px solid var(--line);
}

.history-row b,
.history-row span {
  display: block;
}

.history-row b {
  color: var(--tx-1);
  font-size: 12px;
}

.history-row span {
  margin-top: 3px;
  color: var(--tx-4);
  font-size: 10px;
}

.form-grid {
  display: grid;
  gap: 12px;
}

.form-grid.two {
  grid-template-columns: 1fr 1fr;
}

.form-grid.three {
  grid-template-columns: 1fr 1fr 1fr;
}

.image-upload {
  display: flex;
  align-items: flex-start;
  gap: 12px;
}

.image-preview {
  width: 160px;
  height: 96px;
  border-radius: 8px;
}

.image-actions {
  display: flex;
  align-items: center;
  gap: 6px;
}

@media (max-width: 1100px) {
  .timeline-layout {
    grid-template-columns: 180px minmax(0, 1fr);
  }

  .filter-select {
    width: 110px;
  }

  .search-input {
    width: 170px;
  }

  .year-header {
    position: static;
  }

  .quick-add {
    opacity: 1;
  }
}

@media (max-width: 900px) {
  .timeline-layout {
    grid-template-columns: minmax(0, 1fr);
  }

  .chronology-index {
    display: none;
  }

  .mobile-year-bar {
    display: flex;
  }

  .year-overview {
    display: none;
  }

  :deep(.world-tabs) {
    max-width: 100%;
    min-width: 0;
    overflow: hidden;
  }

  :deep(.world-tabs .el-tabs__nav-wrap) {
    max-width: 100%;
    overflow-x: auto;
  }

  .year-header {
    position: static;
  }

  .quick-add {
    opacity: 1;
  }

  .stat-strip {
    grid-template-columns: repeat(4, minmax(0, 1fr));
  }

  .stat-status {
    display: none;
  }
}

@media (max-width: 700px) {
  .page-head {
    flex-direction: column;
  }

  .head-actions {
    width: 100%;
    flex-wrap: wrap;
  }

  .stat-strip {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .filter-bar {
    align-items: stretch;
  }

  .search-input,
  .filter-select,
  .year-range {
    width: 100%;
  }

  .density-switch {
    margin-left: 0;
  }

  .era-banner {
    align-items: flex-start;
    flex-direction: column;
    padding: 13px;
  }

  .era-banner-meta {
    text-align: left;
  }

  .year-header {
    position: static;
    padding-left: 8px;
  }

  .event-list {
    margin-left: 8px;
    padding-left: 10px;
  }

  .form-grid.two,
  .form-grid.three {
    grid-template-columns: 1fr;
  }

  .image-preview {
    width: 120px;
    height: 76px;
  }
}

@media print {
  .page-head,
  .stat-strip,
  .filter-bar,
  .mobile-year-bar,
  .chronology-index,
  .back-top,
  .el-drawer,
  .el-overlay,
  :global(.world-tabs) {
    display: none !important;
  }

  .timeline-page {
    max-width: none;
  }

  .timeline-layout {
    display: block;
  }

  .era-section {
    break-inside: avoid;
  }

  .year-section {
    break-inside: avoid;
  }

  .event-card {
    box-shadow: none;
  }
}
</style>
