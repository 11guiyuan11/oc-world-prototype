<template>
  <div class="worlds">
    <div class="head">
      <div>
        <h1>我的世界观</h1>
        <div class="workspace-row">
          <el-select v-model="workspaceId" size="small" class="workspace-select" @change="onWorkspaceChange">
            <el-option
              v-for="ws in workspaces"
              :key="ws.id"
              :label="`${ws.name} · ${ws.type === 'TEAM' ? '团队' : '个人'}`"
              :value="ws.id"
            />
          </el-select>
          <el-tag v-if="workspace?.type === 'TEAM'" size="small" type="warning">
            {{ roleLabel(workspace.role) }}
          </el-tag>
        </div>
        <p class="sub">
          {{ workspace?.name || '个人工作区' }} ·
          {{ workspace?.planCode === 'LIFETIME' ? '买断版' : '免费版' }} ·
          存储 {{ storageText }}
        </p>
      </div>
      <el-button type="primary" :disabled="!workspace || !canEdit" @click="openCreate">新建世界观</el-button>
    </div>

    <div class="toolbar">
      <el-input
        v-model="query.keyword"
        placeholder="搜索名称或一句话简介"
        clearable
        class="search"
        @keyup.enter="search"
      />
      <el-button @click="search">搜索</el-button>
      <el-button @click="reset">重置</el-button>
    </div>

    <div v-loading="loading" class="grid">
      <el-card
        v-for="world in worlds"
        :key="world.id"
        shadow="hover"
        class="card"
        @click="openDetail(world)"
      >
        <div class="cover" :style="coverStyle(world)">
          <span v-if="!world.coverUrl">{{ world.name.slice(0, 1) }}</span>
        </div>
        <div class="body">
          <div class="title-row">
            <h3>{{ world.name }}</h3>
            <el-tag size="small" type="info">{{ visibilityLabel(world.visibility) }}</el-tag>
          </div>
          <p class="tagline">{{ world.tagline || '还没有一句话简介' }}</p>
          <div class="tags">
            <el-tag v-for="tag in world.genreTags || []" :key="tag" size="small">{{ tag }}</el-tag>
          </div>
          <div class="meta">
            {{ world.era || '未设定时代' }} · 更新于 {{ formatDate(world.updateTime) }}
          </div>
          <div class="actions" v-if="canEdit" @click.stop>
            <el-button link type="primary" @click="openEdit(world)">编辑</el-button>
            <el-button link type="danger" @click="remove(world)">删除</el-button>
          </div>
        </div>
      </el-card>

      <el-empty
        v-if="!loading && worlds.length === 0"
        class="empty"
        description="还没有世界观，先建一个吧"
      />
    </div>

    <div class="pager" v-if="total > 0">
      <el-pagination
        v-model:current-page="query.current"
        v-model:page-size="query.size"
        :total="total"
        layout="total, prev, pager, next"
        @change="load"
      />
    </div>

    <el-dialog
      v-model="dialogVisible"
      :title="editingId ? '编辑世界观' : '新建世界观'"
      width="600px"
      destroy-on-close
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
        <el-form-item label="世界观名称" prop="name">
          <el-input v-model="form.name" maxlength="120" show-word-limit placeholder="例如：雾港纪事" />
        </el-form-item>
        <el-form-item label="一句话简介">
          <el-input v-model="form.tagline" maxlength="255" placeholder="星历 302 年，雾从海上来" />
        </el-form-item>
        <el-form-item label="类型标签">
          <el-input v-model="genreText" placeholder="奇幻、悬疑、蒸汽朋克（用逗号分隔）" />
        </el-form-item>
        <div class="form-row">
          <el-form-item label="时代背景">
            <el-input v-model="form.era" placeholder="例如：蒸汽纪元" />
          </el-form-item>
          <el-form-item label="纪年名称">
            <el-input v-model="form.calendarName" placeholder="例如：星历" />
          </el-form-item>
          <el-form-item label="纪年起点">
            <el-input-number v-model="form.calendarStart" :min="0" :max="99999" controls-position="right" />
          </el-form-item>
        </div>
        <el-form-item label="封面">
          <div class="cover-upload">
            <img v-if="form.coverUrl" :src="form.coverUrl" alt="cover" />
            <div v-else class="cover-placeholder">未上传</div>
            <el-upload :show-file-list="false" :http-request="uploadCover" accept="image/*">
              <el-button size="small" :loading="uploading">上传封面</el-button>
            </el-upload>
          </div>
        </el-form-item>
        <el-form-item label="长简介">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="4"
            maxlength="2000"
            show-word-limit
            placeholder="世界观背景、规则、冲突……"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="submit">
          {{ editingId ? '保存' : '创建' }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { listWorkspaces } from '@/api/workspace'
import { createWorld, deleteWorld, pageWorlds, updateWorld } from '@/api/world'
import { uploadAsset } from '@/api/asset'

const router = useRouter()
const route = useRoute()
const loading = ref(false)
const saving = ref(false)
const uploading = ref(false)
const workspaces = ref([])
const workspaceId = ref(null)
const worlds = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const editingId = ref(null)
const editingVersion = ref(null)
const formRef = ref()
const genreText = ref('')

const query = reactive({
  keyword: typeof route.query.keyword === 'string' ? route.query.keyword : '',
  current: 1,
  size: 12
})

// 指挥条全局搜索会把关键词带进地址栏，这里保持列表页与地址栏同步
watch(
  () => route.query.keyword,
  (value) => {
    const kw = typeof value === 'string' ? value : ''
    if (kw !== query.keyword) {
      query.keyword = kw
      query.current = 1
      load()
    }
  }
)
const form = reactive({
  name: '',
  tagline: '',
  era: '',
  calendarName: '',
  calendarStart: null,
  coverUrl: '',
  description: ''
})

const workspace = computed(
  () => workspaces.value.find((item) => item.id === workspaceId.value) || workspaces.value[0] || null
)
const canEdit = computed(
  () => !workspace.value || ['OWNER', 'ADMIN', 'EDITOR'].includes(workspace.value.role)
)

const rules = {
  name: [{ required: true, message: '请输入世界观名称', trigger: 'blur' }]
}

const storageText = computed(() => {
  if (!workspace.value) return '-'
  const used = Number(workspace.value.storageUsed || 0) / 1024 / 1024
  const limit = Number(workspace.value.storageLimit || 0) / 1024 / 1024
  return `${used.toFixed(1)} / ${limit.toFixed(0)} MB`
})

function formatDate(value) {
  return value ? String(value).replace('T', ' ').slice(0, 16) : '-'
}

function visibilityLabel(value) {
  return { PRIVATE: '私密', UNLISTED: '不公开', PUBLIC: '公开' }[value] || value
}

function roleLabel(role) {
  return { OWNER: '所有者', ADMIN: '管理员', EDITOR: '编辑', VIEWER: '只读' }[role] || role
}

function coverStyle(world) {
  if (world.coverUrl) {
    return {
      backgroundImage: `url(${world.coverUrl})`,
      backgroundSize: 'cover',
      backgroundPosition: 'center'
    }
  }
  const colors = ['#9b86c8', '#2563eb', '#db2777', '#8fa8c4', '#ea580c']
  const color = colors[Number(world.id || 0) % colors.length]
  return { background: `linear-gradient(135deg, ${color}, #2b2338)` }
}

async function loadWorkspaces() {
  workspaces.value = await listWorkspaces()
  if (!workspaces.value.some((item) => item.id === workspaceId.value)) {
    const personal = workspaces.value.find((item) => item.type === 'PERSONAL')
    workspaceId.value = (personal || workspaces.value[0])?.id || null
  }
}

function onWorkspaceChange() {
  query.current = 1
  load()
}

async function load() {
  if (!workspace.value) return
  loading.value = true
  try {
    const data = await pageWorlds({
      workspaceId: workspace.value.id,
      keyword: query.keyword,
      current: query.current,
      size: query.size
    })
    worlds.value = data.records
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
  query.current = 1
  load()
}

function resetForm() {
  form.name = ''
  form.tagline = ''
  form.era = ''
  form.calendarName = ''
  form.calendarStart = null
  form.coverUrl = ''
  form.description = ''
  genreText.value = ''
  editingId.value = null
  editingVersion.value = null
}

function openCreate() {
  if (!canEdit.value) return
  resetForm()
  dialogVisible.value = true
}

function openEdit(world) {
  if (!canEdit.value) return
  editingId.value = world.id
  editingVersion.value = world.version
  form.name = world.name
  form.tagline = world.tagline || ''
  form.era = world.era || ''
  form.calendarName = world.calendarName || ''
  form.calendarStart = world.calendarStart ?? null
  form.coverUrl = world.coverUrl || ''
  form.description = world.description || ''
  genreText.value = (world.genreTags || []).join('、')
  dialogVisible.value = true
}

function parseTags(text) {
  return text
    .split(/[,，、\s]+/)
    .map((tag) => tag.trim())
    .filter(Boolean)
}

async function uploadCover({ file }) {
  if (!workspace.value) return
  uploading.value = true
  try {
    const asset = await uploadAsset(file, workspace.value.id, 'COVER')
    form.coverUrl = asset.url
    ElMessage.success('封面上传成功')
  } finally {
    uploading.value = false
  }
}

async function submit() {
  try {
    await formRef.value.validate()
  } catch {
    return
  }
  if (!workspace.value) return
  if (!canEdit.value) {
    ElMessage.warning('当前角色只有只读权限')
    return
  }
  saving.value = true
  try {
    const payload = {
      workspaceId: workspace.value.id,
      name: form.name,
      tagline: form.tagline,
      genreTags: parseTags(genreText.value),
      era: form.era,
      calendarName: form.calendarName,
      calendarStart: form.calendarStart,
      coverUrl: form.coverUrl,
      description: form.description
    }
    if (editingId.value) {
      await updateWorld(editingId.value, { ...payload, version: editingVersion.value })
      ElMessage.success('已保存')
    } else {
      await createWorld(payload)
      ElMessage.success('世界观已创建')
    }
    dialogVisible.value = false
    await load()
  } finally {
    saving.value = false
  }
}

async function remove(world) {
  if (!canEdit.value) return
  try {
    await ElMessageBox.confirm(
      `删除「${world.name}」会同时删除其角色，且不可恢复。确定继续？`,
      '删除世界观',
      { type: 'warning' }
    )
  } catch {
    return
  }
  await deleteWorld(world.id)
  ElMessage.success('已删除')
  await load()
}

function openDetail(world) {
  router.push(`/worlds/${world.id}`)
}

onMounted(async () => {
  await loadWorkspaces()
  await load()
})
</script>

<style scoped>
.worlds {
  max-width: 1100px;
  margin: 0 auto;
}

.head {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 16px;
  margin-bottom: 18px;
}

h1 {
  margin: 0 0 6px;
  font-size: 24px;
}

.sub {
  margin: 0;
  color: #77688c;
  font-size: 13px;
}

.workspace-row {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 8px;
}

.workspace-select {
  width: 280px;
}

.toolbar {
  display: flex;
  gap: 8px;
  margin-bottom: 16px;
}

.search {
  max-width: 300px;
}

.grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(268px, 1fr));
  gap: 16px;
  min-height: 240px;
}

