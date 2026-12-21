<template>
  <div class="share-page">
    <WorldTabs :world-id="worldId" :world-name="world?.name" active="share" />

    <div class="oc-page-head">
      <div>
        <div class="oc-mini-label">TAROT SHOWCASE · 展示卡生成器</div>
        <h2>塔罗展示卡</h2>
        <p>为角色抽一张专属牌面，调配颜色与字段，导出属于他的星图名片。</p>
      </div>
      <div class="oc-filters">
        <span class="oc-chip" :class="watermark ? 'amber' : 'mint'">
          {{ watermark ? 'FREE · 带水印' : 'LIFETIME · 无水印' }}
        </span>
        <span class="head-count">{{ characters.length }} 个角色可选</span>
        <el-button :loading="exporting" @click="exportPng">导出 PNG</el-button>
        <el-button type="primary" :loading="saving" @click="save">保存并生成星链</el-button>
      </div>
    </div>

    <div v-if="characters.length === 0" class="empty-wrap oc-panel">
      <el-empty description="还没有角色，先到「概览与角色」添加角色" />
    </div>

    <div v-else class="cardgen">
      <div class="cfg oc-panel">
        <div class="cfg-head">
          <div class="oc-mini-label">牌面配置 / CONFIG</div>
          <span class="cfg-count">{{ characters.length }} 个角色</span>
        </div>

        <h4>选择角色</h4>
        <el-select v-model="characterId" style="width: 100%" @change="loadCard">
          <el-option v-for="c in characters" :key="c.id" :label="c.name" :value="c.id">
            <div class="character-option">
              <el-avatar :size="22" :src="c.avatarUrl || undefined">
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

        <h4>牌组配色 <small>{{ themeLabel }}</small></h4>
        <div class="swatches">
          <button
            v-for="item in themes"
            :key="item.value"
            type="button"
            class="sw"
            :class="{ on: theme === item.value }"
            :style="{ background: item.color }"
            :title="item.label"
            :aria-label="`配色：${item.label}`"
            @click="theme = item.value"
          />
        </div>

        <h4>字段显隐</h4>
        <div class="swrow">
          头像
          <button type="button" class="toggle" :class="{ on: fields.avatar }" role="switch" :aria-checked="fields.avatar" aria-label="头像" @click="fields.avatar = !fields.avatar" />
        </div>
        <div class="swrow">
          角色名
          <button type="button" class="toggle" :class="{ on: fields.name }" role="switch" :aria-checked="fields.name" aria-label="角色名" @click="fields.name = !fields.name" />
        </div>
        <div class="swrow">
          身份
          <button type="button" class="toggle" :class="{ on: fields.identity }" role="switch" :aria-checked="fields.identity" aria-label="身份" @click="fields.identity = !fields.identity" />
        </div>
        <div class="swrow">
          别名
          <button type="button" class="toggle" :class="{ on: fields.aliases }" role="switch" :aria-checked="fields.aliases" aria-label="别名" @click="fields.aliases = !fields.aliases" />
        </div>
        <div class="swrow">
          阵营
          <button type="button" class="toggle" :class="{ on: fields.faction }" role="switch" :aria-checked="fields.faction" aria-label="阵营" @click="fields.faction = !fields.faction" />
        </div>
        <div class="swrow">
          年龄
          <button type="button" class="toggle" :class="{ on: fields.age }" role="switch" :aria-checked="fields.age" aria-label="年龄" @click="fields.age = !fields.age" />
        </div>
        <div class="swrow">
          简介
          <button type="button" class="toggle" :class="{ on: fields.intro }" role="switch" :aria-checked="fields.intro" aria-label="简介" @click="fields.intro = !fields.intro" />
        </div>
        <div class="swrow">
          性格标签
          <button type="button" class="toggle" :class="{ on: fields.tags }" role="switch" :aria-checked="fields.tags" aria-label="性格标签" @click="fields.tags = !fields.tags" />
        </div>
        <div class="swrow">
          人物面板
          <button type="button" class="toggle" :class="{ on: fields.attributes }" role="switch" :aria-checked="fields.attributes" aria-label="人物面板" @click="fields.attributes = !fields.attributes" />
        </div>
        <div class="swrow">
          世界观
          <button type="button" class="toggle" :class="{ on: fields.world }" role="switch" :aria-checked="fields.world" aria-label="世界观" @click="fields.world = !fields.world" />
        </div>

        <h4>牌面版式</h4>
        <div class="oc-seg-small layout-seg">
          <button
            v-for="item in layouts"
            :key="item.value"
            type="button"
            :class="{ on: layout === item.value }"
            @click="layout = item.value"
          >
            {{ item.label }}
          </button>
        </div>

        <el-alert
          v-if="watermark"
          title="免费版导出与公开页会带 OCREATE 水印；买断版自动去水印。"
          type="warning"
          :closable="false"
          show-icon
          class="watermark-hint"
        />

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
      </div>

      <div class="oc-preview-stage">
        <div class="stage-inner">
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

      <aside class="insp oc-panel">
        <div class="oc-mini-label">气质提示词 / AI INSIGHT</div>
        <h4>角色核心气质</h4>
        <div class="oc-prompt-box">
          <span v-for="kw in traitKeywords" :key="kw" class="kw">{{ kw }}</span>
          <p class="trait-text">{{ traitText }}</p>
        </div>
        <div class="oc-divider" />
        <div class="oc-mini-label">牌阵预览 / SPREAD</div>
        <svg class="spread" viewBox="0 0 200 160" aria-hidden="true">
          <g fill="rgba(217,183,120,0.12)" stroke="rgba(217,183,120,0.7)" stroke-width="1">
            <rect x="86" y="62" width="28" height="40" rx="3" />
            <rect x="86" y="14" width="28" height="40" rx="3" />
            <rect x="86" y="110" width="28" height="40" rx="3" />
            <rect x="34" y="62" width="28" height="40" rx="3" />
            <rect x="138" y="62" width="28" height="40" rx="3" />
          </g>
          <g fill="#f0d9a0" font-size="8" text-anchor="middle" font-family="IBM Plex Mono, monospace">
            <text x="100" y="88">现在</text>
            <text x="100" y="40">过去</text>
            <text x="100" y="136">未来</text>
            <text x="48" y="88">建议</text>
            <text x="152" y="88">结果</text>
          </g>
        </svg>
        <div class="insp-tip">当前角色 · {{ selected?.name || '未选择' }}</div>
      </aside>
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
  { value: 'violet', label: '紫雾', color: 'linear-gradient(135deg,#f0d9a0,#8b6cf6)' },
  { value: 'ocean', label: '深海', color: 'linear-gradient(135deg,#4fd1e8,#8b6cf6)' },
  { value: 'ink', label: '墨夜', color: 'linear-gradient(135deg,#b9b2d6,#12102a)' },
  { value: 'rose', label: '绯红', color: 'linear-gradient(135deg,#f472b6,#f5b971)' },
  { value: 'ember', label: '余烬', color: 'linear-gradient(135deg,#f5b971,#d9b778)' },
  { value: 'forest', label: '苔林', color: 'linear-gradient(135deg,#5eead4,#8b6cf6)' }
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

