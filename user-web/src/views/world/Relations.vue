<template>
  <div class="relations-page">
    <WorldTabs class="tabs" :world-id="worldId" :world-name="world?.name" active="relations" />

    <div class="oc-page-head">
      <div>
        <div class="oc-mini-label">CONSTELLATION MAP · {{ world?.name || '关系星图' }}</div>
        <h2>关系星图</h2>
        <p>拖拽星辰，牵引羁绊，让命运在星河间显形。</p>
      </div>
      <div class="oc-filters">
        <span class="head-sub">{{ characters.length }} 角色 · {{ relations.length }} 关系</span>
        <el-radio-group v-model="viewMode" size="small" class="view-switch">
          <el-radio-button value="2d">2D 图</el-radio-button>
          <el-radio-button value="3d">3D 星图</el-radio-button>
        </el-radio-group>
        <el-button :disabled="characters.length < 2" type="primary" @click="openCreate">添加关系</el-button>
        <el-button @click="listVisible = true">关系列表（{{ tableData.length }}）</el-button>
        <el-button @click="reload">刷新</el-button>
      </div>
    </div>

    <el-alert
      v-if="characters.length < 2"
      title="至少需要两个角色才能建立关系，请先在「概览与角色」中添加角色。"
      type="info"
      :closable="false"
      show-icon
      class="hint"
    />

    <div ref="graphShellRef" class="graph-shell oc-graph-wrap" :class="{ 'is-fullscreen': isFullscreen }">
      <div v-if="viewMode === '2d'" class="graph-toolbar oc-graph-tools">
        <div class="toolbar-left">
          <el-input
            v-model="searchQuery"
            class="search-input"
            placeholder="搜索角色 / 关系"
            clearable
            @input="onSearchInput"
          />
          <el-select
            v-model="activeTypes"
            class="type-filter gtool-select"
            :class="{ on: activeTypes.length > 0 }"
            multiple
            collapse-tags
            collapse-tags-tooltip
            placeholder="全部类型"
            @change="applyVisualState"
          >
            <el-option v-for="type in typeOptions" :key="type" :label="type" :value="type">
              <span class="type-option-dot" :style="{ background: typeColor(type) }" />
              {{ type }}
            </el-option>
          </el-select>
          <el-button
            class="toolbar-btn oc-gtool"
            :class="{ on: Boolean(pathText) }"
            @click="pathDialogVisible = true"
          >路径</el-button>
        </div>
        <div class="toolbar-right">
          <el-tag size="small" effect="plain" class="layout-scope-tag">
            {{ layoutScope === 'TEAM' ? '团队布局' : '我的布局' }}
          </el-tag>
          <el-dropdown trigger="click" @command="onLayoutCommand">
            <el-button class="toolbar-btn oc-gtool">布局 ▾</el-button>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="team" :disabled="layoutScope === 'TEAM'">团队布局</el-dropdown-item>
                <el-dropdown-item command="personal" :disabled="layoutScope === 'PERSONAL'">我的布局</el-dropdown-item>
                <el-dropdown-item divided command="auto">自动整理</el-dropdown-item>
                <el-dropdown-item command="reset">重置布局</el-dropdown-item>
                <el-dropdown-item command="history">历史版本</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
          <el-button class="toolbar-btn oc-gtool" @click="fitGraph">适应画布</el-button>
          <el-button class="toolbar-btn oc-gtool" :class="{ on: isFullscreen }" @click="toggleFullscreen">
            {{ isFullscreen ? '退出全屏' : '全屏' }}
          </el-button>
          <el-button class="toolbar-btn oc-gtool" :loading="exporting" @click="exportGraph">导出</el-button>
        </div>
      </div>

      <div ref="flowWrapRef" class="flow-wrap" :class="{ 'flow-wrap-3d': viewMode === '3d' }">
        <Relation3D
          v-if="viewMode === '3d'"
          :world-id="worldId"
          :characters="characters"
          :relations="relations"
          :fullscreen="isFullscreen"
          @toggle-fullscreen="toggleFullscreen"
        />
        <VueFlow
          v-else
          v-model:nodes="nodes"
          v-model:edges="edges"
          :min-zoom="0.25"
          :max-zoom="1.8"
          :only-render-visible-elements="true"
          :default-viewport="{ x: 0, y: 0, zoom: 1 }"
          :connect-on-click="false"
          class="flow"
          @connect="onConnect"
          @node-click="onNodeClick"
          @node-double-click="onNodeDoubleClick"
          @node-drag-start="onNodeDragStart"
          @node-drag-stop="onNodeDragStop"
          @edge-mouse-enter="onEdgeMouseEnter"
          @edge-mouse-leave="onEdgeMouseLeave"
          @edge-click="onEdgeClick"
          @pane-click="onPaneClick"
          @nodes-initialized="fitGraph"
          @viewport-change="onViewportChange"
        >
          <template #node-character="nodeProps">
            <CharacterNode v-bind="nodeProps" />
          </template>
          <template #edge-relation="edgeProps">
            <RelationEdge v-bind="edgeProps" />
          </template>
          <Background pattern-color="rgba(217, 183, 120, 0.16)" :gap="24" />
          <Controls position="bottom-left" class="no-export" />
          <MiniMap
            pannable
            zoomable
            :node-color="miniMapNodeColor"
            :node-stroke-color="miniMapStrokeColor"
            :mask-color="'rgba(5, 4, 12, 0.72)'"
            class="oc-minimap no-export"
          />
        </VueFlow>

        <div v-if="viewMode === '2d'" class="graph-legend oc-graph-legend no-export">
          <div class="legend-title oc-mini-label">羁绊图例 / LEGEND</div>
          <div v-for="type in typeOptions" :key="type" class="legend-item li">
            <i :style="{ borderTopColor: typeColor(type), borderTopStyle: typeLineStyle(type) }" />
            <span>{{ type }}</span>
          </div>
        </div>

        <div v-if="relationPreview" class="relation-preview no-export">
          <button class="preview-close" @click="clearRelationPreview">×</button>
          <div class="preview-type" :style="{ color: typeColor(relationPreview.type) }">
            {{ relationPreview.type || '关系' }}
          </div>
          <div class="preview-label">{{ relationPreview.label || '未命名关系' }}</div>
          <p v-if="relationPreview.note">{{ relationPreview.note }}</p>
          <div class="preview-route">
            {{ characterName(relationPreview.sourceId) }} → {{ characterName(relationPreview.targetId) }}
          </div>
        </div>

        <div v-if="pathText" class="path-banner no-export">
          <span class="path-icon">⌁</span>
          <span class="path-text">{{ pathText }}</span>
          <button class="path-close" @click="clearPath">×</button>
        </div>

        <div v-if="viewMode === '2d'" class="graph-status no-export">
          <span class="status-dot" :class="syncState" />
          {{ syncLabel }}
          <span v-if="focusedCharacter" class="focus-chip">
            聚焦：{{ focusedCharacter.name }}
            <button @click="clearFocus">×</button>
          </span>
        </div>

        <div v-if="viewMode === '2d' && characters.length === 0 && !loading" class="empty-overlay">
          <el-empty description="还没有角色，先去添加角色" />
        </div>
      </div>
    </div>

    <el-drawer v-model="listVisible" title="关系列表" size="min(920px, 94vw)">
      <div class="list-head">
        <div>
          <span>{{ tableData.length }} 条关系</span>
          <el-tag v-if="focusedCharacter" size="small" closable @close="clearFocus">
            仅看 {{ focusedCharacter.name }}
          </el-tag>
        </div>
        <span v-if="hoveredRelationId || selectedRelationId" class="list-tip">图中已高亮</span>
      </div>
      <el-table
        :data="tableData"
        border
        empty-text="还没有关系"
        :row-class-name="tableRowClass"
        @cell-mouse-enter="onTableRowEnter"
        @cell-mouse-leave="onTableRowLeave"
        @row-click="onTableRowClick"
      >
        <el-table-column label="起点" min-width="120">
          <template #default="{ row }">{{ characterName(row.sourceId) }}</template>
        </el-table-column>
        <el-table-column label="终点" min-width="120">
          <template #default="{ row }">{{ characterName(row.targetId) }}</template>
        </el-table-column>
        <el-table-column prop="label" label="关系" min-width="120" />
        <el-table-column prop="type" label="类型" width="100" />
        <el-table-column label="线型" width="100">
          <template #default="{ row }">{{ row.lineStyle }}</template>
        </el-table-column>
        <el-table-column label="备注" min-width="160" show-overflow-tooltip>
          <template #default="{ row }">{{ row.note || '-' }}</template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click.stop="openEdit(row)">编辑</el-button>
            <el-button link type="danger" @click.stop="remove(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-drawer>

    <el-dialog
      v-model="dialogVisible"
      :title="editingId ? '编辑关系' : '添加关系'"
      width="560px"
      destroy-on-close
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
        <div class="form-row">
          <el-form-item label="起点角色" prop="sourceId">
            <el-select v-model="form.sourceId" placeholder="选择角色">
              <el-option v-for="c in characters" :key="c.id" :label="c.name" :value="c.id" />
            </el-select>
          </el-form-item>
          <el-form-item label="终点角色" prop="targetId">
            <el-select v-model="form.targetId" placeholder="选择角色">
              <el-option v-for="c in characters" :key="c.id" :label="c.name" :value="c.id" />
            </el-select>
          </el-form-item>
        </div>
        <div class="form-row">
          <el-form-item label="关系类型">
            <el-select v-model="form.type" placeholder="选择类型" @change="onFormTypeChange">
              <el-option v-for="type in typeOptions" :key="type" :label="type" :value="type" />
            </el-select>
          </el-form-item>
          <el-form-item label="关系名">
            <el-input v-model="form.label" maxlength="80" placeholder="例如：师徒 / 宿敌" />
          </el-form-item>
        </div>
        <div class="form-row">
          <el-form-item label="颜色">
            <el-color-picker v-model="form.color" />
          </el-form-item>
          <el-form-item label="线型">
            <el-select v-model="form.lineStyle">
              <el-option label="实线" value="solid" />
              <el-option label="虚线" value="dashed" />
              <el-option label="点线" value="dotted" />
            </el-select>
          </el-form-item>
        </div>
        <el-form-item label="备注">
          <el-input v-model="form.note" type="textarea" :rows="3" maxlength="255" show-word-limit />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="submit">
          {{ editingId ? '保存' : '创建' }}
        </el-button>
      </template>
    </el-dialog>

    <el-drawer v-model="drawerVisible" title="角色档案" size="380px" class="character-drawer">
      <div v-if="drawerCharacter" class="drawer-character">
        <div class="drawer-head">
          <div class="drawer-avatar">
            <img v-if="drawerCharacter.avatarUrl" :src="drawerCharacter.avatarUrl" :alt="drawerCharacter.name" />
            <span v-else>{{ drawerCharacter.name?.slice(0, 1) }}</span>
          </div>
          <div>
            <div class="drawer-name">{{ drawerCharacter.name }}</div>
            <div class="drawer-identity">{{ drawerCharacter.identity || '身份未设定' }}</div>
            <el-tag v-if="drawerCharacter.faction" size="small" effect="plain">
              {{ drawerCharacter.faction }}
            </el-tag>
          </div>
        </div>
        <p class="drawer-intro">{{ drawerCharacter.intro || '这个角色还没有简介。' }}</p>
        <div class="drawer-relations">
          <div class="drawer-section-title">关联角色 · {{ drawerRelations.length }}</div>
          <div
            v-for="item in drawerRelations"
            :key="item.id"
            class="drawer-relation-item"
            @click="selectRelationRow(item)"
          >
            <span class="drawer-relation-label">{{ item.label || item.type || '关系' }}</span>
            <span class="drawer-relation-people">
              {{ characterName(item.sourceId) }} → {{ characterName(item.targetId) }}
            </span>
          </div>
          <el-empty v-if="drawerRelations.length === 0" description="暂无关联关系" :image-size="60" />
        </div>
        <div class="drawer-actions">
          <el-button @click="centerCharacter(drawerCharacter)">在图中定位</el-button>
          <el-button @click="focusedCharacterId = String(drawerCharacter.id); drawerVisible = false; applyVisualState()">
            只看此角色
          </el-button>
        </div>
      </div>
    </el-drawer>

    <el-dialog v-model="pathDialogVisible" title="关系路径" width="420px">
      <el-form label-position="top">
        <el-form-item label="起点">
          <el-select v-model="pathFrom" placeholder="选择起点角色" filterable>
            <el-option v-for="c in characters" :key="c.id" :label="c.name" :value="Number(c.id)" />
          </el-select>
        </el-form-item>
        <el-form-item label="终点">
          <el-select v-model="pathTo" placeholder="选择终点角色" filterable>
            <el-option v-for="c in characters" :key="c.id" :label="c.name" :value="Number(c.id)" />
          </el-select>
        </el-form-item>
      </el-form>
      <div v-if="pathText" class="path-dialog-result">{{ pathText }}</div>
      <template #footer>
        <el-button @click="pathDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="findPath">查找路径</el-button>
      </template>
    </el-dialog>

    <el-drawer v-model="historyVisible" title="2D 布局历史" size="420px">
      <div v-loading="historyLoading" class="history-body">
        <el-empty v-if="!historyLoading && historyRows.length === 0" description="还没有历史版本" />
        <div v-for="item in historyRows" :key="item.id" class="history-item">
          <div>
            <div class="history-title">
              版本 v{{ item.version }}
              <span class="history-scope">{{ item.scope === 'TEAM' ? '团队' : '我的' }}</span>
            </div>
            <div class="history-meta">{{ item.createdByName }} · {{ formatTime(item.createTime) }}</div>
            <div class="history-count">{{ Object.keys(item.positions || {}).length }} 个节点</div>
          </div>
          <el-button size="small" type="primary" plain @click="restoreHistory(item)">恢复</el-button>
        </div>
      </div>
    </el-drawer>
  </div>
