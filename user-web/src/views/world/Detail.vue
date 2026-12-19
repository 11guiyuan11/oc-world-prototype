<template>
  <div class="detail-page">
    <WorldTabs :world-id="worldId" :world-name="world?.name" active="overview" />

    <template v-if="world">
      <section class="world-hero" :style="coverStyle">
        <div class="hero-shade" />
        <div class="hero-top">
          <div class="hero-badges">
            <span class="hero-badge">{{ visibilityLabel(world.visibility) }}</span>
            <span v-if="world.era" class="hero-badge soft">{{ world.era }}</span>
            <span v-if="world.calendarName" class="hero-badge soft">{{ world.calendarName }}</span>
          </div>
          <div class="hero-actions">
            <el-button size="small" @click="worldEditVisible = true">编辑世界观</el-button>
            <el-button size="small" type="primary" plain @click="$router.push(`/worlds/${worldId}/relations`)">
              进入关系图 →
            </el-button>
          </div>
        </div>

        <div class="hero-content">
          <p class="hero-kicker">WORLD OVERVIEW · 世界概览</p>
          <h1>{{ world.name }}</h1>
          <p class="hero-tagline">{{ world.tagline || '还没有一句话简介' }}</p>
          <div class="hero-tags">
            <el-tag v-for="tag in world.genreTags || []" :key="tag" size="small" effect="dark">{{ tag }}</el-tag>
          </div>
          <p class="hero-description">{{ world.description || '还没有填写世界观简介。' }}</p>
          <div class="hero-meta">
            <span>创建于 {{ formatDate(world.createTime) }}</span>
            <span>最近更新 {{ formatDate(world.updateTime) }}</span>
          </div>
        </div>
        <div class="hero-mark">{{ world.name?.slice(0, 1) }}</div>
      </section>

      <div class="stat-strip">
        <div class="stat-card">
          <span class="stat-label">角色</span>
          <b>{{ facets?.total ?? 0 }}</b>
          <small>{{ facets?.pinned || 0 }} 个置顶</small>
        </div>
        <div class="stat-card">
          <span class="stat-label">人物关系</span>
          <b>{{ overview.relations }}</b>
          <small>关系网络</small>
        </div>
        <div class="stat-card">
          <span class="stat-label">时间轴事件</span>
          <b>{{ overview.events }}</b>
          <small>编年史</small>
        </div>
        <div class="stat-card">
          <span class="stat-label">图鉴条目</span>
          <b>{{ overview.codex }}</b>
          <small>设定沉淀</small>
        </div>
        <div class="stat-card">
          <span class="stat-label">地图地点</span>
          <b>{{ overview.markers }}</b>
          <small>地图标记</small>
        </div>
      </div>

      <AchievementStrip class="detail-achv" :items="worldMedals" />

      <div class="overview-grid">
        <section class="quick-panel">
          <div class="panel-head">
            <div>
              <h2>创作入口</h2>
              <p>继续搭建这个世界最容易上手的方向。</p>
            </div>
          </div>
          <div class="quick-grid">
            <button
              v-for="card in quickCards"
              :key="card.key"
              class="quick-card"
              @click="$router.push(card.to)"
            >
              <span class="quick-icon" :style="{ color: card.color, background: `${card.color}12` }">{{ card.icon }}</span>
              <span class="quick-copy">
                <b>{{ card.title }}</b>
                <small>{{ card.hint }}</small>
              </span>
              <span class="quick-count">{{ card.count }}</span>
              <span class="quick-arrow">→</span>
            </button>
          </div>

          <div v-if="world.genreTags?.length" class="panel-tags">
            <span>世界标签</span>
            <el-tag v-for="tag in world.genreTags" :key="tag" size="small" effect="plain">{{ tag }}</el-tag>
          </div>

          <div v-if="recentCharacters.length" class="panel-recent">
            <div class="panel-subhead">
              <span>最近档案</span>
              <small>点击进入角色</small>
            </div>
            <div class="recent-list">
              <button v-for="character in recentCharacters" :key="character.id" class="recent-character" @click="openCharacter(character)">
                <el-avatar :size="24" :src="character.avatarUrl || undefined" :style="{ background: character.themeColor || '#7c3aed' }">
                  {{ character.name?.slice(0, 1) }}
                </el-avatar>
                <span>{{ character.name }}</span>
                <small>{{ character.identity || '身份未设定' }}</small>
              </button>
            </div>
          </div>
        </section>

        <aside class="world-side">
          <div class="side-card">
            <div class="side-title">世界速览</div>
            <div class="fact-list">
              <div><span>时代</span><b>{{ world.era || '未设定' }}</b></div>
              <div><span>纪年</span><b>{{ world.calendarName || '未设定' }}</b></div>
              <div><span>起始年</span><b>{{ world.calendarStart ?? '—' }}</b></div>
              <div><span>可见性</span><b>{{ visibilityLabel(world.visibility) }}</b></div>
            </div>
          </div>

          <div class="side-card">
            <div class="side-title">阵营分布</div>
            <div v-if="topFactions.length" class="faction-list">
              <div v-for="faction in topFactions" :key="faction.name" class="faction-row">
                <span>{{ faction.name }}</span>
                <div class="faction-track"><i :style="{ width: `${(faction.count / maxFactionCount) * 100}%` }" /></div>
                <b>{{ faction.count }}</b>
              </div>
            </div>
            <p v-else class="side-empty">还没有阵营信息，可以在角色档案里补充。</p>
          </div>

          <div class="side-card completion-card">
            <div class="side-title">档案完整度</div>
            <div class="completion-row">
              <span>有头像</span><b>{{ facets?.withAvatar || 0 }} / {{ facets?.total || 0 }}</b>
            </div>
            <div class="completion-track">
              <i :style="{ width: `${avatarCompletion}%` }" />
            </div>
            <p>完善头像、身份和人物关系，会让关系图与展示卡更完整。</p>
          </div>
        </aside>
      </div>

      <section class="roster-section">
        <div class="section-head">
          <div>
            <h2>角色档案 <span>{{ total }}</span></h2>
            <p>点击角色查看完整档案，包括人物关系与编年史足迹。</p>
          </div>
          <el-button type="primary" @click="openCreate">＋ 新增角色</el-button>
        </div>

        <div class="roster-toolbar">
          <el-input
            v-model="query.keyword"
            class="roster-search"
            clearable
            placeholder="搜索角色名、身份、别名"
            @keyup.enter="search"
            @clear="search"
          />
          <el-select v-model="query.faction" clearable placeholder="全部阵营" class="toolbar-select">
            <el-option v-for="faction in facets?.factions || []" :key="faction.name" :label="`${faction.name} ${faction.count}`" :value="faction.name" />
          </el-select>
          <el-select v-model="query.tag" clearable placeholder="性格标签" class="toolbar-select">
            <el-option v-for="tag in facets?.tags || []" :key="tag.name" :label="`${tag.name} ${tag.count}`" :value="tag.name" />
          </el-select>
          <el-select v-model="query.sort" class="toolbar-select sort-select">
            <el-option label="置顶优先" value="pinned" />
            <el-option label="最近更新" value="updated" />
            <el-option label="按名称" value="name" />
            <el-option label="创建时间" value="created" />
          </el-select>
          <el-switch v-model="query.hasAvatar" active-text="有头像" />
          <el-switch v-model="query.pinned" active-text="只看置顶" />
          <div class="view-toggle">
            <el-radio-group v-model="viewMode" size="small">
              <el-radio-button value="grid">▦</el-radio-button>
              <el-radio-button value="list">☷</el-radio-button>
            </el-radio-group>
          </div>
          <el-button text class="filter-reset" @click="resetFilters">重置</el-button>
        </div>

        <div v-loading="loading" class="character-grid" :class="`mode-${viewMode}`">
          <CharacterCard
            v-for="character in characters"
            :key="character.id"
            :character="character"
            :view-mode="viewMode"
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
      backgroundImage: `linear-gradient(100deg, rgba(8,12,26,.9), rgba(8,12,26,.35) 72%), url(${world.value.coverUrl})`,
      backgroundSize: 'cover',
      backgroundPosition: 'center'
    }
  }
  return { background: 'linear-gradient(120deg, #2b2338, #1f2937 58%, #312e81)' }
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
  color: #4a3b5e;
}

