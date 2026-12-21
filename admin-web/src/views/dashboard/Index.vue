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
  padding: 24px;
  border: 1px solid var(--line);
  border-radius: var(--r-l);
  background:
    radial-gradient(circle at 0% 0%, rgba(124, 92, 255, 0.18), transparent 46%),
    linear-gradient(120deg, var(--bg-panel-solid), var(--bg-deep));
  box-shadow: var(--shadow);
}

.hero h2 {
  margin: 0 0 6px;
  color: var(--gold-2);
  font-family: var(--serif);
  font-size: 22px;
  font-weight: 600;
}

.hero p {
  margin: 0;
  color: var(--tx-3);
  font-size: 13px;
}

.metric-label {
  color: var(--tx-4);
  font-family: var(--mono);
  font-size: 9px;
  letter-spacing: 0.1em;
  text-transform: uppercase;
}

.metric-value {
  margin: 6px 0 4px;
  color: var(--gold-2);
  font-family: var(--serif);
  font-size: 28px;
  font-weight: 600;
  font-variant-numeric: tabular-nums;
}

.metric-sub {
  color: var(--tx-4);
  font-size: 12px;
}

ul {
  margin: 0;
  padding-left: 18px;
  color: var(--tx-2);
  font-size: 13px;
  line-height: 1.9;
}

code {
  padding: 1px 5px;
  border-radius: 4px;
  background: var(--gold-soft);
  color: var(--gold-2);
}

/* —— 窄屏：步骤条只留标题，避免文字互相重叠 —— */
@media (max-width: 900px) {
  .hero {
    flex-direction: column;
    align-items: flex-start;
    padding: 18px;
  }

  :deep(.el-step__description) {
    display: none;
  }

  :deep(.el-step__title) {
    font-size: 12px;
    line-height: 1.4;
    white-space: normal;
  }

  :deep(.el-step__head) {
    width: 22px;
    height: 22px;
  }
}
</style>
