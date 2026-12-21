<template>
  <div ref="mapShellRef" class="world-map" :class="{ 'is-fullscreen': isFullscreen }">
    <div class="map-toolbar oc-graph-tools">
      <div class="toolbar-left">
        <el-radio-group v-model="mode" size="small" @change="onModeChange">
          <el-radio-button value="view">查看</el-radio-button>
          <el-radio-button value="edit">编辑</el-radio-button>
        </el-radio-group>
        <template v-if="mode === 'edit'">
          <el-button size="small" :type="tool === 'marker' ? 'primary' : 'default'" @click="tool = 'marker'">标记</el-button>
          <el-button size="small" :type="tool === 'shape' ? 'primary' : 'default'" @click="startShapeTool">区域</el-button>
          <el-button size="small" :type="tool === 'route' ? 'primary' : 'default'" @click="startRouteTool">路线</el-button>
        </template>
        <el-upload :show-file-list="false" :http-request="uploadMap" accept="image/*">
          <el-button size="small" :loading="mapUploading">上传底图</el-button>
        </el-upload>
        <el-button size="small" @click="openMapSettings">地图设置</el-button>
        <el-button size="small" @click="openChildDialog">子地图</el-button>
        <el-select
          v-model="mapJumpId"
          class="map-jump"
          size="small"
          placeholder="切换地图"
          @change="enterMap"
        >
          <el-option v-for="item in mapNodes" :key="item.id" :label="item.name" :value="item.id" />
        </el-select>
      </div>
      <div class="toolbar-right">
        <el-input
          v-model="search"
          class="map-search"
          placeholder="搜索地点"
          clearable
          @input="onSearch"
        />
        <el-select
          v-model="activeTypes"
          class="type-filter"
          multiple
          collapse-tags
          collapse-tags-tooltip
          placeholder="全部类型"
          @change="applyMarkerFilter"
        >
          <el-option v-for="item in markerTypeOptions" :key="item.value" :label="item.label" :value="item.value" />
        </el-select>
        <el-dropdown trigger="click" @command="toggleLayer">
          <el-button size="small">图层 ▾</el-button>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="labels">{{ showLabels ? '✓ ' : '' }}地点标签</el-dropdown-item>
              <el-dropdown-item command="shapes">{{ showShapes ? '✓ ' : '' }}区域图层</el-dropdown-item>
              <el-dropdown-item command="routes">{{ showRoutes ? '✓ ' : '' }}路线图层</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
        <el-button size="small" @click="openHistory">历史</el-button>
        <el-button size="small" :loading="exporting" @click="exportMap">导出</el-button>
        <el-button size="small" @click="toggleFullscreen">{{ isFullscreen ? '退出全屏' : '全屏' }}</el-button>
      </div>
    </div>

    <div class="map-meta">
      <el-breadcrumb separator="/">
        <el-breadcrumb-item v-for="item in breadcrumb" :key="item.id">
          <a href="javascript:void(0)" @click="enterMap(item.id)">{{ item.name }}</a>
        </el-breadcrumb-item>
      </el-breadcrumb>
      <div class="map-meta-right">
        <span>{{ visibleMarkers.length }} 个地点</span>
        <span class="zoom-label">{{ Math.round(scale * 100) }}%</span>
        <span class="map-status" :class="syncState">{{ syncLabel }}</span>
      </div>
    </div>

    <div class="map-stage-wrap oc-graph-wrap" v-loading="loading">
      <div
        ref="viewportRef"
        class="map-viewport"
        @wheel.prevent="onWheel"
        @pointerdown="onViewportPointerDown"
        @pointermove="onViewportPointerMove"
        @pointerup="onViewportPointerUp"
        @pointercancel="onViewportPointerUp"
        @click="onViewportClick"
        @dblclick="onViewportDoubleClick"
      >
        <div ref="stageRef" class="map-stage" :style="stageStyle">
          <img
            v-if="map?.imageUrl"
            :src="map.imageUrl"
            alt="world map"
            draggable="false"
            @load="onImageLoad"
          />
          <div v-else class="map-empty">
            <el-empty description="还没有上传地图底图">
              <el-upload :show-file-list="false" :http-request="uploadMap" accept="image/*">
                <el-button type="primary" :loading="mapUploading">上传地图底图</el-button>
              </el-upload>
            </el-empty>
          </div>

          <svg
            v-if="map?.imageUrl"
            class="map-vector-layer"
            :viewBox="`0 0 ${stageW} ${stageH}`"
            preserveAspectRatio="none"
          >
            <defs>
              <marker id="map-route-arrow" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse">
                <path d="M 0 0 L 10 5 L 0 10 z" fill="#d9b778" />
              </marker>
            </defs>
            <template v-if="showShapes">
              <polygon
                v-for="shape in map.shapes || []"
                :key="`shape-${shape.id}`"
                :points="shapePoints(shape)"
                :style="shapeStyle(shape)"
                :class="{ 'map-shape': true, 'is-editable': mode === 'edit' }"
                @click.stop="onShapeClick(shape)"
              />
              <template v-for="shape in map.shapes || []" :key="`shape-label-${shape.id}`">
                <text
                  v-if="shape.label"
                  :x="shapeLabelPosition(shape).x"
                  :y="shapeLabelPosition(shape).y"
                  class="map-shape-label"
                  :style="{ fill: shape.style?.stroke || '#4fd1e8' }"
                >
                  {{ shape.label }}
                </text>
              </template>
            </template>
            <template v-if="showRoutes">
              <polyline
                v-for="route in map.routes || []"
                :key="`route-${route.id}`"
                :points="routePoints(route)"
                :style="routeStyle(route)"
                :class="{ 'map-route': true, 'is-editable': mode === 'edit' }"
                marker-end="url(#map-route-arrow)"
                @click.stop="onRouteClick(route)"
              />
              <template v-for="route in map.routes || []" :key="`route-label-${route.id}`">
                <text
                  v-if="route.label"
                  :x="routeLabelPosition(route).x"
                  :y="routeLabelPosition(route).y"
                  class="map-route-label"
                  :style="{ fill: route.style?.stroke || '#d9b778' }"
                >
                  {{ route.label }}
                </text>
              </template>
            </template>
            <polyline
              v-if="draftShape.length"
              :points="draftShapePoints"
              class="draft-shape"
            />
            <polyline
              v-if="draftRoute.length"
              :points="draftRoutePoints"
              class="draft-route"
            />
          </svg>

          <div class="marker-layer">
            <div
              v-for="marker in visibleMarkers"
              :key="marker.id"
              class="map-marker"
              :class="{
                'is-selected': selectedMarker?.id === marker.id,
                'is-dimmed': isMarkerDimmed(marker),
                'is-important': marker.importance > 0,
                'is-dragging': draggingMarkerId === marker.id
              }"
              :style="markerWrapperStyle(marker)"
              @pointerdown.stop="onMarkerPointerDown($event, marker)"
              @click.stop="onMarkerClick(marker)"
            >
              <div class="marker-pin" :style="markerPinStyle(marker)">
                <span class="marker-icon">{{ markerIcon(marker) }}</span>
              </div>
              <div
                v-if="showLabels && marker.labelVisible !== false"
                class="marker-label"
                :style="markerLabelStyle(marker)"
              >
                {{ marker.name }}
              </div>
            </div>
          </div>
        </div>

        <div class="map-zoom-controls oc-gtool no-export">
          <el-button size="small" @click.stop="zoomBy(1.2)">＋</el-button>
          <span>{{ Math.round(scale * 100) }}%</span>
          <el-button size="small" @click.stop="zoomBy(0.83)">－</el-button>
          <el-button size="small" @click.stop="fitMap">适应</el-button>
        </div>

        <div class="map-legend oc-graph-legend no-export">
          <span v-for="item in markerTypeOptions" :key="item.value" class="legend-item">
            <i :style="{ background: item.color }">{{ item.icon }}</i>{{ item.label }}
          </span>
        </div>

        <div v-if="map?.imageUrl" class="map-minimap oc-minimap no-export">
          <img :src="map.imageUrl" alt="" />
          <span class="minimap-viewport" :style="minimapViewportStyle" />
        </div>

        <div v-if="mode === 'edit' && tool === 'shape'" class="draw-hint no-export">
          点击地图添加区域顶点，双击结束
        </div>
        <div v-if="mode === 'edit' && tool === 'route'" class="draw-hint no-export">
          依次点击两个地点创建路线
        </div>
      </div>
    </div>

    <div class="map-bottom">
      <div class="map-tip">
        <template v-if="mode === 'edit'">
          编辑模式：点击空白新增标记 · 拖拽标记调整位置 · 双指/滚轮缩放
        </template>
        <template v-else>查看模式：点击地点查看详情 · 滚轮缩放 · 拖动画布平移</template>
      </div>
      <div v-if="map?.description" class="map-description">{{ map.description }}</div>
    </div>

    <el-drawer v-model="drawerVisible" title="地点详情" size="390px">
      <div v-if="selectedMarker" class="place-detail">
        <div class="place-head">
          <div class="place-icon" :style="{ background: selectedMarker.color || '#d9b778' }">
            {{ markerIcon(selectedMarker) }}
          </div>
          <div>
            <div class="place-name">{{ selectedMarker.name }}</div>
            <el-tag size="small" effect="plain">{{ markerTypeLabel(selectedMarker.markerType) }}</el-tag>
          </div>
        </div>
        <p class="place-description">{{ selectedMarker.description || '这个地点还没有描述。' }}</p>
        <div class="place-coords">坐标：{{ (selectedMarker.x * 100).toFixed(1) }}% , {{ (selectedMarker.y * 100).toFixed(1) }}%</div>

        <div class="place-links">
          <div v-if="selectedMarker.codexId" class="place-link" @click="gotoCodex(selectedMarker)">
            <span>关联图鉴</span><b>{{ codexName(selectedMarker.codexId) }}</b>
          </div>
          <div v-if="selectedMarker.characterId" class="place-link" @click="gotoCharacter(selectedMarker)">
            <span>关联角色</span><b>{{ characterName(selectedMarker.characterId) }}</b>
          </div>
          <div v-if="selectedMarker.eventId" class="place-link" @click="gotoTimeline(selectedMarker)">
            <span>关联事件</span><b>{{ eventName(selectedMarker.eventId) }}</b>
          </div>
        </div>

        <div class="place-actions">
          <el-button type="primary" @click="openEditMarker(selectedMarker)">编辑地点</el-button>
          <el-button v-if="selectedMarker.targetMapNodeId" @click="enterMap(selectedMarker.targetMapNodeId)">
            进入子地图
          </el-button>
          <el-button @click="createRouteFromMarker(selectedMarker)">从此地出发</el-button>
          <el-button type="danger" plain @click="removeMarker(selectedMarker)">删除</el-button>
        </div>
      </div>
    </el-drawer>

    <el-dialog v-model="markerDialog" :title="editingMarkerId ? '编辑地点' : '新增地点'" width="620px" destroy-on-close>
      <el-form ref="markerFormRef" :model="markerForm" :rules="markerRules" label-position="top">
        <div class="form-row">
          <el-form-item label="地点名称" prop="name">
            <el-input v-model="markerForm.name" maxlength="80" />
          </el-form-item>
          <el-form-item label="地点类型">
            <el-select v-model="markerForm.markerType">
              <el-option v-for="item in markerTypeOptions" :key="item.value" :label="`${item.icon} ${item.label}`" :value="item.value" />
            </el-select>
          </el-form-item>
        </div>
        <div class="form-row">
          <el-form-item label="颜色">
            <el-color-picker v-model="markerForm.color" />
          </el-form-item>
          <el-form-item label="重要度">
            <el-select v-model="markerForm.importance">
              <el-option label="普通", :value="0" />
              <el-option label="重要", :value="1" />
              <el-option label="核心", :value="2" />
            </el-select>
          </el-form-item>
          <el-form-item label="显示标签">
            <el-switch v-model="markerForm.labelVisible" />
          </el-form-item>
        </div>
        <el-form-item label="描述">
          <el-input v-model="markerForm.description" type="textarea" :rows="3" maxlength="255" show-word-limit />
        </el-form-item>
        <div class="form-row">
          <el-form-item label="关联图鉴">
            <el-select v-model="markerForm.codexId" clearable filterable placeholder="不关联">
              <el-option v-for="item in codexList" :key="item.id" :label="item.title" :value="item.id" />
            </el-select>
          </el-form-item>
          <el-form-item label="关联角色">
            <el-select v-model="markerForm.characterId" clearable filterable placeholder="不关联">
              <el-option v-for="item in characters" :key="item.id" :label="item.name" :value="item.id" />
            </el-select>
          </el-form-item>
        </div>
        <div class="form-row">
          <el-form-item label="关联时间线事件">
            <el-select v-model="markerForm.eventId" clearable filterable placeholder="不关联">
              <el-option v-for="item in timeline" :key="item.id" :label="item.title" :value="item.id" />
            </el-select>
          </el-form-item>
          <el-form-item label="进入子地图">
            <el-select v-model="markerForm.targetMapNodeId" clearable placeholder="不关联">
              <el-option
                v-for="item in childMapOptions"
                :key="item.id"
                :label="item.name"
                :value="item.id"
              />
            </el-select>
          </el-form-item>
        </div>
        <div class="form-row">
          <el-form-item label="坐标">
            <span class="coord">{{ (markerForm.x * 100).toFixed(1) }}% , {{ (markerForm.y * 100).toFixed(1) }}%</span>
          </el-form-item>
        </div>
      </el-form>
      <template #footer>
        <el-button @click="markerDialog = false">取消</el-button>
        <el-button type="primary" :loading="savingMarker" @click="submitMarker">
          {{ editingMarkerId ? '保存' : '创建' }}
        </el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="shapeDialog" :title="editingShapeId ? '编辑区域' : '新增区域'" width="460px">
      <el-form label-position="top">
        <el-form-item label="区域名称">
          <el-input v-model="shapeForm.label" maxlength="80" />
        </el-form-item>
        <div class="form-row">
          <el-form-item label="描边颜色">
            <el-color-picker v-model="shapeForm.color" />
          </el-form-item>
          <el-form-item label="填充透明度">
            <el-slider v-model="shapeForm.opacity" :min="0" :max="0.8" :step="0.05" />
          </el-form-item>
        </div>
        <div class="coord">{{ shapeForm.points?.length || 0 }} 个顶点</div>
      </el-form>
      <template #footer>
        <el-button v-if="editingShapeId" type="danger" plain @click="removeShape">删除</el-button>
        <el-button @click="shapeDialog = false">取消</el-button>
        <el-button type="primary" :loading="savingShape" @click="submitShape">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="routeDialog" :title="editingRouteId ? '编辑路线' : '新增路线'" width="460px">
      <el-form label-position="top">
        <el-form-item label="路线名称">
          <el-input v-model="routeForm.label" maxlength="80" />
        </el-form-item>
        <el-form-item label="路线颜色">
          <el-color-picker v-model="routeForm.color" />
        </el-form-item>
        <div class="coord">{{ routeForm.points?.length || 0 }} 个节点</div>
      </el-form>
      <template #footer>
        <el-button v-if="editingRouteId" type="danger" plain @click="removeRoute">删除</el-button>
        <el-button @click="routeDialog = false">取消</el-button>
        <el-button type="primary" :loading="savingRoute" @click="submitRoute">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="mapSettingsDialog" title="地图设置" width="480px">
      <el-form label-position="top">
        <el-form-item label="地图名称">
          <el-input v-model="settingsForm.name" maxlength="80" />
        </el-form-item>
        <el-form-item label="地图描述">
          <el-input v-model="settingsForm.description" type="textarea" :rows="3" maxlength="500" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="mapSettingsDialog = false">取消</el-button>
        <el-button type="primary" :loading="savingSettings" @click="saveMapSettings">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="childDialog" title="创建子地图" width="460px">
      <el-form label-position="top">
        <el-form-item label="子地图名称">
          <el-input v-model="childForm.name" maxlength="80" placeholder="例如：旧城区" />
        </el-form-item>
        <el-form-item label="层级">
          <el-select v-model="childForm.level">
            <el-option label="区域" value="REGION" />
            <el-option label="城市" value="CITY" />
            <el-option label="建筑" value="BUILDING" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="childDialog = false">取消</el-button>
        <el-button type="primary" :loading="savingChild" @click="submitChild">创建</el-button>
      </template>
    </el-dialog>

    <el-drawer v-model="historyVisible" title="地图历史" size="420px">
      <div v-loading="historyLoading" class="history-body">
        <el-empty v-if="!historyLoading && historyRows.length === 0" description="还没有历史版本" />
        <div v-for="item in historyRows" :key="item.id" class="history-item">
          <div>
            <div class="history-title">
              版本 v{{ item.version }}
              <span class="history-badge">{{ item.markerCount }} 地点 · {{ item.shapeCount }} 区域 · {{ item.routeCount }} 路线</span>
            </div>
            <div class="history-meta">{{ item.createdByName }} · {{ formatTime(item.createTime) }}</div>
          </div>
          <el-button size="small" type="primary" plain @click="restoreHistory(item)">恢复</el-button>
        </div>
      </div>
    </el-drawer>
  </div>
