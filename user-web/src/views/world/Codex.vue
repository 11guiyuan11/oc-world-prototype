<template>
  <div class="codex-page">
    <WorldTabs :world-id="worldId" :world-name="world?.name" active="codex" />

    <section class="codex-hero">
      <div class="hero-copy">
        <p class="hero-kicker">CODEX · 设定库</p>
        <h2>图鉴与地图</h2>
        <p class="hero-sub">把地点、组织、物品与术语沉淀成可检索的世界设定。</p>
        <div class="hero-stats">
          <span><b>{{ facets.total || 0 }}</b> 条目</span>
          <span><b>{{ activeCategoryCount }}</b> 分类</span>
          <span><b>{{ facets.tags?.length || 0 }}</b> 标签</span>
          <span><b>{{ facets.withCover || 0 }}</b> 有封面</span>
        </div>
      </div>
      <div class="hero-actions">
        <el-button @click="tab = 'map'">打开地图</el-button>
        <el-button type="primary" @click="openCreate">＋ 新增条目</el-button>
      </div>
      <span class="hero-mark">典</span>
    </section>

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
            <span class="pill-icon" :style="{ color: categoryMeta(item.name).color }">{{ categoryMeta(item.name).icon }}</span>
            <span>{{ item.name }}</span>
            <b>{{ item.count }}</b>
          </button>
        </div>

        <div class="toolbar">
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
  color: #4a3b5e;
}

.codex-hero {
  position: relative;
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 16px;
  overflow: hidden;
  margin-bottom: 12px;
  padding: 20px 22px;
  border-radius: 15px;
  color: #fff;
  background:
    radial-gradient(circle at 84% 8%, rgba(124, 58, 237, 0.36), transparent 36%),
    linear-gradient(120deg, #2b2338, #1f2937 60%, #312e81);
}

.hero-copy {
  position: relative;
  z-index: 1;
}

.hero-kicker {
  margin: 0 0 4px;
  color: #b7a6d6;
  font-size: 8px;
  font-weight: 750;
  letter-spacing: 0.18em;
}

.hero-copy h2 {
  margin: 0;
  color: #fff;
  font-size: 25px;
  font-weight: 850;
  letter-spacing: -0.03em;
}

.hero-sub {
  margin: 4px 0 9px;
  color: rgba(255, 255, 255, 0.55);
  font-size: 10px;
}

.hero-stats {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  color: rgba(255, 255, 255, 0.45);
  font-size: 8px;
}

.hero-stats b {
  margin-right: 2px;
  color: #dcd3ec;
  font-size: 13px;
  font-variant-numeric: tabular-nums;
}

.hero-actions {
  position: relative;
  z-index: 1;
  display: flex;
  flex: none;
  gap: 6px;
}

.hero-mark {
  position: absolute;
  right: 22%;
  bottom: -28px;
  color: rgba(255, 255, 255, 0.035);
  font-size: 150px;
  font-weight: 900;
  line-height: 1;
}

.tabs :deep(.el-tabs__header) {
  margin-bottom: 10px;
}

.category-rail {
  display: flex;
  gap: 5px;
  overflow-x: auto;
  padding: 2px 0 8px;
  scrollbar-width: thin;
}

.category-pill {
  display: flex;
  align-items: center;
  flex: none;
  gap: 5px;
  padding: 6px 10px;
  border: 1px solid rgba(150, 126, 178, 0.14);
  border-radius: 8px;
  color: #77688c;
  background: #fff;
  font-size: 11px;
  line-height: 1.4;
  white-space: nowrap;
  cursor: pointer;
}

.category-pill:hover {
  border-color: #dcd3ec;
  background: #f6f1fa;
}

.category-pill.active {
  border-color: #cdc0e2;
  color: #8b76b8;
  background: #f6f1fa;
}

.category-pill b {
  color: #b3a8c4;
  font-size: 10px;
  font-weight: 600;
}

.pill-icon {
  font-size: 12px;
}

.toolbar {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 6px;
  margin: 5px 0 12px;
  padding: 8px;
  border: 1px solid rgba(150, 126, 178, 0.12);
  border-radius: 9px;
  background: #f6f1fa;
}

.search {
  width: 245px;
}

.tag-select {
  width: 128px;
}

.sort-select {
  width: 112px;
}

.view-toggle {
  margin-left: auto;
}

.reset-button {
  padding-right: 2px;
  padding-left: 2px;
  color: #a99cb8;
  font-size: 9px;
}

.codex-grid {
  min-height: 220px;
}

.codex-grid.mode-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(272px, 1fr));
  gap: 10px;
}

.codex-grid.mode-list {
  display: grid;
  gap: 7px;
}

.empty {
  grid-column: 1 / -1;
}

.list-meta {
  margin-top: 9px;
  color: #c3b9d1;
  font-size: 8px;
  text-align: right;
}

@media (max-width: 1000px) {
  .codex-grid.mode-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 700px) {
  .codex-hero {
    align-items: flex-start;
    flex-direction: column;
    padding: 16px;
  }

  .hero-actions {
    align-self: stretch;
  }

  .hero-actions .el-button {
    flex: 1;
  }

  .search,
  .tag-select,
  .sort-select {
    width: 100%;
  }

  .view-toggle {
    margin-left: 0;
  }

  .codex-grid.mode-grid {
    grid-template-columns: 1fr;
  }
}
</style>
