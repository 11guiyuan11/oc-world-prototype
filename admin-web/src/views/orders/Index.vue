<template>
  <div class="orders">
    <header class="oc-page-head">
      <div class="head-copy">
        <div class="oc-mini-label">ORDERS · 支付与履约</div>
        <h2>订单管理</h2>
        <p>查看支付宝沙箱订单、支付流水、状态日志与异常退款。虚拟商品不支持用户主动退款，重复支付由管理员原路退回。</p>
      </div>
      <div class="oc-filters">
        <el-button :loading="loading" @click="load">刷新</el-button>
      </div>
    </header>

    <el-form :model="query" inline class="filters" @submit.prevent>
      <el-form-item label="关键词">
        <el-input
          v-model="query.keyword"
          placeholder="订单号、商品、用户邮箱/昵称"
          clearable
          @keyup.enter="search"
        />
      </el-form-item>
      <el-form-item label="状态">
        <el-select v-model="query.status" clearable placeholder="全部" style="width: 150px">
          <el-option label="待支付" value="PENDING" />
          <el-option label="已到账" value="FULFILLED" />
          <el-option label="已关闭" value="CLOSED" />
          <el-option label="重复支付待退款" value="DUPLICATE" />
          <el-option label="已退款" value="REFUNDED" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="search">查询</el-button>
        <el-button @click="reset">重置</el-button>
      </el-form-item>
    </el-form>

    <el-table v-loading="loading" :data="rows" border empty-text="暂无订单">
      <el-table-column prop="orderNo" label="订单号" min-width="210" />
      <el-table-column label="用户" min-width="190">
        <template #default="{ row }">
          <div>{{ row.userNickname || '-' }}</div>
          <div class="sub">{{ row.userEmail || '-' }}</div>
        </template>
      </el-table-column>
      <el-table-column label="商品" min-width="150">
        <template #default="{ row }">
          <div>{{ row.itemName }}</div>
          <div class="sub">{{ row.itemType }} / {{ row.itemCode }}</div>
        </template>
      </el-table-column>
      <el-table-column label="金额" width="100" align="right">
        <template #default="{ row }">¥{{ Number(row.amount).toFixed(2) }}</template>
      </el-table-column>
      <el-table-column label="状态" width="135">
        <template #default="{ row }">
          <el-tag :type="statusType(row.status)" size="small">{{ row.statusText }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="channel" label="渠道" width="90" />
      <el-table-column label="渠道交易号" min-width="190">
        <template #default="{ row }">{{ row.channelTxnId || '-' }}</template>
      </el-table-column>
      <el-table-column label="支付时间" width="165">
        <template #default="{ row }">{{ row.payTime || '-' }}</template>
      </el-table-column>
      <el-table-column label="下单时间" width="165">
        <template #default="{ row }">{{ row.createTime || '-' }}</template>
      </el-table-column>
      <el-table-column label="操作" width="90" :fixed="narrow ? false : 'right'">
        <template #default="{ row }">
          <el-button link type="primary" @click="openDetail(row)">详情</el-button>
        </template>
      </el-table-column>
    </el-table>

    <div class="pager">
      <el-pagination
        v-model:current-page="query.current"
        v-model:page-size="query.size"
        :total="total"
        layout="total, prev, pager, next"
        @change="load"
      />
    </div>

    <el-drawer v-model="detailVisible" title="订单详情" size="720px" destroy-on-close>
      <div v-loading="detailLoading" class="detail">
        <template v-if="detail">
          <div class="detail-title">
            <div>
              <b>{{ detail.order.orderNo }}</b>
              <span class="sub">{{ detail.order.createTime }}</span>
            </div>
            <el-tag :type="statusType(detail.order.status)" size="small">{{ detail.order.statusText }}</el-tag>
          </div>

          <el-descriptions :column="2" border size="small">
            <el-descriptions-item label="用户">
              {{ detail.order.userNickname || '-' }}（{{ detail.order.userEmail || '-' }}）
            </el-descriptions-item>
            <el-descriptions-item label="金额">¥{{ Number(detail.order.amount).toFixed(2) }}</el-descriptions-item>
            <el-descriptions-item label="商品">
              {{ detail.order.itemName }}（{{ detail.order.itemType }} / {{ detail.order.itemCode }}）
            </el-descriptions-item>
            <el-descriptions-item label="渠道">{{ detail.order.channel }}</el-descriptions-item>
            <el-descriptions-item label="渠道交易号">{{ detail.order.channelTxnId || '-' }}</el-descriptions-item>
            <el-descriptions-item label="买家标识">{{ detail.order.buyerId || '-' }}</el-descriptions-item>
            <el-descriptions-item label="下单时间">{{ detail.order.createTime || '-' }}</el-descriptions-item>
            <el-descriptions-item label="过期时间">{{ detail.order.expireTime || '-' }}</el-descriptions-item>
            <el-descriptions-item label="支付时间">{{ detail.order.payTime || '-' }}</el-descriptions-item>
            <el-descriptions-item label="履约时间">{{ detail.order.fulfillTime || '-' }}</el-descriptions-item>
          </el-descriptions>

          <h4>商品快照</h4>
          <el-descriptions v-if="detail.item" :column="2" border size="small">
            <el-descriptions-item label="价格">¥{{ Number(detail.item.price).toFixed(2) }}</el-descriptions-item>
            <el-descriptions-item label="数量">{{ detail.item.quantity }}</el-descriptions-item>
            <el-descriptions-item v-if="detail.item.points !== null" label="点数">{{ detail.item.points }}</el-descriptions-item>
            <el-descriptions-item label="快照编码" :span="2">
              <pre class="json">{{ pretty(detail.item.snapshotJson) }}</pre>
            </el-descriptions-item>
          </el-descriptions>
          <el-empty v-else description="无商品快照" :image-size="60" />

          <h4>支付流水</h4>
          <el-table :data="detail.payments" size="small" border empty-text="暂无支付流水">
            <el-table-column type="expand">
              <template #default="{ row }">
                <pre class="json">{{ pretty(row.rawNotify) }}</pre>
              </template>
            </el-table-column>
            <el-table-column prop="channelTxnId" label="支付宝交易号" min-width="200" />
            <el-table-column label="金额" width="90">
              <template #default="{ row }">¥{{ Number(row.amount).toFixed(2) }}</template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="95" />
            <el-table-column prop="buyerId" label="买家标识" min-width="150" />
            <el-table-column prop="notifyTime" label="通知时间" width="165" />
          </el-table>

          <h4>状态日志</h4>
          <el-table :data="detail.statusLogs" size="small" border empty-text="暂无状态日志">
            <el-table-column label="变更" width="185">
              <template #default="{ row }">
                {{ row.fromStatus || '创建' }} → {{ row.toStatus }}
              </template>
            </el-table-column>
            <el-table-column label="操作者" width="105">
              <template #default="{ row }">{{ row.operatorType }}{{ row.operatorId ? ` #${row.operatorId}` : '' }}</template>
            </el-table-column>
            <el-table-column prop="remark" label="备注" min-width="220" />
            <el-table-column prop="createTime" label="时间" width="165" />
          </el-table>

          <h4>退款记录</h4>
          <el-table :data="detail.refunds" size="small" border empty-text="暂无退款记录">
            <el-table-column prop="refundNo" label="退款单号" min-width="190" />
            <el-table-column label="金额" width="90">
              <template #default="{ row }">¥{{ Number(row.amount).toFixed(2) }}</template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="95" />
            <el-table-column prop="reason" label="原因" min-width="170" />
            <el-table-column prop="createTime" label="时间" width="165" />
          </el-table>
        </template>
      </div>
      <template #footer>
        <div class="drawer-foot">
          <el-button @click="detailVisible = false">关闭</el-button>
          <el-button v-if="canSync" :loading="syncing" @click="syncOrder">同步支付宝状态</el-button>
          <el-button
            v-if="detail?.order?.status === 'DUPLICATE'"
            type="danger"
            :loading="refunding"
            @click="refundOrder"
          >
            原路退款
          </el-button>
        </div>
      </template>
    </el-drawer>
  </div>
</template>

<script setup>
import { computed, onBeforeUnmount, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/utils/request'

const narrow = ref(window.innerWidth <= 900)
const loading = ref(false)
const rows = ref([])
const total = ref(0)
const query = reactive({ current: 1, size: 20, status: '', keyword: '' })

const detailVisible = ref(false)
const detailLoading = ref(false)
const detail = ref(null)
const syncing = ref(false)
const refunding = ref(false)

const canSync = computed(() =>
  ['PENDING', 'CLOSED'].includes(detail.value?.order?.status)
)

function statusType(status) {
  if (status === 'FULFILLED') return 'success'
  if (status === 'PENDING') return 'warning'
  if (status === 'DUPLICATE') return 'danger'
  return 'info'
}

function pretty(value) {
  if (!value) return '-'
  try {
    return JSON.stringify(JSON.parse(value), null, 2)
  } catch {
    return value
  }
}

async function load() {
  loading.value = true
  try {
    const data = await request.get('/admin/orders', {
      params: {
        current: query.current,
        size: query.size,
        status: query.status || undefined,
        keyword: query.keyword || undefined
      }
    })
    rows.value = data.records || []
    total.value = data.total || 0
  } finally {
    loading.value = false
  }
}

function search() {
  query.current = 1
  load()
}

function reset() {
  query.current = 1
  query.status = ''
  query.keyword = ''
  load()
}

async function openDetail(row) {
  detailVisible.value = true
  detail.value = null
  detailLoading.value = true
  try {
    detail.value = await request.get(`/admin/orders/${encodeURIComponent(row.orderNo)}`)
  } finally {
    detailLoading.value = false
  }
}

async function syncOrder() {
  if (!detail.value?.order?.orderNo) return
  syncing.value = true
  try {
    detail.value = await request.post(`/admin/orders/${encodeURIComponent(detail.value.order.orderNo)}/sync`)
    ElMessage.success('已同步支付宝最新状态')
    await load()
  } finally {
    syncing.value = false
  }
}

async function refundOrder() {
  if (!detail.value?.order?.orderNo) return
  let reason
  try {
    const result = await ElMessageBox.prompt(
      '仅对重复支付且未发放权益的买断订单退款，退款将原路退回支付宝。请输入退款原因：',
      '重复支付退款',
      {
        confirmButtonText: '确认退款',
        cancelButtonText: '取消',
        inputPlaceholder: '例如：用户重复支付买断版，权益仅发放一次',
        inputValue: '用户重复支付买断版，未重复发放权益',
        inputValidator: (value) => (value && value.trim() ? true : '请填写退款原因'),
        type: 'warning'
      }
    )
    reason = result.value
  } catch {
    return
  }
  refunding.value = true
  try {
    detail.value = await request.post(
      `/admin/orders/${encodeURIComponent(detail.value.order.orderNo)}/refund`,
      { reason }
    )
    ElMessage.success('退款已完成，订单已标记为已退款')
    await load()
  } finally {
    refunding.value = false
  }
}

function onResize() {
  narrow.value = window.innerWidth <= 900
}

onMounted(() => {
  window.addEventListener('resize', onResize)
  load()
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', onResize)
})
</script>

<style scoped>
.orders {
  display: flex;
  flex-direction: column;
  gap: 16px;
}
.head-copy {
  min-width: 0;
}
.filters {
  margin-bottom: 0;
}
.sub {
  margin-top: 2px;
  color: var(--tx-4);
  font-size: 11px;
}
.pager {
  display: flex;
  justify-content: flex-end;
}
.detail {
  min-height: 200px;
}
.detail-title {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 14px;
}
.detail-title b {
  display: block;
  color: var(--tx-1);
  font-family: var(--serif);
  font-size: 16px;
  font-weight: 600;
  word-break: break-all;
}
.detail h4 {
  margin: 22px 0 10px;
  color: var(--gold-2);
  font-family: var(--serif);
  font-size: 14px;
  font-weight: 600;
}
.json {
  max-height: 220px;
  margin: 0;
  padding: 10px;
  overflow: auto;
  border: 1px solid var(--line);
  border-radius: 6px;
  background: var(--bg-panel-soft);
  color: var(--tx-2);
  font-family: var(--mono);
  font-size: 11px;
  line-height: 1.6;
  white-space: pre-wrap;
  word-break: break-all;
}
.drawer-foot {
  display: flex;
  justify-content: flex-end;
  gap: 8px;
}
</style>
