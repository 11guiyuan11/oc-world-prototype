<template>
  <div ref="container" class="relation-3d">
    <div ref="canvasHost" class="canvas-host" />

    <div class="hud">
      <div class="hud-badge">
        <span class="live-dot" />
        3D 关系星图 · {{ characters.length }} 角色 / {{ relations.length }} 关系
        <span class="hud-hint">拖拽角色 · 空白旋转</span>
        <span class="scope-pill">{{ layoutScope === 'TEAM' ? '团队布局' : '我的布局' }}</span>
        <span v-if="pinnedIds.size" class="pin-pill">钉住 {{ pinnedIds.size }}</span>
        <span class="sync-state" :class="syncState">{{ syncLabel }}</span>
      </div>
      <div class="hud-actions">
        <el-button size="small" :class="{ on: autoRotate }" @click="toggleRotate">{{ autoRotate ? '暂停旋转' : '自动旋转' }}</el-button>
        <el-dropdown trigger="click" @command="onLayoutCommand">
          <el-button size="small">布局 ▾</el-button>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="team" :disabled="layoutScope === 'TEAM'">团队布局</el-dropdown-item>
              <el-dropdown-item command="personal" :disabled="layoutScope === 'PERSONAL'">我的布局</el-dropdown-item>
              <el-dropdown-item divided command="auto">力导向自动整理</el-dropdown-item>
              <el-dropdown-item command="unlock">解锁全部钉住</el-dropdown-item>
              <el-dropdown-item command="reset">重置当前布局</el-dropdown-item>
              <el-dropdown-item command="history">历史版本</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
        <el-button size="small" @click="resetView">重置视角</el-button>
        <el-button size="small" @click="emit('toggle-fullscreen')">
          {{ fullscreen ? '退出全屏' : '全屏' }}
        </el-button>
        <el-button size="small" :class="{ on: bloomEnabled }" @click="toggleBloom">{{ bloomEnabled ? '辉光' : '辉光关' }}</el-button>
        <el-button size="small" :class="{ on: dofEnabled }" @click="toggleDof">{{ dofEnabled ? '景深' : '景深关' }}</el-button>
      </div>
    </div>

    <div class="vignette" />

    <div v-if="relationLegend.length" class="legend-panel">
      <div class="legend-title">羁绊图例 / LEGEND</div>
      <div v-for="item in relationLegend" :key="item.type" class="legend-item">
        <span
          class="legend-line"
          :class="'is-' + item.lineStyle"
          :style="{ borderTopColor: item.color }"
        />
        <span class="legend-name">{{ item.type }}</span>
        <span class="legend-count">{{ item.count }}</span>
      </div>
    </div>

    <div v-if="selected" class="info-card">
      <button class="info-close" @click="clearSelection">×</button>
      <div class="info-name">{{ selected.name }}</div>
      <div class="info-role">{{ selected.identity || '身份未设定' }}</div>
      <p>{{ selected.intro || '这个角色还没有简介。' }}</p>
      <div v-if="pinnedIds.has(String(selected.id))" class="pinned-tip">已钉住：自动整理时保持位置</div>
    </div>

    <div v-if="relationInfo" class="relation-card">
      <div class="relation-type">{{ relationInfo.type || '关系' }}</div>
      <div class="relation-label">{{ relationInfo.label || '未命名关系' }}</div>
      <p>{{ relationInfo.note || '这条关系还没有备注。' }}</p>
    </div>

    <div v-if="characters.length === 0" class="empty">
      <div class="empty-title">还没有角色</div>
      <div class="empty-sub">先在「概览与角色」里添加角色，3D 星图会自动生成。</div>
    </div>

    <el-drawer v-model="historyVisible" title="3D 布局历史" size="420px" class="history-drawer">
      <div v-loading="historyLoading" class="history-body">
        <el-empty v-if="!historyLoading && historyRows.length === 0" description="还没有历史版本" />
        <div v-for="item in historyRows" :key="item.id" class="history-item">
          <div class="history-main">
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
import { computed, onBeforeUnmount, onMounted, ref, watch } from 'vue'
import { ElMessage } from 'element-plus'
import * as THREE from 'three'
import { OrbitControls } from 'three/examples/jsm/controls/OrbitControls.js'
import { CSS2DObject, CSS2DRenderer } from 'three/examples/jsm/renderers/CSS2DRenderer.js'
import { EffectComposer } from 'three/examples/jsm/postprocessing/EffectComposer.js'
import { RenderPass } from 'three/examples/jsm/postprocessing/RenderPass.js'
import { UnrealBloomPass } from 'three/examples/jsm/postprocessing/UnrealBloomPass.js'
import { BokehPass } from 'three/examples/jsm/postprocessing/BokehPass.js'
import { OutputPass } from 'three/examples/jsm/postprocessing/OutputPass.js'
import { RoomEnvironment } from 'three/examples/jsm/environments/RoomEnvironment.js'
import {
  forceCenter,
  forceCollide,
  forceLink,
  forceManyBody,
  forceSimulation,
  forceX,
  forceY,
  forceZ
} from 'd3-force-3d'
import {
  getRelationLayout,
  getRelationLayoutHistory,
  resetRelationLayout,
  restoreRelationLayout,
  saveRelationLayout
} from '@/api/relation'
import { useAuthStore } from '@/stores/auth'

const props = defineProps({
  characters: { type: Array, default: () => [] },
  relations: { type: Array, default: () => [] },
  worldId: { type: [Number, String], default: 'default' },
  fullscreen: { type: Boolean, default: false }
})

const emit = defineEmits(['toggle-fullscreen'])

const auth = useAuthStore()
const container = ref()
const canvasHost = ref()
const selected = ref(null)
const relationInfo = ref(null)
const autoRotate = ref(true)
const bloomEnabled = ref(true)
const dofEnabled = ref(true)
const syncState = ref('loading')
const layoutScope = ref('TEAM')
const layoutVersion = ref(0)
const layoutReady = ref(false)
const pinnedIds = ref(new Set())
const historyVisible = ref(false)
const historyLoading = ref(false)
const historyRows = ref([])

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

// 关系类型图例：按出现次数排序，供 HUD 展示
const relationLegend = computed(() => {
  const bucket = new Map()
  props.relations.forEach((relation) => {
    const type = relation.type || '其他'
    const current = bucket.get(type)
    if (current) current.count += 1
    else bucket.set(type, { type, color: relationColor(relation), lineStyle: relationLineStyle(relation), count: 1 })
  })
  return [...bucket.values()].sort((a, b) => b.count - a.count)
})

// 原型「星河塔罗」关系配色与线型：搭档=青实线 / 敌对=玫红虚线 / 契约=金实线 / 亲情=薄荷点线
const RELATION_TYPE_STYLE = {
  搭档: { color: '#4fd1e8', lineStyle: 'solid' },
  敌对: { color: '#f472b6', lineStyle: 'dashed' },
  契约: { color: '#d9b778', lineStyle: 'solid' },
  亲情: { color: '#5eead4', lineStyle: 'dotted' }
}
const RELATION_FALLBACK_COLORS = ['#8b6cf6', '#b388ff', '#f5b971']
const NODE_FALLBACK_COLOR = '#8b6cf6'
const GOLD_COLOR = '#d9b778'
const LABEL_COLOR = '#b9b2d6'
const LABEL_COLOR_STRONG = '#efeaff'
const LABEL_COLOR_ACTIVE = '#f0d9a0'

function hashText(text) {
  let hash = 0
  for (let i = 0; i < text.length; i += 1) hash = (hash * 31 + text.charCodeAt(i)) >>> 0
  return hash
}

function relationTypeStyle(relation) {
  return RELATION_TYPE_STYLE[relation?.type] || null
}

function relationColor(relation) {
  const preset = relationTypeStyle(relation)
  if (preset) return preset.color
  if (relation?.color) return relation.color
  const type = relation?.type || '其他'
  return RELATION_FALLBACK_COLORS[hashText(type) % RELATION_FALLBACK_COLORS.length]
}

function relationLineStyle(relation) {
  const preset = relationTypeStyle(relation)
  if (preset) return preset.lineStyle
  return relation?.lineStyle || 'solid'
}

let scene
let camera
let renderer
let labelRenderer
let controls
let composer
let bloomPass
let bokehPass
let graphGroup
let starField
let glowTexture
let starRayTexture
let dotTexture
let platform
let galaxyDome
let introProgress = 0
let frameId
let resizeObserver
let clock
let raycaster
let pointer
let hoveredMesh
let selectedMesh
let hoveredFlow
let pointerDown = null
let nodePositions = new Map()
let serverPositions = {}
let dragging = null
let dragPlane = null
let dragOffset = null
let dragPointerStart = null
let dragMoved = false
let socket = null
let reconnectTimer = null
let closedByUser = false
let pendingRemoteLayout = null
const nodeMeshes = []
const edgeFlows = []
const nodeLabels = []
const tempQuat = new THREE.Quaternion()
const tempSpin = new THREE.Quaternion()
const Z_AXIS = new THREE.Vector3(0, 0, 1)
const tempSpinB = new THREE.Quaternion()
const wobbleEuler = new THREE.Euler()
const BASE_EMISSIVE = 0.5
const HOVER_EMISSIVE = 1.35
const SELECT_EMISSIVE = 1.9

function createGlowTexture() {
  const size = 128
  const canvas = document.createElement('canvas')
  canvas.width = size
  canvas.height = size
  const ctx = canvas.getContext('2d')
  const gradient = ctx.createRadialGradient(size / 2, size / 2, 0, size / 2, size / 2, size / 2)
  gradient.addColorStop(0, 'rgba(255,255,255,0.95)')
  gradient.addColorStop(0.22, 'rgba(255,255,255,0.55)')
  gradient.addColorStop(0.55, 'rgba(255,255,255,0.14)')
  gradient.addColorStop(1, 'rgba(255,255,255,0)')
  ctx.fillStyle = gradient
  ctx.fillRect(0, 0, size, size)
  const texture = new THREE.CanvasTexture(canvas)
  texture.needsUpdate = true
  return texture
}

