<template>
  <div v-loading="loading" class="account">
    <div class="head">
      <h2>账户中心</h2>
      <p>资料、计划、点数与存储；支付暂未接入，买断与点数由管理员发放。</p>
    </div>

    <el-row :gutter="16">
      <el-col :xs="24" :sm="8">
        <el-card shadow="never">
          <div class="label">当前计划</div>
          <div class="value">{{ account?.planCode === 'LIFETIME' ? '买断版' : '免费版' }}</div>
          <div class="sub">
            {{ account?.planCode === 'LIFETIME' ? '无限世界 / 无限角色 / 去水印' : '1 个世界 / 5 个角色 / 带水印' }}
          </div>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="8">
        <el-card shadow="never">
          <div class="label">点数余额</div>
          <div class="value">{{ account?.credits?.balance ?? 0 }} 点</div>
          <div class="sub">已消耗 {{ account?.credits?.totalConsumed ?? 0 }} 点</div>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="8">
        <el-card shadow="never">
          <div class="label">云存储</div>
          <div class="value">{{ storageText }}</div>
          <div class="sub">工作区数 {{ account?.workspaceCount ?? 0 }}</div>
        </el-card>
      </el-col>
    </el-row>

    <el-card shadow="never">
      <template #header><b>资料</b></template>
      <el-form label-position="top" class="profile-form">
        <el-form-item label="登录账号">
          <el-input :model-value="account?.user?.email || account?.user?.phone || ''" disabled />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input :model-value="account?.user?.phone || '未绑定'" disabled />
        </el-form-item>
        <el-form-item label="昵称">
          <el-input v-model="profile.nickname" maxlength="32" />
        </el-form-item>
        <el-form-item label="头像">
          <div class="avatar-row">
            <div class="avatar">
              <img v-if="profile.avatarUrl" :src="profile.avatarUrl" alt="avatar" />
              <span v-else>{{ (profile.nickname || 'OC').slice(0, 1) }}</span>
            </div>
            <el-upload :show-file-list="false" :http-request="uploadAvatar" accept="image/*">
              <el-button size="small" :loading="uploading">上传头像</el-button>
            </el-upload>
          </div>
        </el-form-item>
        <el-button type="primary" :loading="saving" @click="saveProfile">保存资料</el-button>
      </el-form>
    </el-card>

    <el-card shadow="never">
      <template #header>
        <div class="ledger-head">
          <b>主页外观</b>
          <span>主题色与主页背景，只影响你的账号</span>
        </div>
      </template>
      <div class="appearance">
        <div class="appearance-form">
          <div class="appearance-label">主题色</div>
          <div class="swatches">
            <button
              v-for="color in presetColors"
              :key="color"
              class="swatch"
              :class="{ active: profile.themeColor === color }"
              :style="{ background: color }"
              :title="color"
              @click="profile.themeColor = color"
            />
            <el-color-picker v-model="profile.themeColor" />
          </div>

          <div class="appearance-label">主页背景</div>
          <div class="bg-row">
            <div class="bg-thumb" :style="previewStyle">
              <span v-if="!profile.homeBackground">未上传背景</span>
            </div>
            <el-upload :show-file-list="false" :http-request="uploadBackground" accept="image/*">
              <el-button size="small" :loading="bgUploading">上传背景</el-button>
            </el-upload>
            <el-button v-if="profile.homeBackground" size="small" @click="profile.homeBackground = ''">
              移除
            </el-button>
          </div>

          <el-button type="primary" :loading="appearanceSaving" @click="saveAppearance">
            保存外观
          </el-button>
        </div>

        <div class="appearance-preview" :style="previewStyle">
          <div class="preview-eyebrow">你的主页 · 预览</div>
          <div class="preview-title">{{ profile.nickname || '创作者' }}，欢迎回来</div>
          <div class="preview-sub">雾从海上来，故事从这里开始。</div>
        </div>
      </div>
    </el-card>

    <el-card shadow="never">
      <template #header>
        <div class="ledger-head">
          <b>点数流水</b>
          <span>共 {{ ledgerTotal }} 条</span>
        </div>
      </template>
      <el-table :data="ledger" border empty-text="还没有点数记录">
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column label="变动" width="100">
          <template #default="{ row }">
            <span :class="row.changeAmount > 0 ? 'plus' : 'minus'">
              {{ row.changeAmount > 0 ? '+' : '' }}{{ row.changeAmount }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="balanceAfter" label="余额" width="90" />
        <el-table-column label="类型" width="110">
          <template #default="{ row }">{{ typeLabel(row.type) }}</template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" min-width="180" />
        <el-table-column label="时间" width="170">
          <template #default="{ row }">{{ formatDate(row.createTime) }}</template>
        </el-table-column>
      </el-table>
      <div class="pager">
        <el-pagination
          v-model:current-page="ledgerQuery.current"
          v-model:page-size="ledgerQuery.size"
          :total="ledgerTotal"
          layout="total, prev, pager, next"
          @change="loadLedger"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '@/stores/auth'
import { getAccount, getCreditLedger, updateProfile } from '@/api/account'
import { uploadAsset } from '@/api/asset'
import { mixHex } from '@/utils/theme'

const auth = useAuthStore()
const loading = ref(false)
const saving = ref(false)
const uploading = ref(false)
const appearanceSaving = ref(false)
const bgUploading = ref(false)
const account = ref(null)
const ledger = ref([])
const ledgerTotal = ref(0)
const ledgerQuery = reactive({ current: 1, size: 10 })
const profile = reactive({
  nickname: '',
  avatarUrl: '',
  themeColor: '#7c3aed',
  homeBackground: ''
})
const presetColors = ['#7c3aed', '#0891b2', '#059669', '#ea580c', '#db2777', '#111827']

const storageText = computed(() => {
  if (!account.value) return '-'
  const used = Number(account.value.storageUsed || 0) / 1024 / 1024
  const limit = Number(account.value.storageLimit || 0) / 1024 / 1024
  return `${used.toFixed(1)} / ${limit.toFixed(0)} MB`
})

const previewStyle = computed(() => {
  const color = profile.themeColor || '#7c3aed'
  if (profile.homeBackground) {
    return {
      backgroundImage: `linear-gradient(105deg, rgba(6,10,18,.92) 0%, rgba(6,10,18,.62) 55%, rgba(6,10,18,.32) 100%), url("${profile.homeBackground}")`,
      backgroundSize: 'cover',
      backgroundPosition: 'center'
    }
  }
  return {
    background: `radial-gradient(circle at 85% 10%, ${color}66, transparent 42%), linear-gradient(135deg, ${mixHex(color, '#05070d', 0.5)}, #0b1020 72%)`
  }
})

function formatDate(value) {
  return value ? String(value).replace('T', ' ').slice(0, 16) : '-'
}

function typeLabel(type) {
  return { GRANT: '赠送', CONSUME: 'AI 消耗', RELEASE: '失败退还', ADJUST: '调整' }[type] || type
}

async function loadAccount() {
  loading.value = true
  try {
    account.value = await getAccount()
    profile.nickname = account.value.user.nickname
    profile.avatarUrl = account.value.user.avatarUrl || ''
    profile.themeColor = account.value.user.themeColor || '#7c3aed'
    profile.homeBackground = account.value.user.homeBackground || ''
  } finally {
    loading.value = false
  }
}

async function loadLedger() {
  const data = await getCreditLedger({ current: ledgerQuery.current, size: ledgerQuery.size })
  ledger.value = data.records
  ledgerTotal.value = data.total
}

async function uploadAvatar({ file }) {
  const personal = account.value?.workspaces?.find((item) => item.type === 'PERSONAL')
  if (!personal) return
  uploading.value = true
  try {
    const asset = await uploadAsset(file, personal.id, 'AVATAR')
    profile.avatarUrl = asset.url
    const user = await updateProfile({ nickname: profile.nickname, avatarUrl: profile.avatarUrl })
    auth.user = user
    if (account.value) account.value.user = user
    ElMessage.success('头像已更新')
  } finally {
    uploading.value = false
  }
}

async function uploadBackground({ file }) {
  const personal = account.value?.workspaces?.find((item) => item.type === 'PERSONAL')
  if (!personal) return
  bgUploading.value = true
  try {
    const asset = await uploadAsset(file, personal.id, 'COVER')
    profile.homeBackground = asset.url
    ElMessage.success('背景上传成功，点击“保存外观”后生效')
  } finally {
    bgUploading.value = false
  }
}

async function saveAppearance() {
  appearanceSaving.value = true
  try {
    const user = await updateProfile({
      themeColor: profile.themeColor,
      homeBackground: profile.homeBackground
    })
    auth.user = user
    if (account.value) account.value.user = user
    ElMessage.success('主页外观已保存')
  } finally {
    appearanceSaving.value = false
  }
}

async function saveProfile() {
  saving.value = true
  try {
    const user = await updateProfile({ nickname: profile.nickname, avatarUrl: profile.avatarUrl })
    auth.user = user
    ElMessage.success('资料已保存')
    await loadAccount()
  } finally {
    saving.value = false
  }
}

onMounted(async () => {
  await loadAccount()
  await loadLedger()
})
</script>

<style scoped>
.account {
  max-width: 1000px;
  margin: 0 auto;
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.head h2 {
  margin: 0 0 4px;
  font-size: 22px;
}

.head p {
  margin: 0;
  color: #6b7280;
  font-size: 12px;
}

.label {
  font-size: 12px;
  color: #6b7280;
}

.value {
  font-size: 24px;
  font-weight: 800;
  margin: 6px 0 4px;
}

.sub {
  font-size: 12px;
  color: #9ca3af;
}

.profile-form {
  max-width: 460px;
}

.avatar-row {
  display: flex;
  align-items: center;
  gap: 12px;
}

.avatar {
  width: 64px;
  height: 64px;
  border-radius: 14px;
  background: var(--el-color-primary, #7c3aed);
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 22px;
  font-weight: 700;
  overflow: hidden;
}

.appearance {
  display: grid;
  grid-template-columns: minmax(0, 1fr) minmax(0, 1fr);
  gap: 24px;
  align-items: stretch;
}

.appearance-label {
  font-size: 12px;
  color: #6b7280;
  margin: 2px 0 8px;
}

.swatches {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 18px;
}

.swatch {
  width: 30px;
  height: 30px;
  border-radius: 9px;
  border: 2px solid transparent;
  cursor: pointer;
}

.swatch.active {
  border-color: #111827;
  box-shadow: 0 0 0 3px rgba(17, 24, 39, 0.1);
}

.bg-row {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 18px;
}

.bg-thumb {
  width: 150px;
  height: 82px;
  border-radius: 10px;
  background: #f3f4f6;
  background-size: cover;
  background-position: center;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #9ca3af;
  font-size: 11px;
  overflow: hidden;
}

.appearance-preview {
  min-height: 230px;
  border-radius: 16px;
  padding: 26px;
  color: #fff;
  display: flex;
  flex-direction: column;
  justify-content: flex-end;
  background-size: cover;
  background-position: center;
  box-shadow: inset 0 0 0 1px rgba(255, 255, 255, 0.12);
}

.preview-eyebrow {
  font-size: 10px;
  letter-spacing: 0.14em;
  color: rgba(255, 255, 255, 0.62);
  text-transform: uppercase;
}

.preview-title {
  font-size: 22px;
  font-weight: 800;
  margin: 8px 0 6px;
}

.preview-sub {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.72);
}

.avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.ledger-head {
  display: flex;
  justify-content: space-between;
  color: #6b7280;
  font-size: 12px;
}

.plus {
  color: #059669;
  font-weight: 600;
}

.minus {
  color: #dc2626;
  font-weight: 600;
}

.pager {
  display: flex;
  justify-content: flex-end;
  margin-top: 12px;
}

@media (max-width: 800px) {
  .appearance {
    grid-template-columns: 1fr;
  }
}
</style>
