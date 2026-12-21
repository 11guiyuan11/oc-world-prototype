<template>
  <div class="pricing">
    <header class="oc-page-head">
      <div class="head-copy">
        <div class="oc-mini-label">PRICING · 定价与点数</div>
        <h2>免费打底，按次付费，68 元买断</h2>
        <p v-if="paymentConfig.enabled">
          支付宝沙箱支付已启用。支付成功后，买断权益或点数会自动到账。
        </p>
        <p v-else>
          支付宝沙箱支付尚未配置。价格与权益来自数据库，配置凭证后即可在线支付。
        </p>
      </div>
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
            <span v-else>¥{{ formatPrice(plan.price) }}</span>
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
          :loading="creating === plan.code"
          :disabled="planButtonDisabled(plan)"
          @click="buyPlan(plan)"
        >
          {{ planButtonText(plan) }}
        </el-button>
      </el-card>

      <el-empty v-if="!loading && plans.length === 0" description="暂无计划数据，请检查后端 /public/plans" />
    </div>

    <section class="credits">
      <h2>点数包（AI 与高清导出按次消耗）</h2>
      <div class="credit-grid">
        <el-card v-for="pack in creditPacks" :key="pack.code" shadow="never">
          <div class="credit-name">{{ pack.name }}</div>
          <div class="credit-price">¥{{ formatPrice(pack.price) }}</div>
          <div class="credit-points">{{ pack.points }} 点</div>
          <el-button
            :loading="creating === pack.code"
            :disabled="!paymentConfig.enabled"
            @click="buyPack(pack)"
          >
            {{ paymentConfig.enabled ? '立即购买' : '支付未配置' }}
          </el-button>
        </el-card>
        <el-empty v-if="!loading && creditPacks.length === 0" description="暂无点数包数据" />
      </div>
    </section>

    <section v-if="loggedIn" class="recent">
      <div class="section-head">
        <h2>我的订单</h2>
        <el-button link type="primary" @click="loadOrders">刷新</el-button>
      </div>
      <el-table :data="orders" size="small" class="order-table" empty-text="还没有订单">
        <el-table-column prop="orderNo" label="订单号" min-width="190" />
        <el-table-column prop="itemName" label="商品" min-width="130" />
        <el-table-column label="金额" width="90">
          <template #default="{ row }">¥{{ formatPrice(row.amount) }}</template>
        </el-table-column>
        <el-table-column label="状态" width="130">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)" size="small">{{ row.statusText }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="下单时间" min-width="160" />
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button
              v-if="row.status === 'PENDING'"
              link
              type="primary"
              :loading="creating === row.orderNo"
              @click="resumeOrder(row)"
            >
              继续支付
            </el-button>
            <el-button link type="primary" @click="viewOrder(row)">查看</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div v-if="orderTotal > orderQuery.size" class="order-pager">
        <el-pagination
          v-model:current-page="orderQuery.current"
          v-model:page-size="orderQuery.size"
          :total="orderTotal"
          layout="total, prev, pager, next"
          @change="loadOrders"
        />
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
        title="虚拟商品：支付成功后不支持七天无理由退款；如有支付异常请联系演示账号管理员"
        type="warning"
        :closable="false"
        show-icon
      />
      <el-alert
        v-if="!paymentConfig.enabled"
        :title="paymentConfig.reason || '支付宝沙箱支付未配置'"
        type="error"
        :closable="false"
        show-icon
      />
    </section>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/utils/request'
import { getToken } from '@/utils/auth'
import { useAuthStore } from '@/stores/auth'
import { getAccount } from '@/api/account'
import {
  createPaymentOrder,
  getPaymentConfig,
  listPaymentOrders,
  resumePaymentOrder
} from '@/api/payment'

const router = useRouter()
const auth = useAuthStore()
const loading = ref(false)
const creating = ref('')
const plans = ref([])
const creditPacks = ref([])
const paymentConfig = ref({ enabled: false, sandbox: true, channel: 'ALIPAY', reason: '' })
const accountPlan = ref('FREE')
const orders = ref([])
const orderQuery = ref({ current: 1, size: 5 })
const orderTotal = ref(0)
const loggedIn = ref(!!getToken())
const pendingKeys = new Map()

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

function planButtonDisabled(plan) {
  if (plan.code === 'FREE') return true
  if (plan.code === 'LIFETIME' && accountPlan.value === 'LIFETIME') return true
  return !paymentConfig.value.enabled || creating.value === plan.code
}

function formatPrice(value) {
  return Number(value || 0).toFixed(2)
}

function planButtonText(plan) {
  if (plan.code === 'FREE') return '当前可用'
  if (plan.code === 'LIFETIME' && accountPlan.value === 'LIFETIME') return '已拥有买断版'
  if (!paymentConfig.value.enabled) return '支付未配置'
  return `¥${formatPrice(plan.price)} 立即买断`
}

function statusType(status) {
  if (status === 'FULFILLED') return 'success'
  if (status === 'PENDING') return 'warning'
  if (status === 'DUPLICATE') return 'danger'
  if (status === 'REFUNDED') return 'info'
  if (status === 'CLOSED') return 'info'
  return 'info'
}

function makeIdempotencyKey() {
  if (crypto?.randomUUID) return crypto.randomUUID()
  return `${Date.now()}-${Math.random().toString(16).slice(2)}`
}

function submitPayHtml(html) {
  const container = document.createElement('div')
  container.style.display = 'none'
  container.innerHTML = html
  const form = container.querySelector('form[name="punchout_form"]') || container.querySelector('form')
  if (!form) {
    throw new Error('支付宝支付表单生成失败')
  }
  document.body.appendChild(container)
  form.setAttribute('target', '_self')
  form.submit()
}