function createStarRayTexture() {
  const size = 256
  const canvas = document.createElement('canvas')
  canvas.width = size
  canvas.height = size
  const ctx = canvas.getContext('2d')
  ctx.translate(size / 2, size / 2)
  ctx.globalCompositeOperation = 'lighter'

  const drawRay = (angle, length, width, alpha) => {
    ctx.save()
    ctx.rotate(angle)
    const gradient = ctx.createLinearGradient(0, 0, length, 0)
    gradient.addColorStop(0, `rgba(255,255,255,${alpha})`)
    gradient.addColorStop(0.16, `rgba(255,255,255,${alpha * 0.92})`)
    gradient.addColorStop(0.52, `rgba(255,255,255,${alpha * 0.34})`)
    gradient.addColorStop(1, 'rgba(255,255,255,0)')
    ctx.fillStyle = gradient
    ctx.beginPath()
    ctx.moveTo(0, -width)
    ctx.lineTo(length, -width * 0.08)
    ctx.lineTo(length, width * 0.08)
    ctx.lineTo(0, width)
    ctx.closePath()
    ctx.fill()

    const softGradient = ctx.createLinearGradient(0, 0, length, 0)
    softGradient.addColorStop(0, `rgba(255,255,255,${alpha * 0.22})`)
    softGradient.addColorStop(1, 'rgba(255,255,255,0)')
    ctx.fillStyle = softGradient
    ctx.beginPath()
    ctx.moveTo(0, -width * 2.4)
    ctx.lineTo(length * 0.72, 0)
    ctx.lineTo(0, width * 2.4)
    ctx.closePath()
    ctx.fill()
    ctx.restore()
  }

  for (let i = 0; i < 4; i += 1) {
    drawRay((Math.PI / 2) * i, 124, 3.2, 0.95)
  }
  for (let i = 0; i < 4; i += 1) {
    drawRay(Math.PI / 4 + (Math.PI / 2) * i, 74, 1.4, 0.42)
  }

  const core = ctx.createRadialGradient(0, 0, 0, 0, 0, 36)
  core.addColorStop(0, 'rgba(255,255,255,0.98)')
  core.addColorStop(0.28, 'rgba(255,255,255,0.62)')
  core.addColorStop(1, 'rgba(255,255,255,0)')
  ctx.fillStyle = core
  ctx.beginPath()
  ctx.arc(0, 0, 36, 0, Math.PI * 2)
  ctx.fill()

  const texture = new THREE.CanvasTexture(canvas)
  texture.colorSpace = THREE.SRGBColorSpace
  texture.needsUpdate = true
  return texture
}

// 柔边圆点贴图：用于星尘与流动粒子，避免默认方形点
function createDotTexture() {
  const size = 64
  const canvas = document.createElement('canvas')
  canvas.width = size
  canvas.height = size
  const ctx = canvas.getContext('2d')
  const gradient = ctx.createRadialGradient(size / 2, size / 2, 0, size / 2, size / 2, size / 2)
  gradient.addColorStop(0, 'rgba(255,255,255,1)')
  gradient.addColorStop(0.35, 'rgba(255,255,255,0.85)')
  gradient.addColorStop(0.72, 'rgba(255,255,255,0.2)')
  gradient.addColorStop(1, 'rgba(255,255,255,0)')
  ctx.fillStyle = gradient
  ctx.fillRect(0, 0, size, size)
  const texture = new THREE.CanvasTexture(canvas)
  texture.needsUpdate = true
  return texture
}

// 连线纹理：沿管长方向重复，实线 / 虚线 / 点线共用同一套 UV
function createEdgeStripTexture(kind) {
  const width = 64
  const height = 4
  const canvas = document.createElement('canvas')
  canvas.width = width
  canvas.height = height
  const ctx = canvas.getContext('2d')
  ctx.clearRect(0, 0, width, height)
  ctx.fillStyle = '#ffffff'
  if (kind === 'dotted') ctx.fillRect(0, 0, width * 0.22, height)
  else if (kind === 'dashed') ctx.fillRect(0, 0, width * 0.62, height)
  else ctx.fillRect(0, 0, width, height)
  const texture = new THREE.CanvasTexture(canvas)
  texture.wrapS = THREE.RepeatWrapping
  texture.wrapT = THREE.ClampToEdgeWrapping
  texture.colorSpace = THREE.SRGBColorSpace
  texture.needsUpdate = true
  return texture
}

// 能量流纹理：一条带拖尾的亮带，配合 offset 动画沿连线奔跑
function createEnergyBandTexture() {
  const width = 128
  const height = 4
  const canvas = document.createElement('canvas')
  canvas.width = width
  canvas.height = height
  const ctx = canvas.getContext('2d')
  const gradient = ctx.createLinearGradient(0, 0, width, 0)
  gradient.addColorStop(0, 'rgba(255,255,255,0)')
  gradient.addColorStop(0.7, 'rgba(255,255,255,0.08)')
  gradient.addColorStop(0.9, 'rgba(255,255,255,0.95)')
  gradient.addColorStop(0.97, 'rgba(255,255,255,0.45)')
  gradient.addColorStop(1, 'rgba(255,255,255,0)')
  ctx.fillStyle = gradient
  ctx.fillRect(0, 0, width, height)
  const texture = new THREE.CanvasTexture(canvas)
  texture.wrapS = THREE.RepeatWrapping
  texture.wrapT = THREE.ClampToEdgeWrapping
  texture.colorSpace = THREE.SRGBColorSpace
  texture.needsUpdate = true
  return texture
}

// 轮廓辉光壳：背面渲染 + 菲涅尔，只在晶体外缘留一圈光边
function createRimMaterial(color) {
  return new THREE.ShaderMaterial({
    uniforms: {
      uColor: { value: new THREE.Color(color) },
      uPower: { value: 2.2 },
      uIntensity: { value: 0.85 }
    },
    vertexShader: `
      varying vec3 vNormalW;
      varying vec3 vViewDir;
      void main() {
        vec4 worldPos = modelMatrix * vec4(position, 1.0);
        vNormalW = normalize(mat3(modelMatrix) * normal);
        vViewDir = normalize(cameraPosition - worldPos.xyz);
        gl_Position = projectionMatrix * viewMatrix * worldPos;
      }
    `,
    fragmentShader: `
      uniform vec3 uColor;
      uniform float uPower;
      uniform float uIntensity;
      varying vec3 vNormalW;
      varying vec3 vViewDir;
      void main() {
        float facing = abs(dot(normalize(vNormalW), normalize(vViewDir)));
        float fresnel = pow(1.0 - facing, uPower);
        gl_FragColor = vec4(uColor * fresnel * uIntensity, fresnel);
      }
    `,
    transparent: true,
    blending: THREE.AdditiveBlending,
    depthWrite: false,
    side: THREE.BackSide
  })
}

// 关系名标签：悬停连线时浮现在曲线中点
function createRelationLabelSprite(relation, color) {
  const text = relation.label || relation.type || '关系'
  const font = 'bold 34px "PingFang SC", "Microsoft YaHei", sans-serif'
  const probe = document.createElement('canvas').getContext('2d')
  probe.font = font
  const width = Math.ceil(probe.measureText(text).width) + 48
  const height = 72
  const canvas = document.createElement('canvas')
  canvas.width = width
  canvas.height = height
  const ctx = canvas.getContext('2d')
  ctx.font = font
  ctx.textAlign = 'center'
  ctx.textBaseline = 'middle'
  ctx.fillStyle = 'rgba(10,8,26,0.9)'
  if (ctx.roundRect) {
    ctx.beginPath()
    ctx.roundRect(0, 0, width, height, height / 2)
    ctx.fill()
    ctx.strokeStyle = color
    ctx.lineWidth = 3
    ctx.beginPath()
    ctx.roundRect(1.5, 1.5, width - 3, height - 3, height / 2)
    ctx.stroke()
  } else {
    ctx.fillRect(0, 0, width, height)
    ctx.strokeStyle = color
    ctx.lineWidth = 3
    ctx.strokeRect(1.5, 1.5, width - 3, height - 3)
  }
  ctx.fillStyle = '#efeaff'
  ctx.fillText(text, width / 2, height / 2 + 2)
  const texture = new THREE.CanvasTexture(canvas)
  texture.colorSpace = THREE.SRGBColorSpace
  const sprite = new THREE.Sprite(
    new THREE.SpriteMaterial({
      map: texture,
      transparent: true,
      depthWrite: false,
      depthTest: false
    })
  )
  sprite.scale.set(width / 85, height / 85, 1)
  sprite.visible = false
  sprite.renderOrder = 9
  return sprite
}

function createStarShape() {
  const shape = new THREE.Shape()
  const top = 1.18
  const side = 0.72
  const inner = 0.18
  shape.moveTo(0, top)
  shape.lineTo(inner, inner)
  shape.lineTo(side, 0)
  shape.lineTo(inner, -inner)
  shape.lineTo(0, -top)
  shape.lineTo(-inner, -inner)
  shape.lineTo(-side, 0)
  shape.lineTo(-inner, inner)
  shape.closePath()
  return shape
}

function createCrystalGeometry() {
  const geometry = new THREE.ExtrudeGeometry(createStarShape(), {
    depth: 0.42,
    bevelEnabled: true,
    bevelThickness: 0.17,
    bevelSize: 0.1,
    bevelSegments: 3,
    curveSegments: 1
  })
  geometry.center()
  return geometry
}

function registerOpacity(mesh, material, baseOpacity) {
  if (!material) return
  if (!mesh.userData.opacityTargets) mesh.userData.opacityTargets = []
  mesh.userData.opacityTargets.push({ material, baseOpacity })
}

function nodeColor(character) {
  const color = new THREE.Color(character.themeColor || NODE_FALLBACK_COLOR)
  const hsl = {}
  color.getHSL(hsl)
  if (hsl.l < 0.3) {
    color.setHSL(hsl.h, Math.min(0.78, hsl.s + 0.16), 0.48)
  }
  return `#${color.getHexString()}`
}

function createLabel(character, color, degree, isCenter = false) {
  const el = document.createElement('div')
  el.style.cssText = [
    'display:flex',
    'align-items:center',
    'gap:6px',
    'padding:4px 9px 4px 4px',
    'border-radius:999px',
    'background:rgba(10,8,26,.82)',
    'border:1px solid rgba(176,160,235,.26)',
    'box-shadow:0 8px 24px rgba(0,0,0,.45)',
    'backdrop-filter:blur(8px)',
    'color:' + (isCenter ? LABEL_COLOR_STRONG : LABEL_COLOR),
    'white-space:nowrap',
    'pointer-events:none',
    'transition:opacity .2s ease'
  ].join(';')

  const name = document.createElement('span')
  name.textContent = character.name
  name.style.cssText = 'font-size:12px;font-weight:700;letter-spacing:.02em;transition:color .2s ease'
  el.appendChild(name)

  if (degree > 0) {
    const badge = document.createElement('span')
    badge.textContent = degree
    badge.style.cssText = [
      'min-width:15px',
      'height:15px',
      'padding:0 4px',
      'border-radius:999px',
      'display:inline-flex',
      'align-items:center',
      'justify-content:center',
      'font-size:9px',
      'font-weight:700',
      'color:#05040c',
      'background:' + color
    ].join(';')
    el.appendChild(badge)
  }

  return el
}

