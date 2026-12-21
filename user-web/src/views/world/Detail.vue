<template>
  <div class="detail-page">
    <WorldTabs :world-id="worldId" :world-name="world?.name" active="overview" />

    <template v-if="world">
      <div class="oc-page-head">
        <div>
          <div class="oc-mini-label">CHARACTER ARCANA · {{ world.name }}</div>
          <h2>角色牌库</h2>
          <p>每位角色，都是一张大阿卡纳。悬停牌面，窥见命运。</p>
        </div>
        <div class="oc-filters">
          <el-input
            v-model="query.keyword"
            class="filter-search"
            clearable
            placeholder="搜寻角色…"
            @keyup.enter="search"
            @clear="search"
          />
          <el-select v-model="query.faction" clearable placeholder="全部阵营" class="filter-select">
            <el-option
              v-for="faction in facets?.factions || []"
              :key="faction.name"
              :label="`${faction.name} ${faction.count}`"
              :value="faction.name"
            />
          </el-select>
          <el-select v-model="query.tag" clearable placeholder="性格标签" class="filter-select">
            <el-option
              v-for="tag in facets?.tags || []"
              :key="tag.name"
              :label="`${tag.name} ${tag.count}`"
              :value="tag.name"
            />
          </el-select>
          <el-select v-model="query.sort" class="filter-select sort-select">
            <el-option label="置顶优先" value="pinned" />
            <el-option label="最近更新" value="updated" />
            <el-option label="按名称" value="name" />
            <el-option label="创建时间" value="created" />
          </el-select>
          <el-switch v-model="query.hasAvatar" active-text="有头像" />
          <el-switch v-model="query.pinned" active-text="只看置顶" />
          <div class="oc-seg-small view-seg">
            <button type="button" :class="{ on: viewMode === 'grid' }" @click="viewMode = 'grid'">牌阵</button>
            <button type="button" :class="{ on: viewMode === 'list' }" @click="viewMode = 'list'">列表</button>
          </div>
          <el-button text class="filter-reset" @click="resetFilters">重置</el-button>
          <el-button type="primary" @click="openCreate">＋ 新增角色</el-button>
        </div>
      </div>

      <section class="oc-hero world-hero" :style="coverStyle">
        <span class="oc-corner tl"></span>
        <span class="oc-corner tr"></span>
        <span class="oc-corner bl"></span>
        <span class="oc-corner br"></span>
        <div class="hero-mark">{{ world.name?.slice(0, 1) }}</div>

        <div class="hero-top">
          <div class="hero-badges">
            <span class="oc-chip gold">{{ visibilityLabel(world.visibility) }}</span>
            <span v-if="world.era" class="oc-chip">{{ world.era }}</span>
            <span v-if="world.calendarName" class="oc-chip cyan">{{ world.calendarName }}</span>
          </div>
          <div class="hero-actions">
            <el-button size="small" @click="worldEditVisible = true">编辑世界观</el-button>
            <el-button size="small" type="primary" @click="$router.push(`/worlds/${worldId}/relations`)">
              进入关系图 →
            </el-button>
          </div>
        </div>

        <div class="hero-content">
          <p class="hero-kicker oc-mini-label">WORLD OVERVIEW · 世界概览</p>
          <h1>{{ world.name }}</h1>
          <p class="hero-tagline">{{ world.tagline || '还没有一句话简介' }}</p>
          <div v-if="world.genreTags?.length" class="hero-tags">
            <span v-for="tag in world.genreTags" :key="tag" class="oc-tag">{{ tag }}</span>
          </div>
          <p class="hero-description">{{ world.description || '还没有填写世界观简介。' }}</p>
          <div class="hero-meta">
            <span>创建于 {{ formatDate(world.createTime) }}</span>
            <span>最近更新 {{ formatDate(world.updateTime) }}</span>
          </div>
        </div>

        <div class="stat-row">
          <div class="stat">
            <b>{{ facets?.total ?? 0 }}</b>
            <span>角色 · 置顶 {{ facets?.pinned || 0 }}</span>
          </div>
          <div class="stat">
            <b>{{ overview.relations }}</b>
            <span>人物关系</span>
          </div>
          <div class="stat">
            <b>{{ overview.events }}</b>
            <span>时间轴事件</span>
          </div>
          <div class="stat">
            <b>{{ overview.codex }}</b>
            <span>图鉴条目</span>
          </div>
          <div class="stat">
            <b>{{ overview.markers }}</b>
            <span>地图地点</span>
          </div>
        </div>
      </section>

      <AchievementStrip class="detail-achv" :items="worldMedals" />

      <div class="codex-layout">
        <section class="roster-section">
          <div class="section-head">
            <div class="oc-section-title">
              角色牌库
              <small>共 {{ total }} 位 · 点击牌面查看完整档案</small>
            </div>
          </div>

          <div v-loading="loading" class="character-grid" :class="`mode-${viewMode}`">
            <CharacterCard
              v-for="(character, index) in characters"
              :key="character.id"
              :character="character"
              :view-mode="viewMode"
              :index="(query.current - 1) * query.size + index"
              @open="openCharacter"
              @edit="openEdit"
              @delete="removeCharacter"
              @pin="togglePin"
            />
            <el-empty
              v-if="!loading && !characters.length"
              class="empty-roster"
              description="当前条件下没有角色"
            >
              <template #description>
                <p>{{ query.keyword || query.faction || query.tag ? '没有匹配的角色，试试放宽筛选。' : '还没有角色，先创建第一个角色。' }}</p>
              </template>
              <el-button type="primary" @click="openCreate">新增角色</el-button>
            </el-empty>
          </div>

          <div v-if="total > 0" class="pager">
            <el-pagination
              v-model:current-page="query.current"
              v-model:page-size="query.size"
              :total="total"
              :page-sizes="[6, 12, 24]"
              layout="total, sizes, prev, pager, next"
              @current-change="loadCharacters"
              @size-change="onPageSizeChange"
            />
          </div>
        </section>

        <aside class="inspector">
          <section class="oc-panel insp-panel">
            <div class="insp-title">世界速览</div>
            <div class="oc-kv"><span>时代</span><b>{{ world.era || '未设定' }}</b></div>
            <div class="oc-kv"><span>纪年</span><b>{{ world.calendarName || '未设定' }}</b></div>
            <div class="oc-kv"><span>起始年</span><b>{{ world.calendarStart ?? '—' }}</b></div>
            <div class="oc-kv"><span>可见性</span><b>{{ visibilityLabel(world.visibility) }}</b></div>
          </section>

          <section class="oc-panel insp-panel">
            <div class="insp-title">阵营分布</div>
            <div v-if="topFactions.length" class="faction-list">
              <div v-for="faction in topFactions" :key="faction.name" class="faction-row">
                <span>{{ faction.name }}</span>
                <div class="faction-track"><i :style="{ width: `${(faction.count / maxFactionCount) * 100}%` }" /></div>
                <b>{{ faction.count }}</b>
              </div>
            </div>
            <p v-else class="side-empty">还没有阵营信息，可以在角色档案里补充。</p>
          </section>

          <section class="oc-panel insp-panel completion-card">
            <div class="insp-title">档案完整度</div>
            <div class="completion-row">
              <span>有头像</span><b>{{ facets?.withAvatar || 0 }} / {{ facets?.total || 0 }}</b>
            </div>
            <div class="completion-track">
              <i :style="{ width: `${avatarCompletion}%` }" />
            </div>
            <p>完善头像、身份和人物关系，会让关系图与展示卡更完整。</p>
          </section>

          <section class="oc-panel insp-panel">
            <div class="insp-title">创作入口</div>
            <div class="quick-list">
              <button
                v-for="card in quickCards"
                :key="card.key"
                class="quick-card"
                @click="$router.push(card.to)"
              >
                <span class="quick-icon">{{ card.icon }}</span>
                <span class="quick-copy">
                  <b>{{ card.title }}</b>
                  <small>{{ card.hint }}</small>
                </span>
                <span class="quick-count">{{ card.count }}</span>
                <span class="quick-arrow">→</span>
              </button>
            </div>

            <div v-if="world.genreTags?.length" class="panel-tags">
              <span class="oc-mini-label">世界标签</span>
              <span v-for="tag in world.genreTags" :key="tag" class="oc-tag">{{ tag }}</span>
            </div>

            <div v-if="recentCharacters.length" class="panel-recent">
              <div class="panel-subhead">
                <span class="oc-mini-label">最近档案</span>
                <small>点击进入角色</small>
              </div>
              <div class="recent-list">
                <button
                  v-for="character in recentCharacters"
                  :key="character.id"
                  class="recent-character"
                  @click="openCharacter(character)"
                >
                  <el-avatar :size="24" :src="character.avatarUrl || undefined" :style="{ background: character.themeColor || '#7c3aed' }">
                    {{ character.name?.slice(0, 1) }}
                  </el-avatar>
                  <span>{{ character.name }}</span>
                  <small>{{ character.identity || '身份未设定' }}</small>
                </button>
              </div>
            </div>
          </section>
        </aside>
      </div>
    </template>

    <div v-else v-loading="true" class="page-loading" />

    <CharacterEditorDialog
      v-model="editorVisible"
      :world-id="worldId"
      :workspace-id="world?.workspaceId"
      :character="editingCharacter"
      :default-color="'#7c3aed'"
      @saved="onCharacterSaved"
    />

    <WorldEditorDialog
      v-model="worldEditVisible"
      :world="world"
      @saved="onWorldSaved"
    />

    <CharacterDetailDrawer
      v-model="drawerVisible"
      :character="selectedCharacter"
      :profile="selectedProfile"
      :loading="profileLoading"
      @edit="openEdit"
      @delete="removeCharacter"
      @pin="togglePin"
      @open-character="openCharacterById"
      @open-timeline="openTimelineEvent"
    />
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import WorldTabs from '@/components/WorldTabs.vue'
import CharacterCard from '@/components/character/CharacterCard.vue'
import AchievementStrip from '@/components/gamify/AchievementStrip.vue'
import { worldAchievements } from '@/utils/gamify'
import CharacterDetailDrawer from '@/components/character/CharacterDetailDrawer.vue'
import CharacterEditorDialog from '@/components/character/CharacterEditorDialog.vue'
import WorldEditorDialog from '@/components/character/WorldEditorDialog.vue'
import { getWorld } from '@/api/world'
import {
  deleteCharacter,
  getCharacter,
  getCharacterFacets,
  getCharacterProfile,
  pageCharacters,
  updateCharacter
} from '@/api/character'
import { listRelations } from '@/api/relation'
import { listTimeline } from '@/api/timeline'
import { listCodex } from '@/api/codex'
import { getWorldMap } from '@/api/map'

