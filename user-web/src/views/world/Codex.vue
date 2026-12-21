<template>
  <div class="codex-page">
    <WorldTabs :world-id="worldId" :world-name="world?.name" active="codex" />

    <div class="oc-page-head">
      <div class="head-copy">
        <div class="oc-mini-label">CODEX &amp; ATLAS · {{ world?.name || '世界' }}</div>
        <h2>图鉴地图</h2>
        <p>把设定沉淀成图鉴，把地点铺成星图。</p>
        <div class="head-stats">
          <span><b>{{ facets.total || 0 }}</b> 条目</span>
          <span><b>{{ activeCategoryCount }}</b> 分类</span>
          <span><b>{{ facets.tags?.length || 0 }}</b> 标签</span>
          <span><b>{{ facets.withCover || 0 }}</b> 有封面</span>
        </div>
      </div>
      <div class="oc-filters">
        <el-input
          v-model="keyword"
          class="search"
          clearable
          placeholder="搜索标题、摘要、正文或标签"
          @keyup.enter="loadCodex"
          @clear="loadCodex"
        />
        <el-select v-model="tag" clearable placeholder="全部标签" class="tag-select">
          <el-option v-for="item in facets.tags || []" :key="item.name" :label="`${item.name} ${item.count}`" :value="item.name" />
        </el-select>
        <el-select v-model="sort" class="sort-select">
          <el-option label="置顶优先" value="pinned" />
          <el-option label="最近更新" value="updated" />
          <el-option label="按标题" value="name" />
          <el-option label="创建时间" value="created" />
        </el-select>
        <div class="view-toggle">
          <el-radio-group v-model="viewMode" size="small">
            <el-radio-button value="grid">▦</el-radio-button>
            <el-radio-button value="list">☷</el-radio-button>
          </el-radio-group>
        </div>
        <el-button text class="reset-button" @click="resetFilters">重置</el-button>
        <el-button @click="tab = 'map'">打开地图</el-button>
        <el-button type="primary" @click="openCreate">＋ 新增条目</el-button>
      </div>
    </div>

    <el-tabs v-model="tab" class="tabs">
      <el-tab-pane label="图鉴" name="codex">
        <div class="category-rail">
          <button class="category-pill" :class="{ active: !category }" @click="selectCategory('')">
            <span class="pill-icon">▤</span>
            <span>全部</span>
            <b>{{ facets.total || 0 }}</b>
          </button>
          <button
            v-for="item in categoryOptions"
            :key="item.name"
            class="category-pill"
            :class="{ active: category === item.name }"
            @click="selectCategory(item.name)"
          >
            <span class="pill-icon">{{ categoryMeta(item.name).icon }}</span>
            <span>{{ item.name }}</span>
            <b>{{ item.count }}</b>
          </button>
        </div>

        <div v-loading="loading" class="codex-grid" :class="`mode-${viewMode}`">
          <CodexCard
            v-for="entry in codexList"
            :key="entry.id"
            :entry="entry"
            :view-mode="viewMode"
            @open="openDetail"
            @edit="openEdit"
            @pin="togglePin"
            @delete="removeCodex"
          />
          <el-empty v-if="!loading && !codexList.length" class="empty" description="当前条件下没有图鉴条目">
            <template #description>
              <p>{{ keyword || category || tag ? '没有匹配条目，试试放宽筛选。' : '还没有图鉴条目，先记录第一个设定。' }}</p>
            </template>
            <el-button type="primary" @click="openCreate">新增条目</el-button>
          </el-empty>
        </div>
        <div v-if="codexList.length" class="list-meta">
          共 {{ codexList.length }} 条
          <span v-if="keyword || category || tag"> · 已筛选</span>
        </div>
      </el-tab-pane>

      <el-tab-pane label="地图" name="map" lazy>
        <WorldMap :world-id="worldId" :world="world" />
      </el-tab-pane>
    </el-tabs>

    <CodexEditorDialog
      v-model="editorVisible"
      :world-id="worldId"
      :workspace-id="world?.workspaceId"
      :entry="editingEntry"
      @saved="onSaved"
    />

    <CodexDetailDrawer
      v-model="drawerVisible"
      :entry="selectedEntry"
      @edit="openEdit"
      @pin="togglePin"
      @delete="removeCodex"
    />
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import WorldTabs from '@/components/WorldTabs.vue'
import WorldMap from '@/components/map/WorldMap.vue'
import CodexCard from '@/components/codex/CodexCard.vue'
import CodexDetailDrawer from '@/components/codex/CodexDetailDrawer.vue'
import CodexEditorDialog from '@/components/codex/CodexEditorDialog.vue'
import { getWorld } from '@/api/world'
import { deleteCodex, getCodexFacets, listCodex, updateCodex } from '@/api/codex'
import { CODEX_CATEGORIES, categoryMeta } from '@/utils/codex'