// 悬停或选中节点时，标签文字变为原型高亮金
function setLabelActive(mesh, active) {
  const label = mesh?.children?.find((child) => child.isCSS2DObject)
  const nameEl = label?.element?.firstElementChild
  if (!nameEl) return
  nameEl.style.color = active
    ? LABEL_COLOR_ACTIVE
    : mesh.userData.isCenter
      ? LABEL_COLOR_STRONG
      : LABEL_COLOR
}

function initScene() {
  const width = container.value.clientWidth || 900
  const height = container.value.clientHeight || 520

  scene = new THREE.Scene()
  // 透明背景：让外层 .oc-graph-wrap 的金线星云渐变与星点透出来
  scene.background = null
  scene.fog = new THREE.FogExp2('#05040c', 0.016)

  camera = new THREE.PerspectiveCamera(45, width / height, 0.1, 120)
  camera.position.set(0, 6.5, 18)

  renderer = new THREE.WebGLRenderer({ antialias: true, alpha: true })
  renderer.setClearColor(0x000000, 0)
  renderer.setPixelRatio(Math.min(window.devicePixelRatio || 1, 2))
  renderer.setSize(width, height)
  renderer.toneMapping = THREE.ACESFilmicToneMapping
  renderer.toneMappingExposure = 1.0

  // 环境反射：给晶体材质提供高光来源，否则金属度只会发灰
  const pmrem = new THREE.PMREMGenerator(renderer)
  scene.environment = pmrem.fromScene(new RoomEnvironment(), 0.04).texture
  scene.environmentIntensity = 0.55
  pmrem.dispose()
  renderer.domElement.style.cssText = 'position:absolute;inset:0;width:100%;height:100%;display:block;'
  canvasHost.value.appendChild(renderer.domElement)

  labelRenderer = new CSS2DRenderer()
  labelRenderer.setSize(width, height)
  labelRenderer.domElement.style.cssText =
    'position:absolute;inset:0;pointer-events:none;overflow:hidden;'
  canvasHost.value.appendChild(labelRenderer.domElement)

  composer = new EffectComposer(renderer)
  composer.setSize(width, height)
  composer.addPass(new RenderPass(scene, camera))
  bloomPass = new UnrealBloomPass(new THREE.Vector2(width, height), 0.38, 0.5, 0.62)
  bloomPass.enabled = bloomEnabled.value
  composer.addPass(bloomPass)
  bokehPass = new BokehPass(scene, camera, {
    focus: 18,
    aperture: 0.000025,
    maxblur: 0.004
  })
  bokehPass.enabled = dofEnabled.value
  composer.addPass(bokehPass)
  composer.addPass(new OutputPass())

  controls = new OrbitControls(camera, renderer.domElement)
  controls.enableDamping = true
  controls.dampingFactor = 0.06
  controls.autoRotate = autoRotate.value
  controls.autoRotateSpeed = 0.4
  controls.minDistance = 7
  controls.maxDistance = 38
  controls.target.set(0, 0, 0)

  scene.add(new THREE.AmbientLight(0xffffff, 0.85))
  const violetLight = new THREE.PointLight(0x7c5cff, 42, 50)
  violetLight.position.set(8, 9, 8)
  scene.add(violetLight)
  const cyanLight = new THREE.PointLight(0x4fd1e8, 32, 45)
  cyanLight.position.set(-8, -4, 6)
  scene.add(cyanLight)
  const warmLight = new THREE.PointLight(0xd9b778, 18, 40)
  warmLight.position.set(0, 6, -9)
  scene.add(warmLight)

  glowTexture = createGlowTexture()
  starRayTexture = createStarRayTexture()
  dotTexture = createDotTexture()

  platform = createPlatform()
  scene.add(platform)

  galaxyDome = createGalaxyDome()
  scene.add(galaxyDome)

  starField = createStars()
  scene.add(starField)

  graphGroup = new THREE.Group()
  scene.add(graphGroup)

  raycaster = new THREE.Raycaster()
  raycaster.params.Line.threshold = 0.4
  pointer = new THREE.Vector2()

  renderer.domElement.addEventListener('pointerdown', onPointerDown)
  renderer.domElement.addEventListener('pointerup', onPointerUp)
  renderer.domElement.addEventListener('pointercancel', onPointerCancel)
  renderer.domElement.addEventListener('pointermove', onPointerMove)
  renderer.domElement.addEventListener('pointerleave', onPointerLeave)

  resizeObserver = new ResizeObserver(onResize)
  resizeObserver.observe(container.value)

  clock = new THREE.Clock()
  animate()
}

// 圆形星台：替代方形网格，同心环形成柔和的落点层次
function createPlatform() {
  const group = new THREE.Group()

  const disc = new THREE.Mesh(
    new THREE.CircleGeometry(17, 96),
    new THREE.MeshBasicMaterial({
      color: 0x0a0818,
      transparent: true,
      opacity: 0.46,
      depthWrite: false,
      side: THREE.DoubleSide
    })
  )
  disc.rotation.x = -Math.PI / 2
  disc.position.y = -3.2
  group.add(disc)

  for (let i = 0; i < 5; i += 1) {
    const radius = 3.2 + i * 3.3
    const ring = new THREE.Mesh(
      new THREE.RingGeometry(radius, radius + 0.03, 160),
      new THREE.MeshBasicMaterial({
        color: i % 2 === 0 ? 0xd9b778 : 0x7c5cff,
        transparent: true,
        opacity: 0.4 - i * 0.055,
        blending: THREE.AdditiveBlending,
        depthWrite: false,
        side: THREE.DoubleSide
      })
    )
    ring.rotation.x = -Math.PI / 2
    ring.position.y = -3.17
    group.add(ring)
  }

  const halo = new THREE.Mesh(
    new THREE.RingGeometry(0.1, 5.6, 96),
    new THREE.MeshBasicMaterial({
      color: 0x7c5cff,
      transparent: true,
      opacity: 0.1,
      blending: THREE.AdditiveBlending,
      depthWrite: false,
      side: THREE.DoubleSide
    })
  )
  halo.rotation.x = -Math.PI / 2
  halo.position.y = -3.15
  group.add(halo)

  return group
}

// 银河带贴图：水平环绕的低对比星带，只做氛围不抢戏
function createGalaxyTexture() {
  const width = 2048
  const height = 1024
  const canvas = document.createElement('canvas')
  canvas.width = width
  canvas.height = height
  const ctx = canvas.getContext('2d')

  // 透明底：银河只叠星云与星点，不遮挡外层 .oc-graph-wrap 的底色
  ctx.clearRect(0, 0, width, height)

  const bandY = height * 0.54
  const bandHalf = height * 0.22

  const drawBlob = (x, y, rx, ry, color, alpha, rotation = 0) => {
    const radius = Math.max(rx, ry)
    const gradient = ctx.createRadialGradient(0, 0, 0, 0, 0, radius)
    gradient.addColorStop(0, 'rgba(' + color + ',' + alpha.toFixed(3) + ')')
    gradient.addColorStop(0.55, 'rgba(' + color + ',' + (alpha * 0.42).toFixed(3) + ')')
    gradient.addColorStop(1, 'rgba(' + color + ',0)')
    ctx.save()
    ctx.translate(x, y)
    if (rotation) ctx.rotate(rotation)
    ctx.scale(1, ry / radius)
    ctx.fillStyle = gradient
    ctx.beginPath()
    ctx.arc(0, 0, radius, 0, Math.PI * 2)
    ctx.fill()
    ctx.restore()
  }

  const cloudColors = ['124,92,255', '139,108,246', '79,209,232', '179,136,255', '94,234,212']
  const warmColors = ['217,183,120', '245,185,113']

  // 大尺度弥散层：极低透明度，铺出整体明暗
  for (let i = 0; i < 16; i += 1) {
    const x = Math.random() * width
    const y = bandY + (Math.random() - 0.5) * bandHalf * 2.2
    const rx = 320 + Math.random() * 420
    const ry = 90 + Math.random() * 140
    const color = cloudColors[Math.floor(Math.random() * cloudColors.length)]
    drawBlob(x, y, rx, ry, color, 0.035 + Math.random() * 0.03)
  }

  // 中尺度团块：星云的主体层次
  for (let i = 0; i < 34; i += 1) {
    const x = Math.random() * width
    const y = bandY + (Math.random() - 0.5) * bandHalf * 1.6
    const rx = 150 + Math.random() * 240
    const ry = 36 + Math.random() * 76
    const color = cloudColors[Math.floor(Math.random() * cloudColors.length)]
    drawBlob(x, y, rx, ry, color, 0.06 + Math.random() * 0.065, (Math.random() - 0.5) * 0.5)
  }

  // 亮核：小而亮，掺一点暖色，像恒星形成区
  for (let i = 0; i < 22; i += 1) {
    const x = Math.random() * width
    const y = bandY + (Math.random() - 0.5) * bandHalf * 1.1
    const rx = 40 + Math.random() * 80
    const ry = 24 + Math.random() * 46
    const palette = Math.random() < 0.35 ? warmColors : cloudColors
    const color = palette[Math.floor(Math.random() * palette.length)]
    drawBlob(x, y, rx, ry, color, 0.1 + Math.random() * 0.1, (Math.random() - 0.5) * 0.8)
  }

  const band = ctx.createLinearGradient(0, bandY - bandHalf, 0, bandY + bandHalf)
  band.addColorStop(0, 'rgba(124,92,255,0)')
  band.addColorStop(0.32, 'rgba(139,108,246,0.12)')
  band.addColorStop(0.5, 'rgba(179,136,255,0.16)')
  band.addColorStop(0.68, 'rgba(79,209,232,0.1)')
  band.addColorStop(1, 'rgba(124,92,255,0)')
  ctx.fillStyle = band
  ctx.fillRect(0, bandY - bandHalf, width, bandHalf * 2)

  // 星团：中心密集、向外稀疏的星点群
  for (let i = 0; i < 9; i += 1) {
    const cx = Math.random() * width
    const cy = bandY + (Math.random() - 0.5) * bandHalf * 1.3
    const spread = 46 + Math.random() * 70
    const count = 140 + Math.floor(Math.random() * 130)
    for (let j = 0; j < count; j += 1) {
      const angle = Math.random() * Math.PI * 2
      const distance = Math.pow(Math.random(), 1.8) * spread
      const sx = cx + Math.cos(angle) * distance
      const sy = cy + Math.sin(angle) * distance * 0.55
      const alpha = (1 - distance / spread) * (0.22 + Math.random() * 0.6)
      ctx.fillStyle = 'rgba(255,255,255,' + alpha.toFixed(3) + ')'
      ctx.beginPath()
      ctx.arc(sx, sy, Math.random() < 0.86 ? 0.55 : 1.15, 0, Math.PI * 2)
      ctx.fill()
    }
  }

  // 细密星尘：越靠近星带越密
  for (let i = 0; i < 4200; i += 1) {
    const x = Math.random() * width
    const y = Math.random() * height
    const inBand = 1 - Math.min(Math.abs(y - bandY) / bandHalf, 1)
    const density = 0.12 + inBand * 0.48
    const size = Math.random() < 0.94 ? 0.6 : 1.3
    ctx.fillStyle = 'rgba(255,255,255,' + (density * (0.14 + Math.random() * 0.46)).toFixed(3) + ')'
    ctx.beginPath()
    ctx.arc(x, y, size, 0, Math.PI * 2)
    ctx.fill()
  }

  const texture = new THREE.CanvasTexture(canvas)
  texture.colorSpace = THREE.SRGBColorSpace
  texture.needsUpdate = true
  return texture
}