const route = useRoute()
const router = useRouter()
const worldId = Number(route.params.id)

const world = ref(null)
const characters = ref([])
const facets = ref(null)
const total = ref(0)
const loading = ref(true)
const drawerVisible = ref(false)
const selectedCharacter = ref(null)
const selectedProfile = ref(null)
const profileLoading = ref(false)
const editorVisible = ref(false)
const editingCharacter = ref(null)
const worldEditVisible = ref(false)
const viewMode = ref('grid')
const overview = reactive({ relations: 0, events: 0, codex: 0, markers: 0 })

const query = reactive({
  keyword: '',
  faction: '',
  tag: '',
  hasAvatar: false,
  pinned: false,
  sort: 'pinned',
  current: 1,
  size: 12
})

const coverStyle = computed(() => {
  if (world.value?.coverUrl) {
    return {
      backgroundImage: `linear-gradient(135deg, rgba(10,8,26,.92), rgba(10,8,26,.62) 62%, rgba(20,16,48,.55)), url(${world.value.coverUrl})`,
      backgroundSize: 'cover',
      backgroundPosition: 'center'
    }
  }
  return {}
})

const worldMedals = computed(() => worldAchievements({ facets: facets.value, overview }))
const topFactions = computed(() => (facets.value?.factions || []).slice(0, 4))
const recentCharacters = computed(() => characters.value.slice(0, 3))
const maxFactionCount = computed(() => Math.max(1, ...topFactions.value.map((faction) => faction.count)))
const avatarCompletion = computed(() => {
  if (!facets.value?.total) return 0
  return Math.round(((facets.value.withAvatar || 0) / facets.value.total) * 100)
})
const quickCards = computed(() => [
  {
    key: 'relations',
    title: '关系网络',
    hint: '梳理人物之间的连接',
    icon: '⌘',
    color: '#9b86c8',
    count: overview.relations,
    to: `/worlds/${worldId}/relations`
  },
  {
    key: 'timeline',
    title: '编年史',
    hint: '把世界大事写进时间轴',
    icon: '◷',
    color: '#8fa8c4',
    count: overview.events,
    to: `/worlds/${worldId}/timeline`
  },
  {
    key: 'codex',
    title: '图鉴与地图',
    hint: '沉淀地点、组织与设定',
    icon: '▤',
    color: '#8fa8c4',
    count: overview.codex,
    to: `/worlds/${worldId}/codex`
  },
  {
    key: 'share',
    title: '展示卡',
    hint: '整理一张可分享的角色卡',
    icon: '◇',
    color: '#f59e0b',
    count: facets.value?.total || 0,
    to: `/worlds/${worldId}/share-card`
  }
])

