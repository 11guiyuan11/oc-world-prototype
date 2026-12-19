<template>
  <div class="share-page">
    <WorldTabs :world-id="worldId" :world-name="world?.name" active="share" />

    <section class="share-hero">
      <div>
        <p class="hero-kicker">CHARACTER CARD · 展示卡</p>
        <h2>把角色做成一张可分享的档案</h2>
        <p>选择角色、版式和可见字段，保存后生成公开链接，也可以直接导出 PNG。</p>
      </div>
      <div class="hero-side">
        <span class="plan-pill" :class="{ lifetime: !watermark }">{{ watermark ? 'FREE · 带水印' : 'LIFETIME · 无水印' }}</span>
        <span class="hero-count">{{ characters.length }} 个角色可选</span>
      </div>
    </section>

    <div v-if="characters.length === 0" class="empty-wrap">
      <el-empty description="还没有角色，先到「概览与角色」添加角色" />
    </div>

    <div v-else class="layout">
      <el-card shadow="never" class="config">
        <div class="config-section">
          <div class="section-label">选择角色</div>
          <el-select v-model="characterId" style="width: 100%" @change="loadCard">
            <el-option v-for="c in characters" :key="c.id" :label="c.name" :value="c.id">
              <div class="character-option">
                <el-avatar :size="22" :src="c.avatarUrl || undefined" :style="{ background: c.themeColor || '#7c3aed' }">
                  {{ c.name?.slice(0, 1) }}
                </el-avatar>
                <span>{{ c.name }}</span>
                <small>{{ c.identity || '身份未设定' }}</small>
              </div>
            </el-option>
          </el-select>
          <p v-if="selected" class="selected-hint">
            {{ selected.faction || '未设定阵营' }} · {{ selected.age ? `${selected.age} 岁` : '年龄未设定' }}
          </p>
        </div>

        <div class="config-section">
          <div class="section-label">主题</div>
          <div class="theme-list">
            <button
              v-for="item in themes"
              :key="item.value"
              class="theme-item"
              :class="{ active: theme === item.value }"
              :title="item.label"
              @click="theme = item.value"
            >
              <span class="theme-dot" :style="{ background: item.color }" />
              <span>{{ item.label }}</span>
            </button>
          </div>
        </div>

        <div class="config-section">
          <div class="section-label">版式</div>
          <div class="layout-list">
            <button
              v-for="item in layouts"
              :key="item.value"
              class="layout-item"
              :class="{ active: layout === item.value }"
              @click="layout = item.value"
            >
              <span class="layout-preview" :class="`preview-${item.value}`">
                <i /><b /><em />
              </span>
              <span>{{ item.label }}</span>
            </button>
          </div>
        </div>

        <div class="config-section">
          <div class="section-label">展示字段</div>
          <div class="fields">
            <el-checkbox v-model="fields.avatar">头像</el-checkbox>
            <el-checkbox v-model="fields.name">角色名</el-checkbox>
            <el-checkbox v-model="fields.identity">身份</el-checkbox>
            <el-checkbox v-model="fields.aliases">别名</el-checkbox>
            <el-checkbox v-model="fields.faction">阵营</el-checkbox>
            <el-checkbox v-model="fields.age">年龄</el-checkbox>
            <el-checkbox v-model="fields.intro">简介</el-checkbox>
            <el-checkbox v-model="fields.tags">性格标签</el-checkbox>
            <el-checkbox v-model="fields.attributes">人物面板</el-checkbox>
            <el-checkbox v-model="fields.world">世界观</el-checkbox>
          </div>
        </div>

        <el-alert
          v-if="watermark"
          title="免费版导出与公开页会带 OCREATE 水印；买断版自动去水印。"
          type="warning"
          :closable="false"
          show-icon
          class="watermark-hint"
        />

        <div class="buttons">
          <el-button type="primary" :loading="saving" @click="save">保存并生成链接</el-button>
          <el-button :loading="exporting" @click="exportPng">导出 PNG</el-button>
        </div>

        <div v-if="publicPath" class="link-box">
          <div class="link-head">
            <span>公开分享链接</span>
            <span>浏览 {{ viewCount }} 次</span>
          </div>
          <el-input :model-value="fullLink" readonly>
            <template #append>
              <el-button @click="copyLink">复制</el-button>
            </template>
          </el-input>
          <div class="link-actions">
            <el-button text type="primary" @click="openPublic">打开公开页 →</el-button>
            <span>链接更新后仍保持同一个 slug</span>
          </div>
        </div>
      </el-card>

      <div class="preview-wrap">
        <div class="preview-toolbar">
          <span>实时预览</span>
          <span>{{ layoutLabel }} · {{ themeLabel }}</span>
        </div>
        <div ref="cardRef" class="preview" :class="`preview-${layout}`">
          <ShareCardView
            :data="cardData"
            :fields="fields"
            :theme="theme"
            :layout="layout"
            :watermark="watermark"
          />
        </div>
        <p class="preview-note">导出为 2 倍像素 PNG；公开页使用同一份卡片配置。</p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { toPng } from 'html-to-image'
