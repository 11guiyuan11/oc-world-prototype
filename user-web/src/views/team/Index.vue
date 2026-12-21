<template>
  <div class="team-page">
    <header class="oc-page-head">
      <div class="head-copy">
        <div class="oc-mini-label">TEAM · 协作工作区</div>
        <h2>团队协作</h2>
        <p>买断版可创建 1 个团队工作区，最多 5 个席位；成员按角色共享世界观。</p>
      </div>
      <div class="oc-filters">
        <el-button v-if="!team" type="primary" @click="createDialog = true">创建团队</el-button>
      </div>
    </header>

    <el-card v-if="!team" shadow="never">
      <el-empty description="还没有团队工作区">
        <el-button type="primary" @click="createDialog = true">创建团队</el-button>
      </el-empty>
      <el-alert
        v-if="!isLifetime"
        title="当前账号需要买断版才能创建团队；可让管理员在用户管理中赠送买断。"
        type="info"
        :closable="false"
        show-icon
      />
    </el-card>

    <template v-else>
      <el-card shadow="never">
        <div class="team-head">
          <div>
            <div class="team-name">{{ team.name }}</div>
            <div class="team-meta">{{ team.planCode }} · {{ members.length }} / 5 席位</div>
          </div>
          <el-button v-if="canManage" type="primary" @click="openInvite">邀请成员</el-button>
        </div>

        <el-table v-loading="loading" :data="members" border empty-text="还没有成员">
          <el-table-column prop="nickname" label="昵称" min-width="140" />
          <el-table-column prop="email" label="邮箱" min-width="200" />
          <el-table-column label="角色" width="180">
            <template #default="{ row }">
              <el-tag v-if="row.role === 'OWNER'" type="warning" size="small">所有者</el-tag>
              <el-select
                v-else-if="canManage"
                :model-value="row.role"
                size="small"
                @change="(role) => changeRole(row, role)"
              >
                <el-option label="管理员" value="ADMIN" />
                <el-option label="编辑" value="EDITOR" />
                <el-option label="只读" value="VIEWER" />
              </el-select>
              <span v-else>{{ roleLabel(row.role) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="加入时间" width="170">
            <template #default="{ row }">{{ formatDate(row.joinedAt) }}</template>
          </el-table-column>
          <el-table-column v-if="canManage" label="操作" width="110">
            <template #default="{ row }">
              <el-button
                v-if="row.role !== 'OWNER'"
                link
                type="danger"
                @click="remove(row)"
              >
                移除
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-card>

      <el-alert
        title="邀请链接 7 天有效；被邀请人需使用邀请邮箱注册/登录后接受。团队工作区可在「我的世界观」顶部切换。"
        type="info"
        :closable="false"
        show-icon
      />
    </template>

    <el-dialog v-model="createDialog" title="创建团队工作区" width="440px" destroy-on-close>
      <el-form ref="createRef" :model="createForm" :rules="createRules" label-position="top">
        <el-form-item label="团队名称" prop="name">
          <el-input v-model="createForm.name" maxlength="80" placeholder="例如：雾港制作组" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="createDialog = false">取消</el-button>
        <el-button type="primary" :loading="creating" @click="submitCreate">创建</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="inviteDialog" title="邀请成员" width="460px" destroy-on-close>
      <el-form ref="inviteRef" :model="inviteForm" :rules="inviteRules" label-position="top">
        <el-form-item label="成员邮箱" prop="email">
          <el-input v-model="inviteForm.email" placeholder="teammate@example.com" />
        </el-form-item>
        <el-form-item label="角色">
          <el-select v-model="inviteForm.role">
            <el-option label="管理员" value="ADMIN" />
            <el-option label="编辑" value="EDITOR" />
            <el-option label="只读" value="VIEWER" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="inviteDialog = false">取消</el-button>
        <el-button type="primary" :loading="inviting" @click="submitInvite">生成邀请链接</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="linkDialog" title="邀请链接" width="560px">
      <el-alert
        :title="`发送给 ${inviteResult?.email}（${roleLabel(inviteResult?.role)}），7 天内有效`"
        type="success"
        :closable="false"
        show-icon
      />
      <el-input :model-value="fullInviteLink" readonly class="link-input">
        <template #append>
          <el-button @click="copyLink">复制</el-button>
        </template>
      </el-input>
      <template #footer>
        <el-button type="primary" @click="linkDialog = false">完成</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { listWorkspaces } from '@/api/workspace'
import { getAccount } from '@/api/account'
import {
  createTeam,
  inviteMember,
  listMembers,
  removeMember,
  updateMemberRole
} from '@/api/team'

const loading = ref(false)
const creating = ref(false)
const inviting = ref(false)
const workspaces = ref([])
const members = ref([])
const isLifetime = ref(false)
const createDialog = ref(false)
const inviteDialog = ref(false)
const linkDialog = ref(false)
const inviteResult = ref(null)
const createRef = ref()
const inviteRef = ref()

const createForm = reactive({ name: '' })
const createRules = { name: [{ required: true, message: '请输入团队名称', trigger: 'blur' }] }
const inviteForm = reactive({ email: '', role: 'EDITOR' })
const inviteRules = {
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '邮箱格式不正确', trigger: 'blur' }
  ]
}