const route = useRoute()
const worldId = Number(route.params.id)

const world = ref(null)
const tab = ref(route.query.tab === 'map' ? 'map' : 'codex')
const codexList = ref([])
const facets = reactive({ total: 0, pinned: 0, withCover: 0, categories: [], tags: [] })
const loading = ref(false)
const category = ref('')
const keyword = ref('')
const tag = ref('')
const sort = ref('pinned')
const viewMode = ref('grid')
const editorVisible = ref(false)
const editingEntry = ref(null)
const drawerVisible = ref(false)
const selectedEntry = ref(null)

const categoryOptions = computed(() => {
  const map = new Map((facets.categories || []).map((item) => [item.name, item.count]))
  return CODEX_CATEGORIES.map((name) => ({ name, count: map.get(name) || 0 }))
})
const activeCategoryCount = computed(() => categoryOptions.value.filter((item) => item.count > 0).length)

watch(
  () => route.query.tab,
  (value) => {
    if (value === 'map' || value === 'codex') tab.value = value
  }
)

watch(
  () => [category.value, tag.value, sort.value],
  () => loadCodex()
)

async function loadWorld() {
  world.value = await getWorld(worldId)
}

async function loadFacets() {
  const data = await getCodexFacets(worldId)
  Object.assign(facets, data)
}

async function loadCodex() {
  loading.value = true
  try {
    codexList.value = await listCodex(worldId, {
      category: category.value,
      keyword: keyword.value,
      tag: tag.value,
      sort: sort.value
    })
    if (selectedEntry.value) {
      const refreshed = codexList.value.find((item) => item.id === selectedEntry.value.id)
      if (refreshed) selectedEntry.value = refreshed
    }
  } finally {
    loading.value = false
  }
}

function selectCategory(value) {
  category.value = value
}

function resetFilters() {
  category.value = ''
  keyword.value = ''
  tag.value = ''
  sort.value = 'pinned'
  loadCodex()
}

function openCreate() {
  editingEntry.value = null
  editorVisible.value = true
}

function openEdit(entry) {
  editingEntry.value = entry
  editorVisible.value = true
  drawerVisible.value = false
}

function openDetail(entry) {
  selectedEntry.value = entry
  drawerVisible.value = true
}

async function onSaved(saved) {
  editorVisible.value = false
  editingEntry.value = null
  await Promise.all([loadCodex(), loadFacets()])
  if (drawerVisible.value && saved) {
    selectedEntry.value = saved
  }
}

function entryPayload(entry, overrides = {}) {
  return {
    category: entry.category,
    title: entry.title,
    summary: entry.summary || '',
    coverUrl: entry.coverUrl || '',
    content: entry.content || '',
    tags: entry.tags || [],
    pinned: entry.pinned === true,
    version: entry.version,
    ...overrides
  }
}