const traitKeywords = computed(() => {
  const tags = selected.value?.personalityTags || []
  return tags.length ? tags.slice(0, 6) : ['冷静', '洞察', '克制', '晨星', '灯塔']
})

const traitText = computed(() => {
  const c = selected.value
  if (!c) return '选择一位角色，查看他的牌面气质与关键词。'
  const parts = []
  if (c.name) parts.push(`${c.name}${c.identity ? `，${c.identity}` : ''}。`)
  if (c.faction) parts.push(`隶属 ${c.faction}。`)
  if (c.intro) parts.push(c.intro)
  return parts.join('') || '这位角色的设定尚不完整，可以先在角色牌库补充档案。'
})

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
      backgroundColor: '#0a0818'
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
  color: var(--tx-2);
}

.head-count {
  color: var(--tx-4);
  font-family: var(--mono);
  font-size: 10px;
  letter-spacing: 0.04em;
  white-space: nowrap;
}

.empty-wrap {
  padding: 36px;
}

.cardgen {
  display: grid;
  grid-template-columns: 280px minmax(0, 1fr) 260px;
  gap: 18px;
  align-items: start;
}

.cfg,
.insp {
  padding: 20px;
}

.cfg {
  position: sticky;
  top: 80px;
}

.insp {
  position: sticky;
  top: 80px;
}

.cfg-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
  margin-bottom: 14px;
}

.cfg-count {
  color: var(--tx-4);
  font-family: var(--mono);
  font-size: 9.5px;
  white-space: nowrap;
}