async function loadAccount() {
  if (!loggedIn.value) return
  try {
    const account = await getAccount()
    accountPlan.value = account.planCode || 'FREE'
  } catch {
    accountPlan.value = 'FREE'
  }
}

async function loadOrders() {
  if (!loggedIn.value) return
  try {
    const data = await listPaymentOrders({
      current: orderQuery.value.current,
      size: orderQuery.value.size
    })
    orders.value = data.records || []
    orderTotal.value = data.total || 0
  } catch {
    orders.value = []
    orderTotal.value = 0
  }
}

function requireLogin() {
  if (loggedIn.value) return true
  ElMessage.warning('请先登录再购买')
  router.push({ path: '/login', query: { redirect: '/pricing' } })
  return false
}

async function confirmPurchase() {
  try {
    await ElMessageBox.confirm(
      '购买的是虚拟商品，支付成功后不支持七天无理由退款；买断版只发放权益、不赠送点数，点数包只发放点数。确认继续支付？',
      '购买确认',
      {
        confirmButtonText: '确认购买',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    return true
  } catch {
    return false
  }
}

async function createOrder(itemType, itemCode) {
  if (!requireLogin()) return
  if (!paymentConfig.value.enabled) {
    ElMessage.warning(paymentConfig.value.reason || '支付宝沙箱支付未配置')
    return
  }
  if (creating.value) return
  if (!(await confirmPurchase())) return
  creating.value = itemCode
  const slot = `${itemType}:${itemCode}`
  if (!pendingKeys.has(slot)) pendingKeys.set(slot, makeIdempotencyKey())
  try {
    const result = await createPaymentOrder({ itemType, itemCode }, pendingKeys.get(slot))
    pendingKeys.delete(slot)
    if (result.alreadyFulfilled) {
      ElMessage.success('该商品已支付并到账')
      await Promise.all([loadAccount(), loadOrders()])
      return
    }
    if (!result.payHtml) {
      ElMessage.error('未获取到支付宝支付表单，请稍后重试')
      return
    }
    submitPayHtml(result.payHtml)
  } catch (error) {
    // 网络中断或服务端 5xx 时保留同一个幂等键，用户重试不会重复下单；
    // 明确的 4xx 业务错误则换新键，避免被旧订单状态卡住。
    if (error?.response && error.response.status < 500) pendingKeys.delete(slot)
    if (!error?.response && error?.message) ElMessage.error(error.message)
  } finally {
    creating.value = ''
  }
}

async function resumeOrder(order) {
  if (creating.value) return
  creating.value = order.orderNo
  try {
    const result = await resumePaymentOrder(order.orderNo)
    if (result.alreadyFulfilled) {
      ElMessage.success('该订单已支付并到账')
      await Promise.all([loadAccount(), loadOrders()])
      return
    }
    if (!result.payHtml) {
      ElMessage.error('未获取到支付宝支付表单，请稍后重试')
      return
    }
    submitPayHtml(result.payHtml)
  } catch {
    // 统一错误提示由 request 拦截器处理
  } finally {
    creating.value = ''
  }
}

function viewOrder(order) {
  router.push({ path: '/pricing/result', query: { orderNo: order.orderNo } })
}

function buyPlan(plan) {
  if (plan.code !== 'LIFETIME') return
  createOrder('PLAN', plan.code)
}

function buyPack(pack) {
  createOrder('CREDIT_PACK', pack.code)
}

onMounted(async () => {
  loading.value = true
  try {
    const [config, planData, packData] = await Promise.all([
      getPaymentConfig(),
      request.get('/public/plans'),
      request.get('/public/credit-packs')
    ])
    paymentConfig.value = config
    plans.value = planData
    creditPacks.value = packData
    loggedIn.value = !!getToken()
    if (loggedIn.value) {
      if (!auth.user) {
        try {
          await auth.fetchMe()
        } catch {
          // 登录失效由 request 拦截器处理
        }
      }
      await Promise.all([loadAccount(), loadOrders()])
    }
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

.head-copy {
  min-width: 0;
}

.plans {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(276px, 1fr));
  gap: 16px;
  min-height: 220px;
}

.plan {
  border: 1px solid var(--line);
}

.plan-head {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
}

.plan-name {
  color: var(--tx-1);
  font-family: var(--serif);
  font-size: 18px;
  font-weight: 600;
}

.plan-code {
  margin-top: 2px;
  color: var(--tx-4);
  font-family: var(--mono);
  font-size: 10px;
  letter-spacing: 0.08em;
}

.price {
  color: var(--gold-2);
  font-family: var(--serif);
  font-size: 26px;
  font-weight: 600;
  font-variant-numeric: tabular-nums;
}

.features {
  min-height: 150px;
  margin: 16px 0;
  padding-left: 16px;
  color: var(--tx-2);
  font-size: 13px;
  line-height: 1.9;
}

.cta {
  width: 100%;
}

.credits h2,
.section-head h2 {
  margin: 0 0 12px;
  color: var(--tx-1);
  font-family: var(--serif);
  font-size: 18px;
  font-weight: 600;
}

.credit-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(220px, 1fr));
  gap: 16px;
}

.credit-name {
  color: var(--tx-1);
  font-weight: 600;
}

.credit-price {
  margin-top: 6px;
  color: var(--gold-2);
  font-family: var(--serif);
  font-size: 24px;
  font-weight: 600;
  font-variant-numeric: tabular-nums;
}

.credit-points {
  margin-bottom: 12px;
  color: var(--tx-3);
  font-size: 13px;
}

.section-head {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.order-table {
  border: 1px solid var(--line);
  border-radius: var(--r-m);
  overflow: hidden;
}

.order-pager {
  display: flex;
  justify-content: flex-end;
  margin-top: 12px;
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