async function togglePin(entry) {
  try {
    const saved = await updateCodex(entry.id, entryPayload(entry, { pinned: !entry.pinned }))
    ElMessage.success(saved.pinned ? '已置顶条目' : '已取消置顶')
    await Promise.all([loadCodex(), loadFacets()])
    if (selectedEntry.value?.id === saved.id) selectedEntry.value = saved
  } catch {
    ElMessage.error('置顶失败，请刷新后重试')
  }
}

async function removeCodex(entry) {
  try {
    await ElMessageBox.confirm(`删除图鉴条目「${entry.title}」？`, '删除条目', { type: 'warning' })
  } catch {
    return
  }
  try {
    await deleteCodex(entry.id)
    if (selectedEntry.value?.id === entry.id) {
      drawerVisible.value = false
      selectedEntry.value = null
    }
    ElMessage.success('条目已删除')
    await Promise.all([loadCodex(), loadFacets()])
  } catch {
    ElMessage.error('删除图鉴条目失败')
  }
}

onMounted(async () => {
  await Promise.all([loadWorld(), loadFacets(), loadCodex()])
})
</script>

<style scoped>
.codex-page {
  width: 100%;
  max-width: 1180px;
  min-width: 0;
  margin: 0 auto;
  color: var(--tx-1);
}

.head-copy {
  min-width: 0;
}

.head-stats {
  display: flex;
  flex-wrap: wrap;
  gap: 14px;
  margin-top: 10px;
  color: var(--tx-3);
  font-family: var(--mono);
  font-size: 10px;
  letter-spacing: 0.04em;
}

.head-stats b {
  margin-right: 3px;
  color: var(--gold-2);
  font-size: 13px;
  font-variant-numeric: tabular-nums;
}

.tabs :deep(.el-tabs__header) {
  margin-bottom: 12px;
}

.category-rail {
  display: flex;
  gap: 8px;
  overflow-x: auto;
  padding: 2px 0 10px;
  scrollbar-width: thin;
}

.category-pill {
  display: inline-flex;
  align-items: center;
  flex: none;
  gap: 6px;
  padding: 6px 12px;
  border: 1px solid var(--line);
  border-radius: 999px;
  background: rgba(10, 8, 26, 0.62);
  color: var(--tx-2);
  font-size: 11px;
  line-height: 1.4;
  white-space: nowrap;
  cursor: pointer;
  transition: all 0.2s var(--ease);
}

.category-pill:hover {
  border-color: var(--gold-line);
  color: var(--tx-1);
}

.category-pill.active {
  border-color: var(--gold-line);
  background: var(--gold-soft);
  color: var(--gold-2);
}

.category-pill b {
  color: var(--tx-3);
  font-family: var(--mono);
  font-size: 10px;
  font-weight: 600;
}

.category-pill.active b {
  color: var(--gold-2);
}

.pill-icon {
  color: var(--gold);
  font-size: 12px;
}

.search {
  width: 220px;
}

.tag-select {
  width: 128px;
}

.sort-select {
  width: 116px;
}

.view-toggle {
  display: inline-flex;
}

.reset-button {
  padding-right: 4px;
  padding-left: 4px;
  color: var(--tx-3);
  font-size: 11px;
}

.reset-button:hover {
  color: var(--gold-2);
}

.codex-grid {
  min-height: 220px;
}

.codex-grid.mode-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(272px, 1fr));
  gap: 14px;
}

.codex-grid.mode-list {
  display: grid;
  gap: 10px;
}

.empty {
  grid-column: 1 / -1;
}

.list-meta {
  margin-top: 12px;
  color: var(--tx-4);
  font-family: var(--mono);
  font-size: 10px;
  letter-spacing: 0.06em;
  text-align: right;
}

@media (max-width: 1100px) {
  .codex-grid.mode-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 700px) {
  .oc-page-head {
    align-items: flex-start;
  }

  .oc-filters {
    width: 100%;
  }

  .search,
  .tag-select,
  .sort-select {
    width: 100%;
  }

  .codex-grid.mode-grid {
    grid-template-columns: 1fr;
  }
}
</style>