.world-hero {
  position: relative;
  min-height: 285px;
  margin-bottom: 12px;
  overflow: hidden;
  border-radius: 20px;
  color: #fff;
  box-shadow: 0 18px 44px rgba(120, 100, 150, 0.16);
}

.hero-shade {
  position: absolute;
  inset: 0;
  background:
    radial-gradient(circle at 80% 20%, rgba(124, 58, 237, 0.32), transparent 40%),
    linear-gradient(90deg, rgba(8, 12, 26, 0.72), transparent 75%);
}

.hero-top {
  position: relative;
  z-index: 2;
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 12px;
  padding: 20px 22px 0;
}

.hero-badges {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
}

.hero-badge {
  padding: 3px 8px;
  border: 1px solid rgba(255, 255, 255, 0.14);
  border-radius: 999px;
  color: rgba(255, 255, 255, 0.72);
  background: rgba(255, 255, 255, 0.07);
  font-size: 11px;
  white-space: nowrap;
  backdrop-filter: blur(5px);
}

.hero-badge.soft {
  color: #cdc0e2;
}

.hero-actions {
  display: flex;
  gap: 6px;
}

.hero-content {
  position: relative;
  z-index: 2;
  max-width: 760px;
  padding: 24px 26px 22px;
}

.hero-kicker {
  margin: 0 0 5px;
  color: #b7a6d6;
  font-size: 8px;
  font-weight: 750;
  letter-spacing: 0.18em;
}