.card {
  cursor: pointer;
  overflow: hidden;
}

.cover {
  height: 112px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 34px;
  font-weight: 800;
  margin: -20px -20px 14px;
}

.body {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.title-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
}

h3 {
  margin: 0;
  font-size: 17px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.tagline {
  margin: 0;
  color: #77688c;
  font-size: 13px;
  min-height: 20px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.tags {
  display: flex;
  gap: 6px;
  flex-wrap: wrap;
  min-height: 24px;
}

.meta {
  color: #a99cb8;
  font-size: 11px;
}

.actions {
  border-top: 1px solid #f6f1fa;
  padding-top: 8px;
  display: flex;
  justify-content: flex-end;
}

.empty {
  grid-column: 1 / -1;
}

.pager {
  display: flex;
  justify-content: center;
  margin-top: 18px;
}

.form-row {
  display: grid;
  grid-template-columns: 1.2fr 1fr 0.8fr;
  gap: 12px;
}

.cover-upload {
  display: flex;
  align-items: center;
  gap: 12px;
}

.cover-upload img,
.cover-placeholder {
  width: 120px;
  height: 72px;
  border-radius: 8px;
  object-fit: cover;
  background: #f6f1fa;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #a99cb8;
  font-size: 12px;
}

@media (max-width: 900px) {
  .grid {
    grid-template-columns: 1fr;
  }
  .form-row {
    grid-template-columns: 1fr;
  }
}
</style>
