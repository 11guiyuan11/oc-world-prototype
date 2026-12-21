<template>
  <div class="payment-result">
    <el-card v-loading="loading" shadow="never" class="result-card">
      <template v-if="order">
        <el-result
          :icon="resultIcon"
          :title="resultTitle"
          :sub-title="resultSubtitle"
        >
          <template #extra>
            <div class="order-meta">
              <div><span>订单号</span><strong>{{ order.orderNo }}</strong></div>
              <div><span>商品</span><strong>{{ order.itemName }}</strong></div>
              <div><span>金额</span><strong>¥{{ Number(order.amount).toFixed(2) }}</strong></div>
              <div><span>状态</span><strong>{{ order.statusText }}</strong></div>
            </div>
            <div class="actions">
              <el-button type="primary" @click="router.push('/pricing')">返回定价</el-button>
              <el-button
                v-if="order.status === 'PENDING'"
                type="primary"
                plain
                :loading="paying"
                @click="continuePay"
              >
                继续支付
              </el-button>
              <el-button v-if="!isTerminal" :loading="refreshing" @click="refresh">刷新状态</el-button>
            </div>
          </template>
        </el-result>
        <p v-if="order.status === 'PENDING'" class="hint">
          已收到支付结果页，正在等待支付宝异步通知。到账通常需要几秒钟，也可以点击“刷新状态”。
        </p>
        <p v-else-if="order.status === 'FULFILLED'" class="hint">
          买断权益或点数已自动发放；虚拟商品不支持七天无理由退款。
        </p>
        <p v-else-if="order.status === 'DUPLICATE'" class="hint warn">
          检测到重复的买断支付，系统未重复发放权益。该订单已标记为“重复支付待退款”，管理员核对后会原路退款。
        </p>
        <p v-else-if="order.status === 'REFUNDED'" class="hint">
          退款已提交支付宝原路退回，到账时间以支付宝处理结果为准。
        </p>
        <p v-else-if="order.status === 'CLOSED'" class="hint">
          订单已关闭。如果你在关闭前已经完成付款，请点击“刷新状态”，系统会向支付宝查询并补发权益。
        </p>
      </template>
      <el-empty v-else-if="!loading" description="订单不存在或登录已过期">
        <el-button type="primary" @click="goLogin">去登录</el-button>
      </el-empty>
    </el-card>
  </div>
</template>

<script setup>
import { computed, onBeforeUnmount, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getToken } from '@/utils/auth'
import { getPaymentOrder, resumePaymentOrder } from '@/api/payment'

const route = useRoute()
const router = useRouter()
const loading = ref(true)
const refreshing = ref(false)
const paying = ref(false)
const order = ref(null)
let timer = null

const success = computed(() => order.value?.status === 'FULFILLED')
const isTerminal = computed(() =>
  ['FULFILLED', 'DUPLICATE', 'REFUNDED'].includes(order.value?.status)
)
const resultIcon = computed(() => {
  if (success.value) return 'success'
  if (order.value?.status === 'DUPLICATE') return 'warning'
  if (order.value?.status === 'CLOSED') return 'error'
  return 'info'
})
const resultTitle = computed(() => {
  if (success.value) return '支付成功'
  if (order.value?.status === 'DUPLICATE') return '重复支付待退款'
  if (order.value?.status === 'REFUNDED') return '已退款'
  if (order.value?.status === 'CLOSED') return '订单已关闭'
  return '等待支付结果'
})
const resultSubtitle = computed(() => {
  if (success.value) return order.value?.itemType === 'PLAN' ? '买断权益已发放' : '点数已到账'
  if (order.value?.status === 'DUPLICATE') return '买断权益已存在，本次支付不会重复发放，等待管理员退款'
  if (order.value?.status === 'REFUNDED') return '退款已原路退回，请留意支付宝账单'
  if (order.value?.status === 'CLOSED') return '订单已超时关闭，如已付款可刷新查询'
  return '支付宝处理中，请稍候'
})

async function refresh() {
  if (!getToken()) {
    loading.value = false
    return
  }
  refreshing.value = true
  try {
    order.value = await getPaymentOrder(route.query.orderNo || route.query.out_trade_no)
  } catch {
    order.value = null
  } finally {
    loading.value = false
    refreshing.value = false
  }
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

async function continuePay() {
  if (paying.value || !order.value?.orderNo) return
  paying.value = true
  try {
    const result = await resumePaymentOrder(order.value.orderNo)
    if (result.alreadyFulfilled) {
      await refresh()
      return
    }
    if (!result.payHtml) {
      ElMessage.error('未获取到支付宝支付表单，请稍后重试')
      return
    }
    submitPayHtml(result.payHtml)
  } catch {
    // request 拦截器已统一提示
  } finally {
    paying.value = false
  }
}

function goLogin() {
  router.push({ path: '/login', query: { redirect: route.fullPath } })
}

onMounted(() => {
  refresh()
  timer = window.setInterval(() => {
    if (order.value?.status === 'PENDING') refresh()
  }, 2500)
})

onBeforeUnmount(() => {
  if (timer) window.clearInterval(timer)
})
</script>

<style scoped>
.payment-result {
  max-width: 760px;
  margin: 40px auto;
  padding: 0 20px;
}
.result-card {
  border: 1px solid var(--line);
  border-radius: var(--r-l);
}
.order-meta {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 10px 24px;
  text-align: left;
  margin: 4px auto 20px;
  max-width: 520px;
}
.order-meta div {
  display: flex;
  justify-content: space-between;
  gap: 14px;
  padding: 9px 12px;
  border: 1px solid var(--line);
  border-radius: 9px;
  background: var(--bg-panel-soft);
  font-size: 13px;
}
.order-meta span {
  color: var(--tx-3);
}
.order-meta strong {
  color: var(--tx-1);
  font-weight: 600;
  word-break: break-all;
  text-align: right;
}
.actions {
  display: flex;
  justify-content: center;
  gap: 10px;
  flex-wrap: wrap;
}
.hint {
  margin: 0;
  text-align: center;
  color: var(--tx-3);
  font-size: 12px;
  line-height: 1.8;
}
.hint.warn {
  color: var(--amber);
}
</style>