.cfg h4,
.insp h4 {
  margin: 16px 0 8px;
  color: var(--gold-2);
  font-family: var(--serif);
  font-size: 16px;
  font-weight: 600;
}

.cfg-head + h4 {
  margin-top: 0;
}

.cfg h4 small {
  margin-left: 6px;
  color: var(--tx-3);
  font-family: var(--mono);
  font-size: 9px;
  font-weight: 400;
  letter-spacing: 0.08em;
}

.insp h4 {
  margin: 8px 0 12px;
}

.character-option {
  display: flex;
  align-items: center;
  gap: 8px;
}

.character-option small {
  margin-left: auto;
  color: var(--tx-4);
  font-size: 10px;
}

.character-option :deep(.el-avatar) {
  flex: none;
  border: 1px solid var(--gold-line);
  background: linear-gradient(135deg, var(--gold-2), var(--nebula));
  color: #0a0818;
  font-size: 10px;
  font-weight: 700;
}

.selected-hint {
  margin: 6px 0 0;
  color: var(--tx-3);
  font-size: 10.5px;
}

.swatches {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin: 10px 0 6px;
}

.sw {
  width: 30px;
  height: 30px;
  padding: 0;
  border: 2px solid transparent;
  border-radius: 50%;
  cursor: pointer;
  transition:
    transform 0.2s var(--ease),
    border-color 0.2s var(--ease),
    box-shadow 0.2s var(--ease);
}

.sw:hover {
  transform: scale(1.12);
}

.sw.on {
  border-color: #efeaff;
  box-shadow: 0 0 0 2px var(--gold);
}

.swrow {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
  padding: 8px 0;
  border-bottom: 1px solid var(--line);
  color: var(--tx-2);
  font-size: 11.5px;
}

.toggle {
  position: relative;
  flex: none;
  width: 32px;
  height: 18px;
  padding: 0;
  border: 1px solid var(--line-2);
  border-radius: 999px;
  background: rgba(0, 0, 0, 0.35);
  cursor: pointer;
  transition:
    background 0.2s var(--ease),
    border-color 0.2s var(--ease);
}

.toggle::after {
  content: '';
  position: absolute;
  top: 2px;
  left: 2px;
  width: 12px;
  height: 12px;
  border-radius: 50%;
  background: var(--tx-3);
  transition:
    left 0.2s var(--ease),
    background 0.2s var(--ease);
}

.toggle.on {
  border-color: var(--gold);
  background: var(--gold-soft);
}

.toggle.on::after {
  left: 16px;
  background: var(--gold-2);
}

.layout-seg {
  display: flex;
  width: 100%;
}

.layout-seg button {
  flex: 1;
}

.watermark-hint {
  margin-top: 14px;
}

.link-box {
  margin-top: 16px;
  padding-top: 14px;
  border-top: 1px solid var(--line);
}

.link-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
  margin-bottom: 8px;
  color: var(--tx-3);
  font-family: var(--mono);
  font-size: 9.5px;
  letter-spacing: 0.04em;
}

.link-actions {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
  margin-top: 6px;
}

.link-actions span {
  color: var(--tx-4);
  font-size: 9.5px;
}

.oc-preview-stage {
  padding: 20px;
}

.stage-inner {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 10px;
  width: 100%;
  min-width: 0;
}

.preview-toolbar {
  display: flex;
  justify-content: space-between;
  gap: 12px;
  width: 100%;
  max-width: 340px;
  color: var(--tx-4);
  font-family: var(--mono);
  font-size: 9px;
  letter-spacing: 0.06em;
}

.preview {
  width: 300px;
  max-width: 100%;
}

.preview-note {
  margin: 0;
  color: var(--tx-4);
  font-family: var(--mono);
  font-size: 9px;
  text-align: center;
}

.trait-text {
  margin: 10px 0 0;
  color: var(--tx-2);
}

.spread {
  display: block;
  width: 100%;
  margin-top: 8px;
}

.insp-tip {
  margin-top: 6px;
  color: var(--tx-4);
  font-family: var(--mono);
  font-size: 9px;
  text-align: center;
}

@media (max-width: 1100px) {
  .cardgen {
    grid-template-columns: 1fr;
  }

  .cfg,
  .insp {
    position: static;
  }
}

@media (max-width: 600px) {
  .oc-preview-stage {
    padding: 16px 12px;
  }

  .preview {
    width: 100%;
    max-width: 300px;
  }
}
</style>