watch(
  () => [query.faction, query.tag, query.hasAvatar, query.pinned, query.sort],
  () => {
    query.current = 1
    loadCharacters()
  }
)

async function loadWorld() {
  world.value = await getWorld(worldId)
}

async function loadFacets() {
  facets.value = await getCharacterFacets(worldId)
}

async function loadCharacters() {
  loading.value = true
  try {
    const data = await pageCharacters(worldId, {
      keyword: query.keyword,
      faction: query.faction,
      tag: query.tag,
      hasAvatar: query.hasAvatar || undefined,
      pinned: query.pinned || undefined,
      sort: query.sort,
      current: query.current,
      size: query.size
    })
    characters.value = data.records
    total.value = data.total
    if (selectedCharacter.value) {
      const refreshed = data.records.find((item) => item.id === selectedCharacter.value.id)
      if (refreshed) selectedCharacter.value = refreshed
    }
  } finally {
    loading.value = false
  }
}

async function loadOverview() {
  const [relations, events, codex, map] = await Promise.all([
    listRelations(worldId).catch(() => []),
    listTimeline(worldId).catch(() => []),
    listCodex(worldId).catch(() => []),
    getWorldMap(worldId).catch(() => null)
  ])
  overview.relations = relations.length
  overview.events = events.length
  overview.codex = codex.length
  overview.markers = map?.markers?.length || 0
}

