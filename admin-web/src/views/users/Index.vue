<template>
  <div class="users">
    <header class="oc-page-head">
      <div class="head-copy">
        <div class="oc-mini-label">USERS · 账号与权益</div>
        <h2>用户管理</h2>
        <p>查询、封禁/解封、重置密码与查看用户工作区。</p>
      </div>
      <div class="oc-filters">
        <el-button :loading="loading" @click="load">刷新</el-button>
      </div>
    </header>

    <el-form :model="query" inline class="filters" @submit.prevent>
      <el-form-item label="关键词">
        <el-input
          v-model="query.keyword"
          placeholder="邮箱、手机号或昵称"
          clearable
          @keyup.enter="search"
        />
      </el-form-item>
      <el-form-item label="角色">
        <el-select v-model="query.role" clearable placeholder="全部" style="width: 120px">
          <el-option label="普通用户" value="USER" />
          <el-option label="管理员" value="ADMIN" />
        </el-select>
      </el-form-item>
      <el-form-item label="状态">
        <el-select v-model="query.status" clearable placeholder="全部" style="width: 120px">
          <el-option label="正常" :value="1" />
          <el-option label="已封禁" :value="0" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="search">查询</el-button>
        <el-button @click="reset">重置</el-button>
      </el-form-item>
    </el-form>

    <el-table v-loading="loading" :data="rows" border empty-text="暂无用户">
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column label="邮箱/手机号" min-width="190">
        <template #default="{ row }">{{ row.email || row.phone || '-' }}</template>
      </el-table-column>
      <el-table-column prop="nickname" label="昵称" min-width="120" />
      <el-table-column label="角色" width="100">
        <template #default="{ row }">
          <el-tag :type="row.role === 'ADMIN' ? 'warning' : 'info'" size="small">
            {{ row.role === 'ADMIN' ? '管理员' : '用户' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
            {{ row.status === 1 ? '正常' : '已封禁' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="计划" width="100">
        <template #default="{ row }">
          <el-tag :type="row.planCode === 'LIFETIME' ? 'warning' : 'info'" size="small">
            {{ row.planCode === 'LIFETIME' ? '买断' : '免费' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="点数" width="80" align="center">
        <template #default="{ row }">{{ row.creditBalance ?? 0 }}</template>
      </el-table-column>
      <el-table-column label="工作区" width="90" align="center">
        <template #default="{ row }">{{ row.workspaceCount }}</template>
      </el-table-column>
      <el-table-column label="世界" width="80" align="center">
        <template #default="{ row }">{{ row.worldCount }}</template>
      </el-table-column>
      <el-table-column label="角色" width="80" align="center">
        <template #default="{ row }">{{ row.characterCount }}</template>
      </el-table-column>
      <el-table-column label="最近登录" width="160">
        <template #default="{ row }">{{ formatDate(row.lastLoginTime) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="220" :fixed="narrow ? false : 'right'">
        <template #default="{ row }">
          <el-button link type="primary" @click="openDetail(row)">详情</el-button>
          <el-button link type="warning" @click="openPassword(row)">重置密码</el-button>
          <el-button link :type="row.status === 1 ? 'danger' : 'success'" @click="toggle(row)">
            {{ row.status === 1 ? '封禁' : '解封' }}
          </el-button>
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

    <el-drawer v-model="detailVisible" title="用户详情" size="520px">
      <template v-if="detail">
        <el-descriptions :column="1" border>
          <el-descriptions-item label="ID">{{ detail.user.id }}</el-descriptions-item>
          <el-descriptions-item label="邮箱">{{ detail.user.email || '未绑定' }}</el-descriptions-item>
          <el-descriptions-item label="手机号">{{ detail.user.phone || '未绑定' }}</el-descriptions-item>
          <el-descriptions-item label="昵称">{{ detail.user.nickname }}</el-descriptions-item>
          <el-descriptions-item label="角色">
            {{ detail.user.role === 'ADMIN' ? '管理员' : '普通用户' }}
          </el-descriptions-item>
          <el-descriptions-item label="状态">
            {{ detail.user.status === 1 ? '正常' : '已封禁' }}
          </el-descriptions-item>
          <el-descriptions-item label="注册时间">{{ formatDate(detail.user.createTime) }}</el-descriptions-item>
          <el-descriptions-item label="最近登录">{{ formatDate(detail.user.lastLoginTime) }}</el-descriptions-item>
          <el-descriptions-item label="计划">
            {{ detail.user.planCode === 'LIFETIME' ? '买断版' : '免费版' }}
          </el-descriptions-item>
          <el-descriptions-item label="点数余额">{{ detail.user.creditBalance ?? 0 }} 点</el-descriptions-item>
          <el-descriptions-item label="内容统计">
            {{ detail.user.worldCount }} 个世界 / {{ detail.user.characterCount }} 个角色
          </el-descriptions-item>
        </el-descriptions>

        <div class="grant-actions">
          <el-button type="warning" @click="grantLifetime(detail.user)">赠送买断</el-button>
          <el-button @click="openGrantCredits(detail.user)">赠送点数</el-button>
        </div>

        <h4>工作区</h4>
        <el-table :data="detail.workspaces" border size="small" empty-text="没有工作区">
          <el-table-column prop="name" label="名称" min-width="140" />
          <el-table-column prop="type" label="类型" width="100" />
          <el-table-column prop="planCode" label="计划" width="100" />
          <el-table-column prop="role" label="角色" width="90" />
          <el-table-column prop="worldCount" label="世界数" width="80" />
        </el-table>
      </template>
    </el-drawer>

    <el-dialog v-model="creditsVisible" title="赠送点数" width="440px" destroy-on-close>
      <el-alert
        :title="`赠送给 ${creditsForm.email || ''}；用于客服补发或运营赠送。`"
        type="info"
        :closable="false"
        show-icon
        class="pwd-hint"
      />
      <el-form ref="creditsRef" :model="creditsForm" :rules="creditsRules" label-position="top">
        <el-form-item label="点数" prop="points">
          <el-input-number v-model="creditsForm.points" :min="1" :max="100000" controls-position="right" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="creditsForm.remark" maxlength="255" placeholder="例如：课程演示赠送" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="creditsVisible = false">取消</el-button>
        <el-button type="primary" :loading="creditsSaving" @click="submitCredits">确认赠送</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="passwordVisible" title="重置用户密码" width="420px" destroy-on-close>
      <el-alert
        title="重置后该用户所有登录状态会失效，需要使用新密码重新登录。"
        type="warning"
        :closable="false"
        show-icon
        class="pwd-hint"
      />
      <el-form ref="passwordRef" :model="passwordForm" :rules="passwordRules" label-position="top">
        <el-form-item label="新密码" prop="newPassword">
          <el-input v-model="passwordForm.newPassword" type="password" show-password placeholder="8-32 位" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="passwordVisible = false">取消</el-button>
        <el-button type="primary" :loading="passwordSaving" @click="submitPassword">确认重置</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onBeforeUnmount, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getUser, grantCredits, grantLifetime as grantLifetimeApi, pageUsers, resetUserPassword, updateUserStatus } from '@/api/user'

const narrow = ref(window.innerWidth <= 900)
const loading = ref(false)
const rows = ref([])
const total = ref(0)
const query = reactive({ keyword: '', role: '', status: null, current: 1, size: 10 })

const detailVisible = ref(false)
const detail = ref(null)

const passwordVisible = ref(false)
const passwordSaving = ref(false)
const passwordRef = ref()
const passwordForm = reactive({ id: null, newPassword: '' })
const passwordRules = {
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 8, max: 32, message: '密码长度需为 8-32 位', trigger: 'blur' }
  ]
}

const creditsVisible = ref(false)
const creditsSaving = ref(false)
const creditsRef = ref()
const creditsForm = reactive({ id: null, email: '', points: 100, remark: '' })
const creditsRules = {
  points: [{ required: true, message: '请输入点数', trigger: 'blur' }]
}

function formatDate(value) {
  return value ? String(value).replace('T', ' ').slice(0, 16) : '-'
}

async function load() {
  loading.value = true
  try {
    const params = {
      keyword: query.keyword,
      role: query.role,
      current: query.current,
      size: query.size
    }
    if (query.status !== null && query.status !== '') {
      params.status = query.status
    }
    const data = await pageUsers(params)
    rows.value = data.records
    total.value = data.total
  } finally {
    loading.value = false
  }
}

function search() {
  query.current = 1
  load()
}

function reset() {
  query.keyword = ''
  query.role = ''
  query.status = null
  query.current = 1
  load()
}

async function openDetail(row) {
  detail.value = await getUser(row.id)
  detailVisible.value = true
}

async function refreshAfterGrant(userId) {
  await load()
  detail.value = await getUser(userId)
  detailVisible.value = true
}

async function grantLifetime(user) {
  try {
    await ElMessageBox.confirm(`给「${user.email}」赠送买断版？`, '赠送买断', { type: 'warning' })
  } catch {
    return
  }
  await grantLifetimeApi(user.id)
  ElMessage.success('已赠送买断')
  await refreshAfterGrant(user.id)
}

function openGrantCredits(user) {
  creditsForm.id = user.id
  creditsForm.email = user.email
  creditsForm.points = 100
  creditsForm.remark = ''
  creditsVisible.value = true
}

async function submitCredits() {
  try {
    await creditsRef.value.validate()
  } catch {
    return
  }
  creditsSaving.value = true
  try {
    await grantCredits(creditsForm.id, creditsForm.points, creditsForm.remark)
    ElMessage.success('点数已赠送')
    creditsVisible.value = false
    await refreshAfterGrant(creditsForm.id)
  } finally {
    creditsSaving.value = false
  }
}

async function toggle(row) {
  const next = row.status === 1 ? 0 : 1
  const action = next === 0 ? '封禁' : '解封'
  try {
    await ElMessageBox.confirm(`确定${action}用户「${row.email}」？`, `${action}用户`, {
      type: 'warning'
    })
  } catch {
    return
  }
  await updateUserStatus(row.id, next)
  ElMessage.success(`${action}成功`)
  await load()
}

function openPassword(row) {
  passwordForm.id = row.id
  passwordForm.newPassword = ''
  passwordVisible.value = true
}

async function submitPassword() {
  try {
    await passwordRef.value.validate()
  } catch {
    return
  }
  passwordSaving.value = true
  try {
    await resetUserPassword(passwordForm.id, passwordForm.newPassword)
    ElMessage.success('密码已重置，该用户需重新登录')
    passwordVisible.value = false
  } finally {
    passwordSaving.value = false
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
.users {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.head-copy {
  min-width: 0;
}

.filters {
  padding: 14px 16px 0;
  border: 1px solid var(--line);
  border-radius: var(--r-m);
  background: var(--bg-panel);
}

.pager {
  display: flex;
  justify-content: flex-end;
}

h4 {
  margin: 20px 0 10px;
  color: var(--gold-2);
  font-family: var(--serif);
  font-size: 14px;
  font-weight: 600;
}

.grant-actions {
  display: flex;
  gap: 8px;
  margin: 16px 0;
}

.pwd-hint {
  margin-bottom: 14px;
}
</style>
