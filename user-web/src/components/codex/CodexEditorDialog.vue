<template>
  <el-dialog
    :model-value="modelValue"
    :title="editingId ? '编辑图鉴条目' : '新增图鉴条目'"
    width="min(760px, 94vw)"
    destroy-on-close
    @update:model-value="$emit('update:modelValue', $event)"
  >
    <div class="editor-layout">
      <div class="editor-main">
        <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
          <div class="form-grid two">
            <el-form-item label="分类" prop="category">
              <el-select v-model="form.category" style="width: 100%">
                <el-option v-for="item in CODEX_CATEGORIES" :key="item" :label="item" :value="item" />
              </el-select>
            </el-form-item>
            <el-form-item label="标题" prop="title">
              <el-input v-model="form.title" maxlength="120" placeholder="例如：雾港旧灯塔" />
            </el-form-item>
          </div>

          <el-form-item label="摘要">
            <div class="summary-field">
              <el-input v-model="form.summary" maxlength="255" show-word-limit placeholder="一句话说明这个条目的核心设定" />
              <el-button text type="primary" class="summary-generate" @click="generateSummary">从正文生成</el-button>
            </div>
          </el-form-item>

          <el-form-item label="封面">
            <div class="cover-field">
              <div class="cover-preview" :style="coverStyle">
                <img v-if="form.coverUrl" :src="form.coverUrl" alt="cover" />
                <span v-else>{{ categoryMeta(form.category).icon }} {{ form.category }}</span>
              </div>
              <div class="cover-actions">
                <el-upload :show-file-list="false" :http-request="uploadCover" accept="image/*">
                  <el-button size="small" :loading="uploading">{{ form.coverUrl ? '更换封面' : '上传封面' }}</el-button>
                </el-upload>
                <el-button v-if="form.coverUrl" size="small" text type="danger" @click="form.coverUrl = ''">移除</el-button>
                <span class="cover-hint">不会裁切，建议 16:9</span>
              </div>
            </div>
          </el-form-item>

          <el-form-item label="正文">
            <el-input
              v-model="form.content"
              type="textarea"
              :rows="8"
              maxlength="5000"
              show-word-limit
              placeholder="详细描述这个角色、地点、组织、物品或术语…"
            />
          </el-form-item>

          <el-form-item label="标签">
            <el-input v-model="tagsText" placeholder="旧灯塔、潮汐、禁区（用逗号分隔）" />
          </el-form-item>

          <div class="editor-options">
            <el-checkbox v-model="form.pinned">在图鉴中置顶</el-checkbox>
            <span>置顶条目会优先展示在列表顶部</span>
          </div>
        </el-form>
      </div>

      <aside class="editor-preview">
        <div class="preview-label">卡片预览</div>
        <div class="preview-card">
          <div class="preview-cover" :style="coverStyle">
            <img v-if="form.coverUrl" :src="form.coverUrl" alt="" />
            <template v-else>
              <span class="preview-icon">{{ categoryMeta(form.category).icon }}</span>
              <span>{{ form.category }}</span>
            </template>
            <span class="oc-chip preview-category" :class="tone.chip">{{ form.category }}</span>
          </div>
          <div class="preview-body">
            <b>{{ form.title || '未命名条目' }}</b>
            <p>{{ form.summary || excerpt(form.content) || '摘要会显示在这里。' }}</p>
            <div class="preview-tags">
              <span v-for="tag in parsedTags.slice(0, 3)" :key="tag">#{{ tag }}</span>
            </div>
          </div>
        </div>
        <p class="preview-tip">封面与摘要会直接用于图鉴卡片和详情页。</p>
      </aside>
    </div>

    <template #footer>
      <el-button @click="$emit('update:modelValue', false)">取消</el-button>
      <el-button type="primary" :loading="saving" @click="submit">
        {{ editingId ? '保存条目' : '创建条目' }}
      </el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { computed, reactive, ref, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { CODEX_CATEGORIES, categoryMeta, excerpt } from '@/utils/codex'
import { createCodex, updateCodex } from '@/api/codex'
import { uploadAsset } from '@/api/asset'

const props = defineProps({
  modelValue: { type: Boolean, default: false },
  worldId: { type: Number, required: true },
  workspaceId: { type: Number, default: null },
  entry: { type: Object, default: null }
})

const emit = defineEmits(['update:modelValue', 'saved'])

const formRef = ref()
const saving = ref(false)
const uploading = ref(false)
const editingId = ref(null)
const editingVersion = ref(0)
const tagsText = ref('')
const form = reactive({
  category: '地点',
  title: '',
  summary: '',
  coverUrl: '',
  content: '',
  pinned: false
})

const rules = {
  category: [{ required: true, message: '请选择分类', trigger: 'change' }],
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }]
}

const parsedTags = computed(() => tagsText.value
  .split(/[,，、\s]+/)
  .map((tag) => tag.trim())
  .filter(Boolean))

const TONES = {
  角色: { color: '#d9b778', chip: 'gold' },
  地点: { color: '#4fd1e8', chip: 'cyan' },
  组织: { color: '#f472b6', chip: 'rose' },
  物品: { color: '#f5b971', chip: 'amber' },
  种族: { color: '#5eead4', chip: 'mint' },
  术语: { color: '#8b6cf6', chip: '' }
}
const tone = computed(() => TONES[form.category] || { color: '#d9b778', chip: 'gold' })
const coverStyle = computed(() => (form.coverUrl
  ? {}
  : { background: `linear-gradient(160deg, ${tone.value.color}40, #0e0c20 72%)` }))

watch(
  () => props.modelValue,
  (visible) => {
    if (!visible) return
    fillForm(props.entry)
  }
)