function search() {
  query.current = 1
  loadCharacters()
}

function resetFilters() {
  query.keyword = ''
  query.faction = ''
  query.tag = ''
  query.hasAvatar = false
  query.pinned = false
  query.sort = 'pinned'
  query.current = 1
  loadCharacters()
}

function onPageSizeChange() {
  query.current = 1
  loadCharacters()
}

function openCreate() {
  editingCharacter.value = null
  editorVisible.value = true
}

function openEdit(character) {
  editingCharacter.value = character
  editorVisible.value = true
  drawerVisible.value = false
}

async function openCharacter(character) {
  selectedCharacter.value = character
  drawerVisible.value = true
  await loadProfile(character.id)
}

async function openCharacterById(id) {
  if (!id) return
  let character = characters.value.find((item) => item.id === id)
  if (!character) {
    try {
      character = await getCharacter(id)
    } catch {
      ElMessage.error('角色不存在')
      return
    }
  }
  selectedCharacter.value = character
  drawerVisible.value = true
  await loadProfile(id)
}

async function loadProfile(id) {
  profileLoading.value = true
  selectedProfile.value = null
  try {
    const profile = await getCharacterProfile(id)
    selectedProfile.value = profile
    selectedCharacter.value = profile.character
  } catch {
    ElMessage.error('角色档案加载失败')
  } finally {
    profileLoading.value = false
  }
}