</template>

<script setup>
import { computed, defineAsyncComponent, nextTick, onBeforeUnmount, onMounted, reactive, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { VueFlow, MarkerType, useVueFlow } from '@vue-flow/core'
import { Background } from '@vue-flow/background'
import { Controls } from '@vue-flow/controls'
import { MiniMap } from '@vue-flow/minimap'
import { toPng } from 'html-to-image'
import '@vue-flow/core/dist/style.css'
import '@vue-flow/core/dist/theme-default.css'
import '@vue-flow/controls/dist/style.css'
import '@vue-flow/minimap/dist/style.css'
import {
  forceCenter,
  forceCollide,
  forceLink,
  forceManyBody,
  forceSimulation,
  forceX,
  forceY
} from 'd3-force-3d'
import WorldTabs from '@/components/WorldTabs.vue'
import CharacterNode from '@/components/CharacterNode.vue'
import RelationEdge from '@/components/RelationEdge.vue'
import { getWorld } from '@/api/world'
import { pageCharacters } from '@/api/character'
import {
  createRelation,
  deleteRelation,
  getRelationLayout,
  getRelationLayoutHistory,
  listRelations,
  resetRelationLayout,
  restoreRelationLayout,
  saveRelationLayout,
  updateRelation
} from '@/api/relation'
import { useAuthStore } from '@/stores/auth'

const Relation3D = defineAsyncComponent(() => import('@/components/Relation3D.vue'))

const route = useRoute()
const auth = useAuthStore()
const worldId = Number(route.params.id)

const { setCenter, setViewport } = useVueFlow()

const world = ref(null)
const characters = ref([])
const relations = ref([])
const viewMode = ref('2d')
const nodes = ref([])
const edges = ref([])
const loading = ref(false)
const saving = ref(false)
const exporting = ref(false)
const dialogVisible = ref(false)
const editingId = ref(null)
const editingVersion = ref(null)
const formRef = ref()
const graphShellRef = ref()
const flowWrapRef = ref()

const searchQuery = ref('')
const baseTypes = ['师徒', '敌对', '契约', '亲情', '搭档', '其他']
const activeTypes = ref([])
const focusedCharacterId = ref(null)
const hoveredRelationId = ref(null)
const selectedRelationId = ref(null)
const drawerVisible = ref(false)
const drawerCharacter = ref(null)
const pathDialogVisible = ref(false)
const pathFrom = ref(null)
const pathTo = ref(null)
const pathText = ref('')
const pathNodeIds = ref(new Set())
const pathEdgeIds = ref(new Set())
const layoutScope = ref('TEAM')
const layoutVersion = ref(0)
const layoutReady = ref(false)
const serverPositions = {}
const syncState = ref('loading')
const historyVisible = ref(false)
const historyLoading = ref(false)
const historyRows = ref([])
const isFullscreen = ref(false)
const listVisible = ref(false)
const currentZoom = ref(1)
// 低于该缩放才把节点收成紧凑头像；画布铺满后高度变小，阈值相应下调
const COMPACT_ZOOM = 0.5

let saveTimer = null
let reconnectTimer = null
let socket = null
let closedByUser = false
let draggingNode = false
let pendingRemoteLayout = null

const form = reactive({
  sourceId: null,
  targetId: null,
  type: '其他',
  label: '',
  color: '#d9b778',
  lineStyle: 'solid',
  note: ''
})

const rules = {
  sourceId: [{ required: true, message: '请选择起点角色', type: 'number', trigger: 'change' }],
  targetId: [{ required: true, message: '请选择终点角色', type: 'number', trigger: 'change' }]
}

const syncLabel = computed(
  () =>
    ({
      loading: '布局加载中',
      synced: '已同步',
      saving: '保存中',
      error: '同步失败',
      offline: '离线'
    })[syncState.value] || '本地布局'
)

const focusedCharacter = computed(
  () => characters.value.find((item) => String(item.id) === String(focusedCharacterId.value)) || null
)

const drawerRelations = computed(() => {
  if (!drawerCharacter.value) return []
  return relations.value.filter(
    (item) =>
      String(item.sourceId) === String(drawerCharacter.value.id) ||
      String(item.targetId) === String(drawerCharacter.value.id)
  )
})

const relationPreview = computed(() => {
  const id = selectedRelationId.value || hoveredRelationId.value
  if (!id) return null
  return relations.value.find((item) => `relation-${item.id}` === id) || null
})

const typeOptions = computed(() => [
  ...new Set([...baseTypes, ...relations.value.map((item) => item.type || '其他')])
])

const tableData = computed(() => {
  let list = relations.value
  if (activeTypes.value.length > 0) {
    list = list.filter((item) => activeTypes.value.includes(item.type || '其他'))
  }
  if (focusedCharacter.value) {
    const id = String(focusedCharacter.value.id)
    list = list.filter((item) => String(item.sourceId) === id || String(item.targetId) === id)
  }
  const query = searchQuery.value.trim().toLowerCase()
  if (query) {
    list = list.filter((item) => {
      const source = characterName(item.sourceId).toLowerCase()
      const target = characterName(item.targetId).toLowerCase()
      return (
        source.includes(query) ||
        target.includes(query) ||
        String(item.label || '').toLowerCase().includes(query) ||
        String(item.type || '').toLowerCase().includes(query) ||
        String(item.note || '').toLowerCase().includes(query)
      )
    })
  }
  return list
})

const TYPE_STYLES = {
  搭档: { color: 'var(--cyan)', lineStyle: 'solid', hex: '#4fd1e8' },
  敌对: { color: 'var(--rose)', lineStyle: 'dashed', hex: '#f472b6' },
  契约: { color: 'var(--gold)', lineStyle: 'solid', hex: '#d9b778' },
  亲情: { color: 'var(--mint)', lineStyle: 'dotted', hex: '#5eead4' },
  师徒: { color: 'var(--nebula-2)', lineStyle: 'solid', hex: '#b388ff' },
  旧友: { color: 'var(--amber)', lineStyle: 'dashed', hex: '#f5b971' },
  债主: { color: 'var(--rose)', lineStyle: 'dotted', hex: '#f472b6' },
  其他: { color: 'var(--tx-3)', lineStyle: 'solid', hex: '#8a83ad' }
}

function typeColor(type) {
  return (TYPE_STYLES[type] || TYPE_STYLES['其他']).color
}

function typeLineStyle(type) {
  return (TYPE_STYLES[type] || TYPE_STYLES['其他']).lineStyle
}

function typeHex(type) {
  return (TYPE_STYLES[type] || TYPE_STYLES['其他']).hex
}

function onFormTypeChange(type) {
  form.color = typeHex(type)
  form.lineStyle = typeLineStyle(type)
}

function characterName(id) {
  return characters.value.find((c) => String(c.id) === String(id))?.name || `#${id}`
}

function nodeMap() {
  return new Map(nodes.value.map((node) => [String(node.id), node]))
}

function factionTarget(character) {
  const text = character.faction || '未分组'
  let hash = 0
  for (let i = 0; i < text.length; i += 1) {
    hash = (hash * 31 + text.charCodeAt(i)) >>> 0
  }
  const angle = ((hash % 360) * Math.PI) / 180
  return {
    x: 460 + Math.cos(angle) * 170,
    y: 320 + Math.sin(angle) * 120
  }
}

function relationDistance(relation) {
  const type = relation.type || ''
  if (['师徒', '搭档', '亲情', '旧友'].includes(type)) return 330
  if (['敌对', '债主'].includes(type)) return 440
  if (type === '契约') return 370
  return 360
}

function computeForceLayout() {
  const total = Math.max(characters.value.length, 1)
  const forceNodes = characters.value.map((character, index) => {
    const angle = (Math.PI * 2 * index) / total - Math.PI / 2
    const target = factionTarget(character)
    return {
      id: String(character.id),
      x: 460 + Math.cos(angle) * 210,
      y: 320 + Math.sin(angle) * 150,
      clusterX: target.x,
      clusterY: target.y
    }
  })
  const byId = new Map(forceNodes.map((node) => [node.id, node]))
  const links = relations.value
    .map((relation) => ({
      source: String(relation.sourceId),
      target: String(relation.targetId),
      distance: relationDistance(relation)
    }))
    .filter((link) => byId.has(link.source) && byId.has(link.target))

  const simulation = forceSimulation(forceNodes, 2)
    .force(
      'link',
      forceLink(links)
        .id((node) => node.id)
        .distance((link) => link.distance)
        .strength(0.45)
    )
    .force('charge', forceManyBody().strength(-900).distanceMax(1000))
    .force('center', forceCenter(460, 320))
    .force('collide', forceCollide(205))
    .force('clusterX', forceX((node) => node.clusterX).strength(0.035))
    .force('clusterY', forceY((node) => node.clusterY).strength(0.035))
  simulation.stop()
  for (let i = 0; i < 220; i += 1) simulation.tick()

  const positions = new Map()
  forceNodes.forEach((node) => {
    positions.set(node.id, {
      x: Math.max(60, Math.min(920, node.x || 460)),
      y: Math.max(60, Math.min(620, node.y || 320))
    })
  })
  return positions
}

function buildGraph({ fit = true, useExisting = true } = {}) {
  if (!characters.value.length) {
    nodes.value = []
    edges.value = []
    return
  }
  const forcePositions = computeForceLayout()
  const existing = new Map()
  if (useExisting) {
    nodes.value.forEach((node) => existing.set(String(node.id), node.position))
  }

  const pairCounts = new Map()
  nodes.value = characters.value.map((character) => {
    const id = String(character.id)
    const saved = serverPositions[id]
    const previous = existing.get(id)
    const fallback = forcePositions.get(id) || { x: 460, y: 320 }
    const position = saved
      ? { x: Number(saved.x), y: Number(saved.y) }
      : previous || fallback
    const degree = relations.value.filter(
      (item) => String(item.sourceId) === id || String(item.targetId) === id
    ).length
    return {
      id,
      type: 'character',
      position: { x: Number(position.x), y: Number(position.y) },
      data: {
        character,
        degree,
        dimmed: false,
        searchHit: false,
        compact: currentZoom.value < COMPACT_ZOOM
      }
    }
  })

  edges.value = relations.value.map((relation) => {
    const id = `relation-${relation.id}`
    const parallelKey = `${relation.sourceId}->${relation.targetId}`
    const parallelIndex = pairCounts.get(parallelKey) || 0
    pairCounts.set(parallelKey, parallelIndex + 1)
    const color = relation.color || typeColor(relation.type)
    return {
      id,
      source: String(relation.sourceId),
      target: String(relation.targetId),
      type: 'relation',
      data: {
        relation,
        label: relation.label || relation.type,
        type: relation.type,
        lineStyle: relation.lineStyle || typeLineStyle(relation.type),
        color,
        parallelIndex,
        isSelfLoop: String(relation.sourceId) === String(relation.targetId),
        dimmed: false,
        hovered: false,
        selected: false,
        highlighted: false
      },
      markerEnd: {
        type: MarkerType.ArrowClosed,
        color,
        width: 18,
        height: 18
      }
    }
  })

  nextTick(() => {
    applyVisualState()
    if (fit) {
      setTimeout(() => fitGraph(), 80)
      setTimeout(() => fitGraph(), 350)
    }
  })
}

function applyVisualState() {
  if (!nodes.value.length) return
  const search = searchQuery.value.trim().toLowerCase()
  const searchNodeIds = new Set()
  const searchRelationIds = new Set()
  if (search) {
    characters.value.forEach((character) => {
      const text = [
        character.name,
        character.identity,
        character.faction,
        ...(character.aliases || []),
        ...(character.personalityTags || [])
      ]
        .join(' ')
        .toLowerCase()
      if (text.includes(search)) searchNodeIds.add(String(character.id))
    })
    relations.value.forEach((relation) => {
      const text = [
        relation.label,
        relation.type,
        relation.note,
        characterName(relation.sourceId),
        characterName(relation.targetId)
      ]
        .join(' ')
        .toLowerCase()
      if (text.includes(search)) {
        searchRelationIds.add(`relation-${relation.id}`)
        searchNodeIds.add(String(relation.sourceId))
        searchNodeIds.add(String(relation.targetId))
      }
    })
  }

  let focusNodeIds = null
  let focusEdgeIds = null
  if (pathNodeIds.value.size > 0) {
    focusNodeIds = pathNodeIds.value
    focusEdgeIds = pathEdgeIds.value
  } else if (focusedCharacterId.value) {
    const id = String(focusedCharacterId.value)
    focusNodeIds = new Set([id])
    focusEdgeIds = new Set()
    relations.value.forEach((relation) => {
      if (String(relation.sourceId) === id || String(relation.targetId) === id) {
        focusNodeIds.add(String(relation.sourceId))
        focusNodeIds.add(String(relation.targetId))
        focusEdgeIds.add(`relation-${relation.id}`)
      }
    })
  } else if (selectedRelationId.value) {
    const relation = relations.value.find((item) => `relation-${item.id}` === selectedRelationId.value)
    if (relation) {
      focusNodeIds = new Set([String(relation.sourceId), String(relation.targetId)])
      focusEdgeIds = new Set([selectedRelationId.value])
    }
  }

  const allowedTypes = activeTypes.value.length ? activeTypes.value : typeOptions.value
  let centerNodeId = focusedCharacterId.value ? String(focusedCharacterId.value) : null
  if (!centerNodeId) {
    let maxDegree = -1
    nodes.value.forEach((node) => {
      const degree = Number(node.data?.degree || 0)
      if (degree > maxDegree) {
        maxDegree = degree
        centerNodeId = String(node.id)
      }
    })
  }
  nodes.value = nodes.value.map((node) => {
    const id = String(node.id)
    const searchHit = search ? searchNodeIds.has(id) : false
    const dimmed =
      (search && !searchHit) ||
      (focusNodeIds ? !focusNodeIds.has(id) : false)
    return {
      ...node,
      data: {
        ...node.data,
        dimmed,
        searchHit,
        isCenter: id === centerNodeId && !dimmed,
        compact: currentZoom.value < COMPACT_ZOOM
      }
    }
  })

  edges.value = edges.value.map((edge) => {
    const relation = edge.data?.relation
    const type = relation?.type || '其他'
    const searchMatch = search
      ? searchRelationIds.has(edge.id) ||
        searchNodeIds.has(String(edge.source)) ||
        searchNodeIds.has(String(edge.target))
      : true
    const focusMatch = focusEdgeIds ? focusEdgeIds.has(edge.id) : true
    const hidden = !allowedTypes.includes(type)
    return {
      ...edge,
      hidden,
      data: {
        ...edge.data,
        dimmed: hidden || (search && !searchMatch) || (focusEdgeIds && !focusMatch),
        hovered: hoveredRelationId.value === edge.id,
        selected: selectedRelationId.value === edge.id,
        highlighted: focusEdgeIds ? focusEdgeIds.has(edge.id) : false
      }
    }
  })
}

function onSearchInput() {
  const query = searchQuery.value.trim()
  if (query) {
    focusedCharacterId.value = null
    selectedRelationId.value = null
    hoveredRelationId.value = null
    pathNodeIds.value = new Set()
    pathEdgeIds.value = new Set()
    pathText.value = ''
  }
  applyVisualState()
  if (query) {
    nextTick(() => centerSearchHits())
  }
}

function centerSearchHits() {
  const hits = nodes.value.filter((node) => node.data?.searchHit)
  if (!hits.length) return
  const xs = hits.map((node) => node.position.x + 60)
  const ys = hits.map((node) => node.position.y + 45)
  const centerX = xs.reduce((sum, value) => sum + value, 0) / xs.length
  const centerY = ys.reduce((sum, value) => sum + value, 0) / ys.length
  setCenter(centerX, centerY, {
    zoom: hits.length === 1 ? 1.15 : Math.max(0.55, Math.min(0.95, 4.2 / Math.sqrt(hits.length))),
    duration: 300
  })
}

function onViewportChange(viewport) {
  const nextZoom = viewport?.zoom || 1
  const wasCompact = currentZoom.value < COMPACT_ZOOM
  currentZoom.value = nextZoom
  const isCompact = nextZoom < COMPACT_ZOOM
  if (wasCompact !== isCompact) {
    applyVisualState()
  }
}

function fitGraph() {
  if (!flowWrapRef.value || !nodes.value.length) return
  const width = flowWrapRef.value.clientWidth || 1000
  const height = flowWrapRef.value.clientHeight || 560
  const nodeWidth = 200
  const nodeHeight = 96
  const xs = nodes.value.map((node) => Number(node.position.x) || 0)
  const ys = nodes.value.map((node) => Number(node.position.y) || 0)
  const minX = Math.min(...xs)
  const maxX = Math.max(...xs)
  const minY = Math.min(...ys)
  const maxY = Math.max(...ys)
  const spanX = Math.max(maxX - minX + nodeWidth, 1)
  const spanY = Math.max(maxY - minY + nodeHeight, 1)
  const padding = 82
  // 自动适配不低于 0.5：画布很窄时宁可横向裁切并允许拖拽，也不把图标缩到看不清
  const zoom = Math.max(
    0.5,
    Math.min(1.05, (width - padding * 2) / spanX, (height - padding * 2) / spanY)
  )
  const x = (width - spanX * zoom) / 2 - minX * zoom
  const y = (height - spanY * zoom) / 2 - minY * zoom
  setViewport({ x, y, zoom }, { duration: 300 })
}

async function loadWorld() {
  world.value = await getWorld(worldId)
}

async function loadAll() {
  loading.value = true
  try {
    const [characterPage, relationList] = await Promise.all([
      pageCharacters(worldId, { current: 1, size: 100 }),
      listRelations(worldId)
    ])
    characters.value = characterPage.records
    relations.value = relationList
    await loadLayout()
    buildGraph()
  } finally {
    loading.value = false
  }
}

async function reloadData() {
  const [characterPage, relationList] = await Promise.all([
    pageCharacters(worldId, { current: 1, size: 100 }),
    listRelations(worldId)
  ])
  characters.value = characterPage.records
  relations.value = relationList
  buildGraph({ fit: false })
}

async function loadLayout() {
  syncState.value = 'loading'
  try {
    const data = await getRelationLayout(worldId, layoutScope.value, '2D')
    applyLayoutData(data)
    syncState.value = 'synced'
  } catch {
    Object.keys(serverPositions).forEach((key) => delete serverPositions[key])
    layoutVersion.value = 0
    syncState.value = 'error'
  } finally {
    layoutReady.value = true
  }
}

function applyLayoutData(data) {
  layoutVersion.value = data.version || 0
  Object.keys(serverPositions).forEach((key) => delete serverPositions[key])
  Object.assign(serverPositions, data.positions || {})
  if (data.scope) layoutScope.value = data.scope
}

function nodePositionsPayload() {
  const positions = {}
  nodes.value.forEach((node) => {
    positions[String(node.id)] = {
      x: Number(Number(node.position.x).toFixed(2)),
      y: Number(Number(node.position.y).toFixed(2)),
      z: 0
    }
  })
  return positions
}

function scheduleLayoutSave() {
  if (saveTimer) window.clearTimeout(saveTimer)
  saveTimer = window.setTimeout(() => saveLayout(), 350)
}

async function saveLayout() {
  if (!layoutReady.value || !nodes.value.length) return
  syncState.value = 'saving'
  try {
    const data = await saveRelationLayout(
      worldId,
      {
        positions: nodePositionsPayload(),
        pinnedIds: [],
        version: layoutVersion.value
      },
      layoutScope.value,
      '2D'
    )
    applyLayoutData(data)
    syncState.value = 'synced'
  } catch (error) {
    if (error?.response?.status === 409) {
      ElMessage.warning('布局已被其他成员更新，正在重新加载')
      await loadLayout()
      buildGraph()
      return
    }
    syncState.value = 'error'
    ElMessage.error('2D 布局保存失败')
  }
}

async function resetLayout() {
  try {
    await resetRelationLayout(worldId, layoutScope.value, '2D')
    Object.keys(serverPositions).forEach((key) => delete serverPositions[key])
    layoutVersion.value = 0
    buildGraph()
    saveLayout()
    ElMessage.success('已恢复自动布局')
  } catch {
    ElMessage.error('重置布局失败')
  }
}

function autoLayout() {
  const positions = computeForceLayout()
  nodes.value = nodes.value.map((node) => {
    const position = positions.get(String(node.id))
    return position ? { ...node, position: { ...position } } : node
  })
  nextTick(() => {
    fitGraph()
    applyVisualState()
    saveLayout()
    ElMessage.success('已自动整理并同步')
  })
}

async function switchScope(scope) {
  if (layoutScope.value === scope) return
  layoutScope.value = scope
  layoutReady.value = false
  Object.keys(serverPositions).forEach((key) => delete serverPositions[key])
  await loadLayout()
  buildGraph({ useExisting: false })
  ElMessage.success(scope === 'TEAM' ? '已切换到团队布局' : '已切换到我的布局')
}

function onLayoutCommand(command) {
  if (command === 'team') switchScope('TEAM')
  else if (command === 'personal') switchScope('PERSONAL')
  else if (command === 'auto') autoLayout()
  else if (command === 'reset') resetLayout()
  else if (command === 'history') openHistory()
}

function onNodeDragStart() {
  draggingNode = true
}

function onNodeDragStop({ node }) {
  draggingNode = false
  if (node) {
    const target = nodes.value.find((item) => item.id === node.id)
    if (target) target.position = { ...node.position }
  }
  scheduleLayoutSave()
  if (pendingRemoteLayout) {
    const remote = pendingRemoteLayout
    pendingRemoteLayout = null
    if (Number(remote.version) > layoutVersion.value) {
      applyLayoutData(remote)
      buildGraph({ fit: false })
      ElMessage.info('其他成员更新了 2D 布局')
    }
  }
}

function onNodeClick({ node }) {
  if (!node) return
  focusedCharacterId.value = String(node.id)
  selectedRelationId.value = null
  hoveredRelationId.value = null
  pathNodeIds.value = new Set()
  pathEdgeIds.value = new Set()
  pathText.value = ''
  drawerCharacter.value = node.data?.character || characters.value.find((c) => String(c.id) === node.id)
  drawerVisible.value = true
  applyVisualState()
}

function onNodeDoubleClick({ node }) {
  if (node) {
    drawerCharacter.value = node.data?.character || characters.value.find((c) => String(c.id) === node.id)
    drawerVisible.value = true
  }
}

function onEdgeMouseEnter({ edge }) {
  hoveredRelationId.value = edge?.id || null
  applyVisualState()
}

function onEdgeMouseLeave() {
  hoveredRelationId.value = null
  applyVisualState()
}

function onEdgeClick({ edge }) {
  selectedRelationId.value = edge?.id || null
  hoveredRelationId.value = edge?.id || null
  focusedCharacterId.value = null
  clearPath()
  applyVisualState()
}

function onPaneClick() {
  focusedCharacterId.value = null
  selectedRelationId.value = null
  hoveredRelationId.value = null
  drawerVisible.value = false
  clearPath()
  applyVisualState()
}

function clearFocus() {
  focusedCharacterId.value = null
  applyVisualState()
}

function clearRelationPreview() {
  hoveredRelationId.value = null
  selectedRelationId.value = null
  applyVisualState()
}

function centerCharacter(character) {
  const node = nodes.value.find((item) => String(item.id) === String(character.id))
  if (!node) return
  setCenter(node.position.x + 60, node.position.y + 45, { zoom: 1.15, duration: 300 })
}

function selectRelationRow(row) {
  const id = `relation-${row.id}`
  selectedRelationId.value = id
  hoveredRelationId.value = id
  focusedCharacterId.value = null
  pathNodeIds.value = new Set()
  pathEdgeIds.value = new Set()
  pathText.value = ''
  drawerVisible.value = false
  applyVisualState()
  const source = nodes.value.find((node) => String(node.id) === String(row.sourceId))
  const target = nodes.value.find((node) => String(node.id) === String(row.targetId))
  if (source && target) {
    setCenter(
      (source.position.x + target.position.x) / 2 + 60,
      (source.position.y + target.position.y) / 2 + 45,
      { zoom: 1.05, duration: 300 }
    )
  }
}

function onTableRowEnter(row) {
  hoveredRelationId.value = `relation-${row.id}`
  applyVisualState()
}

function onTableRowLeave() {
  hoveredRelationId.value = null
  applyVisualState()
}

function onTableRowClick(row) {
  selectRelationRow(row)
}

function tableRowClass({ row }) {
  if (selectedRelationId.value === `relation-${row.id}`) return 'is-selected-row'
  if (hoveredRelationId.value === `relation-${row.id}`) return 'is-hovered-row'
  return ''
}

function miniMapNodeColor(node) {
  return node.data?.isCenter ? 'var(--gold-2)' : 'var(--nebula-2)'
}

function miniMapStrokeColor() {
  return 'rgba(10, 8, 26, 0.9)'
}

function onConnect(connection) {
  if (!connection?.source || !connection?.target) return
  if (connection.source === connection.target) {
    ElMessage.warning('不能把角色连接到自身')
    return
  }
  const exists = relations.value.some(
    (item) =>
      String(item.sourceId) === String(connection.source) &&
      String(item.targetId) === String(connection.target)
  )
  if (exists) {
    ElMessage.warning('这两个角色之间已有同方向关系')
    return
  }
  openCreate()
  form.sourceId = Number(connection.source)
  form.targetId = Number(connection.target)
}

function findPath() {
  if (!pathFrom.value || !pathTo.value) {
    ElMessage.warning('请选择起点和终点')
    return
  }
  if (Number(pathFrom.value) === Number(pathTo.value)) {
    ElMessage.warning('起点和终点不能相同')
    return
  }
  const adjacency = new Map()
  relations.value.forEach((relation) => {
    const source = String(relation.sourceId)
    const target = String(relation.targetId)
    if (!adjacency.has(source)) adjacency.set(source, [])
    if (!adjacency.has(target)) adjacency.set(target, [])
    adjacency.get(source).push({ to: target, edgeId: `relation-${relation.id}`, relation })
    adjacency.get(target).push({ to: source, edgeId: `relation-${relation.id}`, relation })
  })
  const start = String(pathFrom.value)
  const end = String(pathTo.value)
  const queue = [start]
  const visited = new Set([start])
  const previous = new Map()
  while (queue.length) {
    const current = queue.shift()
    if (current === end) break
    for (const link of adjacency.get(current) || []) {
      if (visited.has(link.to)) continue
      visited.add(link.to)
      previous.set(link.to, { from: current, edgeId: link.edgeId })
      queue.push(link.to)
    }
  }
  if (!visited.has(end)) {
    ElMessage.warning('这两个角色之间没有可达路径')
    return
  }
  const nodeIds = new Set([end])
  const edgeIds = new Set()
  let cursor = end
  while (cursor !== start) {
    const step = previous.get(cursor)
    if (!step) break
    edgeIds.add(step.edgeId)
    nodeIds.add(step.from)
    cursor = step.from
  }
  pathNodeIds.value = nodeIds
  pathEdgeIds.value = edgeIds
  pathText.value = [...nodeIds]
    .reverse()
    .map((id) => characterName(id))
    .join(' → ')
  pathDialogVisible.value = false
  focusedCharacterId.value = null
  selectedRelationId.value = null
  applyVisualState()
  nextTick(() => fitGraph())
}

function clearPath() {
  pathNodeIds.value = new Set()
  pathEdgeIds.value = new Set()
  pathText.value = ''
  applyVisualState()
}

function openCreate() {
  editingId.value = null
  editingVersion.value = null
  form.sourceId = null
  form.targetId = null
  form.type = '其他'
  form.label = ''
  form.color = typeHex('其他')
  form.lineStyle = typeLineStyle('其他')
  form.note = ''
  dialogVisible.value = true
}

function openEdit(relation) {
  editingId.value = relation.id
  editingVersion.value = relation.version
  form.sourceId = relation.sourceId
  form.targetId = relation.targetId
  form.type = relation.type || '其他'
  form.label = relation.label || ''
  form.color = relation.color || typeHex(relation.type)
  form.lineStyle = relation.lineStyle || 'solid'
  form.note = relation.note || ''
  dialogVisible.value = true
}

async function submit() {
  try {
    await formRef.value.validate()
  } catch {
    return
  }
  if (form.sourceId === form.targetId) {
    ElMessage.warning('起点和终点不能相同')
    return
  }
  const duplicate = relations.value.some(
    (item) =>
      item.id !== editingId.value &&
      String(item.sourceId) === String(form.sourceId) &&
      String(item.targetId) === String(form.targetId)
  )
  if (duplicate) {
    ElMessage.warning('这两个角色之间已有同方向关系')
    return
  }
  saving.value = true
  try {
    const payload = {
      sourceId: form.sourceId,
      targetId: form.targetId,
      type: form.type,
      label: form.label,
      color: form.color || typeHex(form.type),
      lineStyle: form.lineStyle,
      note: form.note
    }
    if (editingId.value) {
      await updateRelation(editingId.value, { ...payload, version: editingVersion.value })
      ElMessage.success('已保存')
    } else {
      await createRelation(worldId, payload)
      ElMessage.success('关系已创建')
    }
    dialogVisible.value = false
    await reloadData()
  } finally {
    saving.value = false
  }
}

async function remove(relation) {
  try {
    await ElMessageBox.confirm('删除这条关系？', '删除关系', { type: 'warning' })
  } catch {
    return
  }
  await deleteRelation(relation.id)
  if (selectedRelationId.value === `relation-${relation.id}`) {
    selectedRelationId.value = null
  }
  ElMessage.success('已删除')
  await reloadData()
}

async function reload() {
  await reloadData()
}

async function openHistory() {
  historyVisible.value = true
  historyLoading.value = true
  try {
    historyRows.value = await getRelationLayoutHistory(worldId, layoutScope.value, '2D')
  } finally {
    historyLoading.value = false
  }
}

async function restoreHistory(item) {
  try {
    const data = await restoreRelationLayout(worldId, item.id, layoutScope.value, '2D')
    applyLayoutData(data)
    buildGraph({ useExisting: false })
    syncState.value = 'synced'
    historyVisible.value = false
    ElMessage.success('已恢复历史布局')
  } catch {
    ElMessage.error('恢复历史布局失败')
  }
}

function formatTime(value) {
  return value ? String(value).replace('T', ' ').slice(0, 16) : '-'
}

async function toggleFullscreen() {
  try {
    if (document.fullscreenElement) {
      await document.exitFullscreen()
    } else {
      await graphShellRef.value?.requestFullscreen()
    }
  } catch {
    ElMessage.warning('当前浏览器不支持全屏')
  }
}

async function exportGraph() {
  if (!flowWrapRef.value) return
  exporting.value = true
  try {
    const dataUrl = await toPng(flowWrapRef.value, {
      backgroundColor: '#0a0818',
      pixelRatio: 2,
      filter: (node) => {
        if (!(node instanceof HTMLElement)) return true
        return !node.classList?.contains('no-export')
      }
    })
    const link = document.createElement('a')
    link.download = `关系图-${world.value?.name || worldId}.png`
    link.href = dataUrl
    link.click()
    ElMessage.success('已导出关系图')
  } catch {
    ElMessage.error('导出失败，请稍后重试')
  } finally {
    exporting.value = false
  }
}

function onFullscreenChange() {
  isFullscreen.value = Boolean(document.fullscreenElement)
  if (isFullscreen.value && viewMode.value === '2d') nextTick(() => fitGraph())
}

function connectRealtime() {
  if (closedByUser || viewMode.value !== '2d') return
  const token = localStorage.getItem('ocreate_user_token')
  if (!token) return
  try {
    socket = new WebSocket(
      `${location.protocol === 'https:' ? 'wss:' : 'ws:'}//${location.host}/ws/relation-layout?worldId=${encodeURIComponent(
        worldId
      )}&token=${encodeURIComponent(token)}`
    )
  } catch {
    return
  }
  socket.onopen = () => {
    if (syncState.value === 'offline') syncState.value = 'synced'
  }
  socket.onmessage = (event) => {
    try {
      const message = JSON.parse(event.data)
      if (message.type !== 'layout' || !message.data) return
      const data = message.data
      if (data.viewType !== '2D') return
      if (data.scope !== layoutScope.value) return
      if (data.updatedBy && Number(data.updatedBy) === Number(auth.user?.id)) return
      if (draggingNode) {
        pendingRemoteLayout = data
        return
      }
      applyLayoutData(data)
      buildGraph({ fit: false, useExisting: false })
      syncState.value = 'synced'
      ElMessage.info('其他成员更新了 2D 布局')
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

watch(viewMode, (mode) => {
  if (mode === '2d') {
    nextTick(() => {
      fitGraph()
      connectRealtime()
    })
  } else {
    closeRealtime()
  }
})

onMounted(async () => {
  document.addEventListener('fullscreenchange', onFullscreenChange)
  await loadWorld()
  await loadAll()
  connectRealtime()
})

onBeforeUnmount(() => {
  closedByUser = true
  if (saveTimer) window.clearTimeout(saveTimer)
  closeRealtime()
  document.removeEventListener('fullscreenchange', onFullscreenChange)
})
</script>

<style scoped>
.relations-page {
  display: flex;
  flex-direction: column;
  gap: 12px;
  height: calc(100vh - 112px);
  min-height: 520px;
}

.tabs {
  flex: none;
}

.oc-page-head {
  flex: none;
  margin-bottom: 0;
}

.head-sub {
  color: var(--tx-3);
  font-family: var(--mono);
  font-size: 10px;
  letter-spacing: 0.04em;
  white-space: nowrap;
}

.view-switch {
  margin-right: 2px;
}

.hint {
  flex: none;
}

.graph-shell.oc-graph-wrap {
  flex: 1 1 auto;
  height: auto;
  min-height: 0;
}

.graph-toolbar {
  justify-content: space-between;
  gap: 8px;
}

.toolbar-left,
.toolbar-right {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 8px;
  min-width: 0;
}

.toolbar-left {
  flex: 1;
}

.toolbar-right {
  justify-content: flex-end;
}

.search-input {
  width: 190px;
}

.type-filter {
  width: 168px;
}

.graph-toolbar :deep(.el-input__wrapper),
.graph-toolbar :deep(.el-select__wrapper) {
  border-radius: 10px;
  background: rgba(10, 8, 26, 0.82);
  box-shadow: 0 0 0 1px var(--line-2) inset;
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(10px);
}

.graph-toolbar :deep(.el-input__wrapper.is-focus),
.graph-toolbar :deep(.el-select__wrapper.is-focused) {
  box-shadow: 0 0 0 1px var(--gold-line) inset;
}

.type-filter.on :deep(.el-select__wrapper) {
  box-shadow: 0 0 0 1px var(--gold-line) inset;
}

.toolbar-btn.oc-gtool {
  height: 34px;
  margin-left: 0;
  padding: 8px 12px;
  border: 1px solid var(--line-2);
  border-radius: 10px;
  background: rgba(10, 8, 26, 0.82);
  color: var(--tx-2);
  font-size: 11px;
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(10px);
}

.toolbar-btn.oc-gtool:hover,
.toolbar-btn.oc-gtool:focus {
  border-color: var(--gold-line);
  background: rgba(10, 8, 26, 0.92);
  color: var(--tx-1);
}

.toolbar-btn.oc-gtool.on {
  border-color: var(--gold-line);
  background: rgba(217, 183, 120, 0.1);
  color: var(--gold-2);
}

.layout-scope-tag {
  flex: 0 0 auto;
  border-color: var(--line-2);
  background: rgba(10, 8, 26, 0.82);
  color: var(--tx-3);
  font-family: var(--mono);
  font-size: 10px;
}

.type-option-dot {
  display: inline-block;
  width: 7px;
  height: 7px;
  margin-right: 6px;
  border-radius: 50%;
}

.flow-wrap {
  position: absolute;
  inset: 0;
  overflow: hidden;
  background: transparent;
}

.flow-wrap-3d {
  background: var(--bg-void);
}

.flow {
  height: 100%;
  background: transparent;
}

:deep(.vue-flow) {
  background: transparent;
}

:deep(.vue-flow__background) {
  background: transparent;
}

.empty-overlay {
  position: absolute;
  inset: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(5, 4, 12, 0.68);
  backdrop-filter: blur(4px);
  -webkit-backdrop-filter: blur(4px);
}

.graph-legend.oc-graph-legend {
  bottom: 104px;
  display: flex;
  flex-direction: column;
  gap: 3px;
  pointer-events: none;
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(10px);
}

.legend-title {
  margin-bottom: 4px;
  color: var(--tx-4);
  font-size: 9px;
}

.legend-item {
  display: flex;
  align-items: center;
  gap: 8px;
  color: var(--tx-2);
  font-size: 10px;
}

.legend-item i {
  flex: none;
  width: 18px;
  height: 0;
  border-top: 2px solid;
}

.relation-preview {
  position: absolute;
  right: 228px;
  bottom: 16px;
  width: 260px;
  padding: 14px 16px;
  border: 1px solid var(--line-2);
  border-radius: 12px;
  background: rgba(10, 8, 26, 0.9);
  box-shadow: var(--shadow);
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(10px);
  z-index: 4;
}

.preview-close,
.path-close {
  position: absolute;
  top: 5px;
  right: 8px;
  border: 0;
  background: transparent;
  color: var(--tx-3);
  font-size: 17px;
  cursor: pointer;
}

.preview-close:hover,
.path-close:hover {
  color: var(--gold-2);
}

.preview-type {
  font-family: var(--mono);
  font-size: 10px;
  font-weight: 700;
  letter-spacing: 0.08em;
}

.preview-label {
  margin-top: 3px;
  color: var(--tx-1);
  font-family: var(--serif);
  font-size: 15px;
  font-weight: 600;
}

.relation-preview p {
  margin: 7px 0 0;
  color: var(--tx-3);
  font-size: 11px;
  line-height: 1.7;
}

.preview-route {
  margin-top: 8px;
  padding-top: 7px;
  border-top: 1px solid var(--line);
  color: var(--tx-4);
  font-family: var(--mono);
  font-size: 10px;
}

.path-banner {
  position: absolute;
  top: 72px;
  left: 50%;
  display: flex;
  align-items: center;
  gap: 7px;
  max-width: calc(100% - 360px);
  padding: 7px 12px;
  border: 1px solid var(--gold-line);
  border-radius: 999px;
  color: var(--gold-2);
  background: rgba(10, 8, 26, 0.86);
  box-shadow: var(--shadow);
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(10px);
  font-size: 11px;
  transform: translateX(-50%);
  z-index: 4;
}

.path-icon {
  color: var(--gold);
  font-size: 15px;
}

.path-text {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.path-close {
  position: static;
  margin-left: 2px;
}

.graph-status {
  position: absolute;
  right: 16px;
  top: 72px;
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 6px 10px;
  border: 1px solid var(--line);
  border-radius: 999px;
  color: var(--tx-3);
  background: rgba(10, 8, 26, 0.82);
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(10px);
  font-family: var(--mono);
  font-size: 10px;
  z-index: 3;
}

.status-dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: var(--mint);
  box-shadow: 0 0 8px color-mix(in srgb, var(--mint) 60%, transparent);
}

.status-dot.saving,
.status-dot.loading {
  background: var(--amber);
  box-shadow: 0 0 8px color-mix(in srgb, var(--amber) 60%, transparent);
}

.status-dot.error,
.status-dot.offline {
  background: var(--rose);
  box-shadow: 0 0 8px color-mix(in srgb, var(--rose) 60%, transparent);
}

.focus-chip {
  display: inline-flex;
  align-items: center;
  gap: 3px;
  margin-left: 2px;
  padding-left: 6px;
  border-left: 1px solid var(--line-2);
  color: var(--gold-2);
}

.focus-chip button {
  border: 0;
  background: transparent;
  color: var(--tx-3);
  cursor: pointer;
}

.focus-chip button:hover {
  color: var(--gold-2);
}

.list-head {
  margin-bottom: 12px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
  color: var(--tx-3);
  font-size: 12px;
}

.list-head > div {
  display: flex;
  align-items: center;
  gap: 8px;
}

.list-tip {
  color: var(--gold-2);
}

:deep(.is-hovered-row > td) {
  background: rgba(217, 183, 120, 0.06) !important;
}

:deep(.is-selected-row > td) {
  background: var(--gold-soft) !important;
}

.form-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
}

.drawer-character {
  color: var(--tx-1);
}

.drawer-head {
  display: flex;
  align-items: center;
  gap: 12px;
}

.drawer-avatar {
  display: grid;
  place-items: center;
  width: 54px;
  height: 54px;
  overflow: hidden;
  border: 1px solid var(--gold-line);
  border-radius: 50%;
  background: linear-gradient(135deg, var(--gold-2), var(--nebula));
  box-shadow: var(--glow-gold);
  color: var(--bg-deep);
  font-family: var(--serif);
  font-size: 20px;
  font-weight: 700;
}

.drawer-avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.drawer-name {
  color: var(--tx-1);
  font-family: var(--serif);
  font-size: 18px;
  font-weight: 600;
}

.drawer-identity {
  margin: 2px 0 5px;
  color: var(--tx-3);
  font-size: 11px;
}

.drawer-intro {
  margin: 16px 0;
  color: var(--tx-2);
  font-size: 12px;
  line-height: 1.8;
}

.drawer-section-title {
  margin-bottom: 8px;
  color: var(--tx-4);
  font-family: var(--mono);
  font-size: 10px;
  font-weight: 600;
  letter-spacing: 0.12em;
  text-transform: uppercase;
}

.drawer-relation-item {
  display: flex;
  flex-direction: column;
  gap: 3px;
  padding: 10px 0;
  border-bottom: 1px solid var(--line);
  cursor: pointer;
}

.drawer-relation-item:hover .drawer-relation-label {
  color: var(--gold-2);
}

.drawer-relation-label {
  color: var(--tx-1);
  font-size: 12px;
  font-weight: 600;
}

.drawer-relation-people {
  color: var(--tx-3);
  font-size: 10px;
}

.drawer-actions {
  display: flex;
  gap: 8px;
  margin-top: 18px;
}

.path-dialog-result {
  padding: 10px 12px;
  border: 1px solid var(--gold-line);
  border-radius: 10px;
  color: var(--gold-2);
  background: var(--gold-soft);
  font-size: 12px;
  line-height: 1.6;
}

.history-body {
  min-height: 120px;
}

.history-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  padding: 12px 0;
  border-bottom: 1px solid var(--line);
}

.history-title {
  color: var(--tx-1);
  font-family: var(--serif);
  font-size: 13px;
  font-weight: 600;
}

.history-scope {
  margin-left: 6px;
  padding: 1px 6px;
  border: 1px solid rgba(79, 209, 232, 0.25);
  border-radius: 999px;
  color: var(--cyan);
  background: rgba(79, 209, 232, 0.12);
  font-size: 10px;
  font-weight: 500;
}

.history-meta,
.history-count {
  margin-top: 3px;
  color: var(--tx-3);
  font-size: 11px;
}

.history-count {
  font-family: var(--mono);
  font-size: 10px;
}

:deep(.vue-flow__node-character) {
  width: auto !important;
  padding: 0 !important;
  border: 0 !important;
  background: transparent !important;
  box-shadow: none !important;
}

:deep(.vue-flow__node-character.selected) {
  box-shadow: none !important;
}

:deep(.vue-flow__edge-path) {
  transition: opacity 0.18s ease;
}

:deep(.vue-flow__edge:hover .vue-flow__edge-path),
:deep(.vue-flow__edge.selected .vue-flow__edge-path) {
  filter: drop-shadow(0 0 4px rgba(240, 217, 160, 0.35));
}

:deep(.vue-flow__controls) {
  left: 16px;
  bottom: 16px;
  margin: 0;
  overflow: hidden;
  border: 1px solid var(--line-2);
  border-radius: 10px;
  background: rgba(10, 8, 26, 0.82);
  box-shadow: var(--shadow);
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(10px);
}

:deep(.vue-flow__controls-button) {
  width: 28px;
  height: 28px;
  border: 0;
  border-bottom: 1px solid var(--line);
  background: transparent;
  color: var(--tx-2);
}

:deep(.vue-flow__controls-button:last-child) {
  border-bottom: 0;
}

:deep(.vue-flow__controls-button:hover) {
  background: var(--gold-soft);
  color: var(--gold-2);
}

:deep(.vue-flow__controls-button svg) {
  max-width: 12px;
  max-height: 12px;
  fill: currentColor;
}

:deep(.vue-flow__minimap.oc-minimap) {
  width: 150px;
  height: 100px;
  overflow: hidden;
  border: 1px solid var(--gold-line);
  border-radius: 10px;
  background: rgba(10, 8, 26, 0.8);
}

:deep(.vue-flow__minimap.oc-minimap svg) {
  display: block;
  width: 100%;
  height: 100%;
  background: transparent;
}

.graph-shell.is-fullscreen {
  border: 0;
  border-radius: 0;
}

@media (max-width: 1100px) {
  .graph-toolbar {
    flex-direction: column;
    align-items: stretch;
  }

  .toolbar-left,
  .toolbar-right {
    justify-content: flex-start;
  }
}

@media (max-width: 900px) {
  .search-input,
  .type-filter {
    width: calc(50% - 4px);
  }

  .graph-legend.oc-graph-legend {
    display: none;
  }
}

@media (max-width: 800px) {
  .relations-page {
    height: auto;
    min-height: 0;
  }

  .graph-shell.oc-graph-wrap {
    flex: none;
    height: 520px;
  }

  .oc-page-head {
    align-items: flex-start;
    flex-direction: column;
  }

  .oc-filters {
    flex-wrap: wrap;
  }

  .form-row {
    grid-template-columns: 1fr;
  }

  .relation-preview {
    right: 10px;
    bottom: 170px;
    width: calc(100% - 20px);
  }

  .path-banner {
    max-width: calc(100% - 24px);
  }
}
</style>
