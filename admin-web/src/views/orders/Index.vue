<template>
  <div class="orders">
    <div class="head">
      <div>
        <h2>订单管理</h2>
        <p>查看支付宝沙箱订单、支付流水与权益到账状态。虚拟商品不支持用户主动退款。</p>
      </div>
      <el-button :loading="loading" @click="load">刷新</el-button>
    </div>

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
        <el-select v-model="query.status" clearable placeholder="全部" style="width: 130px">
          <el-option label="待支付" value="PENDING" />
          <el-option label="已到账" value="FULFILLED" />
          <el-option label="已关闭" value="CLOSED" />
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
      <el-table-column label="状态" width="100">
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
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import request from '@/utils/request'

const loading = ref(false)
const rows = ref([])
const total = ref(0)
const query = reactive({ current: 1, size: 20, status: '', keyword: '' })

function statusType(status) {
  if (status === 'FULFILLED') return 'success'
  if (status === 'PENDING') return 'warning'
  return 'info'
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

onMounted(load)
</script>

<style scoped>
.orders {
  display: flex;
  flex-direction: column;
  gap: 16px;
}
.head {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
}
.head h2 {
  margin: 0 0 6px;
  font-size: 22px;
}
.head p {
  margin: 0;
  color: #6b7280;
  font-size: 13px;
}
.filters {
  margin-bottom: 0;
}
.sub {
  margin-top: 2px;
  color: #9ca3af;
  font-size: 11px;
}
.pager {
  display: flex;
  justify-content: flex-end;
}
</style>