// 银河穹顶：内视球体，跟随视角转动但始终在最远处
function createGalaxyDome() {
  const texture = createGalaxyTexture()
  const dome = new THREE.Mesh(
    new THREE.SphereGeometry(80, 64, 40),
    new THREE.MeshBasicMaterial({
      map: texture,
      side: THREE.BackSide,
      fog: false,
      transparent: true,
      opacity: 0.85,
      blending: THREE.AdditiveBlending,
      depthWrite: false
    })
  )
  dome.renderOrder = -10
  return dome
}

function createStars() {
  const group = new THREE.Group()
  const palette = ['#7c5cff', '#4fd1e8', '#b388ff', '#d9b778', '#efeaff', '#8b6cf6'].map((c) =>
    new THREE.Color(c)
  )
  const layers = [
    { count: 340, near: 13, far: 34, size: 0.085, opacity: 0.95 },
    { count: 240, near: 36, far: 66, size: 0.17, opacity: 0.42 },
    { count: 620, near: 20, far: 62, size: 0.05, opacity: 0.6 }
  ]

  layers.forEach((layer, layerIndex) => {
    const positions = new Float32Array(layer.count * 3)
    const colors = new Float32Array(layer.count * 3)
    for (let i = 0; i < layer.count; i += 1) {
      const radius = layer.near + Math.random() * (layer.far - layer.near)
      const theta = Math.random() * Math.PI * 2
      const phi = Math.acos(2 * Math.random() - 1)
      positions[i * 3] = radius * Math.sin(phi) * Math.cos(theta)
      positions[i * 3 + 1] = radius * Math.cos(phi) * 0.7
      positions[i * 3 + 2] = radius * Math.sin(phi) * Math.sin(theta)
      const color = palette[Math.floor(Math.random() * palette.length)]
      colors[i * 3] = color.r
      colors[i * 3 + 1] = color.g
      colors[i * 3 + 2] = color.b
    }
    const geometry = new THREE.BufferGeometry()
    geometry.setAttribute('position', new THREE.BufferAttribute(positions, 3))
    geometry.setAttribute('color', new THREE.BufferAttribute(colors, 3))
    const material = new THREE.PointsMaterial({
      size: layer.size,
      map: dotTexture,
      vertexColors: true,
      transparent: true,
      opacity: layer.opacity,
      depthWrite: false,
      blending: THREE.AdditiveBlending,
      sizeAttenuation: true
    })
    const points = new THREE.Points(geometry, material)
    points.rotation.z = layerIndex * 0.8
    group.add(points)
  })

  return group
}

function clearGraph() {
  if (!graphGroup) return
  edgeFlows.forEach((flow) => {
    flow.tube?.material?.map?.dispose()
    flow.band?.material?.map?.dispose()
  })
  while (graphGroup.children.length > 0) {
    const child = graphGroup.children.pop()
    child.traverse((object) => {
      if (object.geometry) object.geometry.dispose()
      if (object.material) {
        if (Array.isArray(object.material)) object.material.forEach((material) => material.dispose())
        else object.material.dispose()
      }
      if (object.isCSS2DObject && object.element?.parentNode) {
        object.element.parentNode.removeChild(object.element)
      }
    })
  }
  nodeMeshes.length = 0
  edgeFlows.length = 0
  nodeLabels.length = 0
  hoveredMesh = null
  selectedMesh = null
  hoveredFlow = null
  selected.value = null
  relationInfo.value = null
}

function factionTarget(faction) {
  const text = faction || '未分组'
  let hash = 0
  for (let i = 0; i < text.length; i += 1) {
    hash = (hash * 31 + text.charCodeAt(i)) >>> 0
  }
  const angle = ((hash % 360) * Math.PI) / 180
  const radius = 3.4
  return {
    x: Math.cos(angle) * radius,
    y: ((hash >> 4) % 3 - 1) * 1.1,
    z: Math.sin(angle) * radius
  }
}

function relationDistance(relation) {
  const type = relation.type || ''
  if (['师徒', '搭档', '亲情', '旧友'].includes(type)) return 3.9
  if (['敌对', '债主'].includes(type)) return 6.0
  if (type === '契约') return 4.8
  return 4.6
}

function computeForceLayout(pinCurrent = false) {
  const nodes = props.characters.map((character, index) => {
    const angle = (Math.PI * 2 * index) / Math.max(props.characters.length, 1)
    const radius = 4.2 + (index % 3) * 0.8
    const target = factionTarget(character.faction)
    return {
      id: String(character.id),
      name: character.name,
      x: Math.cos(angle) * radius,
      y: Math.sin(index * 1.3) * 1.4,
      z: Math.sin(angle) * radius,
      clusterX: target.x,
      clusterY: target.y,
      clusterZ: target.z
    }
  })
  const byId = new Map(nodes.map((node) => [node.id, node]))
  const links = props.relations
    .map((relation) => ({
      source: String(relation.sourceId),
      target: String(relation.targetId),
      distance: relationDistance(relation)
    }))
    .filter((link) => byId.has(link.source) && byId.has(link.target))

  if (pinCurrent) {
    nodes.forEach((node) => {
      if (pinnedIds.value.has(node.id) && nodePositions.has(node.id)) {
        const current = nodePositions.get(node.id)
        node.x = current.x
        node.y = current.y
        node.z = current.z
        node.fx = current.x
        node.fy = current.y
        node.fz = current.z
      }
    })
  }

  const simulation = forceSimulation(nodes, 3)
    .force('link', forceLink(links).id((node) => node.id).distance((link) => link.distance).strength(0.55))
    .force('charge', forceManyBody().strength(-26).distanceMax(18))
    .force('center', forceCenter(0, 0, 0))
    .force('collide', forceCollide(1.1))
    .force('clusterX', forceX((node) => node.clusterX).strength(0.035))
    .force('clusterY', forceY((node) => node.clusterY).strength(0.035))
    .force('clusterZ', forceZ((node) => node.clusterZ).strength(0.035))
  simulation.stop()
  for (let i = 0; i < 180; i += 1) simulation.tick()

  const positions = new Map()
  nodes.forEach((node) => {
    const position = new THREE.Vector3(
      Math.max(-12, Math.min(12, node.x || 0)),
      Math.max(-4.5, Math.min(4.5, node.y || 0)),
      Math.max(-12, Math.min(12, node.z || 0))
    )
    positions.set(node.id, position)
  })
  return positions
}