</template>

<script setup>
import { computed, nextTick, onBeforeUnmount, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { toPng } from 'html-to-image'
import { getWorld } from '@/api/world'
import { deleteAsset, uploadAsset } from '@/api/asset'
import { listCodex } from '@/api/codex'
import { pageCharacters } from '@/api/character'
import { listTimeline } from '@/api/timeline'
import {
  addMapMarker,
  addMapRoute,
  addMapShape,
  createMapNode,
  deleteMapMarker,
  deleteMapRoute,
  deleteMapShape,
  getMapHistory,
  getMapNode,
  getWorldMap,
  listMapNodes,
  restoreMapHistory,
  updateMapMarker,
  updateMapNode,
  updateMapRoute,
  updateMapShape
} from '@/api/map'
import { useAuthStore } from '@/stores/auth'

const props = defineProps({
  worldId: { type: Number, required: true },
  world: { type: Object, default: null }
})

const router = useRouter()
const auth = useAuthStore()
const mapShellRef = ref()
const viewportRef = ref()
const stageRef = ref()
const map = ref(null)
const mapNodes = ref([])
const mapJumpId = ref(null)
const currentWorld = ref(props.world)
const loading = ref(false)
const mapUploading = ref(false)
const exporting = ref(false)
const isFullscreen = ref(false)

const mode = ref('view')
const tool = ref('marker')
const search = ref('')
const activeTypes = ref([])
const showLabels = ref(true)
const showShapes = ref(true)
const showRoutes = ref(true)
const syncState = ref('loading')

const scale = ref(1)
const tx = ref(0)
const ty = ref(0)
const viewportSize = ref({ width: 1000, height: 600 })
const naturalSize = ref({ width: 0, height: 0 })

const markerDialog = ref(false)
const editingMarkerId = ref(null)
const editingMarkerVersion = ref(0)
const savingMarker = ref(false)
const markerFormRef = ref()
const markerForm = reactive({
  x: 0.5,
  y: 0.5,
  name: '',
  color: '#d9b778',
  icon: '',
  markerType: 'CITY',
  importance: 0,
  labelVisible: true,
  description: '',
  codexId: null,
  characterId: null,
  eventId: null,
  targetMapNodeId: null
})
const markerRules = {
  name: [{ required: true, message: '请输入地点名称', trigger: 'blur' }]
}

const drawerVisible = ref(false)
const selectedMarker = ref(null)

const shapeDialog = ref(false)
const editingShapeId = ref(null)
const editingShapeVersion = ref(0)
const savingShape = ref(false)
const shapeForm = reactive({ label: '', color: '#4fd1e8', opacity: 0.22, points: [] })
const draftShape = ref([])

const routeDialog = ref(false)
const editingRouteId = ref(null)
const editingRouteVersion = ref(0)
const savingRoute = ref(false)
const routeForm = reactive({ label: '', color: '#d9b778', points: [], sourceMarkerId: null, targetMarkerId: null })
const draftRoute = ref([])

const historyVisible = ref(false)
const historyLoading = ref(false)
const historyRows = ref([])
const mapSettingsDialog = ref(false)
const settingsForm = reactive({ name: '', description: '' })
const savingSettings = ref(false)
const childDialog = ref(false)
const savingChild = ref(false)
const childForm = reactive({ name: '', level: 'REGION' })

const codexList = ref([])
const characters = ref([])
const timeline = ref([])
const draggingMarkerId = ref(null)
let suppressClickUntil = 0
let panState = null
let markerDragState = null
let resizeObserver
let socket
let reconnectTimer
let closedByUser = false

const markerTypeOptions = [
  { value: 'CITY', label: '城市', icon: '▣', color: '#d9b778' },
  { value: 'PORT', label: '港口', icon: '⚓', color: '#4fd1e8' },
  { value: 'RUINS', label: '遗迹', icon: '◈', color: '#8b6cf6' },
  { value: 'FACTION', label: '势力', icon: '⚔', color: '#5eead4' },
  { value: 'DANGER', label: '危险区', icon: '⚠', color: '#f472b6' },
  { value: 'CUSTOM', label: '自定义', icon: '•', color: '#d9b778' }
]

const markerTypeMap = Object.fromEntries(markerTypeOptions.map((item) => [item.value, item]))
const codexMap = computed(() => new Map(codexList.value.map((item) => [item.id, item])))
const characterMap = computed(() => new Map(characters.value.map((item) => [item.id, item])))
const timelineMap = computed(() => new Map(timeline.value.map((item) => [item.id, item])))
const mapNodeMap = computed(() => new Map(mapNodes.value.map((item) => [item.id, item])))

const syncLabel = computed(() => (syncState.value === 'synced' ? '已同步' : syncState.value === 'offline' ? '离线' : '同步中'))
const stageW = computed(() => Number(map.value?.imageWidth) || naturalSize.value.width || 1000)
const stageH = computed(() => Number(map.value?.imageHeight) || naturalSize.value.height || 600)
const stageStyle = computed(() => ({
  width: `${stageW.value}px`,
  height: `${stageH.value}px`,
  transform: `translate(${tx.value}px, ${ty.value}px) scale(${scale.value})`
}))
const draftShapePoints = computed(() =>
  draftShape.value.map((point) => `${point.x * stageW.value},${point.y * stageH.value}`).join(' ')
)
const draftRoutePoints = computed(() =>
  draftRoute.value.map((point) => `${point.x * stageW.value},${point.y * stageH.value}`).join(' ')
)
const minimapViewportStyle = computed(() => {
  const w = viewportSize.value.width
  const h = viewportSize.value.height
  const mapW = stageW.value * scale.value
  const mapH = stageH.value * scale.value
  if (!mapW || !mapH) return {}
  const left = Math.max(0, (-tx.value / mapW) * 100)
  const top = Math.max(0, (-ty.value / mapH) * 100)
  const width = Math.min(100, (w / mapW) * 100)
  const height = Math.min(100, (h / mapH) * 100)
  return { left: `${left}%`, top: `${top}%`, width: `${width}%`, height: `${height}%` }
})

const breadcrumb = computed(() => {
  if (!map.value) return []
  const result = []
  let current = mapNodeMap.value.get(map.value.id) || map.value
  const guard = new Set()
  while (current && !guard.has(current.id)) {
    guard.add(current.id)
    result.unshift(current)
    current = current.parentId ? mapNodeMap.value.get(current.parentId) : null
  }
  return result
})

const visibleMarkers = computed(() => {
  const list = map.value?.markers || []
  if (!activeTypes.value.length) return list
  return list.filter((marker) => activeTypes.value.includes(marker.markerType || 'CUSTOM'))
})

const childMapOptions = computed(() =>
  mapNodes.value.filter((item) => item.id !== map.value?.id && item.level !== 'WORLD')
)

function markerIcon(marker) {
  return marker.icon || markerTypeMap[marker.markerType]?.icon || '•'
}

function markerTypeLabel(type) {
  return markerTypeMap[type]?.label || '地点'
}

function codexName(id) {
  return codexMap.value.get(id)?.title || `图鉴 #${id}`
}

function characterName(id) {
  return characterMap.value.get(id)?.name || `角色 #${id}`
}

function eventName(id) {
  return timelineMap.value.get(id)?.title || `事件 #${id}`
}

function markerWrapperStyle(marker) {
  return {
    left: `${marker.x * 100}%`,
    top: `${marker.y * 100}%`
  }
}

function markerPinStyle(marker) {
  return {
    background: marker.color || markerTypeMap[marker.markerType]?.color || '#d9b778',
    transform: `translate(-50%, -100%) scale(${1 / Math.max(scale.value, 0.25)})`
  }
}

function markerLabelStyle(marker) {
  return {
    transform: `translate(-50%, 0) scale(${1 / Math.max(scale.value, 0.25)})`
  }
}

function shapePoints(shape) {
  return (shape.points || [])
    .map((point) => `${point.x * stageW.value},${point.y * stageH.value}`)
    .join(' ')
}

function routePoints(route) {
  return (route.points || [])
    .map((point) => `${point.x * stageW.value},${point.y * stageH.value}`)
    .join(' ')
}

function shapeLabelPosition(shape) {
  const points = shape.points || []
  if (!points.length) return { x: 0, y: 0 }
  const minX = Math.min(...points.map((point) => point.x))
  const maxX = Math.max(...points.map((point) => point.x))
  const minY = Math.min(...points.map((point) => point.y))
  return {
    x: ((minX + maxX) / 2) * stageW.value,
    y: Math.max(0.02, minY + 0.035) * stageH.value
  }
}

function routeLabelPosition(route) {
  const points = route.points || []
  if (!points.length) return { x: 0, y: 0 }
  const point = points[Math.floor(points.length / 2)]
  return { x: point.x * stageW.value, y: Math.max(0.02, point.y - 0.03) * stageH.value }
}

function shapeStyle(shape) {
  const style = shape.style || {}
  return {
    fill: style.fill || style.stroke || '#4fd1e8',
    fillOpacity: style.fillOpacity ?? 0.22,
    stroke: style.stroke || '#4fd1e8',
    strokeWidth: style.strokeWidth || 2,
    cursor: mode.value === 'edit' ? 'pointer' : 'default'
  }
}

function routeStyle(route) {
  const style = route.style || {}
  return {
    fill: 'none',
    stroke: style.stroke || route.color || '#d9b778',
    strokeWidth: style.strokeWidth || 2,
    strokeDasharray: style.dashed ? '8 6' : undefined,
    cursor: mode.value === 'edit' ? 'pointer' : 'default'
  }
}

function isMarkerDimmed(marker) {
  const query = search.value.trim().toLowerCase()
  if (!query) return false
  const codex = marker.codexId ? codexName(marker.codexId) : ''
  return ![marker.name, marker.description, markerTypeLabel(marker.markerType), codex]
    .join(' ')
    .toLowerCase()
    .includes(query)
}

function onSearch() {
  const first = visibleMarkers.value.find((marker) => !isMarkerDimmed(marker))
  if (first) focusMarker(first)
}

function focusMarker(marker) {
  const viewport = viewportRef.value
  if (!viewport) return
  const nextScale = Math.max(scale.value, 0.8)
  scale.value = nextScale
  tx.value = viewport.clientWidth / 2 - marker.x * stageW.value * nextScale
  ty.value = viewport.clientHeight / 2 - marker.y * stageH.value * nextScale
}

function applyMarkerFilter() {
  if (!visibleMarkers.value.length) return
}

function toggleLayer(command) {
  if (command === 'labels') showLabels.value = !showLabels.value
  else if (command === 'shapes') showShapes.value = !showShapes.value
  else if (command === 'routes') showRoutes.value = !showRoutes.value
}

function onModeChange() {
  draftShape.value = []
  draftRoute.value = []
  tool.value = 'marker'
}

function startShapeTool() {
  tool.value = 'shape'
  draftShape.value = []
  ElMessage.info('点击地图添加区域顶点，双击结束')
}

function startRouteTool() {
  tool.value = 'route'
  draftRoute.value = []
  ElMessage.info('依次点击两个地点创建路线')
}

async function loadWorldIfNeeded() {
  if (!currentWorld.value) {
    currentWorld.value = await getWorld(props.worldId)
  }
}

async function loadLookups() {
  const [codex, characterPage, events] = await Promise.all([
    listCodex(props.worldId, ''),
    pageCharacters(props.worldId, { current: 1, size: 100 }),
    listTimeline(props.worldId)
  ])
  codexList.value = codex
  characters.value = characterPage.records
  timeline.value = events
}

async function loadMapNodes() {
  mapNodes.value = await listMapNodes(props.worldId)
}

async function loadMap(nodeId = null) {
  loading.value = true
  try {
    const data = nodeId ? await getMapNode(nodeId) : await getWorldMap(props.worldId)
    map.value = data
    mapJumpId.value = data.id
    naturalSize.value = {
      width: data.imageWidth || 0,
      height: data.imageHeight || 0
    }
    selectedMarker.value = null
    drawerVisible.value = false
    syncState.value = 'synced'
    await nextTick()
    fitMap()
    if (nodeId) {
      await loadMapNodes()
    }
  } finally {
    loading.value = false
  }
}

async function enterMap(nodeId) {
  if (!nodeId || nodeId === map.value?.id) return
  await loadMap(nodeId)
}
function fitMap() {
  const viewport = viewportRef.value
  if (!viewport || !map.value?.imageUrl) return
  const width = viewport.clientWidth
  const height = viewport.clientHeight
  viewportSize.value = { width, height }
  const nextScale = Math.min(width / stageW.value, height / stageH.value) * 0.94
  scale.value = Math.max(0.1, Math.min(nextScale, 4))
  tx.value = (width - stageW.value * scale.value) / 2
  ty.value = (height - stageH.value * scale.value) / 2
}

function zoomBy(factor) {
  const viewport = viewportRef.value
  if (!viewport) return
  const centerX = viewport.clientWidth / 2
  const centerY = viewport.clientHeight / 2
  zoomAt(centerX, centerY, factor)
}

function zoomAt(px, py, factor) {
  const next = Math.max(0.15, Math.min(4, scale.value * factor))
  const mapX = (px - tx.value) / scale.value
  const mapY = (py - ty.value) / scale.value
  tx.value = px - mapX * next
  ty.value = py - mapY * next
  scale.value = next
}

function onWheel(event) {
  if (!map.value?.imageUrl) return
  const rect = viewportRef.value.getBoundingClientRect()
  zoomAt(event.clientX - rect.left, event.clientY - rect.top, event.deltaY < 0 ? 1.12 : 0.89)
}

function onViewportPointerDown(event) {
  if (event.button !== 0 || event.target.closest('.map-marker') || event.target.closest('.map-shape') || event.target.closest('.map-route')) return
  panState = {
    pointerId: event.pointerId,
    startX: event.clientX,
    startY: event.clientY,
    startTx: tx.value,
    startTy: ty.value,
    moved: false
  }
  viewportRef.value.setPointerCapture?.(event.pointerId)
}

function onViewportPointerMove(event) {
  if (!panState) return
  const dx = event.clientX - panState.startX
  const dy = event.clientY - panState.startY
  if (Math.abs(dx) + Math.abs(dy) > 4) panState.moved = true
  tx.value = panState.startTx + dx
  ty.value = panState.startTy + dy
}

function onViewportPointerUp(event) {
  if (!panState) return
  const moved = panState.moved
  panState = null
  if (moved) suppressClickUntil = Date.now() + 250
  viewportRef.value.releasePointerCapture?.(event.pointerId)
}

function onViewportClick(event) {
  if (Date.now() < suppressClickUntil) return
  if (mode.value !== 'edit') return
  if (event.target.closest('.map-marker') || event.target.closest('.map-shape') || event.target.closest('.map-route')) return
  const point = eventToMapPoint(event)
  if (!point) return
  if (tool.value === 'marker') {
    openAddMarker(point.x, point.y)
  } else if (tool.value === 'shape') {
    draftShape.value.push(point)
  }
}

function onViewportDoubleClick(event) {
  if (mode.value === 'edit' && tool.value === 'shape' && draftShape.value.length >= 3) {
    shapeForm.points = [...draftShape.value]
    shapeForm.label = ''
    shapeForm.color = '#4fd1e8'
    shapeForm.opacity = 0.22
    editingShapeId.value = null
    editingShapeVersion.value = 0
    shapeDialog.value = true
    draftShape.value = []
    return
  }
  if (event.target.closest('.map-marker') || event.target.closest('.map-shape')) return
  const rect = viewportRef.value.getBoundingClientRect()
  zoomAt(event.clientX - rect.left, event.clientY - rect.top, 1.35)
}

function eventToMapPoint(event) {
  if (!stageRef.value) return null
  const rect = stageRef.value.getBoundingClientRect()
  return {
    x: Math.max(0, Math.min(1, (event.clientX - rect.left) / rect.width)),
    y: Math.max(0, Math.min(1, (event.clientY - rect.top) / rect.height))
  }
}

function onImageLoad(event) {
  naturalSize.value = {
    width: event.target.naturalWidth || 0,
    height: event.target.naturalHeight || 0
  }
  nextTick(fitMap)
}

function onMarkerClick(marker) {
  if (Date.now() < suppressClickUntil) return
  if (mode.value === 'edit' && tool.value === 'route') {
    if (!draftRoute.value.length) {
      draftRoute.value.push({ x: marker.x, y: marker.y, markerId: marker.id, marker })
      ElMessage.info('再点击一个地点完成路线')
    } else {
      const first = draftRoute.value[0]
      if (first.markerId === marker.id) return
      routeForm.points = [
        { x: first.x, y: first.y },
        { x: (first.x + marker.x) / 2, y: Math.min(0.98, (first.y + marker.y) / 2 - 0.04) },
        { x: marker.x, y: marker.y }
      ]
      routeForm.label = ''
      routeForm.color = '#d9b778'
      routeForm.sourceMarkerId = first.markerId
      routeForm.targetMarkerId = marker.id
      editingRouteId.value = null
      editingRouteVersion.value = 0
      draftRoute.value = []
      routeDialog.value = true
    }
    return
  }
  selectedMarker.value = marker
  drawerVisible.value = true
}

function onMarkerPointerDown(event, marker) {
  if (mode.value !== 'edit' || tool.value !== 'marker' || event.button !== 0) return
  event.preventDefault()
  event.stopPropagation()
  markerDragState = {
    marker,
    startX: event.clientX,
    startY: event.clientY,
    startMapX: marker.x,
    startMapY: marker.y,
    moved: false
  }
  draggingMarkerId.value = marker.id
  window.addEventListener('pointermove', onMarkerDragMove)
  window.addEventListener('pointerup', onMarkerDragEnd, { once: true })
}

function onMarkerDragMove(event) {
  if (!markerDragState) return
  const stage = stageRef.value
  if (!stage) return
  const rect = stage.getBoundingClientRect()
  const dx = event.clientX - markerDragState.startX
  const dy = event.clientY - markerDragState.startY
  if (Math.abs(dx) + Math.abs(dy) > 3) markerDragState.moved = true
  markerDragState.marker.x = Math.max(0, Math.min(1, markerDragState.startMapX + dx / rect.width))
  markerDragState.marker.y = Math.max(0, Math.min(1, markerDragState.startMapY + dy / rect.height))
}

async function onMarkerDragEnd() {
  window.removeEventListener('pointermove', onMarkerDragMove)
  const state = markerDragState
  markerDragState = null
  draggingMarkerId.value = null
  if (!state) return
  suppressClickUntil = Date.now() + 300
  if (state.moved) {
    await saveMarkerPosition(state.marker)
  }
}

async function saveMarkerPosition(marker) {
  try {
    const data = await updateMapMarker(marker.id, markerPayload(marker, marker.version))
    Object.assign(marker, data)
    ElMessage.success('地点位置已保存')
    syncState.value = 'synced'
  } catch (error) {
    if (error?.response?.status === 409) {
      ElMessage.warning('地点已被其他成员修改，正在刷新')
      await loadMap(map.value.id)
      return
    }
    ElMessage.error('保存地点位置失败')
    await loadMap(map.value.id)
  }
}

function markerPayload(marker, version) {
  return {
    x: marker.x,
    y: marker.y,
    name: marker.name,
    color: marker.color,
    icon: marker.icon,
    markerType: marker.markerType,
    importance: marker.importance,
    labelVisible: marker.labelVisible !== false,
    description: marker.description,
    codexId: marker.codexId,
    characterId: marker.characterId,
    eventId: marker.eventId,
    targetMapNodeId: marker.targetMapNodeId,
    version
  }
}

function openAddMarker(x, y) {
  editingMarkerId.value = null
  editingMarkerVersion.value = 0
  Object.assign(markerForm, {
    x,
    y,
    name: '',
    color: '#d9b778',
    icon: '',
    markerType: 'CITY',
    importance: 0,
    labelVisible: true,
    description: '',
    codexId: null,
    characterId: null,
    eventId: null,
    targetMapNodeId: null
  })
  markerDialog.value = true
}

function openEditMarker(marker) {
  editingMarkerId.value = marker.id
  editingMarkerVersion.value = marker.version
  Object.assign(markerForm, {
    x: marker.x,
    y: marker.y,
    name: marker.name,
    color: marker.color || '#d9b778',
    icon: marker.icon || '',
    markerType: marker.markerType || 'CITY',
    importance: marker.importance || 0,
    labelVisible: marker.labelVisible !== false,
    description: marker.description || '',
    codexId: marker.codexId || null,
    characterId: marker.characterId || null,
    eventId: marker.eventId || null,
    targetMapNodeId: marker.targetMapNodeId || null
  })
  drawerVisible.value = false
  markerDialog.value = true
}

async function submitMarker() {
  try {
    await markerFormRef.value.validate()
  } catch {
    return
  }
  savingMarker.value = true
  try {
    if (editingMarkerId.value) {
      await updateMapMarker(editingMarkerId.value, {
        ...markerForm,
        version: editingMarkerVersion.value
      })
      ElMessage.success('地点已保存')
    } else {
      await addMapMarker(map.value.id, markerForm)
      ElMessage.success('地点已创建')
    }
    markerDialog.value = false
    await loadMap(map.value.id)
  } catch (error) {
    if (error?.response?.status === 409) {
      ElMessage.warning('地点已被其他成员修改，正在刷新')
      await loadMap(map.value.id)
    } else {
      ElMessage.error('保存地点失败')
    }
  } finally {
    savingMarker.value = false
  }
}

async function removeMarker(marker) {
  try {
    await ElMessageBox.confirm(`删除地点「${marker.name}」？`, '删除地点', { type: 'warning' })
  } catch {
    return
  }
  await deleteMapMarker(marker.id)
  drawerVisible.value = false
  ElMessage.success('地点已删除')
  await loadMap(map.value.id)
}

async function submitShape() {
  if (!shapeForm.points || shapeForm.points.length < 3) {
    ElMessage.warning('区域至少需要 3 个顶点')
    return
  }
  savingShape.value = true
  try {
    const payload = {
      shapeType: 'POLYGON',
      points: shapeForm.points,
      label: shapeForm.label,
      style: {
        stroke: shapeForm.color,
        fill: shapeForm.color,
        fillOpacity: shapeForm.opacity,
        strokeWidth: 2
      },
      version: editingShapeVersion.value
    }
    if (editingShapeId.value) {
      await updateMapShape(editingShapeId.value, payload)
      ElMessage.success('区域已保存')
    } else {
      await addMapShape(map.value.id, payload)
      ElMessage.success('区域已创建')
    }
    shapeDialog.value = false
    await loadMap(map.value.id)
  } catch {
    ElMessage.error('保存区域失败')
  } finally {
    savingShape.value = false
  }
}

function onShapeClick(shape) {
  if (mode.value !== 'edit') return
  editingShapeId.value = shape.id
  editingShapeVersion.value = shape.version
  shapeForm.label = shape.label || ''
  shapeForm.color = shape.style?.stroke || '#4fd1e8'
  shapeForm.opacity = shape.style?.fillOpacity ?? 0.22
  shapeForm.points = shape.points || []
  shapeDialog.value = true
}

async function removeShape() {
  if (!editingShapeId.value) return
  await deleteMapShape(editingShapeId.value)
  shapeDialog.value = false
  ElMessage.success('区域已删除')
  await loadMap(map.value.id)
}

function createRouteFromMarker(marker) {
  drawerVisible.value = false
  mode.value = 'edit'
  tool.value = 'route'
  draftRoute.value = [{ x: marker.x, y: marker.y, markerId: marker.id, marker }]
  ElMessage.info('再点击一个地点完成路线')
}

function onRouteClick(route) {
  if (mode.value !== 'edit') return
  editingRouteId.value = route.id
  editingRouteVersion.value = route.version
  routeForm.label = route.label || ''
  routeForm.color = route.style?.stroke || '#d9b778'
  routeForm.points = route.points || []
  routeForm.sourceMarkerId = route.sourceMarkerId
  routeForm.targetMarkerId = route.targetMarkerId
  routeDialog.value = true
}

async function submitRoute() {
  savingRoute.value = true
  try {
    const payload = {
      sourceMarkerId: routeForm.sourceMarkerId,
      targetMarkerId: routeForm.targetMarkerId,
      points: routeForm.points,
      label: routeForm.label,
      style: { stroke: routeForm.color, strokeWidth: 2 },
      version: editingRouteVersion.value
    }
    if (editingRouteId.value) {
      await updateMapRoute(editingRouteId.value, payload)
      ElMessage.success('路线已保存')
    } else {
      await addMapRoute(map.value.id, payload)
      ElMessage.success('路线已创建')
    }
    routeDialog.value = false
    await loadMap(map.value.id)
  } catch {
    ElMessage.error('保存路线失败')
  } finally {
    savingRoute.value = false
  }
}

async function removeRoute() {
  if (!editingRouteId.value) return
  await deleteMapRoute(editingRouteId.value)
  routeDialog.value = false
  ElMessage.success('路线已删除')
  await loadMap(map.value.id)
}

async function uploadMap({ file }) {
  if (!currentWorld.value?.workspaceId) return
  mapUploading.value = true
  let uploaded = null
  try {
    const dimensions = await readImageSize(file)
    uploaded = await uploadAsset(file, currentWorld.value.workspaceId, 'MAP')
    const updated = await updateMapNode(map.value.id, {
      name: map.value.name,
      description: map.value.description,
      imageUrl: uploaded.url,
      imageWidth: dimensions.width,
      imageHeight: dimensions.height,
      minZoom: map.value.minZoom,
      maxZoom: map.value.maxZoom,
      settings: map.value.settings,
      version: map.value.version
    })
    map.value = updated
    await loadMapNodes()
    ElMessage.success('地图底图已更新')
    await nextTick()
    fitMap()
  } catch {
    if (uploaded?.id) {
      deleteAsset(uploaded.id).catch(() => {})
    }
    ElMessage.error('上传地图失败')
  } finally {
    mapUploading.value = false
  }
}

function readImageSize(file) {
  return new Promise((resolve, reject) => {
    const url = URL.createObjectURL(file)
    const image = new Image()
    image.onload = () => {
      URL.revokeObjectURL(url)
      resolve({ width: image.naturalWidth, height: image.naturalHeight })
    }
    image.onerror = () => {
      URL.revokeObjectURL(url)
      reject(new Error('image load failed'))
    }
    image.src = url
  })
}

function openMapSettings() {
  settingsForm.name = map.value?.name || ''
  settingsForm.description = map.value?.description || ''
  mapSettingsDialog.value = true
}

async function saveMapSettings() {
  savingSettings.value = true
  try {
    const updated = await updateMapNode(map.value.id, {
      name: settingsForm.name,
      description: settingsForm.description,
      imageUrl: map.value.imageUrl,
      imageWidth: map.value.imageWidth,
      imageHeight: map.value.imageHeight,
      minZoom: map.value.minZoom,
      maxZoom: map.value.maxZoom,
      settings: map.value.settings,
      version: map.value.version
    })
    map.value = updated
    mapSettingsDialog.value = false
    await loadMapNodes()
    ElMessage.success('地图设置已保存')
  } catch {
    ElMessage.error('保存地图设置失败')
  } finally {
    savingSettings.value = false
  }
}

function openChildDialog() {
  childForm.name = ''
  childForm.level = 'REGION'
  childDialog.value = true
}

async function submitChild() {
  if (!childForm.name.trim()) {
    ElMessage.warning('请输入子地图名称')
    return
  }
  savingChild.value = true
  try {
    await createMapNode(props.worldId, {
      name: childForm.name,
      parentId: map.value.id,
      level: childForm.level
    })
    childDialog.value = false
    await loadMapNodes()
    ElMessage.success('子地图已创建')
  } catch {
    ElMessage.error('创建子地图失败')
  } finally {
    savingChild.value = false
  }
}

async function openHistory() {
  if (!map.value) return
  historyVisible.value = true
  historyLoading.value = true
  try {
    historyRows.value = await getMapHistory(map.value.id)
  } finally {
    historyLoading.value = false
  }
}

async function restoreHistory(item) {
  try {
    map.value = await restoreMapHistory(map.value.id, item.id)
    historyVisible.value = false
    ElMessage.success('地图已恢复到历史版本')
    await nextTick()
    fitMap()
  } catch {
    ElMessage.error('恢复地图历史失败')
  }
}

async function exportMap() {
  if (!viewportRef.value) return
  exporting.value = true
  try {
    const dataUrl = await toPng(viewportRef.value, {
      backgroundColor: '#05040c',
      pixelRatio: 2,
      filter: (node) => !(node instanceof HTMLElement && node.classList?.contains('no-export'))
    })
    const link = document.createElement('a')
    link.download = `地图-${map.value?.name || props.worldId}.png`
    link.href = dataUrl
    link.click()
    ElMessage.success('地图已导出')
  } catch {
    ElMessage.error('导出地图失败')
  } finally {
    exporting.value = false
  }
}

async function toggleFullscreen() {
  try {
    if (document.fullscreenElement) {
      await document.exitFullscreen()
    } else {
      await mapShellRef.value?.requestFullscreen()
    }
  } catch {
    ElMessage.warning('当前浏览器不支持全屏')
  }
}

function onFullscreenChange() {
  isFullscreen.value = Boolean(document.fullscreenElement)
  nextTick(fitMap)
}

function gotoCodex(marker) {
  if (marker.codexId) {
    router.push({ path: `/worlds/${props.worldId}/codex`, query: { tab: 'codex' } })
  }
}

function gotoCharacter(marker) {
  if (marker.characterId) {
    router.push(`/worlds/${props.worldId}`)
  }
}

function gotoTimeline(marker) {
  if (marker.eventId) {
    router.push(`/worlds/${props.worldId}/timeline`)
  }
}

function formatTime(value) {
  return value ? String(value).replace('T', ' ').slice(0, 16) : '-'
}

function onResize() {
  if (!viewportRef.value) return
  viewportSize.value = {
    width: viewportRef.value.clientWidth,
    height: viewportRef.value.clientHeight
  }
}

function connectRealtime() {
  if (closedByUser) return
  const token = localStorage.getItem('ocreate_user_token')
  if (!token) return
  try {
    socket = new WebSocket(
      `${location.protocol === 'https:' ? 'wss:' : 'ws:'}//${location.host}/ws/map?worldId=${encodeURIComponent(
        props.worldId
      )}&token=${encodeURIComponent(token)}`
    )
  } catch {
    return
  }
  socket.onopen = () => {
    if (syncState.value === 'offline') syncState.value = 'synced'
  }
  socket.onmessage = async (event) => {
    try {
      const message = JSON.parse(event.data)
      if (message.type !== 'map-changed') return
      if (Number(message.mapNodeId) !== Number(map.value?.id)) return
      if (message.updatedBy && Number(message.updatedBy) === Number(auth.user?.id)) return
      await loadMap(map.value.id)
      ElMessage.info('其他成员更新了地图')
    } catch {
      // ignore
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
  document.addEventListener('fullscreenchange', onFullscreenChange)
  await loadWorldIfNeeded()
  await Promise.all([loadLookups(), loadMapNodes()])
  await loadMap()
  connectRealtime()
  if (viewportRef.value) {
    resizeObserver = new ResizeObserver(onResize)
    resizeObserver.observe(viewportRef.value)
    onResize()
  }
})

onBeforeUnmount(() => {
  closedByUser = true
  closeRealtime()
  if (resizeObserver) resizeObserver.disconnect()
  document.removeEventListener('fullscreenchange', onFullscreenChange)
  window.removeEventListener('pointermove', onMarkerDragMove)
})
</script>

<style scoped>
.world-map {
  position: relative;
  color: var(--tx-1);
}

.map-toolbar {
  position: relative;
  top: auto;
  left: auto;
  right: auto;
  z-index: 6;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
  padding: 12px;
  border: 1px solid var(--line);
  border-bottom: 0;
  border-radius: var(--r-xl) var(--r-xl) 0 0;
  background: var(--bg-panel);
  backdrop-filter: blur(14px);
  -webkit-backdrop-filter: blur(14px);
}

.toolbar-left,
.toolbar-right {
  display: flex;
  align-items: center;
  gap: 6px;
  flex-wrap: wrap;
}

.map-search {
  width: 150px;
}

.map-jump {
  width: 130px;
}

.type-filter {
  width: 140px;
}

.map-meta {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
  padding: 8px 14px;
  border: 1px solid var(--line);
  border-top: 0;
  background: rgba(10, 8, 26, 0.72);
  color: var(--tx-3);
  font-family: var(--mono);
  font-size: 10px;
  letter-spacing: 0.04em;
}

.map-meta :deep(.el-breadcrumb__inner a) {
  color: var(--gold-2);
  font-weight: 500;
}

.map-meta-right {
  display: flex;
  align-items: center;
  gap: 10px;
  color: var(--tx-3);
}

.zoom-label {
  color: var(--gold-2);
  font-weight: 700;
}

.map-status {
  color: var(--mint);
}

.map-status.syncing {
  color: var(--amber);
}

.map-status.offline {
  color: var(--rose);
}

.map-stage-wrap {
  position: relative;
  height: 620px;
  min-height: 0;
  border-top: 0;
  border-radius: 0 0 var(--r-xl) var(--r-xl);
  overflow: hidden;
}

.map-viewport {
  position: relative;
  width: 100%;
  height: 100%;
  overflow: hidden;
  cursor: grab;
  touch-action: none;
  background: transparent;
}

.map-viewport:active {
  cursor: grabbing;
}

.map-stage {
  position: absolute;
  left: 0;
  top: 0;
  transform-origin: 0 0;
  box-shadow: 0 12px 40px rgba(0, 0, 0, 0.55);
  user-select: none;
}

.map-stage > img {
  display: block;
  width: 100%;
  height: 100%;
  background: var(--bg-raised);
  object-fit: fill;
  user-select: none;
  pointer-events: none;
}

.map-empty {
  display: grid;
  place-items: center;
  width: 100%;
  height: 100%;
  min-width: 520px;
  min-height: 360px;
  background: transparent;
  color: var(--tx-3);
}

.map-vector-layer {
  position: absolute;
  inset: 0;
  width: 100%;
  height: 100%;
  overflow: visible;
  pointer-events: none;
}

.map-shape,
.map-route {
  vector-effect: non-scaling-stroke;
  pointer-events: none;
}

.map-shape.is-editable,
.map-route.is-editable {
  pointer-events: auto;
}

.map-shape:hover {
  filter: brightness(1.12);
}

.draft-shape,
.draft-route {
  fill: none;
  stroke: var(--cyan);
  stroke-width: 2;
  stroke-dasharray: 6 5;
  pointer-events: none;
}

.map-shape-label,
.map-route-label {
  font-size: 20px;
  font-weight: 700;
  text-anchor: middle;
  paint-order: stroke;
  stroke: var(--bg-void);
  stroke-width: 5px;
  pointer-events: none;
  user-select: none;
}

.map-route-label {
  font-size: 17px;
}

.marker-layer {
  position: absolute;
  inset: 0;
  pointer-events: none;
}

.map-marker {
  position: absolute;
  width: 0;
  height: 0;
  pointer-events: auto;
  transition: opacity 0.18s ease;
}

.map-marker.is-dimmed {
  opacity: 0.15;
}

.map-marker.is-dragging {
  z-index: 20;
}

.marker-pin {
  position: absolute;
  left: 0;
  top: 0;
  display: grid;
  place-items: center;
  width: 30px;
  height: 30px;
  border: 2px solid var(--bg-void);
  border-radius: 50% 50% 50% 4px;
  box-shadow: 0 0 0 1px var(--gold-line), 0 5px 15px rgba(0, 0, 0, 0.45);
  color: var(--bg-void);
  font-size: 13px;
  font-weight: 700;
  transform-origin: bottom center;
  cursor: pointer;
  transition: box-shadow 0.2s ease;
}

.map-marker.is-selected .marker-pin {
  box-shadow:
    0 0 0 4px rgba(217, 183, 120, 0.28),
    0 8px 22px rgba(0, 0, 0, 0.55);
}

.map-marker.is-important .marker-pin {
  animation: marker-pulse 2.4s ease-in-out infinite;
}

@keyframes marker-pulse {
  0%, 100% { box-shadow: 0 0 0 0 rgba(217, 183, 120, 0.26), 0 5px 15px rgba(0, 0, 0, 0.45); }
  50% { box-shadow: 0 0 0 8px rgba(217, 183, 120, 0), 0 5px 15px rgba(0, 0, 0, 0.45); }
}

.marker-icon {
  font-size: 12px;
  line-height: 1;
}

.marker-label {
  position: absolute;
  left: 0;
  top: 4px;
  padding: 3px 8px;
  border: 1px solid var(--gold-line);
  border-radius: 999px;
  color: var(--tx-1);
  background: rgba(10, 8, 26, 0.86);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.45);
  backdrop-filter: blur(8px);
  -webkit-backdrop-filter: blur(8px);
  font-family: var(--mono);
  font-size: 10px;
  font-weight: 500;
  white-space: nowrap;
  transform-origin: top center;
  pointer-events: none;
}

.map-zoom-controls {
  position: absolute;
  left: 16px;
  bottom: 16px;
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 6px 8px;
  border: 1px solid var(--line-2);
  border-radius: 10px;
  background: rgba(10, 8, 26, 0.82);
  box-shadow: 0 6px 18px rgba(0, 0, 0, 0.4);
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(10px);
  z-index: 5;
  color: var(--tx-2);
  font-family: var(--mono);
  font-size: 10px;
  cursor: default;
}

.map-zoom-controls:hover {
  border-color: var(--line-2);
  color: var(--tx-2);
}

.map-zoom-controls .el-button {
  padding: 4px 6px;
}

.map-legend {
  position: absolute;
  left: 16px;
  top: 16px;
  bottom: auto;
  display: flex;
  flex-direction: column;
  gap: 4px;
  padding: 10px 12px;
  border: 1px solid var(--line);
  border-radius: 12px;
  background: rgba(10, 8, 26, 0.82);
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(10px);
  z-index: 5;
  pointer-events: none;
}

.legend-item {
  display: flex;
  align-items: center;
  gap: 6px;
  color: var(--tx-2);
  font-size: 10px;
}

.legend-item i {
  display: inline-grid;
  place-items: center;
  width: 16px;
  height: 16px;
  border-radius: 50%;
  color: var(--bg-void);
  font-style: normal;
  font-size: 9px;
  font-weight: 700;
}

.map-minimap {
  position: absolute;
  right: 16px;
  bottom: 16px;
  width: 150px;
  height: 98px;
  padding: 4px;
  border: 1px solid var(--gold-line);
  border-radius: 10px;
  background: rgba(10, 8, 26, 0.8);
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.45);
  z-index: 5;
  overflow: hidden;
}

