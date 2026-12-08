<template>
  <div class="pricing">
    <header class="head">
      <h1>免费打底，按次付费，68 元买断</h1>
      <p>价格与权益来自数据库；支付暂未接入，买断与点数由管理员在后台发放。</p>
    </header>

    <div v-loading="loading" class="plans">
      <el-card v-for="plan in plans" :key="plan.code" shadow="never" class="plan">
        <div class="plan-head">
          <div>
            <div class="plan-name">{{ plan.name }}</div>
            <div class="plan-code">{{ plan.code }}</div>
          </div>
          <div class="price">
            <span v-if="Number(plan.price) === 0">免费</span>
            <span v-else>¥{{ Number(plan.price).toFixed(0) }}</span>
          </div>
        </div>
        <ul class="features">
          <li v-for="(value, key) in parseEntitlements(plan.entitlementsJson)" :key="key">
            {{ featureLabel(key, value) }}
          </li>
        </ul>
        <el-button
          class="cta"
          :type="plan.code === 'LIFETIME' ? 'primary' : 'default'"
          disabled
        >
          {{ plan.code === 'LIFETIME' ? '支付暂未接入' : '当前可用' }}
        </el-button>
      </el-card>

      <el-empty v-if="!loading && plans.length === 0" description="暂无计划数据，请检查后端 /public/plans" />
    </div>

    <section class="credits">
      <h2>点数包（AI 与高清导出按次消耗）</h2>
      <div class="credit-grid">
        <el-card v-for="pack in creditPacks" :key="pack.code" shadow="never">
          <div class="credit-name">{{ pack.name }}</div>
          <div class="credit-price">¥{{ Number(pack.price).toFixed(0) }}</div>
          <div class="credit-points">{{ pack.points }} 点</div>
          <el-button disabled>支付暂未接入</el-button>
        </el-card>
        <el-empty v-if="!loading && creditPacks.length === 0" description="暂无点数包数据" />
      </div>
    </section>

    <section class="notes">
      <el-alert
        title="买断买的是功能与授权，不包含无限 AI"
        type="info"
        :closable="false"
        show-icon
      />
      <el-alert
        title="当前不使用 Mock：支付暂未接入；AI 使用真实 DeepSeek Key，缺少 Key 时明确不可用"
        type="warning"
        :closable="false"
        show-icon
      />
    </section>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import request from '@/utils/request'

const loading = ref(false)
const plans = ref([])
const creditPacks = ref([])

const labels = {
  maxWorlds: '世界观数量',
  maxCharacters: '角色数量',
  storageBytes: '云存储',
  watermark: '水印',
  team: '团队协作',
  commercial: '商业授权'
}

function parseEntitlements(json) {
  if (!json) return {}
  try {
    return typeof json === 'string' ? JSON.parse(json) : json
  } catch {
    return {}
  }
}

function featureLabel(key, value) {
  const label = labels[key] || key
  if (typeof value === 'boolean') {
    return `${label}：${value ? '支持' : '不支持'}`
  }
  if (key === 'storageBytes') {
    return `${label}：${Math.round(Number(value) / 1024 / 1024)} MB`
  }
  if (Number(value) === -1) {
    return `${label}：无限`
  }
  return `${label}：${value}`
}

onMounted(async () => {
  loading.value = true
  try {
    const [planData, packData] = await Promise.all([
      request.get('/public/plans'),
      request.get('/public/credit-packs')
    ])
    plans.value = planData
    creditPacks.value = packData
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.pricing {
  max-width: 1100px;
  margin: 0 auto;
  display: flex;
  flex-direction: column;
  gap: 22px;
}

.head h1 {
  margin: 0 0 8px;
  font-size: 26px;
}

.head p {
  margin: 0;
  color: #6b7280;
  font-size: 13px;
}

.plans {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 16px;
  min-height: 220px;
}

.plan {
  border: 1px solid #e5e7eb;
}

.plan-head {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
}

.plan-name {
  font-size: 18px;
  font-weight: 700;
}

.plan-code {
  font-size: 11px;
  color: #9ca3af;
  margin-top: 2px;
}

.price {
  font-size: 26px;
  font-weight: 800;
  color: #6d28d9;
}

.features {
  min-height: 150px;
  margin: 16px 0;
  padding-left: 16px;
  color: #374151;
  font-size: 13px;
  line-height: 1.9;
}

.cta {
  width: 100%;
}

.credits h2 {
  font-size: 18px;
  margin: 0 0 12px;
}

.credit-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 16px;
}

.credit-name {
  font-weight: 700;
}

.credit-price {
  font-size: 24px;
  font-weight: 800;
  color: #6d28d9;
  margin-top: 6px;
}

.credit-points {
  color: #6b7280;
  font-size: 13px;
  margin-bottom: 12px;
}

.notes {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

@media (max-width: 860px) {
  .plans,
  .credit-grid {
    grid-template-columns: 1fr;
  }
}
</style>