function buildGraph() {
  if (!graphGroup) return
  const previousCount = nodeMeshes.length
  clearGraph()
  if (props.characters.length === 0) return
  if (previousCount !== props.characters.length) introProgress = 0

  const positions = computeForceLayout()
  const saved = serverPositions || {}
  props.characters.forEach((character) => {
    const stored = saved[String(character.id)]
    if (
      stored &&
      Number.isFinite(stored.x) &&
      Number.isFinite(stored.y) &&
      Number.isFinite(stored.z)
    ) {
      positions.set(String(character.id), new THREE.Vector3(stored.x, stored.y, stored.z))
    }
  })
  nodePositions = positions

  const degreeMap = new Map()
  props.relations.forEach((relation) => {
    const source = String(relation.sourceId)
    const target = String(relation.targetId)
    degreeMap.set(source, (degreeMap.get(source) || 0) + 1)
    degreeMap.set(target, (degreeMap.get(target) || 0) + 1)
  })

  // 中心角色（关联最多者，并列取靠前）用原型金色星芒，其余角色用各自主题色发光节点
  let centerId = null
  let centerDegree = -1
  props.characters.forEach((character) => {
    const degree = degreeMap.get(String(character.id)) || 0
    if (degree > centerDegree) {
      centerDegree = degree
      centerId = String(character.id)
    }
  })

  props.characters.forEach((character, index) => {
    const degree = degreeMap.get(String(character.id)) || 0
    const position = nodePositions.get(String(character.id))
    const isCenter = String(character.id) === centerId
    const nodeHex = isCenter ? GOLD_COLOR : nodeColor(character)
    const color = new THREE.Color(nodeHex)
    const lightColor = color.clone().lerp(new THREE.Color(0xefeaff), 0.58)
    const geometry = createCrystalGeometry()
    const material = new THREE.MeshPhysicalMaterial({
      color,
      emissive: color,
      emissiveIntensity: BASE_EMISSIVE,
      roughness: 0.18,
      metalness: 0.6,
      clearcoat: 1,
      clearcoatRoughness: 0.14,
      envMapIntensity: 1.2,
      flatShading: true,
      transparent: true
    })
    const mesh = new THREE.Mesh(geometry, material)
    mesh.position.copy(position)
    mesh.userData.character = character
    mesh.userData.index = index
    mesh.userData.isCrystal = true
    mesh.userData.isCenter = isCenter
    mesh.userData.degree = degree
    mesh.userData.baseScale = 0.86 + Math.min(degree, 5) * 0.055
    mesh.userData.introDelay = index * 0.07
    mesh.userData.labelBaseY = 1.62
    mesh.userData.orbitTilt = new THREE.Quaternion().setFromEuler(
      new THREE.Euler(1.02, 0, 0.26 + index * 0.12)
    )

    const edges = new THREE.LineSegments(
      new THREE.EdgesGeometry(geometry, 26),
      new THREE.LineBasicMaterial({
        color: lightColor,
        transparent: true,
        opacity: 0.48,
        blending: THREE.AdditiveBlending,
        depthWrite: false
      })
    )
    edges.position.z = 0.025
    mesh.add(edges)
    registerOpacity(mesh, edges.material, 0.48)

    const core = new THREE.Mesh(
      new THREE.ShapeGeometry(createStarShape()),
      new THREE.MeshBasicMaterial({
        color: lightColor,
        transparent: true,
        opacity: 0.76,
        blending: THREE.AdditiveBlending,
        depthWrite: false
      })
    )
    core.scale.setScalar(0.6)
    core.position.z = 0.4
    core.renderOrder = 2
    mesh.add(core)
    registerOpacity(mesh, core.material, 0.76)

    // 轮廓辉光壳：略大于晶体，只在剪影外缘透出一圈光边
    const rim = new THREE.Mesh(geometry, createRimMaterial(color))
    rim.scale.setScalar(1.09)
    rim.renderOrder = 1
    mesh.add(rim)
    mesh.userData.rim = rim
    mesh.userData.rimBase = 0.85

    const ray = new THREE.Sprite(
      new THREE.SpriteMaterial({
        map: starRayTexture,
        color,
        transparent: true,
        opacity: 0.7,
        blending: THREE.AdditiveBlending,
        depthWrite: false,
        depthTest: false
      })
    )
    ray.scale.set(3.2, 3.2, 1)
    ray.position.z = 0.44
    ray.renderOrder = 3
    mesh.add(ray)
    registerOpacity(mesh, ray.material, 0.82)
    mesh.userData.raySprite = ray

    const glow = new THREE.Sprite(
      new THREE.SpriteMaterial({
        map: glowTexture,
        color,
        transparent: true,
        opacity: 0.3,
        blending: THREE.AdditiveBlending,
        depthWrite: false,
        depthTest: false
      })
    )
    glow.scale.set(2.2, 2.2, 1)
    glow.position.z = -0.02
    mesh.add(glow)
    registerOpacity(mesh, glow.material, 0.36)

    const ring = new THREE.Mesh(
      new THREE.TorusGeometry(1.02, 0.01, 6, 72),
      new THREE.MeshBasicMaterial({
        color,
        transparent: true,
        opacity: 0.4,
        blending: THREE.AdditiveBlending,
        depthWrite: false
      })
    )
    mesh.add(ring)
    registerOpacity(mesh, ring.material, 0.4)
    mesh.userData.ring = ring

    // 倾斜轨道环：绕世界轴倾斜并自转，撑起立体星体感
    const orbit = new THREE.Mesh(
      new THREE.TorusGeometry(1.46, 0.009, 6, 120),
      new THREE.MeshBasicMaterial({
        color: lightColor,
        transparent: true,
        opacity: 0.55,
        blending: THREE.AdditiveBlending,
        depthWrite: false
      })
    )
    mesh.add(orbit)
    registerOpacity(mesh, orbit.material, 0.55)
    mesh.userData.orbitRing = orbit

    const satellite = new THREE.Sprite(
      new THREE.SpriteMaterial({
        map: dotTexture,
        color: lightColor,
        transparent: true,
        opacity: 0.9,
        blending: THREE.AdditiveBlending,
        depthWrite: false
      })
    )
    satellite.scale.set(0.3, 0.3, 1)
    satellite.renderOrder = 4
    orbit.add(satellite)
    mesh.userData.satellite = satellite
    registerOpacity(mesh, satellite.material, 0.9)

    const selectionRing = new THREE.Mesh(
      new THREE.TorusGeometry(1.34, 0.009, 6, 72),
      new THREE.MeshBasicMaterial({
        color: 0x7c5cff,
        transparent: true,
        opacity: 0.9,
        blending: THREE.AdditiveBlending,
        depthWrite: false
      })
    )
    selectionRing.visible = false
    mesh.add(selectionRing)
    registerOpacity(mesh, selectionRing.material, 0.9)
    mesh.userData.selectionRing = selectionRing

    const pinRing = new THREE.Mesh(
      new THREE.TorusGeometry(1.16, 0.012, 6, 48),
      new THREE.MeshBasicMaterial({
        color: 0xf0d9a0,
        transparent: true,
        opacity: 0.8,
        blending: THREE.AdditiveBlending,
        depthWrite: false
      })
    )
    pinRing.visible = pinnedIds.value.has(String(character.id))
    mesh.add(pinRing)
    registerOpacity(mesh, pinRing.material, 0.8)
    mesh.userData.pinRing = pinRing

    const hitMesh = new THREE.Mesh(
      new THREE.SphereGeometry(0.92, 12, 12),
      new THREE.MeshBasicMaterial({
        transparent: true,
        opacity: 0,
        depthWrite: false,
        colorWrite: false
      })
    )
    mesh.add(hitMesh)
    mesh.userData.hitMesh = hitMesh

    const label = new CSS2DObject(createLabel(character, nodeHex, degree, isCenter))
    label.position.set(0, 1.62, 0)
    label.center.set(0.5, 1)
    mesh.add(label)
    nodeLabels.push(label)

    graphGroup.add(mesh)
    nodeMeshes.push(mesh)
  })

  props.relations.forEach((relation, index) => {
    const relColor = relationColor(relation)
    const color = new THREE.Color(relColor)
    const lightColor = color.clone().lerp(new THREE.Color(0xefeaff), 0.5)
    const lineStyle = relationLineStyle(relation)
    const lineMaterial =
      lineStyle === 'solid'
        ? new THREE.LineBasicMaterial({
            color,
            transparent: true,
            opacity: 0.55,
            blending: THREE.AdditiveBlending,
            depthWrite: false
          })
        : new THREE.LineDashedMaterial({
            color,
            transparent: true,
            opacity: 0.7,
            blending: THREE.AdditiveBlending,
            depthWrite: false,
            dashSize: lineStyle === 'dotted' ? 0.08 : 0.44,
            gapSize: lineStyle === 'dotted' ? 0.3 : 0.24,
            scale: 1
          })
    const line = new THREE.Line(new THREE.BufferGeometry(), lineMaterial)
    graphGroup.add(line)

    // 发光管体：给连线真实粗细，线型改由沿管长重复的纹理表达
    const tube = new THREE.Mesh(
      new THREE.BufferGeometry(),
      new THREE.MeshBasicMaterial({
        color,
        map: createEdgeStripTexture(lineStyle),
        transparent: true,
        opacity: 0.42,
        blending: THREE.AdditiveBlending,
        depthWrite: false
      })
    )
    graphGroup.add(tube)

    // 能量流：套在管体外的亮带，沿起点 → 终点持续奔跑
    const band = new THREE.Mesh(
      new THREE.BufferGeometry(),
      new THREE.MeshBasicMaterial({
        color: lightColor,
        map: createEnergyBandTexture(),
        transparent: true,
        opacity: 0.85,
        blending: THREE.AdditiveBlending,
        depthWrite: false
      })
    )
    graphGroup.add(band)

    const arrow = new THREE.Mesh(
      new THREE.ConeGeometry(0.1, 0.3, 10),
      new THREE.MeshBasicMaterial({
        color,
        transparent: true,
        opacity: 0.9,
        depthWrite: false
      })
    )
    graphGroup.add(arrow)

    const particleCount = 14
    const particlePositions = new Float32Array(particleCount * 3)
    const particleGeometry = new THREE.BufferGeometry()
    particleGeometry.setAttribute('position', new THREE.BufferAttribute(particlePositions, 3))
    const particles = new THREE.Points(
      particleGeometry,
      new THREE.PointsMaterial({
        color,
        map: dotTexture,
        size: 0.17,
        transparent: true,
        opacity: 0.95,
        blending: THREE.AdditiveBlending,
        depthWrite: false,
        sizeAttenuation: true
      })
    )
    graphGroup.add(particles)

    // 彗星头：沿线奔跑的亮点，强化方向感
    const comet = new THREE.Sprite(
      new THREE.SpriteMaterial({
        map: glowTexture,
        color: lightColor,
        transparent: true,
        opacity: 0.95,
        blending: THREE.AdditiveBlending,
        depthWrite: false
      })
    )
    comet.scale.set(0.62, 0.62, 1)
    comet.renderOrder = 6
    graphGroup.add(comet)

    const labelSprite = createRelationLabelSprite(relation, relColor)
    graphGroup.add(labelSprite)

    const flow = {
      relation,
      line,
      tube,
      band,
      arrow,
      particles,
      comet,
      labelSprite,
      count: particleCount,
      offset: Math.random(),
      speed: 0.07 + Math.random() * 0.05,
      bandOffset: Math.random(),
      bandSpeed: 0.09 + Math.random() * 0.06,
      period: lineStyle === 'solid' ? 0 : lineStyle === 'dotted' ? 0.42 : 0.74,
      index,
      curve: null
    }
    line.userData.flow = flow
    edgeFlows.push(flow)
    updateEdgeFlow(flow)
  })

  frameGraph()
  applyFocusStyles()
}

function updateEdgeFlow(flow) {
  const start = nodePositions.get(String(flow.relation.sourceId))
  const end = nodePositions.get(String(flow.relation.targetId))
  if (!start || !end) {
    flow.line.visible = false
    flow.arrow.visible = false
    flow.particles.visible = false
    flow.tube.visible = false
    flow.band.visible = false
    return
  }
  flow.line.visible = true
  flow.arrow.visible = true
  flow.particles.visible = true
  flow.tube.visible = true
  flow.band.visible = true
  const mid = start.clone().add(end).multiplyScalar(0.5)
  const direction = end.clone().sub(start)
  const offset = new THREE.Vector3(
    -direction.z,
    0.9 + (flow.index % 3) * 0.35,
    direction.x
  )
    .normalize()
    .multiplyScalar(1.2)
  mid.add(offset)
  flow.curve = new THREE.QuadraticBezierCurve3(start.clone(), mid, end.clone())
  flow.line.geometry.dispose()
  flow.line.geometry = new THREE.BufferGeometry().setFromPoints(flow.curve.getPoints(72))
  if (flow.line.material.isLineDashedMaterial) flow.line.computeLineDistances()

  const length = flow.curve.getLength()
  const repeat = flow.period > 0 ? Math.max(1, Math.round(length / flow.period)) : 1
  flow.tube.geometry.dispose()
  flow.tube.geometry = new THREE.TubeGeometry(flow.curve, 56, 0.03, 6, false)
  flow.tube.material.map.repeat.set(repeat, 1)
  flow.band.geometry.dispose()
  flow.band.geometry = new THREE.TubeGeometry(flow.curve, 56, 0.055, 6, false)
  flow.band.material.map.repeat.set(Math.max(1, Math.round(length / 3.6)), 1)

  const arrowPoint = flow.curve.getPoint(0.88)
  const tangent = flow.curve.getTangent(0.88).normalize()
  flow.arrow.position.copy(arrowPoint)
  flow.arrow.quaternion.setFromUnitVectors(new THREE.Vector3(0, 1, 0), tangent)
  if (flow.labelSprite) flow.labelSprite.position.copy(flow.curve.getPoint(0.5))
}

function updateEdges() {
  edgeFlows.forEach(updateEdgeFlow)
}

function frameGraph() {
  if (!nodePositions.size) return
  const box = new THREE.Box3().setFromPoints([...nodePositions.values()])
  const center = box.getCenter(new THREE.Vector3())
  const size = box.getSize(new THREE.Vector3())
  const radius = Math.max(size.length() / 2, 4.2)
  const fov = (camera.fov * Math.PI) / 180
  const distance = (radius / Math.tan(fov / 2)) * 1.18
  const lift = distance * 0.08
  camera.position.set(center.x, center.y + distance * 0.24 + lift, center.z + distance)
  controls.target.set(center.x, center.y + lift, center.z)
  controls.update()
}

