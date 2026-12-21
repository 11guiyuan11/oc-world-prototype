<template>
  <el-dialog
    :model-value="modelValue"
    title="编辑世界观"
    width="min(720px, 94vw)"
    destroy-on-close
    @update:model-value="$emit('update:modelValue', $event)"
  >
    <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
      <div class="cover-editor" :style="coverPreview">
        <div class="cover-overlay">
          <span>{{ world?.name || '世界观封面' }}</span>
          <div class="cover-actions">
            <el-upload :show-file-list="false" :http-request="uploadCover" accept="image/*">
              <el-button size="small" :loading="uploading">更换封面</el-button>
            </el-upload>
            <el-button v-if="form.coverUrl" size="small" text @click="form.coverUrl = ''">移除</el-button>
          </div>
        </div>
      </div>

      <div class="form-grid two">
        <el-form-item label="世界观名称" prop="name">
          <el-input v-model="form.name" maxlength="120" />
        </el-form-item>
        <el-form-item label="一句话简介">
          <el-input v-model="form.tagline" maxlength="255" />
        </el-form-item>
      </div>
      <div class="form-grid three">
        <el-form-item label="时代背景">
          <el-input v-model="form.era" maxlength="64" placeholder="例如：海雾纪元" />
        </el-form-item>
        <el-form-item label="纪年名称">
          <el-input v-model="form.calendarName" maxlength="64" placeholder="例如：星历" />
        </el-form-item>
        <el-form-item label="起始年份">
          <el-input-number v-model="form.calendarStart" :min="0" :max="99999" controls-position="right" />
        </el-form-item>
      </div>
      <div class="form-grid two">
        <el-form-item label="类型标签">
          <el-input v-model="genreText" placeholder="奇幻、悬疑、海洋（用逗号分隔）" />
        </el-form-item>
        <el-form-item label="可见性">
          <el-select v-model="form.visibility" style="width: 100%">
            <el-option label="私密" value="PRIVATE" />
            <el-option label="不公开列出" value="UNLISTED" />
            <el-option label="公开" value="PUBLIC" />
          </el-select>
        </el-form-item>
      </div>
      <el-form-item label="世界观简介">
        <el-input v-model="form.description" type="textarea" :rows="5" maxlength="4000" show-word-limit />
      </el-form-item>
    </el-form>

    <template #footer>
      <el-button @click="$emit('update:modelValue', false)">取消</el-button>
      <el-button type="primary" :loading="saving" @click="submit">保存世界观</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { computed, reactive, ref, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { updateWorld } from '@/api/world'
import { uploadAsset } from '@/api/asset'

const props = defineProps({
  modelValue: { type: Boolean, default: false },
  world: { type: Object, default: null }
})

const emit = defineEmits(['update:modelValue', 'saved'])

const formRef = ref()
const saving = ref(false)
const uploading = ref(false)
const genreText = ref('')
const form = reactive({
  name: '',
  tagline: '',
  genreTags: [],
  era: '',
  calendarName: '',
  calendarStart: 0,
  coverUrl: '',
  description: '',
  visibility: 'PRIVATE'
})

const rules = {
  name: [{ required: true, message: '请输入世界观名称', trigger: 'blur' }]
}

const coverPreview = computed(() => {
  if (form.coverUrl) {
    return {
      backgroundImage: `linear-gradient(180deg, rgba(5,4,12,.18), rgba(5,4,12,.82)), url(${form.coverUrl})`,
      backgroundSize: 'cover',
      backgroundPosition: 'center'
    }
  }
  return {
    background:
      'radial-gradient(420px 220px at 82% 12%, rgba(124,92,246,.3), transparent 62%), linear-gradient(135deg, var(--bg-raised), var(--bg-panel-solid))'
  }
})

watch(
  () => props.modelValue,
  (visible) => {
    if (!visible || !props.world) return
    form.name = props.world.name || ''
    form.tagline = props.world.tagline || ''
    form.era = props.world.era || ''
    form.calendarName = props.world.calendarName || ''
    form.calendarStart = props.world.calendarStart ?? 0
    form.coverUrl = props.world.coverUrl || ''
    form.description = props.world.description || ''
    form.visibility = props.world.visibility || 'PRIVATE'
    genreText.value = (props.world.genreTags || []).join('、')
  }
)

function parseTags(text) {
  return text
    .split(/[,，、\s]+/)
    .map((tag) => tag.trim())
    .filter(Boolean)
}

async function uploadCover({ file }) {
  if (!props.world?.workspaceId) return
  uploading.value = true
  try {
    const asset = await uploadAsset(file, props.world.workspaceId, 'COVER')
    form.coverUrl = asset.url
    ElMessage.success('封面已上传')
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
    const saved = await updateWorld(props.world.id, {
      name: form.name,
      tagline: form.tagline,
      genreTags: parseTags(genreText.value),
      era: form.era,
      calendarName: form.calendarName,
      calendarStart: form.calendarStart,
      coverUrl: form.coverUrl,
      description: form.description,
      visibility: form.visibility,
      version: props.world.version
    })
    ElMessage.success('世界观已保存')
    emit('saved', saved)
    emit('update:modelValue', false)
  } catch (error) {
    if (error?.response?.status === 409) {
      ElMessage.warning('世界观已被其他成员修改，正在刷新')
    } else {
      ElMessage.error('保存世界观失败')
    }
  } finally {
    saving.value = false
  }
}
</script>

<style scoped>
.cover-editor {
  position: relative;
  height: 150px;
  margin-bottom: 16px;
  overflow: hidden;
  border: 1px solid var(--gold-line);
  border-radius: var(--r-m);
  background: var(--bg-panel-solid);
}

.cover-overlay {
  position: absolute;
  inset: 0;
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  padding: 12px 14px;
  color: var(--tx-1);
}

.cover-overlay > span {
  color: var(--gold-2);
  font-family: var(--serif);
  font-size: 16px;
  font-weight: 600;
  letter-spacing: 0.04em;
}

.cover-actions {
  display: flex;
  align-items: center;
  gap: 4px;
}

.form-grid {
  display: grid;
  gap: 12px;
}

.form-grid.two {
  grid-template-columns: 1fr 1fr;
}

.form-grid.three {
  grid-template-columns: 1fr 1fr 0.8fr;
}

@media (max-width: 600px) {
  .form-grid.two,
  .form-grid.three {
    grid-template-columns: 1fr;
  }
}
</style>