.world-hero h1 {
  margin: 0;
  color: #fff;
  font-size: clamp(30px, 3.5vw, 44px);
  font-weight: 850;
  letter-spacing: -0.04em;
  line-height: 1.15;
}

.hero-tagline {
  margin: 6px 0 9px;
  color: rgba(255, 255, 255, 0.72);
  font-size: 13px;
}

.hero-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 4px;
}

.hero-tags :deep(.el-tag) {
  border: 1px solid rgba(196, 181, 253, 0.35);
  color: #dcd3ec;
  background: rgba(124, 58, 237, 0.22);
  font-size: 11px;
}

.hero-description {
  display: -webkit-box;
  max-width: 700px;
  margin: 13px 0 0;
  overflow: hidden;
  color: rgba(255, 255, 255, 0.55);
  font-size: 11px;
  line-height: 1.8;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 3;
}

.hero-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  margin-top: 14px;
  color: rgba(255, 255, 255, 0.3);
  font-size: 8px;
}

.hero-mark {
  position: absolute;
  right: 4%;
  bottom: -38px;
  color: rgba(255, 255, 255, 0.035);
  font-size: 210px;
  font-weight: 900;
  line-height: 1;
  user-select: none;
}

.stat-strip {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(128px, 1fr));
  gap: 8px;
  margin-bottom: 13px;
}

.stat-card {
  padding: 10px 13px;
  border: 1px solid rgba(150, 126, 178, 0.16);
  border-radius: 11px;
  background: #fff;
}

.stat-card .stat-label {
  display: block;
  color: #a99cb8;
  font-size: 9px;
}

.stat-card b {
  display: inline-block;
  margin-top: 1px;
  color: #4a3b5e;
  font-size: 22px;
  font-variant-numeric: tabular-nums;
  line-height: 1.1;
}

.stat-card small {
  display: block;
  margin-top: 1px;
  margin-left: 0;
  color: #c3b9d1;
  font-size: 8px;
}

