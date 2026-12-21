<template>
  <canvas ref="canvasRef" class="oc-starfield" aria-hidden="true"></canvas>
  <div class="oc-nebula" :class="{ 'is-black': black }" aria-hidden="true"></div>
</template>

<script setup>
import { computed, onBeforeUnmount, onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'

const route = useRoute()
const canvasRef = ref(null)

// 登录 / 注册页跟随 logo 配色：纯黑底 + logo 黄的星点
const black = computed(() => route.path === '/login' || route.path === '/register')

const TINTS = {
  mixed: ['217,183,120', '176,160,235', '255,255,255'],
  logo: ['254,235,102']
}

let raf = 0
let W = 0
let H = 0
let t = 0
let stars = []
let meteors = []

function pickTint() {
  const palette = black.value ? TINTS.logo : TINTS.mixed
  const roll = Math.random()
  if (palette.length === 1) return palette[0]
  if (roll < 0.15) return palette[0]
  if (roll < 0.45) return palette[1]
  return palette[2]
}

function resize() {
  const canvas = canvasRef.value
  if (!canvas) return
  W = canvas.width = window.innerWidth
  H = canvas.height = window.innerHeight
  const count = Math.min(260, Math.floor((W * H) / 6500))
  stars = Array.from({ length: count }, () => ({
    x: Math.random() * W,
    y: Math.random() * H,
    r: Math.random() * 1.3 + 0.2,
    base: Math.random() * 0.5 + 0.25,
    ph: Math.random() * Math.PI * 2,
    sp: Math.random() * 0.02 + 0.006,
    tint: pickTint()
  }))
}

function spawnMeteor() {
  if (Math.random() < 0.012 && meteors.length < 2) {
    meteors.push({
      x: Math.random() * W * 0.7 + W * 0.2,
      y: -20,
      len: Math.random() * 120 + 80,
      sp: Math.random() * 6 + 7,
      life: 1
    })
  }
}

function draw() {
  const canvas = canvasRef.value
  const ctx = canvas?.getContext('2d')
  if (!ctx) return
  ctx.clearRect(0, 0, W, H)
  t++
  for (const s of stars) {
    const a = s.base + Math.sin(t * s.sp + s.ph) * 0.28
    ctx.beginPath()
    ctx.fillStyle = `rgba(${s.tint},${Math.max(0.05, a)})`
    ctx.arc(s.x, s.y, s.r, 0, Math.PI * 2)
    ctx.fill()
    if (s.r > 1.15) {
      ctx.strokeStyle = `rgba(${s.tint},${Math.max(0.04, a * 0.5)})`
      ctx.lineWidth = 0.6
      ctx.beginPath()
      ctx.moveTo(s.x - 4, s.y)
      ctx.lineTo(s.x + 4, s.y)
      ctx.moveTo(s.x, s.y - 4)
      ctx.lineTo(s.x, s.y + 4)
      ctx.stroke()
    }
  }
  spawnMeteor()
  const meteorRgb = black.value ? '254,235,102' : '240,217,160'
  meteors = meteors.filter((m) => {
    const g = ctx.createLinearGradient(m.x, m.y, m.x - m.len, m.y - m.len * 0.45)
    g.addColorStop(0, `rgba(${meteorRgb},${m.life})`)
    g.addColorStop(1, `rgba(${meteorRgb},0)`)
    ctx.strokeStyle = g
    ctx.lineWidth = 1.6
    ctx.beginPath()
    ctx.moveTo(m.x, m.y)
    ctx.lineTo(m.x - m.len, m.y - m.len * 0.45)
    ctx.stroke()
    m.x -= m.sp
    m.y += m.sp * 0.45
    m.life -= 0.008
    return m.life > 0 && m.y < H
  })
  raf = requestAnimationFrame(draw)
}

onMounted(() => {
  resize()
  window.addEventListener('resize', resize)
  raf = requestAnimationFrame(draw)
})

onBeforeUnmount(() => {
  cancelAnimationFrame(raf)
  window.removeEventListener('resize', resize)
})
</script>

<style>
/* 星空层：z-index:-1 落在 #app 内容之下、body 背景之上 */
.oc-starfield {
  position: fixed;
  inset: 0;
  z-index: -1;
  pointer-events: none;
}

.oc-nebula {
  position: fixed;
  inset: 0;
  z-index: -2;
  pointer-events: none;
  background:
    radial-gradient(900px 620px at 12% 8%, rgba(124, 92, 246, 0.2), transparent 62%),
    radial-gradient(760px 520px at 92% 18%, rgba(79, 209, 232, 0.12), transparent 60%),
    radial-gradient(1000px 700px at 78% 96%, rgba(244, 114, 182, 0.12), transparent 60%),
    radial-gradient(700px 500px at 30% 88%, rgba(217, 183, 120, 0.07), transparent 60%),
    linear-gradient(160deg, #080615, #0a081c 45%, #06050f);
}

.oc-nebula::after {
  content: '';
  position: absolute;
  inset: 0;
  opacity: 0.5;
  background-image:
    radial-gradient(1px 1px at 20% 30%, #fff, transparent),
    radial-gradient(1px 1px at 70% 60%, #fff, transparent);
  background-size:
    180px 180px,
    240px 240px;
}

/* 登录 / 注册：与 logo 一致的纯黑底 */
.oc-nebula.is-black {
  background: #000;
}

.oc-nebula.is-black::after {
  display: none;
}
</style>