.map-minimap img {
  width: 100%;
  height: 100%;
  object-fit: fill;
  opacity: 0.82;
}

.minimap-viewport {
  position: absolute;
  border: 2px solid var(--gold);
  background: rgba(217, 183, 120, 0.12);
  pointer-events: none;
}

.draw-hint {
  position: absolute;
  left: 50%;
  bottom: 16px;
  padding: 7px 14px;
  border: 1px solid rgba(79, 209, 232, 0.35);
  border-radius: 999px;
  color: var(--cyan);
  background: rgba(10, 8, 26, 0.86);
  backdrop-filter: blur(8px);
  -webkit-backdrop-filter: blur(8px);
  font-size: 11px;
  transform: translateX(-50%);
  z-index: 6;
}

.map-bottom {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  padding: 10px 2px 0;
  color: var(--tx-3);
  font-size: 11px;
}

.map-description {
  max-width: 45%;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.place-head {
  display: flex;
  align-items: center;
  gap: 12px;
}

.place-icon {
  display: grid;
  place-items: center;
  width: 48px;
  height: 48px;
  border-radius: 14px;
  color: var(--bg-void);
  font-size: 20px;
  font-weight: 700;
}

.place-name {
  margin-bottom: 5px;
  color: var(--tx-1);
  font-family: var(--serif);
  font-size: 18px;
  font-weight: 600;
  letter-spacing: 0.03em;
}

.place-description {
  margin: 16px 0 8px;
  color: var(--tx-2);
  font-size: 12px;
  line-height: 1.8;
}

.place-coords {
  color: var(--tx-4);
  font-family: var(--mono);
  font-size: 10px;
}

.place-links {
  margin-top: 16px;
  padding-top: 12px;
  border-top: 1px solid var(--line);
}

.place-link {
  display: flex;
  justify-content: space-between;
  gap: 10px;
  padding: 9px 0;
  border-bottom: 1px solid var(--line);
  color: var(--tx-2);
  font-size: 11px;
  cursor: pointer;
  transition: color 0.2s var(--ease);
}

.place-link:hover {
  color: var(--gold-2);
}

.place-link b {
  color: var(--gold-2);
  font-weight: 600;
}

.place-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-top: 18px;
}