import WorldTabs from '@/components/WorldTabs.vue'
import ShareCardView from '@/components/ShareCardView.vue'
import { getWorld } from '@/api/world'
import { pageCharacters } from '@/api/character'
import { listWorkspaces } from '@/api/workspace'
import { getShareCard, saveShareCard } from '@/api/share'

const route = useRoute()
const worldId = Number(route.params.id)

const world = ref(null)
const characters = ref([])
const workspacePlan = ref('FREE')
const characterId = ref(null)
const theme = ref('violet')
const layout = ref('card')
const fields = reactive({
  avatar: true,
  name: true,
  identity: true,
  aliases: true,
  faction: true,
  age: true,
  intro: true,
  tags: true,
  attributes: true,
  world: true
})
const version = ref(null)
const publicSlug = ref('')
const publicPath = ref('')
const viewCount = ref(0)
const saving = ref(false)
const exporting = ref(false)
const cardRef = ref()

const themes = [
  { value: 'violet', label: '紫雾', color: 'linear-gradient(135deg,#9b86c8,#4c1d95)' },
  { value: 'ocean', label: '深海', color: 'linear-gradient(135deg,#8fa8c4,#0e7490)' },
  { value: 'ink', label: '墨夜', color: 'linear-gradient(135deg,#374151,#030712)' },
  { value: 'rose', label: '绯红', color: 'linear-gradient(135deg,#e11d48,#4c0519)' },
  { value: 'ember', label: '余烬', color: 'linear-gradient(135deg,#ea580c,#431407)' },
  { value: 'forest', label: '苔林', color: 'linear-gradient(135deg,#059669,#022c22)' }
]

const layouts = [
  { value: 'card', label: '名片' },
  { value: 'long', label: '长图' },
  { value: 'poster', label: '海报' }
]

const selected = computed(() => characters.value.find((c) => c.id === characterId.value) || null)
const watermark = computed(() => workspacePlan.value !== 'LIFETIME')
const fullLink = computed(() => (publicSlug.value ? `${location.origin}/share/${publicSlug.value}` : ''))
const themeLabel = computed(() => themes.find((item) => item.value === theme.value)?.label || '紫雾')
const layoutLabel = computed(() => layouts.find((item) => item.value === layout.value)?.label || '名片')

const cardData = computed(() => ({
  worldName: world.value?.name,
  worldTagline: world.value?.tagline,
  era: world.value?.era,
  calendarName: world.value?.calendarName,
  characterName: selected.value?.name,
  identity: selected.value?.identity,
  aliases: selected.value?.aliases || [],
  faction: selected.value?.faction,
  age: selected.value?.age,
  intro: selected.value?.intro,
  avatarUrl: selected.value?.avatarUrl,
  themeColor: selected.value?.themeColor,
  tags: selected.value?.personalityTags || [],
  attributes: selected.value?.attributes || []
}))

function resetFields() {
  Object.assign(fields, {
    avatar: true,
    name: true,
    identity: true,
    aliases: true,
    faction: true,
    age: true,
    intro: true,
    tags: true,
    attributes: true,
    world: true
  })
}

async function loadCard() {
  if (!characterId.value) return
  version.value = null
  publicSlug.value = ''
  publicPath.value = ''
  viewCount.value = 0
  resetFields()
  const card = await getShareCard(characterId.value)
  if (card) {
    theme.value = card.theme || 'violet'
    layout.value = card.layout || 'card'
    version.value = card.version
    publicSlug.value = card.publicSlug || ''
    publicPath.value = card.publicPath || ''
    viewCount.value = card.viewCount || 0
    if (card.fields) {
      Object.assign(fields, card.fields)
    }
  }
}