async function onCharacterSaved(saved) {
  editorVisible.value = false
  editingCharacter.value = null
  await Promise.all([loadCharacters(), loadFacets()])
  if (drawerVisible.value) {
    selectedCharacter.value = saved
    await loadProfile(saved.id)
  }
}

function onWorldSaved(saved) {
  world.value = saved
  worldEditVisible.value = false
}

function characterPayload(character, overrides = {}) {
  return {
    name: character.name,
    aliases: character.aliases || [],
    identity: character.identity,
    age: character.age,
    faction: character.faction,
    avatarUrl: character.avatarUrl,
    themeColor: character.themeColor,
    intro: character.intro,
    longBio: character.longBio,
    personalityTags: character.personalityTags || [],
    appearance: character.appearance,
    attributes: character.attributes || [],
    taboos: character.taboos || [],
    pinned: character.pinned === true,
    version: character.version,
    ...overrides
  }
}

async function togglePin(character) {
  try {
    const saved = await updateCharacter(character.id, characterPayload(character, { pinned: !character.pinned }))
    ElMessage.success(saved.pinned ? '已置顶角色' : '已取消置顶')
    await Promise.all([loadCharacters(), loadFacets()])
    if (selectedCharacter.value?.id === saved.id) {
      selectedCharacter.value = saved
      await loadProfile(saved.id)
    }
  } catch {
    ElMessage.error('置顶失败，请刷新后重试')
  }
}

async function removeCharacter(character) {
  try {
    await ElMessageBox.confirm(`删除角色「${character.name}」？该角色的关系不会自动删除。`, '删除角色', { type: 'warning' })
  } catch {
    return
  }
  try {
    await deleteCharacter(character.id)
    if (selectedCharacter.value?.id === character.id) {
      drawerVisible.value = false
      selectedCharacter.value = null
      selectedProfile.value = null
    }
    ElMessage.success('角色已删除')
    await Promise.all([loadCharacters(), loadFacets()])
  } catch {
    ElMessage.error('删除角色失败')
  }
}

function openTimelineEvent(event) {
  router.push({ path: `/worlds/${worldId}/timeline`, query: { event: String(event.id) } })
}

function visibilityLabel(value) {
  return value === 'PUBLIC' ? '公开' : value === 'UNLISTED' ? '不公开列出' : '私密'
}

function formatDate(value) {
  return value ? String(value).replace('T', ' ').slice(0, 10) : '—'
}

onMounted(async () => {
  await Promise.all([loadWorld(), loadFacets(), loadCharacters(), loadOverview()])
})
</script>

<style scoped>
.detail-page {
  container-type: inline-size;
  width: 100%;
  max-width: 1240px;
  min-width: 0;
  margin: 0 auto;
  color: var(--tx-2);
}

/* ---------- 页头筛选 ---------- */
.detail-page .oc-filters {
  justify-content: flex-end;
  max-width: 860px;
}

.filter-search {
  width: 190px;
}

.filter-select {
  width: 122px;
}

.sort-select {
  width: 116px;
}

.view-seg {
  flex: none;
}

.filter-reset {
  padding-left: 4px;
  padding-right: 4px;
  color: var(--tx-3);
  font-size: 11px;
}

.filter-reset:hover {
  color: var(--gold-2);
}

/* ---------- 世界概览英雄区 ---------- */
.world-hero {
  display: flex;
  flex-direction: column;
  align-items: stretch;
  justify-content: flex-start;
  gap: 0;
  min-height: 0;
  margin-bottom: 18px;
  padding: 26px 30px 24px;
  color: var(--tx-1);
}

.hero-top {
  position: relative;
  z-index: 2;
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 10px;
}

.hero-badges {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
}

.hero-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.hero-content {
  position: relative;
  z-index: 2;
  max-width: 760px;
  margin-top: 20px;
}