.form-row {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 12px;
}

.coord {
  color: var(--tx-3);
  font-family: var(--mono);
  font-size: 11px;
}

.history-body {
  min-height: 120px;
}

.history-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
  padding: 12px 0;
  border-bottom: 1px solid var(--line);
}

.history-title {
  color: var(--tx-1);
  font-size: 13px;
  font-weight: 600;
}

.history-badge {
  margin-left: 6px;
  color: var(--tx-3);
  font-size: 10px;
  font-weight: 400;
}

.history-meta {
  margin-top: 4px;
  color: var(--tx-4);
  font-family: var(--mono);
  font-size: 10px;
}

.world-map.is-fullscreen {
  padding: 12px;
  background: var(--bg-void);
  overflow: auto;
}

.world-map.is-fullscreen .map-stage-wrap {
  height: calc(100vh - 170px);
}

@media (max-width: 1000px) {
  .map-toolbar {
    align-items: flex-start;
    flex-direction: column;
  }
  .map-search,
  .type-filter {
    width: 130px;
  }
  .map-stage-wrap {
    height: 500px;
  }
  .map-legend {
    display: none;
  }
}

@media (max-width: 700px) {
  .map-stage-wrap {
    height: 420px;
  }
  .map-minimap {
    display: none;
  }
  .map-search,
  .type-filter {
    width: 120px;
  }
  .form-row {
    grid-template-columns: 1fr;
  }
  .map-description {
    display: none;
  }
}
</style>