.detail-achv {
  margin-bottom: 13px;
}

.overview-grid {
  display: grid;
  grid-template-columns: minmax(0, 1.55fr) minmax(268px, 0.8fr);
  gap: 12px;
  align-items: start;
  margin-bottom: 24px;
}

.quick-panel,
.world-side .side-card,
.roster-section {
  border: 1px solid rgba(150, 126, 178, 0.16);
  border-radius: 13px;
  background: #fff;
}

.quick-panel {
  align-self: start;
  padding: 15px;
}

.panel-head h2,
.section-head h2 {
  margin: 0 0 3px;
  color: #4a3b5e;
  font-size: 16px;
  font-weight: 800;
}

.panel-head p,
.section-head p {
  margin: 0;
  color: #a99cb8;
  font-size: 10px;
}

.quick-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 7px;
  margin-top: 12px;
}

.quick-card {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 11px;
  border: 1px solid rgba(150, 126, 178, 0.12);
  border-radius: 9px;
  background: #f6f1fa;
  text-align: left;
  cursor: pointer;
  transition: border-color 0.16s ease, background 0.16s ease;
}

.quick-card:hover {
  border-color: #dcd3ec;
  background: #f6f1fa;
}

.quick-icon {
  display: grid;
  place-items: center;
  flex: none;
  width: 27px;
  height: 27px;
  border-radius: 7px;
  font-size: 12px;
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
  color: #5b4b70;
  font-size: 11px;
}

.quick-copy small {
  margin-top: 2px;
  overflow: hidden;
  color: #a99cb8;
  font-size: 8px;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.quick-count {
  color: #5b4b70;
  font-size: 17px;
  font-variant-numeric: tabular-nums;
  font-weight: 800;
}

.quick-arrow {
  color: #cdc0e2;
  font-size: 11px;
}

.panel-tags {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 5px;
  margin-top: 13px;
  padding-top: 11px;
  border-top: 1px solid rgba(150, 126, 178, 0.10);
}

.panel-tags > span {
  margin-right: 3px;
  color: #a99cb8;
  font-size: 9px;
}

.panel-tags :deep(.el-tag) {
  border-color: rgba(150, 126, 178, 0.14);
  color: #77688c;
  font-size: 9px;
}

.panel-recent {
  margin-top: 10px;
}

.panel-subhead {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 5px;
  color: #77688c;
  font-size: 9px;
  font-weight: 700;
}

.panel-subhead small {
  color: #c3b9d1;
  font-size: 8px;
  font-weight: 400;
}

.recent-list {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(168px, 1fr));
  gap: 6px;
}

.recent-character {
  display: flex;
  align-items: center;
  gap: 5px;
  min-width: 0;
  padding: 5px 6px;
  border: 1px solid rgba(150, 126, 178, 0.12);
  border-radius: 6px;
  color: #77688c;
  background: #fff;
  text-align: left;
  cursor: pointer;
}

.recent-character:hover {
  border-color: #dcd3ec;
  background: #f6f1fa;
}