const team = computed(() => workspaces.value.find((item) => item.type === 'TEAM') || null)
const canManage = computed(() => team.value && ['OWNER', 'ADMIN'].includes(team.value.role))
const fullInviteLink = computed(() =>
  inviteResult.value ? `${location.origin}${inviteResult.value.invitePath}` : ''
)

function roleLabel(role) {
  return { OWNER: '所有者', ADMIN: '管理员', EDITOR: '编辑', VIEWER: '只读' }[role] || role
}

function formatDate(value) {
  return value ? String(value).replace('T', ' ').slice(0, 16) : '-'
}

async function loadWorkspaces() {
  workspaces.value = await listWorkspaces()
}

async function loadMembers() {
  if (!team.value) {
    members.value = []
    return
  }
  loading.value = true
  try {
    members.value = await listMembers(team.value.id)
  } finally {
    loading.value = false
  }
}

async function submitCreate() {
  try {
    await createRef.value.validate()
  } catch {
    return
  }
  creating.value = true
  try {
    await createTeam({ name: createForm.name })
    ElMessage.success('团队已创建')
    createDialog.value = false
    createForm.name = ''
    await loadWorkspaces()
    await loadMembers()
  } finally {
    creating.value = false
  }
}

function openInvite() {
  inviteForm.email = ''
  inviteForm.role = 'EDITOR'
  inviteDialog.value = true
}

async function submitInvite() {
  try {
    await inviteRef.value.validate()
  } catch {
    return
  }
  inviting.value = true
  try {
    inviteResult.value = await inviteMember(team.value.id, {
      email: inviteForm.email,
      role: inviteForm.role
    })
    inviteDialog.value = false
    linkDialog.value = true
    await loadMembers()
  } finally {
    inviting.value = false
  }
}

async function copyLink() {
  try {
    await navigator.clipboard.writeText(fullInviteLink.value)
    ElMessage.success('链接已复制')
  } catch {
    ElMessage.warning('浏览器不允许自动复制，请手动选择链接')
  }
}

async function changeRole(member, role) {
  await updateMemberRole(team.value.id, member.userId, role)
  ElMessage.success('角色已更新')
  await loadMembers()
}

async function remove(member) {
  try {
    await ElMessageBox.confirm(`移除成员「${member.nickname}」？`, '移除成员', { type: 'warning' })
  } catch {
    return
  }
  await removeMember(team.value.id, member.userId)
  ElMessage.success('已移除')
  await loadMembers()
}

onMounted(async () => {
  const account = await getAccount()
  isLifetime.value = account.planCode === 'LIFETIME'
  await loadWorkspaces()
  await loadMembers()
})
</script>

<style scoped>
.team-page {
  max-width: 1000px;
  margin: 0 auto;
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.head-copy {
  min-width: 0;
}

.team-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 14px;
}

.team-name {
  color: var(--gold-2);
  font-family: var(--serif);
  font-size: 17px;
  font-weight: 600;
}

.team-meta {
  margin-top: 2px;
  color: var(--tx-4);
  font-family: var(--mono);
  font-size: 10px;
  letter-spacing: 0.06em;
}

.link-input {
  margin-top: 14px;
}
</style>