watch(
  () => props.entry,
  (entry) => {
    if (props.modelValue) fillForm(entry)
  }
)

function fillForm(entry) {
  editingId.value = entry?.id || null
  editingVersion.value = entry?.version || 0
  form.category = entry?.category || '地点'
  form.title = entry?.title || ''
  form.summary = entry?.summary || ''
  form.coverUrl = entry?.coverUrl || ''
  form.content = entry?.content || ''
  form.pinned = entry?.pinned === true
  tagsText.value = (entry?.tags || []).join('、')
  formRef.value?.clearValidate?.()
}

function generateSummary() {
  if (!form.content.trim()) {
    ElMessage.info('请先填写正文')
    return
  }
  form.summary = excerpt(form.content, 150)
}

async function uploadCover({ file }) {
  if (!props.workspaceId) return
  uploading.value = true
  try {
    const asset = await uploadAsset(file, props.workspaceId, 'COVER')
    form.coverUrl = asset.url
    ElMessage.success('封面上传成功')
  } catch {
    ElMessage.error('封面上传失败')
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
  saving.value = true
  try {
    const payload = {
      category: form.category,
      title: form.title,
      summary: form.summary,
      coverUrl: form.coverUrl,
      content: form.content,
      tags: parsedTags.value,
      pinned: form.pinned
    }
    let saved
    if (editingId.value) {
      saved = await updateCodex(editingId.value, { ...payload, version: editingVersion.value })
      ElMessage.success('图鉴条目已保存')
    } else {
      saved = await createCodex(props.worldId, payload)
      ElMessage.success('图鉴条目已创建')
    }
    emit('saved', saved)
    emit('update:modelValue', false)
  } catch (error) {
    if (error?.response?.status === 409) {
      ElMessage.warning('条目已被其他成员修改，请刷新后重试')
    } else {
      ElMessage.error('保存图鉴条目失败')
    }
  } finally {
    saving.value = false
  }
}
</script>

<style scoped>
.editor-layout {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 228px;
  gap: 20px;
}

.editor-main {
  min-width: 0;
}

.form-grid {
  display: grid;
  gap: 11px;
}

.form-grid.two {
  grid-template-columns: 1fr 1.4fr;
}

.summary-field {
  position: relative;
  width: 100%;
}

.summary-generate {
  position: absolute;
  top: -28px;
  right: 0;
  font-size: 10px;
}

.cover-field {
  display: flex;
  align-items: center;
  gap: 11px;
}

.cover-preview {
  display: grid;
  place-items: center;
  flex: none;
  width: 128px;
  height: 72px;
  overflow: hidden;
  border: 1px solid var(--line);
  border-radius: var(--r-s);
  background:
    radial-gradient(circle at 50% 55%, rgba(124, 92, 246, 0.24), transparent 62%),
    linear-gradient(170deg, rgba(40, 32, 80, 0.9), rgba(14, 12, 32, 0.96));
  color: var(--tx-2);
  font-size: 11px;
  font-weight: 600;
}

.cover-preview img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.cover-actions {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 5px;
}

.cover-hint {
  color: var(--tx-4);
  font-size: 9px;
}

.editor-options {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 9px 12px;
  border: 1px solid var(--line);
  border-radius: var(--r-m);
  background: rgba(0, 0, 0, 0.18);
}

.editor-options span {
  color: var(--tx-3);
  font-size: 10px;
}

.editor-preview {
  padding-top: 27px;
}

.preview-label {
  margin-bottom: 8px;
  color: var(--tx-4);
  font-family: var(--mono);
  font-size: 9px;
  letter-spacing: 0.14em;
  text-transform: uppercase;
}

.preview-card {
  overflow: hidden;
  border: 1px solid var(--gold-line);
  border-radius: 12px;
  background: linear-gradient(170deg, rgba(40, 32, 80, 0.9), rgba(14, 12, 32, 0.96));
  box-shadow:
    0 14px 34px rgba(0, 0, 0, 0.5),
    inset 0 0 0 4px rgba(10, 8, 24, 0.7),
    inset 0 0 0 5px rgba(217, 183, 120, 0.16);
}

.preview-cover {
  position: relative;
  display: flex;
  align-items: flex-end;
  height: 86px;
  padding: 10px;
  overflow: hidden;
  color: var(--tx-3);
  font-size: 8px;
}

.preview-cover img {
  position: absolute;
  inset: 0;
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.preview-icon {
  position: absolute;
  top: 12px;
  left: 12px;
  color: var(--gold);
  opacity: 0.35;
  font-family: var(--serif);
  font-size: 38px;
  font-weight: 700;
  line-height: 1;
}

.preview-category {
  position: relative;
  z-index: 1;
  padding: 2px 8px;
  font-size: 9px;
}

.preview-body {
  padding: 10px 12px 12px;
}

.preview-body b {
  display: block;
  overflow: hidden;
  color: var(--gold-2);
  font-family: var(--serif);
  font-size: 14px;
  font-weight: 600;
  letter-spacing: 0.04em;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.preview-body p {
  display: -webkit-box;
  min-height: 28px;
  margin: 4px 0 8px;
  overflow: hidden;
  color: var(--tx-3);
  font-size: 10px;
  line-height: 1.65;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
}

.preview-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 4px;
}

.preview-tags span {
  color: var(--tx-4);
  font-size: 8px;
}

.preview-tip {
  margin: 9px 0 0;
  color: var(--tx-4);
  font-size: 9px;
  line-height: 1.6;
}

@media (max-width: 700px) {
  .editor-layout {
    grid-template-columns: 1fr;
  }

  .editor-preview {
    display: none;
  }

  .form-grid.two {
    grid-template-columns: 1fr;
  }
}
</style>