async function save() {
  if (!characterId.value) return
  saving.value = true
  try {
    const card = await saveShareCard(characterId.value, {
      characterId: characterId.value,
      fields: { ...fields },
      theme: theme.value,
      layout: layout.value,
      visibility: 'UNLISTED',
      version: version.value
    })
    version.value = card.version
    publicSlug.value = card.publicSlug
    publicPath.value = card.publicPath
    viewCount.value = card.viewCount
    ElMessage.success('展示卡已保存，公开链接已生成')
  } catch (error) {
    if (error?.response?.status === 409) {
      ElMessage.warning('展示卡已被其他请求修改，请刷新后重试')
    } else {
      ElMessage.error('保存展示卡失败')
    }
  } finally {
    saving.value = false
  }
}

async function copyLink() {
  if (!fullLink.value) return
  try {
    await navigator.clipboard.writeText(fullLink.value)
    ElMessage.success('链接已复制')
  } catch {
    ElMessage.warning('浏览器不允许自动复制，请手动选择链接')
  }
}

function openPublic() {
  if (fullLink.value) window.open(fullLink.value, '_blank', 'noopener')
}

async function exportPng() {
  if (!cardRef.value) return
  exporting.value = true
  try {
    const dataUrl = await toPng(cardRef.value, {
      pixelRatio: 2,
      cacheBust: true,
      backgroundColor: '#0b1020'
    })
    const link = document.createElement('a')
    link.download = `${cardData.value.characterName || 'oc'}-${layout.value}.png`
    link.href = dataUrl
    link.click()
    ElMessage.success('PNG 已导出')
  } catch {
    ElMessage.error('导出失败，请重试')
  } finally {
    exporting.value = false
  }
}

onMounted(async () => {
  const [worldData, characterPage, workspaces] = await Promise.all([
    getWorld(worldId),
    pageCharacters(worldId, { current: 1, size: 100 }),
    listWorkspaces()
  ])
  world.value = worldData
  characters.value = characterPage.records
  const workspace = workspaces.find((item) => item.id === worldData.workspaceId) || workspaces[0]
  workspacePlan.value = workspace?.planCode || 'FREE'
  if (characters.value.length > 0) {
    characterId.value = characters.value[0].id
    await loadCard()
  }
})
</script>

<style scoped>
.share-page {
  max-width: 1180px;
  margin: 0 auto;
  color: #4a3b5e;
}

.share-hero {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 14px;
  padding: 18px 20px;
  border: 1px solid rgba(150, 126, 178, 0.14);
  border-radius: 14px;
  background:
    radial-gradient(circle at 88% 12%, rgba(124, 58, 237, 0.12), transparent 34%),
    #fff;
}

.hero-kicker {
  margin: 0 0 4px;
  color: #a996cf;
  font-size: 8px;
  font-weight: 750;
  letter-spacing: 0.16em;
}

.share-hero h2 {
  margin: 0;
  color: #4a3b5e;
  font-size: 22px;
  font-weight: 850;
  letter-spacing: -0.03em;
}

.share-hero p {
  max-width: 540px;
  margin: 4px 0 0;
  color: #77688c;
  font-size: 12px;
  line-height: 1.7;
}

.hero-side {
  display: flex;
  align-items: flex-end;
  flex: none;
  flex-direction: column;
  gap: 6px;
  white-space: nowrap;
}

.plan-pill {
  padding: 4px 10px;
  border: 1px solid #fde68a;
  border-radius: 999px;
  color: #b45309;
  background: #fffbeb;
  font-size: 11px;
  font-weight: 650;
  white-space: nowrap;
}

.plan-pill.lifetime {
  border-color: #a7f3d0;
  color: #047857;
  background: #ecfdf5;
}

.hero-count {
  color: #a99cb8;
  font-size: 11px;
}

.empty-wrap {
  padding: 40px;
  border-radius: 14px;
  background: #fff;
}

.layout {
  display: grid;
  grid-template-columns: 350px minmax(0, 1fr);
  gap: 18px;
  align-items: start;
}

.config {
  position: sticky;
  top: 80px;
  border-color: rgba(150, 126, 178, 0.14);
  border-radius: 13px;
}

.config :deep(.el-card__body) {
  padding: 15px;
}