function currentPositionsPayload() {
  const positions = {}
  nodePositions.forEach((position, id) => {
    positions[id] = {
      x: Number(position.x.toFixed(4)),
      y: Number(position.y.toFixed(4)),
      z: Number(position.z.toFixed(4))
    }
  })
  return positions
}

function applyLayout(data) {
  layoutVersion.value = data.version || 0
  serverPositions = data.positions || {}
  pinnedIds.value = new Set((data.pinnedIds || []).map(String))
  if (data.scope) layoutScope.value = data.scope
}

async function loadLayout() {
  syncState.value = 'loading'
  try {
    const data = await getRelationLayout(props.worldId, layoutScope.value)
    applyLayout(data)
    syncState.value = 'synced'
  } catch (error) {
    serverPositions = {}
    pinnedIds.value = new Set()
    syncState.value = 'error'
  } finally {
    layoutReady.value = true
  }
}

async function saveLayout() {
  if (!layoutReady.value) return
  syncState.value = 'saving'
  try {
    const data = await saveRelationLayout(
      props.worldId,
      {
        positions: currentPositionsPayload(),
        pinnedIds: [...pinnedIds.value].map(Number),
        version: layoutVersion.value
      },
      layoutScope.value
    )
    applyLayout(data)
    syncState.value = 'synced'
  } catch (error) {
    if (error?.response?.status === 409) {
      ElMessage.warning('布局已被其他成员更新，正在重新加载')
      await loadLayout()
      buildGraph()
      return
    }
    syncState.value = 'error'
    ElMessage.error('3D 布局保存失败，请检查网络后重试')
  }
}

async function resetLayout() {
  try {
    await resetRelationLayout(props.worldId, layoutScope.value)
    layoutVersion.value = 0
    serverPositions = {}
    pinnedIds.value = new Set()
    buildGraph()
    syncState.value = 'synced'
    ElMessage.success('已恢复力导向自动布局')
  } catch {
    ElMessage.error('重置布局失败')
  }
}

function autoLayout() {
  const positions = computeForceLayout(true)
  nodePositions = positions
  nodeMeshes.forEach((mesh) => {
    const position = positions.get(String(mesh.userData.character.id))
    if (position) mesh.position.copy(position)
  })
  updateEdges()
  frameGraph()
  applyFocusStyles()
  saveLayout()
  ElMessage.success('已按阵营力导向整理，正在同步布局')
}

function unlockAll() {
  pinnedIds.value = new Set()
  nodeMeshes.forEach((mesh) => {
    if (mesh.userData.pinRing) mesh.userData.pinRing.visible = false
  })
  saveLayout()
  ElMessage.success('已解除全部钉住')
}

async function switchScope(scope) {
  if (layoutScope.value === scope) return
  layoutScope.value = scope
  layoutReady.value = false
  layoutVersion.value = 0
  serverPositions = {}
  pinnedIds.value = new Set()
  await loadLayout()
  buildGraph()
  ElMessage.success(scope === 'TEAM' ? '已切换到团队布局' : '已切换到我的布局')
}

async function openHistory() {
  historyVisible.value = true
  historyLoading.value = true
  try {
    historyRows.value = await getRelationLayoutHistory(props.worldId, layoutScope.value)
  } finally {
    historyLoading.value = false
  }
}

async function restoreHistory(item) {
  try {
    const data = await restoreRelationLayout(props.worldId, item.id, layoutScope.value)
    applyLayout(data)
    buildGraph()
    syncState.value = 'synced'
    historyVisible.value = false
    ElMessage.success('已恢复历史布局')
  } catch {
    ElMessage.error('恢复历史布局失败')
  }
}

function onLayoutCommand(command) {
  if (command === 'team') switchScope('TEAM')
  else if (command === 'personal') switchScope('PERSONAL')
  else if (command === 'auto') autoLayout()
  else if (command === 'unlock') unlockAll()
  else if (command === 'reset') resetLayout()
  else if (command === 'history') openHistory()
}

// 估算标签宽度：中文按 12.5px，其余按 6.5px
function estimateLabelWidth(character, degree) {
  const name = character?.name || ''
  let width = 36
  for (let i = 0; i < name.length; i += 1) {
    width += name.charCodeAt(i) > 255 ? 12.5 : 6.5
  }
  if (degree > 0) width += 18
  return width
}

// 标签避让：在屏幕空间把互相压住的标签依次向上错开
function declutterLabels() {
  const host = canvasHost.value
  if (!host) return
  const rect = host.getBoundingClientRect()
  if (!rect.width || !rect.height) return

  const fovRad = (camera.fov * Math.PI) / 180
  const placed = []
  const sorted = [...nodeMeshes].sort(
    (a, b) => camera.position.distanceToSquared(a.position) - camera.position.distanceToSquared(b.position)
  )

  sorted.forEach((mesh) => {
    const label = mesh.children.find((child) => child.isCSS2DObject)
    if (!label?.element) return

    const projected = mesh.position.clone().project(camera)
    if (projected.z > 1) {
      label.element.style.opacity = '0'
      return
    }

    const distance = camera.position.distanceTo(mesh.position)
    const visibleHeight = 2 * distance * Math.tan(fovRad / 2)
    const scale = mesh.scale.x || 1
    const baseY = mesh.userData.labelBaseY || 1.62
    const defaultOffsetPx = ((baseY * scale) / visibleHeight) * rect.height

    const sx = ((projected.x + 1) / 2) * rect.width
    const sy = ((1 - projected.y) / 2) * rect.height - defaultOffsetPx
    const width = estimateLabelWidth(mesh.userData.character, mesh.userData.degree)
    const height = 28

    let lift = 0
    for (let guard = 0; guard < 4; guard += 1) {
      const box = {
        x1: sx - width / 2,
        x2: sx + width / 2,
        y1: sy - lift - height,
        y2: sy - lift
      }
      const hit = placed.find(
        (p) => !(box.x2 < p.x1 || box.x1 > p.x2 || box.y2 < p.y1 || box.y1 > p.y2)
      )
      if (!hit) {
        placed.push(box)
        break
      }
      lift += height + 4
    }

    // 避让只移动标签的屏幕位置，不能把 CSS2DObject 的世界坐标抬高：
    // 否则很小的像素位移会被换算成巨大的世界坐标，标签会跑到相机后面消失。
    label.position.set(0, baseY, 0)
    label.element.style.marginTop = lift > 0 ? `-${lift}px` : ''

    const dim = mesh.userData.dimFactor ?? 1
    const fade = Math.max(0.4, Math.min(1, 1 - (distance - 18) / 28))
    label.element.style.opacity = String(dim < 1 ? dim * fade : fade)
  })
}

// 入场缓动：节点依次从中心绽放
function introScale(mesh) {
  const delay = mesh.userData.introDelay || 0
  const local = Math.min(Math.max((introProgress - delay) / 0.85, 0), 1)
  if (local <= 0) return 0.001
  const c1 = 1.70158
  const c3 = c1 + 1
  const t = local - 1
  return 1 + c3 * t * t * t + c1 * t * t
}

function animate() {
  frameId = requestAnimationFrame(animate)
  const delta = clock.getDelta()
  const elapsed = clock.elapsedTime
  introProgress = Math.min(1, introProgress + delta / 1.6)

  if (starField) {
    starField.children.forEach((points, layerIndex) => {
      points.rotation.y = elapsed * (0.012 + layerIndex * 0.007)
    })
    starField.rotation.x = Math.sin(elapsed * 0.06) * 0.05
  }

  nodeMeshes.forEach((mesh, index) => {
    // 晶体始终朝向相机，再叠一层缓慢摆动，让各个切面轮流接住高光
    wobbleEuler.set(
      Math.sin(elapsed * 0.7 + index * 1.7) * 0.15,
      Math.cos(elapsed * 0.52 + index * 1.1) * 0.2,
      Math.sin(elapsed * 0.33 + index * 0.9) * 0.07
    )
    mesh.quaternion.copy(camera.quaternion).multiply(tempSpinB.setFromEuler(wobbleEuler))
    const pulse = 1 + Math.sin(elapsed * 1.6 + index * 1.2) * 0.035
    mesh.scale.setScalar((mesh.userData.baseScale || 1) * pulse * introScale(mesh))

    const orbit = mesh.userData.orbitRing
    if (orbit) {
      tempSpin.setFromAxisAngle(Z_AXIS, elapsed * 0.4 + index * 0.7)
      orbit.quaternion
        .copy(tempQuat.copy(mesh.quaternion).invert())
        .multiply(mesh.userData.orbitTilt)
        .multiply(tempSpin)
      const satellite = mesh.userData.satellite
      if (satellite) {
        const angle = elapsed * 0.9 + index * 1.3
        satellite.position.set(Math.cos(angle) * 1.46, Math.sin(angle) * 1.46, 0)
      }
    }

  })

  declutterLabels()

  edgeFlows.forEach((flow) => {
    if (!flow.curve) return
    const array = flow.particles.geometry.attributes.position.array
    for (let i = 0; i < flow.count; i += 1) {
      const t = (elapsed * flow.speed + flow.offset + i / flow.count) % 1
      const point = flow.curve.getPoint(t)
      array[i * 3] = point.x
      array[i * 3 + 1] = point.y
      array[i * 3 + 2] = point.z
    }
    flow.particles.geometry.attributes.position.needsUpdate = true
    if (flow.band) {
      flow.band.material.map.offset.x = -((elapsed * flow.bandSpeed + flow.bandOffset) % 1)
    }
    if (flow.comet) {
      const head = (elapsed * flow.speed * 1.35 + flow.offset) % 1
      flow.comet.position.copy(flow.curve.getPoint(head))
    }
  })

  if (bokehPass?.uniforms?.focus) {
    bokehPass.uniforms.focus.value = camera.position.distanceTo(controls.target)
  }

  controls.update()
  composer.render()
  labelRenderer.render(scene, camera)
}

function setPointer(event) {
  const rect = renderer.domElement.getBoundingClientRect()
  pointer.x = ((event.clientX - rect.left) / rect.width) * 2 - 1
  pointer.y = -((event.clientY - rect.top) / rect.height) * 2 + 1
}

function pickNode(event) {
  setPointer(event)
  raycaster.setFromCamera(pointer, camera)
  const targets = []
  nodeMeshes.forEach((mesh) => {
    targets.push(mesh)
    if (mesh.userData.hitMesh) targets.push(mesh.userData.hitMesh)
  })
  const intersections = raycaster.intersectObjects(targets, false)
  if (intersections.length === 0) return null
  const hit = intersections[0].object
  return nodeMeshes.find((mesh) => mesh === hit || mesh.userData.hitMesh === hit) || null
}

