<template>
  <el-dialog
    :model-value="modelValue"
    title="公开分享编年史"
    width="min(620px, 94vw)"
    destroy-on-close
    @update:model-value="$emit('update:modelValue', $event)"
  >
    <div v-loading="loading" class="share-dialog">
      <el-form label-position="top">
        <div class="share-switch oc-panel-soft">
          <div>
            <b>开启公开只读页面</b>
            <p>任何人拿到链接都可以阅读，不会暴露编辑、角色全文或未选择展示的字段。</p>
          </div>
          <el-switch v-model="form.enabled" />
        </div>

        <el-form-item label="分享页标题">
          <el-input v-model="form.title" maxlength="120" placeholder="例如：雾港纪事 · 编年史" />
        </el-form-item>
        <el-form-item label="分享页副标题">
          <el-input v-model="form.subtitle" maxlength="255" placeholder="一句介绍这个世界的时间轴" />
        </el-form-item>

        <div class="form-row">
          <el-form-item label="主题色">
            <el-color-picker v-model="form.themeColor" />
          </el-form-item>
          <el-form-item label="展示粒度">
            <span class="hint">默认展示全部事件，访客可自行筛选</span>
          </el-form-item>
        </div>

        <el-form-item label="公开字段">
          <div class="field-grid">
            <el-checkbox v-model="form.showDescriptions">事件描述</el-checkbox>
            <el-checkbox v-model="form.showCharacters">关联角色</el-checkbox>
            <el-checkbox v-model="form.showImages">事件图片</el-checkbox>
            <el-checkbox v-model="form.showTags">事件标签</el-checkbox>
            <el-checkbox v-model="form.showLocations">地图地点</el-checkbox>
          </div>
        </el-form-item>
      </el-form>

      <div v-if="form.slug" class="share-link-box oc-panel-soft">
        <div class="link-head">
          <b>{{ form.enabled ? '公开链接已生成' : '链接已保留，但当前未公开' }}</b>
          <span>{{ form.viewCount || 0 }} 次浏览</span>
        </div>
        <div class="link-row">
          <el-input :model-value="publicUrl" readonly />
          <el-button :disabled="!form.enabled" @click="copyLink">复制</el-button>
          <el-button :disabled="!form.enabled" @click="openLink">打开</el-button>
        </div>
        <p v-if="!form.enabled" class="disabled-hint">开启“公开只读页面”后，链接才会对外可访问。</p>
      </div>
      <el-alert
        v-else
        type="info"
        :closable="false"
        show-icon
        title="保存后会生成一个 12 位公开链接，可随时关闭。"
      />
    </div>

    <template #footer>
      <el-button @click="$emit('update:modelValue', false)">取消</el-button>
      <el-button type="primary" :loading="saving" @click="save">保存分享设置</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { computed, reactive, ref, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { getTimelineShare, saveTimelineShare } from '@/api/timeline'

const props = defineProps({
  modelValue: { type: Boolean, default: false },
  worldId: { type: Number, required: true },
  worldName: { type: String, default: '' }
})

defineEmits(['update:modelValue'])

const loading = ref(false)
const saving = ref(false)
const form = reactive({
  slug: '',
  title: '',
  subtitle: '',
  themeColor: '#d9b778',
  showDescriptions: true,
  showCharacters: true,
  showImages: true,
  showTags: true,
  showLocations: false,
  enabled: false,
  viewCount: 0,
  version: 0
})

const publicUrl = computed(() =>
  form.slug ? `${window.location.origin}/share/timeline/${form.slug}` : ''
)

watch(
  () => props.modelValue,
  (visible) => {
    if (visible) load()
  }
)

async function load() {
  loading.value = true
  try {
    const data = await getTimelineShare(props.worldId)
    form.slug = data.slug || ''
    form.title = data.title || `${props.worldName || '我的世界'} · 编年史`
    form.subtitle = data.subtitle || ''
    form.themeColor = data.themeColor || '#d9b778'
    form.showDescriptions = data.showDescriptions !== false
    form.showCharacters = data.showCharacters !== false
    form.showImages = data.showImages !== false
    form.showTags = data.showTags !== false
    form.showLocations = data.showLocations === true
    form.enabled = data.enabled === true
    form.viewCount = data.viewCount || 0
    form.version = data.version || 0
  } catch {
    ElMessage.error('分享设置加载失败')
  } finally {
    loading.value = false
  }
}

async function save() {
  saving.value = true
  try {
    const data = await saveTimelineShare(props.worldId, {
      title: form.title,
      subtitle: form.subtitle,
      themeColor: form.themeColor,
      showDescriptions: form.showDescriptions,
      showCharacters: form.showCharacters,
      showImages: form.showImages,
      showTags: form.showTags,
      showLocations: form.showLocations,
      enabled: form.enabled,
      version: form.version || 0
    })
    form.slug = data.slug
    form.enabled = data.enabled
    form.version = data.version
    form.viewCount = data.viewCount
    ElMessage.success(data.enabled ? '公开分享已开启' : '分享设置已保存')
  } catch {
    ElMessage.error('保存分享设置失败，请刷新后重试')
  } finally {
    saving.value = false
  }
}

async function copyLink() {
  try {
    await navigator.clipboard.writeText(publicUrl.value)
    ElMessage.success('公开链接已复制')
  } catch {
    ElMessage.warning('浏览器不允许自动复制，请手动复制')
  }
}

function openLink() {
  if (publicUrl.value) window.open(publicUrl.value, '_blank', 'noopener')
}
</script>

<style scoped>
.share-dialog {
  min-height: 180px;
}

.share-switch {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 16px;
  padding: 12px 14px;
}

.share-switch b {
  color: var(--gold-2);
  font-family: var(--serif);
  font-size: 13px;
  font-weight: 600;
}

.share-switch p {
  max-width: 430px;
  margin: 4px 0 0;
  color: var(--tx-3);
  font-size: 10.5px;
  line-height: 1.7;
}

.form-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
}

.hint {
  display: inline-block;
  padding-top: 7px;
  color: var(--tx-4);
  font-size: 10px;
}

.field-grid {
  display: flex;
  flex-wrap: wrap;
  gap: 6px 18px;
  padding: 8px 0;
}

.share-link-box {
  padding: 12px 14px;
}

.link-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 8px;
  color: var(--tx-2);
  font-size: 11px;
}

.link-head span {
  color: var(--tx-4);
  font-family: var(--mono);
  font-size: 9px;
}

.link-row {
  display: flex;
  gap: 6px;
}

.disabled-hint {
  margin: 7px 0 0;
  color: var(--amber);
  font-size: 10px;
}

@media (max-width: 600px) {
  .form-row {
    grid-template-columns: 1fr;
  }

  .share-switch {
    align-items: flex-start;
  }
}
</style>