.config-section {
  padding-bottom: 13px;
  margin-bottom: 13px;
  border-bottom: 1px solid rgba(150, 126, 178, 0.10);
}

.section-label {
  margin-bottom: 7px;
  color: #77688c;
  font-size: 9px;
  font-weight: 700;
}

.character-option {
  display: flex;
  align-items: center;
  gap: 7px;
}

.character-option small {
  margin-left: auto;
  color: #c3b9d1;
  font-size: 8px;
}

.selected-hint {
  margin: 5px 0 0;
  color: #c3b9d1;
  font-size: 8px;
}

.theme-list {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 5px;
}

.theme-item {
  display: flex;
  align-items: center;
  gap: 4px;
  padding: 5px;
  border: 1px solid rgba(150, 126, 178, 0.14);
  border-radius: 6px;
  color: #a99cb8;
  background: #fff;
  font-size: 8px;
  cursor: pointer;
}

.theme-item:hover,
.theme-item.active {
  border-color: #cdc0e2;
  color: #8b76b8;
  background: #f6f1fa;
}

.theme-dot {
  display: inline-block;
  width: 15px;
  height: 15px;
  border-radius: 4px;
}

.layout-list {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 5px;
}

.layout-item {
  display: flex;
  align-items: center;
  flex-direction: column;
  gap: 4px;
  padding: 5px;
  border: 1px solid rgba(150, 126, 178, 0.14);
  border-radius: 6px;
  color: #a99cb8;
  background: #fff;
  font-size: 8px;
  cursor: pointer;
}

.layout-item:hover,
.layout-item.active {
  border-color: #cdc0e2;
  color: #8b76b8;
  background: #f6f1fa;
}

.layout-preview {
  display: flex;
  align-items: center;
  flex-direction: column;
  gap: 2px;
  width: 36px;
  height: 27px;
  padding: 4px;
  border-radius: 3px;
  background: rgba(150, 126, 178, 0.12);
}

.layout-preview i {
  width: 60%;
  height: 2px;
  border-radius: 2px;
  background: #c3b9d1;
}

.layout-preview b {
  width: 80%;
  height: 3px;
  border-radius: 2px;
  background: #c3b9d1;
}

.layout-preview em {
  width: 45%;
  height: 2px;
  border-radius: 2px;
  background: #e2e8f0;
}

.layout-preview.preview-long {
  height: 31px;
}

.layout-preview.preview-poster {
  height: 33px;
  background: #ede9fe;
}

.fields {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 2px 8px;
}

.fields :deep(.el-checkbox__label) {
  font-size: 9px;
}

.watermark-hint {
  margin-bottom: 12px;
}

.buttons {
  display: flex;
  gap: 6px;
}

.buttons .el-button {
  flex: 1;
}

.link-box {
  margin-top: 14px;
  padding-top: 12px;
  border-top: 1px solid #f6f1fa;
}

.link-head {
  display: flex;
  justify-content: space-between;
  gap: 6px;
  margin-bottom: 6px;
  color: #a99cb8;
  font-size: 8px;
}

.link-actions {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 6px;
  margin-top: 5px;
}

.link-actions span {
  color: #c3b9d1;
  font-size: 7px;
}

.preview-wrap {
  display: flex;
  align-items: center;
  flex-direction: column;
  gap: 8px;
  min-width: 0;
}

.preview-toolbar {
  display: flex;
  justify-content: space-between;
  width: 100%;
  max-width: 470px;
  padding: 0 4px;
  color: #c3b9d1;
  font-size: 8px;
}

.preview {
  width: 100%;
  max-width: 460px;
  border-radius: 20px;
  box-shadow: 0 22px 60px rgba(17, 24, 39, 0.2);
}

.preview-long,
.preview-poster {
  max-width: 430px;
}

.preview-note {
  margin: 0;
  color: #c3b9d1;
  font-size: 8px;
}

@media (max-width: 900px) {
  .layout {
    grid-template-columns: 1fr;
  }

  .config {
    position: static;
  }

  .share-hero {
    align-items: flex-start;
    flex-direction: column;
  }

  .hero-side {
    align-items: flex-start;
  }
}

@media (max-width: 600px) {
  .share-hero {
    padding: 15px;
  }

  .share-hero h2 {
    font-size: 19px;
  }

  .config :deep(.el-card__body) {
    padding: 12px;
  }

  .preview {
    max-width: 100%;
  }
}
</style>