function pickEdge(event) {
  setPointer(event)
  raycaster.setFromCamera(pointer, camera)
  const lines = edgeFlows.map((flow) => flow.line).filter((line) => line.visible)
  const intersections = raycaster.intersectObjects(lines, false)
  if (intersections.length === 0) return null
  const line = intersections[0].object
  return edgeFlows.find((flow) => flow.line === line) || null
}

function setNodeOpacity(mesh, opacity) {
  mesh.material.transparent = true
  mesh.material.opacity = opacity
  mesh.userData.dimFactor = opacity
  const label = mesh.children.find((child) => child.isCSS2DObject)
  if (label?.element) label.element.style.opacity = opacity < 1 ? '0.25' : '1'
  if (mesh.userData.opacityTargets) {
    mesh.userData.opacityTargets.forEach((target) => {
      target.material.opacity = target.baseOpacity * (opacity < 1 ? opacity : 1)
    })
  }
  if (mesh.userData.pinRing) {
    mesh.userData.pinRing.material.opacity = opacity < 1 ? 0.12 : 0.8
  }
  if (mesh.userData.satellite) {
    mesh.userData.satellite.material.opacity = opacity < 1 ? opacity * 0.6 : 0.9
  }
  if (mesh.userData.rim) {
    const base = mesh.userData.rimBase ?? 0.85
    mesh.userData.rim.material.uniforms.uIntensity.value = opacity < 1 ? base * opacity : base
  }
}

function applyFocusStyles() {
  const focusId = selected.value ? String(selected.value.id) : null
  const relatedNodeIds = new Set()
  if (focusId) {
    relatedNodeIds.add(focusId)
    edgeFlows.forEach((flow) => {
      if (String(flow.relation.sourceId) === focusId) relatedNodeIds.add(String(flow.relation.targetId))
      if (String(flow.relation.targetId) === focusId) relatedNodeIds.add(String(flow.relation.sourceId))
    })
  }

  nodeMeshes.forEach((mesh) => {
    const id = String(mesh.userData.character.id)
    setNodeOpacity(mesh, !focusId || relatedNodeIds.has(id) ? 1 : 0.2)
  })

  edgeFlows.forEach((flow) => {
    const connected =
      !focusId ||
      String(flow.relation.sourceId) === focusId ||
      String(flow.relation.targetId) === focusId
    const hovered = flow === hoveredFlow
    flow.line.material.opacity = hovered ? 1 : connected ? (focusId ? 0.68 : 0.55) : 0.04
    flow.tube.material.opacity = hovered ? 0.9 : connected ? (focusId ? 0.8 : 0.42) : 0.04
    flow.band.material.opacity = hovered ? 1 : connected ? 0.85 : 0.03
    flow.particles.material.opacity = hovered ? 1 : connected ? 0.95 : 0.05
    flow.particles.material.size = hovered ? 0.26 : 0.16
    flow.arrow.material.opacity = hovered ? 1 : connected ? 0.9 : 0.04
    if (flow.comet) {
      flow.comet.material.opacity = hovered ? 1 : connected ? 0.85 : 0.04
      flow.comet.scale.setScalar(hovered ? 0.88 : 0.62)
    }
    if (flow.labelSprite) flow.labelSprite.visible = hovered
  })
}

function clearSelection() {
  selected.value = null
  relationInfo.value = null
  if (selectedMesh) {
    selectedMesh.material.emissiveIntensity = BASE_EMISSIVE
    if (selectedMesh.userData.selectionRing) selectedMesh.userData.selectionRing.visible = false
    setLabelActive(selectedMesh, false)
  }
  selectedMesh = null
  hoveredFlow = null
  applyFocusStyles()
}

function selectMesh(mesh) {
  if (selectedMesh && selectedMesh !== mesh) {
    selectedMesh.material.emissiveIntensity = BASE_EMISSIVE
    if (selectedMesh.userData.selectionRing) selectedMesh.userData.selectionRing.visible = false
    setLabelActive(selectedMesh, false)
  }
  selectedMesh = mesh
  relationInfo.value = null
  if (mesh) {
    mesh.material.emissiveIntensity = SELECT_EMISSIVE
    if (mesh.userData.selectionRing) mesh.userData.selectionRing.visible = true
    setLabelActive(mesh, true)
    selected.value = mesh.userData.character
  } else {
    selected.value = null
  }
  applyFocusStyles()
}

function setHoveredFlow(flow) {
  if (hoveredFlow === flow) return
  hoveredFlow = flow
  relationInfo.value = flow ? flow.relation : null
  applyFocusStyles()
}

function clampPosition(position) {
  position.x = Math.min(Math.max(position.x, -12), 12)
  position.y = Math.min(Math.max(position.y, -4.5), 4.5)
  position.z = Math.min(Math.max(position.z, -12), 12)
  return position
}

function onPointerDown(event) {
  pointerDown = { x: event.clientX, y: event.clientY }
  const mesh = pickNode(event)
  if (!mesh) return

  dragging = { mesh, character: mesh.userData.character }
  dragMoved = false
  dragPointerStart = { x: event.clientX, y: event.clientY }
  controls.enabled = false
  renderer.domElement.setPointerCapture?.(event.pointerId)

  const normal = camera.getWorldDirection(new THREE.Vector3()).negate()
  dragPlane = new THREE.Plane().setFromNormalAndCoplanarPoint(normal, mesh.position)
  const intersection = new THREE.Vector3()
  raycaster.ray.intersectPlane(dragPlane, intersection)
  dragOffset = mesh.position.clone().sub(intersection)
  renderer.domElement.style.cursor = 'grabbing'
}

function finishDrag(event) {
  if (!dragging) return
  const wasDragged = dragMoved
  const mesh = dragging.mesh
  const characterId = String(dragging.character.id)
  dragging = null
  dragPlane = null
  dragOffset = null
  dragPointerStart = null
  dragMoved = false
  pointerDown = null
  controls.enabled = true
  if (event && event.pointerId !== undefined) {
    renderer.domElement.releasePointerCapture?.(event.pointerId)
  }
  renderer.domElement.style.cursor = 'grab'
  if (wasDragged) {
    pinnedIds.value = new Set([...pinnedIds.value, characterId])
    if (mesh.userData.pinRing) mesh.userData.pinRing.visible = true
    applyFocusStyles()
    saveLayout()
  } else {
    selectMesh(mesh)
  }
}

function onPointerUp(event) {
  if (dragging) {
    finishDrag(event)
    return
  }
  if (!pointerDown) return
  const moved = Math.hypot(event.clientX - pointerDown.x, event.clientY - pointerDown.y)
  pointerDown = null
  if (moved > 5) return
  const mesh = pickNode(event)
  if (mesh) {
    selectMesh(mesh)
    return
  }
  const flow = pickEdge(event)
  if (flow) {
    setHoveredFlow(flow)
    return
  }
  clearSelection()
}

function onPointerCancel(event) {
  if (dragging) finishDrag(event)
}

function onPointerLeave() {
  if (dragging) return
  if (hoveredMesh && hoveredMesh !== selectedMesh) {
    hoveredMesh.material.emissiveIntensity = BASE_EMISSIVE
    setLabelActive(hoveredMesh, false)
  }
  hoveredMesh = null
  setHoveredFlow(null)
  renderer.domElement.style.cursor = 'default'
}

function onPointerMove(event) {
  if (dragging) {
    if (
      !dragMoved &&
      Math.hypot(event.clientX - dragPointerStart.x, event.clientY - dragPointerStart.y) > 4
    ) {
      dragMoved = true
    }
    setPointer(event)
    raycaster.setFromCamera(pointer, camera)
    const intersection = new THREE.Vector3()
    if (raycaster.ray.intersectPlane(dragPlane, intersection)) {
      const next = clampPosition(intersection.add(dragOffset))
      dragging.mesh.position.copy(next)
      nodePositions.set(String(dragging.character.id), next.clone())
      updateEdges()
      applyFocusStyles()
    }
    return
  }

  const mesh = pickNode(event)
  if (hoveredMesh && hoveredMesh !== mesh) {
    hoveredMesh.material.emissiveIntensity = hoveredMesh === selectedMesh ? SELECT_EMISSIVE : BASE_EMISSIVE
    if (hoveredMesh !== selectedMesh) setLabelActive(hoveredMesh, false)
  }
  hoveredMesh = mesh
  if (mesh && mesh !== selectedMesh) {
    mesh.material.emissiveIntensity = HOVER_EMISSIVE
    setLabelActive(mesh, true)
  }
  if (!mesh) {
    const flow = pickEdge(event)
    setHoveredFlow(flow)
  } else {
    setHoveredFlow(null)
  }
  renderer.domElement.style.cursor = mesh ? 'grab' : hoveredFlow ? 'pointer' : 'default'
}

function onResize() {
  if (!container.value || !renderer) return
  const width = container.value.clientWidth || 1
  const height = container.value.clientHeight || 1
  camera.aspect = width / height
  camera.updateProjectionMatrix()
  renderer.setSize(width, height)
  labelRenderer.setSize(width, height)
  if (composer) composer.setSize(width, height)
}

function toggleRotate() {
  autoRotate.value = !autoRotate.value
  controls.autoRotate = autoRotate.value
}

function toggleBloom() {
  bloomEnabled.value = !bloomEnabled.value
  if (bloomPass) bloomPass.enabled = bloomEnabled.value
}

function toggleDof() {
  dofEnabled.value = !dofEnabled.value
  if (bokehPass) bokehPass.enabled = dofEnabled.value
}

function resetView() {
  frameGraph()
}

function formatTime(value) {
  return value ? String(value).replace('T', ' ').slice(0, 16) : '-'
}

function connectRealtime() {
  if (closedByUser || !props.worldId) return
  const token = localStorage.getItem('ocreate_user_token')
  if (!token) return
  const protocol = location.protocol === 'https:' ? 'wss:' : 'ws:'
  try {
    socket = new WebSocket(
      `${protocol}//${location.host}/ws/relation-layout?worldId=${encodeURIComponent(
        props.worldId
      )}&token=${encodeURIComponent(token)}`
    )
  } catch {
    return
  }
  socket.onopen = () => {
    if (syncState.value === 'offline') {
      syncState.value = 'synced'
    }
  }
  socket.onmessage = (event) => {
    try {
      const message = JSON.parse(event.data)
      if (message.type !== 'layout' || !message.data) return
      const data = message.data
      if (data.viewType && data.viewType !== '3D') return
      if (data.scope !== layoutScope.value) return
      if (data.updatedBy && Number(data.updatedBy) === Number(auth.user?.id)) return
      if (dragging) {
        pendingRemoteLayout = data
        return
      }
      applyLayout(data)
      buildGraph()
      syncState.value = 'synced'
      ElMessage.info('其他成员更新了 3D 布局')
    } catch {
      // ignore malformed messages
    }
  }
  socket.onclose = () => {
    if (closedByUser) return
    syncState.value = 'offline'
    reconnectTimer = window.setTimeout(connectRealtime, 3000)
  }
  socket.onerror = () => {
    socket?.close()
  }
}