.recent-character > span {
  overflow: hidden;
  font-size: 9px;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.recent-character > small {
  margin-left: auto;
  overflow: hidden;
  color: #a99cb8;
  font-size: 8px;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.world-side {
  display: grid;
  gap: 8px;
}

.side-card {
  padding: 12px 14px;
}

.side-title {
  margin-bottom: 8px;
  color: #5b4b70;
  font-size: 10px;
  font-weight: 750;
}

.fact-list {
  display: grid;
  gap: 6px;
}

.fact-list > div {
  display: flex;
  justify-content: space-between;
  gap: 8px;
  color: #a99cb8;
  font-size: 9px;
}

.fact-list b {
  color: #77688c;
  font-weight: 600;
}

.faction-list {
  display: grid;
  gap: 7px;
}

.faction-row {
  display: grid;
  grid-template-columns: 70px minmax(0, 1fr) 18px;
  align-items: center;
  gap: 6px;
  color: #77688c;
  font-size: 9px;
}

.faction-track {
  height: 5px;
  overflow: hidden;
  border-radius: 999px;
  background: rgba(150, 126, 178, 0.12);
}

.faction-track i {
  display: block;
  height: 100%;
  border-radius: inherit;
  background: linear-gradient(90deg, #b7a6d6, #9b86c8);
}

.faction-row b {
  color: #a99cb8;
  font-size: 8px;
  font-weight: 500;
  text-align: right;
}

.side-empty {
  margin: 0;
  color: #c3b9d1;
  font-size: 9px;
  line-height: 1.6;
}

.completion-row {
  display: flex;
  justify-content: space-between;
  color: #77688c;
  font-size: 9px;
}

.completion-track {
  height: 5px;
  margin-top: 6px;
  overflow: hidden;
  border-radius: 999px;
  background: rgba(150, 126, 178, 0.12);
}

.completion-track i {
  display: block;
  height: 100%;
  border-radius: inherit;
  background: linear-gradient(90deg, #67e8f9, #8fa8c4);
}

.completion-card p {
  margin: 7px 0 0;
  color: #b3a8c4;
  font-size: 8px;
  line-height: 1.6;
}

.roster-section {
  padding: 16px;
}

.section-head {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 12px;
}

.section-head h2 span {
  margin-left: 4px;
  color: #a99cb8;
  font-size: 11px;
  font-weight: 400;
}

.roster-toolbar {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 7px;
  margin: 13px 0;
  padding: 9px;
  border: 1px solid rgba(150, 126, 178, 0.12);
  border-radius: 9px;
  background: #f6f1fa;
}

.roster-search {
  width: 210px;
}

.toolbar-select {
  width: 120px;
}

.sort-select {
  width: 112px;
}

.view-toggle {
  margin-left: auto;
}

.filter-reset {
  padding-left: 2px;
  padding-right: 2px;
  color: #a99cb8;
  font-size: 10px;
}

.character-grid {
  min-height: 200px;
}

.character-grid.mode-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(296px, 1fr));
  gap: 10px;
}

.character-grid.mode-list {
  display: grid;
  gap: 7px;
}

.empty-roster {
  grid-column: 1 / -1;
}

.pager {
  display: flex;
  justify-content: flex-end;
  margin-top: 14px;
}

.page-loading {
  min-height: 400px;
}

/* 断点跟随内容区实际宽度：ATLAS 外壳会吃掉约 490px，视口断点不再准确 */
@container (max-width: 780px) {
  .overview-grid {
    grid-template-columns: minmax(0, 1fr);
  }

  .world-side {
    grid-template-columns: 1fr 1fr;
  }

  .completion-card {
    grid-column: 1 / -1;
  }
}

@container (max-width: 520px) {
  .world-side {
    grid-template-columns: 1fr;
  }

  .completion-card {
    grid-column: auto;
  }

  .quick-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 700px) {
  .world-hero {
    min-height: 260px;
  }

  .hero-top {
    align-items: flex-start;
    flex-direction: column;
  }

  .hero-actions {
    position: absolute;
    top: 18px;
    right: 14px;
  }

  .hero-content {
    padding: 20px 18px;
  }

  .hero-description {
    -webkit-line-clamp: 2;
  }

  .stat-strip {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .quick-grid {
    grid-template-columns: 1fr;
  }

  .world-side {
    grid-template-columns: 1fr;
  }

  .completion-card {
    grid-column: auto;
  }

  .roster-toolbar {
    align-items: stretch;
  }

  .roster-search,
  .toolbar-select,
  .sort-select {
    width: 100%;
  }

  .view-toggle {
    margin-left: 0;
  }

  .character-grid.mode-grid {
    grid-template-columns: 1fr;
  }

  .section-head {
    align-items: flex-start;
    flex-direction: column;
  }
}
</style>
