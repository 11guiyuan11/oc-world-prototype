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
              <el-button v-if="!success" :loading="loading" @click="refresh">刷新状态</el-button>
            </div>
          </template>
        </el-result>
        <p v-if="!success && order.status === 'PENDING'" class="hint">
          已收到支付结果页，正在等待支付宝异步通知。到账通常需要几秒钟，可点击“刷新状态”。
        </p>
        <p v-if="success" class="hint">
          买断权益或点数已自动发放；虚拟商品不支持七天无理由退款。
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
import { getToken } from '@/utils/auth'
import { getPaymentOrder } from '@/api/payment'

const route = useRoute()
const router = useRouter()
const loading = ref(true)
const order = ref(null)
let timer = null

const success = computed(() => order.value?.status === 'FULFILLED')
const resultIcon = computed(() => {
  if (success.value) return 'success'
  if (order.value?.status === 'CLOSED') return 'error'
  return 'info'
})
const resultTitle = computed(() => {
  if (success.value) return '支付成功'
  if (order.value?.status === 'CLOSED') return '订单已关闭'
  return '等待支付结果'
})
const resultSubtitle = computed(() => {
  if (success.value) return order.value?.itemType === 'PLAN' ? '买断权益已发放' : '点数已到账'
  if (order.value?.status === 'CLOSED') return '订单已超时关闭，请重新下单'
  return '支付宝处理中，请稍候'
})

async function refresh() {
  if (!getToken()) {
    loading.value = false
    return
  }
  try {
    order.value = await getPaymentOrder(route.query.orderNo || route.query.out_trade_no)
  } catch {
    order.value = null
  } finally {
    loading.value = false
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
  border: 1px solid #e5e7eb;
  border-radius: 18px;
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
  border-radius: 9px;
  background: #f8fafc;
  font-size: 13px;
}
.order-meta span {
  color: #6b7280;
}
.order-meta strong {
  color: #111827;
  font-weight: 600;
  word-break: break-all;
  text-align: right;
}
.actions {
  display: flex;
  justify-content: center;
  gap: 10px;
}
.hint {
  margin: 0;
  text-align: center;
  color: #6b7280;
  font-size: 12px;
  line-height: 1.8;
}
</style>