.hero-kicker {
  margin: 0;
  color: var(--gold-3);
  letter-spacing: 0.16em;
}

.world-hero h1 {
  margin: 8px 0 0;
  color: var(--tx-1);
  font-family: var(--serif);
  font-size: clamp(26px, 3.4vw, 36px);
  font-weight: 600;
  letter-spacing: 0.02em;
  line-height: 1.2;
}

.hero-tagline {
  margin: 8px 0 0;
  color: var(--tx-2);
  font-size: 13px;
}

.hero-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  margin-top: 10px;
}

.hero-description {
  display: -webkit-box;
  max-width: 700px;
  margin: 12px 0 0;
  overflow: hidden;
  color: var(--tx-3);
  font-size: 12px;
  line-height: 1.8;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 3;
}

.hero-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 14px;
  margin-top: 14px;
  color: var(--tx-4);
  font-family: var(--mono);
  font-size: 10px;
  letter-spacing: 0.04em;
}

.hero-mark {
  position: absolute;
  right: 3%;
  bottom: -46px;
  color: rgba(217, 183, 120, 0.05);
  font-family: var(--serif);
  font-size: 200px;
  font-weight: 600;
  line-height: 1;
  pointer-events: none;
  user-select: none;
}

.world-hero .stat-row {
  position: relative;
  z-index: 2;
  margin-top: 22px;
  padding-top: 18px;
  border-top: 1px solid var(--line);
  gap: 18px 28px;
}

.detail-achv {
  margin-bottom: 18px;
}

/* ---------- 主体两栏：左牌阵 + 右检查器 ---------- */
.codex-layout {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 300px;
  gap: 18px;
  align-items: start;
}

.roster-section {
  min-width: 0;
}

.section-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 14px;
}

.section-head .oc-section-title {
  flex-wrap: wrap;
}

.section-head .oc-section-title small {
  color: var(--tx-4);
  font-family: var(--mono);
  font-size: 10px;
  font-weight: 500;
  letter-spacing: 0.04em;
}

.character-grid {
  min-height: 200px;
}

.character-grid.mode-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(158px, 1fr));
  gap: 16px;
}

.character-grid.mode-list {
  display: grid;
  gap: 10px;
}

.empty-roster {
  grid-column: 1 / -1;
}

.pager {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}

.page-loading {
  min-height: 400px;
}

/* ---------- 右侧检查器 ---------- */
.inspector {
  display: grid;
  gap: 14px;
  min-width: 0;
}

.insp-panel {
  padding: 18px 20px;
}

.insp-title {
  margin-bottom: 10px;
  color: var(--gold-2);
  font-family: var(--serif);
  font-size: 16px;
  font-weight: 600;
  letter-spacing: 0.04em;
}

.side-empty {
  margin: 0;
  color: var(--tx-4);
  font-size: 11px;
  line-height: 1.7;
}

.faction-list {
  display: grid;
  gap: 9px;
}

.faction-row {
  display: grid;
  grid-template-columns: 72px minmax(0, 1fr) 22px;
  align-items: center;
  gap: 8px;
  color: var(--tx-3);
  font-size: 10.5px;
}

