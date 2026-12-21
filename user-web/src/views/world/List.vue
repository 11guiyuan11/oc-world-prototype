<template>
  <div class="worlds">
    <div class="oc-page-head">
      <div>
        <div class="oc-mini-label">WORLD CONSTELLATIONS</div>
        <h2>世界星域</h2>
        <p>每一片星域，都是一整套尚未展开的命运牌阵。</p>
      </div>
      <div class="oc-filters">
        <el-select v-model="workspaceId" size="small" class="workspace-select" @change="onWorkspaceChange">
          <el-option
            v-for="ws in workspaces"
            :key="ws.id"
            :label="`${ws.name} · ${ws.type === 'TEAM' ? '团队' : '个人'}`"
            :value="ws.id"
          />
        </el-select>
        <el-input
          v-model="query.keyword"
          placeholder="搜索星域…"
          clearable
          class="search"
          @keyup.enter="search"
          @clear="search"
        />
        <el-button @click="search">搜索</el-button>
        <el-button type="primary" :disabled="!workspace || !canEdit" @click="openCreate">新世界</el-button>
      </div>
    </div>

    <div class="sub-line">
      <span>{{ workspace?.name || '个人工作区' }}</span>
      <span class="dot">·</span>
      <span>{{ workspace?.planCode === 'LIFETIME' ? '买断版' : '免费版' }}</span>
      <span class="dot">·</span>
      <span>存储 {{ storageText }}</span>
      <el-tag v-if="workspace?.type === 'TEAM'" size="small" type="warning">
        {{ roleLabel(workspace.role) }}
      </el-tag>
    </div>

    <div v-loading="loading" class="oc-world-grid">
      <article
        v-for="(world, index) in worlds"
        :key="world.id"
        class="oc-world-card"
        :class="`wc${(index % 5) + 1}`"
        @click="openDetail(world)"
      >
        <div class="cover-art" :style="coverStyle(world)" />
        <div class="wcorners">
          <span class="oc-corner tl"></span>
          <span class="oc-corner tr"></span>
          <span class="oc-corner bl"></span>
          <span class="oc-corner br"></span>
        </div>
        <svg class="pin" viewBox="0 0 24 24" fill="currentColor" aria-hidden="true">
          <path d="M12 2l1.8 5.2L19 9l-5.2 1.8L12 16l-1.8-5.2L5 9l5.2-1.8L12 2zM19 15l.8 2.2L22 18l-2.2.8L19 21l-.8-2.2L16 18l2.2-.8L19 15z" />
        </svg>

        <div v-if="canEdit" class="card-actions" @click.stop>
          <button class="card-btn" @click="openEdit(world)">编辑</button>
          <button class="card-btn is-danger" @click="remove(world)">删除</button>
        </div>

        <div class="info">
          <div class="roman">ARCANA · {{ toRoman(index + 1) }}</div>
          <h3>{{ world.name }}</h3>
          <p>{{ world.era || '未设定时代' }} · {{ world.tagline || '还没有一句话简介' }}</p>
          <div class="metas">
            <span>◈ {{ visibilityLabel(world.visibility) }}</span>
            <span v-if="world.genreTags?.length">✧ {{ world.genreTags.slice(0, 2).join(' / ') }}</span>
            <span>⌁ {{ formatDate(world.updateTime) }}</span>
          </div>
        </div>
      </article>

      <div
        v-if="!loading && canEdit"
        class="oc-world-card is-new"
        @click="openCreate"
      >
        <div class="new-inner">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round">
            <path d="M12 5v14M5 12h14" />
          </svg>
          <div class="new-title">抽出新世界</div>
          <div class="new-sub">Create a new constellation</div>
        </div>
      </div>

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

// 顶栏全局搜索会把关键词带进地址栏，这里保持列表页与地址栏同步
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
  return value ? String(value).replace('T', ' ').slice(0, 10) : '-'
}

function toRoman(num) {
  const table = [
    [100, 'C'], [90, 'XC'], [50, 'L'], [40, 'XL'], [10, 'X'], [9, 'IX'], [5, 'V'], [4, 'IV'], [1, 'I']
  ]
  let rest = Math.max(1, Math.floor(num))
  let out = ''
  for (const [value, symbol] of table) {
    while (rest >= value) {
      out += symbol
      rest -= value
    }
  }
  return out
}

function visibilityLabel(value) {
  return { PRIVATE: '私密', UNLISTED: '不公开', PUBLIC: '公开' }[value] || value
}

function roleLabel(role) {
  return { OWNER: '所有者', ADMIN: '管理员', EDITOR: '编辑', VIEWER: '只读' }[role] || role
}

function coverStyle(world) {
  if (!world.coverUrl) return undefined
  return {
    backgroundImage: `url(${world.coverUrl})`,
    backgroundSize: 'cover',
    backgroundPosition: 'center'
  }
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
  max-width: 1180px;
  margin: 0 auto;
}

.workspace-select {
  width: 200px;
}

.search {
  width: 220px;
}

.sub-line {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 8px;
  margin: -8px 0 18px;
  color: var(--tx-3);
  font-family: var(--mono);
  font-size: 10.5px;
}

.sub-line .dot {
  color: var(--tx-4);
}

.oc-world-grid {
  min-height: 260px;
}

.oc-world-card .pin {
  width: 16px;
  height: 16px;
  filter: drop-shadow(0 0 8px rgba(217, 183, 120, 0.5));
}

.card-actions {
  position: absolute;
  top: 12px;
  left: 12px;
  z-index: 4;
  display: flex;
  gap: 6px;
}

.card-btn {
  padding: 4px 10px;
  border: 1px solid var(--line-2);
  border-radius: 999px;
  background: rgba(10, 8, 26, 0.78);
  color: var(--tx-2);
  font-size: 10.5px;
  font-weight: 600;
  cursor: pointer;
  backdrop-filter: blur(8px);
  -webkit-backdrop-filter: blur(8px);
  transition: all 0.2s var(--ease);
}

.card-btn:hover {
  border-color: var(--gold-line);
  color: var(--gold-2);
}

.card-btn.is-danger:hover {
  border-color: rgba(244, 114, 182, 0.4);
  color: var(--rose);
}

.oc-world-card.is-new .new-inner {
  color: var(--tx-3);
  text-align: center;
}

.oc-world-card.is-new svg {
  width: 24px;
  height: 24px;
  margin: 0 auto 10px;
}

.oc-world-card.is-new .new-title {
  color: var(--gold-2);
  font-family: var(--serif);
  font-size: 15px;
}

.oc-world-card.is-new .new-sub {
  margin-top: 4px;
  font-size: 10px;
}

.empty {
  grid-column: 1 / -1;
}

.pager {
  display: flex;
  justify-content: center;
  margin-top: 22px;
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
  display: flex;
  align-items: center;
  justify-content: center;
  width: 120px;
  height: 72px;
  border: 1px solid var(--line-2);
  border-radius: 8px;
  background: var(--bg-input);
  color: var(--tx-4);
  font-size: 12px;
  object-fit: cover;
}

@media (max-width: 900px) {
  .form-row {
    grid-template-columns: 1fr;
  }

  .workspace-select,
  .search {
    width: 100%;
  }
}
</style>
