<template>
  <div class="home" :style="themeStyle">
    <section class="hero" :style="heroStyle">
      <div>
        <p class="eyebrow">M0–M3 · 创作与协作已就绪</p>
        <h1>{{ auth.user?.nickname || '创作者' }}，欢迎回到你的世界</h1>
        <p class="sub">
          从世界观、角色、关系图、时间轴、图鉴地图到展示卡，再到 AI 设定检查、点数与团队协作，
          完整创作链路已经打通。支付暂未接入，买断与点数由管理员发放。
        </p>
        <div class="actions">
          <el-button type="primary" @click="$router.push('/worlds')">进入我的世界观</el-button>
          <el-button @click="$router.push('/pricing')">查看定价</el-button>
          <el-button link class="customize" @click="$router.push('/account')">自定义主页外观</el-button>
        </div>
      </div>
      <div class="hero-art">
        <div class="orb orb-a" />
        <div class="orb orb-b" />
        <div class="hero-card">
          <div class="avatar">
            <img v-if="auth.user?.avatarUrl" :src="auth.user.avatarUrl" :alt="auth.user.nickname || 'avatar'" />
            <template v-else>{{ (auth.user?.nickname || 'OC').slice(0, 1) }}</template>
          </div>
          <div>
            <div class="name">{{ auth.user?.nickname || '创作者' }}</div>
            <div class="role">{{ auth.user?.role === 'ADMIN' ? '管理员' : '创作者' }}</div>
          </div>
        </div>
      </div>
    </section>

    <section class="grid">
      <el-card shadow="never">
        <div class="card-head">
          <div class="card-title">创作闭环</div>
          <div class="card-sub">六个阶段，把一个设定推到成品</div>
        </div>
        <ol class="steps">
          <li v-for="(step, index) in steps" :key="step.title">
            <span class="step-index">{{ index + 1 }}</span>
            <span class="step-body">
              <b>{{ step.title }}</b>
              <span>{{ step.desc }}</span>
            </span>
          </li>
        </ol>
      </el-card>

      <el-card shadow="never">
        <div class="card-head">
          <div class="card-title">当前阶段</div>
          <div class="card-sub">M0–M3 已交付能力</div>
        </div>
        <div class="stage">
          <el-tag type="success">M0–M3（支付暂缓）</el-tag>
          <ul>
            <li v-for="item in capabilities" :key="item">
              <span class="check">✓</span>
              <span>{{ item }}</span>
            </li>
          </ul>
        </div>
      </el-card>

      <el-card shadow="never" class="wide">
        <div class="card-head">
          <div class="card-title">下一步</div>
          <div class="card-sub">待排期的体验优化</div>
        </div>
        <p class="muted">
          支付暂缓：订单、支付宝沙箱/微信真实支付、退款需要商户凭证后再接入，不使用 Mock 回调。
          体验优化方向：AI SSE 流式输出、服务端展示卡水印、审计日志、P2 的 3D 与多层级地图。
        </p>
      </el-card>
    </section>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useAuthStore } from '@/stores/auth'
import { hexToRgba, mixHex, themeVars } from '@/utils/theme'

const auth = useAuthStore()

const steps = [
  { title: '建地基', desc: '创建世界观，定下时代与规则' },
  { title: '捏泥人', desc: '角色档案、相册、关系' },
  { title: '连关系', desc: '2D 关系图、时间轴、图鉴地图' },
  { title: '出成品', desc: '展示卡、PNG 导出、公开分享' },
  { title: '做检查', desc: 'AI 一致性检查与灵感追问（按点计费）' },
  { title: '拉团队', desc: '团队工作区、邀请与角色权限' }
]

const capabilities = [
  '双端登录、工作区、世界观/角色 CRUD',
  '关系图、时间轴、图鉴、单层地图',
  '展示卡、公开分享、PNG 导出',
  '点数账户、买断权益、账户中心',
  '团队工作区、邀请与角色权限',
  'AI 一致性检查 / 灵感追问（真实 DeepSeek）'
]

const themeColor = computed(() => auth.user?.themeColor || '#7c3aed')
const homeBackground = computed(() => auth.user?.homeBackground || '')

const themeStyle = computed(() => ({
  ...themeVars(themeColor.value),
  '--theme': themeColor.value,
  '--theme-soft': hexToRgba(themeColor.value, 0.38),
  '--theme-light': mixHex(themeColor.value, '#ffffff', 0.55)
}))