function disposeScene() {
  closedByUser = true
  if (reconnectTimer) window.clearTimeout(reconnectTimer)
  if (socket) socket.close()
  cancelAnimationFrame(frameId)
  if (resizeObserver) resizeObserver.disconnect()
  if (composer) composer.dispose?.()
  if (bloomPass) bloomPass.dispose?.()
  if (bokehPass) bokehPass.dispose?.()
  if (renderer) {
    renderer.domElement.removeEventListener('pointerdown', onPointerDown)
    renderer.domElement.removeEventListener('pointerup', onPointerUp)
    renderer.domElement.removeEventListener('pointercancel', onPointerCancel)
    renderer.domElement.removeEventListener('pointermove', onPointerMove)
    renderer.domElement.removeEventListener('pointerleave', onPointerLeave)
    renderer.dispose()
  }
  if (controls) controls.dispose()
  if (scene?.environment) scene.environment.dispose()
  if (graphGroup) {
    graphGroup.traverse((object) => {
      if (object.geometry) object.geometry.dispose()
      if (object.material) {
        if (Array.isArray(object.material)) object.material.forEach((material) => material.dispose())
        else object.material.dispose()
      }
    })
  }
  if (starField) {
    starField.traverse((object) => {
      if (object.geometry) object.geometry.dispose()
      if (object.material) object.material.dispose()
    })
  }
  if (platform) {
    platform.traverse((object) => {
      if (object.geometry) object.geometry.dispose()
      if (object.material) object.material.dispose()
    })
  }
  if (galaxyDome) {
    galaxyDome.geometry.dispose()
    if (galaxyDome.material.map) galaxyDome.material.map.dispose()
    galaxyDome.material.dispose()
  }
  if (glowTexture) glowTexture.dispose()
  if (starRayTexture) starRayTexture.dispose()
  if (dotTexture) dotTexture.dispose()
  if (canvasHost.value) canvasHost.value.innerHTML = ''
}

watch(
  () => [props.characters, props.relations],
  () => {
    if (layoutReady.value) buildGraph()
  },
  { deep: true }
)

onMounted(async () => {
  initScene()
  await loadLayout()
  buildGraph()
  connectRealtime()
})

onBeforeUnmount(disposeScene)
</script>

<style scoped>
.relation-3d {
  position: relative;
  width: 100%;
  height: 100%;
  min-height: 420px;
  overflow: hidden;
  /* 透明底：由外层 .oc-graph-wrap 的金线 + 星云渐变 + 星点提供背景 */
  background: transparent;
}

.vignette {
  position: absolute;
  inset: 0;
  z-index: 1;
  pointer-events: none;
  background: radial-gradient(ellipse at 50% 45%, transparent 44%, rgba(5, 4, 12, 0.45) 100%);
}

.legend-panel {
  position: absolute;
  left: 16px;
  top: 62px;
  z-index: 3;
  display: flex;
  flex-direction: column;
  gap: 5px;
  padding: 12px 14px;
  border-radius: 12px;
  border: 1px solid var(--line);
  background: rgba(10, 8, 26, 0.82);
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(10px);
  pointer-events: none;
}

.legend-title {
  margin-bottom: 2px;
  color: var(--gold-3);
  font-family: var(--mono);
  font-size: 9px;
  letter-spacing: 0.16em;
  text-transform: uppercase;
}

.legend-item {
  display: flex;
  align-items: center;
  gap: 8px;
  color: var(--tx-2);
  font-size: 11px;
}

.legend-line {
  width: 18px;
  height: 0;
  flex: 0 0 auto;
  border-top: 2px solid var(--line-2);
}

.legend-line.is-dashed {
  border-top-style: dashed;
}

.legend-line.is-dotted {
  border-top-style: dotted;
}

.legend-name {
  min-width: 34px;
}

.legend-count {
  color: var(--tx-3);
  font-family: var(--mono);
  font-size: 10px;
}

.canvas-host {
  position: absolute;
  inset: 0;
}

.hud {
  position: absolute;
  top: 14px;
  left: 14px;
  right: 14px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  pointer-events: none;
  z-index: 2;
}

.hud-badge {
  display: flex;
  align-items: center;
  gap: 7px;
  padding: 8px 12px;
  border-radius: 10px;
  color: var(--tx-2);
  background: rgba(10, 8, 26, 0.82);
  border: 1px solid var(--line-2);
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(10px);
  font-size: 11px;
  letter-spacing: 0.03em;
  flex-wrap: wrap;
}

.live-dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: var(--cyan);
  box-shadow: 0 0 10px var(--cyan);
}

.hud-hint {
  margin-left: 2px;
  padding-left: 8px;
  border-left: 1px solid var(--line);
  color: var(--tx-3);
  font-size: 10px;
}

.scope-pill,
.pin-pill {
  padding: 2px 7px;
  border-radius: 999px;
  border: 1px solid rgba(79, 209, 232, 0.28);
  background: rgba(79, 209, 232, 0.08);
  color: var(--cyan);
  font-size: 10px;
}

.pin-pill {
  border-color: var(--gold-line);
  background: var(--gold-soft);
  color: var(--gold-2);
}

.sync-state {
  padding: 2px 7px;
  border-radius: 999px;
  border: 1px solid var(--line-2);
  color: var(--tx-3);
  font-size: 10px;
}

.sync-state.synced {
  color: var(--mint);
  border-color: rgba(94, 234, 212, 0.3);
  background: rgba(94, 234, 212, 0.08);
}

.sync-state.saving,
.sync-state.loading {
  color: var(--amber);
  border-color: rgba(245, 185, 113, 0.3);
  background: rgba(245, 185, 113, 0.08);
}

.sync-state.error,
.sync-state.offline {
  color: var(--rose);
  border-color: rgba(244, 114, 182, 0.3);
  background: rgba(244, 114, 182, 0.08);
}

.hud-actions {
  display: flex;
  align-items: center;
  gap: 8px;
  pointer-events: auto;
  flex-wrap: wrap;
  justify-content: flex-end;
}

/* 工具按钮对齐原型 .oc-gtool：深色半透明底 + 细描边，激活态金色描边 */
.hud-actions :deep(.el-button) {
  height: auto;
  margin-left: 0;
  padding: 8px 12px;
  border-radius: 10px;
  border: 1px solid var(--line-2);
  background: rgba(10, 8, 26, 0.82);
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(10px);
  color: var(--tx-2);
  font-size: 11px;
  transition: all 0.2s var(--ease);
}

.hud-actions :deep(.el-button:hover),
.hud-actions :deep(.el-button:focus) {
  color: var(--tx-1);
  border-color: var(--gold-line);
  background: rgba(18, 15, 38, 0.9);
}

.hud-actions :deep(.el-button.on) {
  color: var(--gold-2);
  border-color: var(--gold-line);
  background: rgba(217, 183, 120, 0.1);
}

.info-card,
.relation-card {
  position: absolute;
  bottom: 18px;
  width: 270px;
  padding: 15px 16px;
  border-radius: 14px;
  color: var(--tx-1);
  background: rgba(10, 8, 26, 0.86);
  border: 1px solid var(--line-2);
  box-shadow: 0 18px 48px rgba(0, 0, 0, 0.55);
  backdrop-filter: blur(12px);
  -webkit-backdrop-filter: blur(12px);
  z-index: 2;
}

.info-card {
  left: 18px;
}

.relation-card {
  right: 18px;
  border-color: var(--gold-line);
}

.info-close {
  position: absolute;
  top: 8px;
  right: 10px;
  border: 0;
  background: transparent;
  color: var(--tx-3);
  font-size: 20px;
  cursor: pointer;
  transition: color 0.2s var(--ease);
}

.info-close:hover {
  color: var(--gold-2);
}

.info-name {
  color: var(--gold-2);
  font-family: var(--serif);
  font-size: 17px;
  font-weight: 700;
  letter-spacing: 0.04em;
}

.info-role {
  margin-top: 3px;
  color: var(--cyan);
  font-size: 12px;
}

.info-card p,
.relation-card p {
  margin: 10px 0 0;
  color: var(--tx-2);
  font-size: 12px;
  line-height: 1.75;
}

.pinned-tip {
  margin-top: 9px;
  color: var(--gold-2);
  font-size: 11px;
}

.relation-type {
  color: var(--gold-2);
  font-family: var(--mono);
  font-size: 10px;
  letter-spacing: 0.14em;
  text-transform: uppercase;
}

.relation-label {
  margin-top: 4px;
  color: var(--tx-1);
  font-family: var(--serif);
  font-size: 17px;
  font-weight: 700;
}

.empty {
  position: absolute;
  inset: 0;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: var(--tx-2);
  background: rgba(5, 4, 12, 0.78);
  z-index: 3;
}

.empty-title {
  color: var(--gold-2);
  font-family: var(--serif);
  font-size: 17px;
  font-weight: 700;
}

.empty-sub {
  margin-top: 6px;
  color: var(--tx-3);
  font-size: 12px;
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
  font-family: var(--serif);
  font-size: 13px;
  font-weight: 700;
  color: var(--tx-1);
}

.history-scope {
  margin-left: 6px;
  padding: 1px 6px;
  border-radius: 999px;
  border: 1px solid var(--gold-line);
  background: var(--gold-soft);
  color: var(--gold-2);
  font-size: 10px;
  font-weight: 500;
}

.history-meta,
.history-count {
  margin-top: 3px;
  color: var(--tx-3);
  font-size: 11px;
}

@media (max-width: 800px) {
  .relation-3d {
    min-height: 470px;
  }
  .legend-panel {
    display: none;
  }
  .hud {
    top: 10px;
    left: 10px;
    right: 10px;
    flex-direction: column;
    align-items: flex-start;
    gap: 6px;
  }
  .hud-badge {
    gap: 4px;
    padding: 5px 8px;
    font-size: 9px;
  }
  .hud-hint {
    display: none;
  }
  .hud-actions {
    width: 100%;
    justify-content: flex-start;
    gap: 4px;
  }
  .hud-actions :deep(.el-button) {
    margin-left: 0;
    padding: 5px 8px;
    font-size: 11px;
  }
  .info-card,
  .relation-card {
    width: calc(100% - 36px);
  }
  .relation-card {
    bottom: 190px;
  }
}
</style>
