<template>
  <div class="dashboard">
    <div class="hero">
      <div>
        <h2>M1 内容管理已接入</h2>
        <p>用户、世界观、角色与封禁状态均来自 MySQL 实时统计，不使用假数据。</p>
      </div>
      <el-tag :type="health.ok ? 'success' : 'danger'" size="large">
        {{ health.ok ? '后端在线' : '后端未连接' }}
      </el-tag>
    </div>

    <el-row :gutter="16">
      <el-col :xs="12" :sm="6">
        <el-card shadow="never">
          <div class="metric-label">用户总数</div>
          <div class="metric-value">{{ metrics.userCount }}</div>
          <div class="metric-sub">今日新增 {{ metrics.todayUsers }}</div>
        </el-card>
      </el-col>
      <el-col :xs="12" :sm="6">
        <el-card shadow="never">
          <div class="metric-label">世界观</div>
          <div class="metric-value">{{ metrics.worldCount }}</div>
          <div class="metric-sub">全平台累计</div>
        </el-card>
      </el-col>
      <el-col :xs="12" :sm="6">
        <el-card shadow="never">
          <div class="metric-label">角色档案</div>
          <div class="metric-value">{{ metrics.characterCount }}</div>
          <div class="metric-sub">全平台累计</div>
        </el-card>
      </el-col>
      <el-col :xs="12" :sm="6">
        <el-card shadow="never">
          <div class="metric-label">封禁用户</div>
          <div class="metric-value">{{ metrics.bannedCount }}</div>
          <div class="metric-sub">可在用户管理中解封</div>
        </el-card>
      </el-col>
    </el-row>

    <el-card shadow="never">
      <template #header>
        <b>阶段进度</b>
      </template>
      <el-steps :active="2" finish-status="success" align-center>
        <el-step title="M0 脚手架" description="三端工程 / JWT / Flyway" />
        <el-step title="M1 核心内容" description="世界 / 角色 / 上传 / 用户管理" />
        <el-step title="M2 创作链路" description="关系 / 时间轴 / 导出" />
        <el-step title="M3 计费支付" description="点数 / 订单 / 真实支付" />
      </el-steps>
    </el-card>

    <el-card shadow="never">
      <template #header>
        <b>M1 已打通</b>
      </template>
      <ul>
        <li>世界观：分页、关键词搜索、创建、编辑（乐观锁）、删除。</li>
        <li>角色：分页、搜索、创建、编辑（乐观锁）、删除，支持头像与标签。</li>
        <li>图片上传：本地磁盘 + 静态映射 + 存储配额校验。</li>
        <li>免费额度：1 个世界、每世界 5 个角色，超限返回 <code>PLAN_3001</code>。</li>
        <li>管理端：用户列表、详情、封禁/解封、重置密码、看板统计。</li>
      </ul>
    </el-card>
  </div>
</template>

<script setup>
import { onMounted, reactive } from 'vue'
import request from '@/utils/request'
import { getDashboard } from '@/api/user'

const health = reactive({ ok: false })
const metrics = reactive({
  userCount: 0,
  worldCount: 0,
  characterCount: 0,
  bannedCount: 0,
  todayUsers: 0
})

onMounted(async () => {
  try {
    const data = await request.get('/public/health')
    health.ok = data.status === 'UP'
  } catch {
    health.ok = false
  }
  try {
    Object.assign(metrics, await getDashboard())
  } catch {
    // 看板失败不影响页面其他部分
  }
})
</script>

<style scoped>
.dashboard {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.hero {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  background: linear-gradient(135deg, #1f2937, #111827);
  color: #fff;
  border-radius: 14px;
  padding: 24px;
}

.hero h2 {
  margin: 0 0 6px;
}

.hero p {
  margin: 0;
  color: #9ca3af;
  font-size: 13px;
}

.metric-label {
  font-size: 12px;
  color: #6b7280;
}

.metric-value {
  font-size: 28px;
  font-weight: 800;
  margin: 6px 0 4px;
}

.metric-sub {
  font-size: 12px;
  color: #9ca3af;
}

ul {
  margin: 0;
  padding-left: 18px;
  line-height: 1.9;
  color: #374151;
  font-size: 13px;
}

code {
  background: #f3f4f6;
  padding: 1px 5px;
  border-radius: 4px;
}
</style>