const heroStyle = computed(() => {
  const color = themeColor.value
  if (homeBackground.value) {
    return {
      backgroundImage: `linear-gradient(105deg, rgba(6,10,18,.94) 0%, rgba(6,10,18,.78) 42%, rgba(6,10,18,.42) 100%), url("${homeBackground.value}")`,
      backgroundSize: 'cover',
      backgroundPosition: 'center'
    }
  }
  return {
    background: `radial-gradient(circle at 86% 8%, ${hexToRgba(color, 0.5)}, transparent 42%), linear-gradient(135deg, ${mixHex(color, '#05070d', 0.55)}, #0b1020 72%)`
  }
})
</script>

<style scoped>
.home {
  max-width: 1100px;
  margin: 0 auto;
  display: flex;
  flex-direction: column;
  gap: 18px;
}

.hero {
  display: flex;
  justify-content: space-between;
  gap: 24px;
  background: linear-gradient(135deg, #1f2937, #111827);
  color: #fff;
  border-radius: 18px;
  padding: 32px;
  overflow: hidden;
}

.eyebrow {
  margin: 0 0 8px;
  font-size: 11px;
  letter-spacing: 0.14em;
  text-transform: uppercase;
  color: var(--theme-light, #a78bfa);
}

h1 {
  margin: 0;
  font-size: 28px;
}

.sub {
  max-width: 560px;
  color: #9ca3af;
  font-size: 13px;
  line-height: 1.8;
  margin: 12px 0 20px;
}

.actions {
  display: flex;
  align-items: center;
  gap: 10px;
}

.customize {
  color: rgba(255, 255, 255, 0.72);
}

.hero-art {
  position: relative;
  width: 240px;
  min-width: 200px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.orb {
  position: absolute;
  border-radius: 50%;
  filter: blur(2px);
}

.orb-a {
  width: 160px;
  height: 160px;
  background: var(--theme-soft, rgba(124, 58, 237, 0.35));
  top: -30px;
  right: -20px;
}

.orb-b {
  width: 110px;
  height: 110px;
  background: rgba(59, 130, 246, 0.25);
  bottom: -20px;
  left: 0;
}

.hero-card {
  position: relative;
  display: flex;
  align-items: center;
  gap: 12px;
  background: rgba(255, 255, 255, 0.08);
  border: 1px solid rgba(255, 255, 255, 0.14);
  backdrop-filter: blur(10px);
  padding: 16px;
  border-radius: 14px;
  width: 100%;
}

.avatar {
  width: 44px;
  height: 44px;
  border-radius: 50%;
  background: var(--theme, #7c3aed);
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 700;
  overflow: hidden;
  flex: none;
}

.avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  display: block;
}

.name {
  font-weight: 600;
}

.role {
  font-size: 11px;
  color: #c4b5fd;
}

.grid {
  display: grid;
  grid-template-columns: 1.1fr 1fr;
  gap: 16px;
}

.wide {
  grid-column: 1 / -1;
}

.card-head {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 14px;
}

.card-title {
  font-weight: 800;
  font-size: 16px;
  letter-spacing: 0.01em;
  color: var(--oc-text);
}

.card-sub {
  font-size: 11.5px;
  color: var(--oc-text-3);
}

.steps {
  list-style: none;
  margin: 0;
  padding: 0;
  display: grid;
  gap: 8px;
}

.steps li {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 10px 12px;
  border-radius: 12px;
  border: 1px solid var(--oc-border);
  background: var(--oc-surface-soft);
  transition: border-color 0.2s ease, transform 0.2s ease, background-color 0.2s ease;
}

.steps li:hover {
  transform: translateX(3px);
  border-color: color-mix(in srgb, var(--el-color-primary) 28%, transparent);
  background: color-mix(in srgb, var(--el-color-primary) 5%, #fff);
}

.step-index {
  width: 26px;
  height: 26px;
  flex: 0 0 auto;
  border-radius: 9px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  font-size: 11px;
  font-weight: 800;
  color: var(--el-color-primary);
  background: color-mix(in srgb, var(--el-color-primary) 12%, transparent);
}

.step-body {
  display: flex;
  flex-direction: column;
  gap: 2px;
  min-width: 0;
}

.step-body b {
  font-size: 13.5px;
  color: var(--oc-text);
}

.step-body span {
  font-size: 12px;
  color: var(--oc-text-3);
}

.stage ul {
  list-style: none;
  margin: 14px 0 0;
  padding: 0;
  display: grid;
  gap: 9px;
}

.stage li {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  font-size: 13px;
  line-height: 1.6;
  color: var(--oc-text-2);
}

.check {
  color: #10b981;
  font-weight: 800;
  line-height: 1.5;
}

.muted {
  margin: 0;
  color: var(--oc-text-3);
  font-size: 13px;
  line-height: 1.85;
}

@media (max-width: 860px) {
  .grid {
    grid-template-columns: 1fr;
  }
  .hero {
    flex-direction: column;
  }
  .hero-art {
    width: 100%;
  }
}
</style>