.faction-row > span {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.faction-track {
  height: 5px;
  overflow: hidden;
  border-radius: 999px;
  background: rgba(0, 0, 0, 0.3);
}

.faction-track i {
  display: block;
  height: 100%;
  border-radius: inherit;
  background: linear-gradient(90deg, var(--violet), var(--gold));
}

.faction-row b {
  color: var(--gold-2);
  font-family: var(--mono);
  font-size: 10px;
  font-weight: 500;
  text-align: right;
}

.completion-row {
  display: flex;
  justify-content: space-between;
  color: var(--tx-3);
  font-size: 11px;
}

.completion-row b {
  color: var(--tx-1);
  font-weight: 600;
  font-variant-numeric: tabular-nums;
}

.completion-track {
  height: 5px;
  margin-top: 8px;
  overflow: hidden;
  border-radius: 999px;
  background: rgba(0, 0, 0, 0.3);
}

.completion-track i {
  display: block;
  height: 100%;
  border-radius: inherit;
  background: linear-gradient(90deg, var(--violet), var(--gold));
}

.completion-card p {
  margin: 10px 0 0;
  color: var(--tx-4);
  font-size: 10.5px;
  line-height: 1.7;
}

.quick-list {
  display: grid;
  gap: 8px;
}

.quick-card {
  display: flex;
  align-items: center;
  gap: 9px;
  width: 100%;
  padding: 10px 11px;
  border: 1px solid var(--line);
  border-radius: 10px;
  background: rgba(0, 0, 0, 0.18);
  text-align: left;
  cursor: pointer;
  transition: border-color 0.2s var(--ease), background 0.2s var(--ease);
}

.quick-card:hover {
  border-color: var(--gold-line);
  background: var(--gold-soft);
}

.quick-icon {
  display: grid;
  place-items: center;
  flex: none;
  width: 28px;
  height: 28px;
  border: 1px solid var(--gold-line);
  border-radius: 8px;
  background: var(--gold-soft);
  color: var(--gold-2);
  font-size: 13px;
}

.quick-copy {
  flex: 1;
  min-width: 0;
}

.quick-copy b,
.quick-copy small {
  display: block;
}

.quick-copy b {
  color: var(--tx-1);
  font-size: 12px;
  font-weight: 600;
}

.quick-copy small {
  margin-top: 2px;
  overflow: hidden;
  color: var(--tx-4);
  font-size: 10px;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.quick-count {
  color: var(--gold-2);
  font-family: var(--serif);
  font-size: 17px;
  font-variant-numeric: tabular-nums;
  font-weight: 600;
}

.quick-arrow {
  color: var(--tx-4);
  font-size: 12px;
}

.panel-tags {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 5px;
  margin-top: 14px;
  padding-top: 12px;
  border-top: 1px solid var(--line);
}

.panel-tags > span:first-child {
  margin-right: 2px;
}

.panel-recent {
  margin-top: 14px;
  padding-top: 12px;
  border-top: 1px solid var(--line);
}

.panel-subhead {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
  margin-bottom: 8px;
}

.panel-subhead small {
  color: var(--tx-4);
  font-size: 10px;
}

.recent-list {
  display: grid;
  gap: 6px;
}

.recent-character {
  display: flex;
  align-items: center;
  gap: 8px;
  width: 100%;
  min-width: 0;
  padding: 6px 8px;
  border: 1px solid var(--line);
  border-radius: 8px;
  background: rgba(0, 0, 0, 0.18);
  color: var(--tx-2);
  text-align: left;
  cursor: pointer;
  transition: border-color 0.2s var(--ease), background 0.2s var(--ease);
}

.recent-character:hover {
  border-color: var(--gold-line);
  background: var(--gold-soft);
}

.recent-character > span {
  overflow: hidden;
  color: var(--tx-1);
  font-size: 11px;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.recent-character > small {
  margin-left: auto;
  overflow: hidden;
  color: var(--tx-4);
  font-size: 10px;
  text-overflow: ellipsis;
  white-space: nowrap;
}

/* ---------- 响应式 ---------- */
@container (max-width: 860px) {
  .codex-layout {
    grid-template-columns: minmax(0, 1fr);
  }

  .inspector {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@container (max-width: 520px) {
  .world-hero {
    padding: 20px 18px 18px;
  }

  .hero-description {
    -webkit-line-clamp: 2;
  }

  .world-hero .stat-row {
    gap: 14px 20px;
  }

  .inspector {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 1100px) {
  .codex-layout {
    grid-template-columns: minmax(0, 1fr);
  }
}

@media (max-width: 760px) {
  .detail-page .oc-filters {
    justify-content: flex-start;
    width: 100%;
    max-width: none;
  }

  .filter-search,
  .filter-select,
  .sort-select {
    width: 100%;
  }

  .hero-mark {
    display: none;
  }

  .section-head .oc-section-title {
    flex-direction: column;
    align-items: flex-start;
    gap: 4px;
  }
}
</style>
