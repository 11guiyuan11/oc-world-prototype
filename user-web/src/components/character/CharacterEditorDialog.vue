<template>
  <el-dialog
    :model-value="modelValue"
    :title="editingId ? '编辑角色档案' : '新增角色'"
    width="min(780px, 94vw)"
    destroy-on-close
    @update:model-value="$emit('update:modelValue', $event)"
  >
    <el-form ref="formRef" :model="form" :rules="rules" label-position="top" class="character-form">
      <el-tabs v-model="activeTab" class="form-tabs">
        <el-tab-pane label="基础档案" name="basic">
          <div class="profile-edit-head">
            <div class="avatar-editor" :style="{ background: form.themeColor || '#7c3aed' }">
              <img v-if="form.avatarUrl" :src="form.avatarUrl" alt="avatar" />
              <span v-else>{{ form.name?.slice(0, 1) || '角' }}</span>
            </div>
            <div class="avatar-actions">
              <el-upload :show-file-list="false" :http-request="uploadAvatar" accept="image/*">
                <el-button size="small" :loading="uploading">{{ form.avatarUrl ? '更换头像' : '上传头像' }}</el-button>
              </el-upload>
              <el-button v-if="form.avatarUrl" size="small" text type="danger" @click="form.avatarUrl = ''">移除</el-button>
              <span class="avatar-hint">建议正方形，≤ 5MB</span>
            </div>
            <div class="color-field">
              <span>主题色</span>
              <el-color-picker v-model="form.themeColor" />
            </div>
          </div>

          <div class="form-grid two">
            <el-form-item label="角色名" prop="name">
              <el-input v-model="form.name" maxlength="80" placeholder="例如：林见月" />
            </el-form-item>
            <el-form-item label="身份">
              <el-input v-model="form.identity" maxlength="80" placeholder="例如：雾港调查员" />
            </el-form-item>
          </div>
          <div class="form-grid two">
            <el-form-item label="阵营 / 组织">
              <el-input v-model="form.faction" maxlength="80" placeholder="例如：雾港议会" />
            </el-form-item>
            <el-form-item label="年龄">
              <el-input v-model="form.age" maxlength="32" placeholder="例如：27" />
            </el-form-item>
          </div>
          <el-form-item label="别名">
            <el-input v-model="aliasesText" placeholder="多个别名用逗号分隔" />
          </el-form-item>
          <el-form-item label="角色简介">
            <el-input v-model="form.intro" type="textarea" :rows="3" maxlength="1000" show-word-limit />
          </el-form-item>
        </el-tab-pane>

        <el-tab-pane label="故事设定" name="story">
          <el-form-item label="长文设定">
            <el-input v-model="form.longBio" type="textarea" :rows="6" maxlength="4000" show-word-limit />
          </el-form-item>
          <el-form-item label="外貌描述">
            <el-input v-model="form.appearance" type="textarea" :rows="3" maxlength="1000" show-word-limit />
          </el-form-item>
          <div class="form-grid two">
            <el-form-item label="性格标签">
              <el-input v-model="personalityText" placeholder="冷静、敏锐、克制（用逗号分隔）" />
            </el-form-item>
            <el-form-item label="禁忌点">
              <el-input v-model="taboosText" placeholder="例如：不提旧名、不碰海水" />
            </el-form-item>
          </div>
          <div class="writing-tip">
            标签与禁忌会显示在角色卡和档案详情中，也会参与人物筛选。
          </div>
        </el-tab-pane>

        <el-tab-pane label="人物面板" name="attributes">
          <div class="panel-intro">
            <div>
              <b>自定义人物维度</b>
              <p>用 0–100 表示角色在不同维度的强度，例如力量、智力、魅力、意志。</p>
            </div>
            <el-checkbox v-model="form.pinned">在角色档案中置顶</el-checkbox>
          </div>

          <div v-if="attributes.length" class="attribute-editor">
            <div v-for="(attribute, index) in attributes" :key="index" class="attribute-row">
              <el-input v-model="attribute.dimension" maxlength="20" placeholder="维度名称" class="dimension-input" />
              <el-slider v-model="attribute.value" :min="0" :max="100" class="attribute-slider" />
              <span class="attribute-value">{{ attribute.value }}</span>
              <el-button text type="danger" @click="removeAttribute(index)">移除</el-button>
            </div>
          </div>
          <el-empty v-else description="还没有人物维度" :image-size="70" />
          <el-button size="small" plain class="add-attribute" @click="addAttribute">＋ 添加维度</el-button>
        </el-tab-pane>
      </el-tabs>
    </el-form>

    <template #footer>
      <el-button @click="$emit('update:modelValue', false)">取消</el-button>
      <el-button type="primary" :loading="saving" @click="submit">
        {{ editingId ? '保存档案' : '创建角色' }}
      </el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { reactive, ref, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { createCharacter, updateCharacter } from '@/api/character'
import { uploadAsset } from '@/api/asset'

const props = defineProps({
  modelValue: { type: Boolean, default: false },
  worldId: { type: Number, required: true },
  workspaceId: { type: Number, default: null },
  character: { type: Object, default: null },
  defaultColor: { type: String, default: '#7c3aed' }
})

const emit = defineEmits(['update:modelValue', 'saved'])

const formRef = ref()
const activeTab = ref('basic')
const saving = ref(false)
const uploading = ref(false)
const editingId = ref(null)
const editingVersion = ref(0)
const aliasesText = ref('')
const personalityText = ref('')
const taboosText = ref('')
const attributes = reactive([])

const form = reactive({
  name: '',
  identity: '',
  faction: '',
  age: '',
  avatarUrl: '',
  themeColor: '#9b86c8',
  intro: '',
  longBio: '',
  appearance: '',
  pinned: false
})

const rules = {
  name: [{ required: true, message: '请输入角色名', trigger: 'blur' }]
}

watch(
  () => props.modelValue,
  (visible) => {
    if (!visible) return
    activeTab.value = 'basic'
    fillForm(props.character)
  }
)

watch(
  () => props.character,
  (character) => {
    if (props.modelValue) fillForm(character)
  }
)

function fillForm(character) {
  editingId.value = character?.id || null
  editingVersion.value = character?.version || 0
  form.name = character?.name || ''
  form.identity = character?.identity || ''
  form.faction = character?.faction || ''
  form.age = character?.age || ''
  form.avatarUrl = character?.avatarUrl || ''
  form.themeColor = character?.themeColor || props.defaultColor
  form.intro = character?.intro || ''
  form.longBio = character?.longBio || ''
  form.appearance = character?.appearance || ''
  form.pinned = character?.pinned === true
  aliasesText.value = (character?.aliases || []).join('、')
  personalityText.value = (character?.personalityTags || []).join('、')
  taboosText.value = (character?.taboos || []).join('、')
  attributes.splice(0, attributes.length, ...(character?.attributes || []).map((item) => ({
    dimension: item.dimension || '',
    value: Number(item.value) || 0
  })))
  formRef.value?.clearValidate?.()
}

function parseTags(text) {
  return text
    .split(/[,，、\s]+/)
    .map((tag) => tag.trim())
    .filter(Boolean)
}

function addAttribute() {
  attributes.push({ dimension: '', value: 50 })
}

function removeAttribute(index) {
  attributes.splice(index, 1)
}

async function uploadAvatar({ file }) {
  if (!props.workspaceId) return
  uploading.value = true
  try {
    const asset = await uploadAsset(file, props.workspaceId, 'AVATAR')
    form.avatarUrl = asset.url
    ElMessage.success('头像上传成功')
  } catch {
    ElMessage.error('头像上传失败')
  } finally {
    uploading.value = false
  }
}

async function submit() {
  try {
    await formRef.value.validate()
  } catch {
    activeTab.value = 'basic'
    return
  }
  saving.value = true
  try {
    const payload = {
      name: form.name,
      aliases: parseTags(aliasesText.value),
      identity: form.identity,
      age: form.age,
      faction: form.faction,
      avatarUrl: form.avatarUrl,
      themeColor: form.themeColor,
      intro: form.intro,
      longBio: form.longBio,
      personalityTags: parseTags(personalityText.value),
      appearance: form.appearance,
      attributes: attributes
        .filter((item) => item.dimension.trim())
        .map((item) => ({ dimension: item.dimension.trim(), value: Number(item.value) || 0 })),
      taboos: parseTags(taboosText.value),
      pinned: form.pinned
    }
    let saved
    if (editingId.value) {
      saved = await updateCharacter(editingId.value, { ...payload, version: editingVersion.value })
      ElMessage.success('角色档案已保存')
    } else {
      saved = await createCharacter(props.worldId, payload)
      ElMessage.success('角色已创建')
    }
    emit('saved', saved)
    emit('update:modelValue', false)
  } catch (error) {
    if (error?.response?.status === 409) {
      ElMessage.warning('角色已被其他成员修改，正在刷新')
    } else {
      ElMessage.error('保存角色失败')
    }
  } finally {
    saving.value = false
  }
}
</script>

<style scoped>
.character-form {
  min-height: 390px;
}

.form-tabs :deep(.el-tabs__header) {
  margin-bottom: 16px;
}

.profile-edit-head {
  display: flex;
  align-items: center;
  gap: 13px;
  margin-bottom: 16px;
  padding: 12px;
  border: 1px solid var(--line);
  border-radius: var(--r-m);
  background: rgba(0, 0, 0, 0.18);
}

.avatar-editor {
  display: grid;
  place-items: center;
  flex: none;
  width: 66px;
  height: 66px;
  overflow: hidden;
  border: 1px solid var(--gold-line);
  border-radius: 15px;
  color: var(--tx-1);
  font-family: var(--serif);
  font-size: 23px;
  font-weight: 600;
}

.avatar-editor img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.avatar-actions {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 6px;
}

.avatar-hint {
  color: var(--tx-4);
  font-size: 9.5px;
}

.color-field {
  display: flex;
  align-items: center;
  gap: 7px;
  margin-left: auto;
  color: var(--tx-3);
  font-size: 10.5px;
}

.form-grid {
  display: grid;
  gap: 12px;
}

.form-grid.two {
  grid-template-columns: 1fr 1fr;
}

.writing-tip {
  padding: 9px 11px;
  border: 1px dashed var(--gold-line);
  border-radius: var(--r-s);
  color: var(--tx-3);
  background: rgba(0, 0, 0, 0.18);
  font-size: 10px;
  line-height: 1.6;
}

.panel-intro {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 10px;
  margin-bottom: 14px;
  padding: 10px 12px;
  border: 1px solid var(--line);
  border-radius: var(--r-s);
  background: rgba(0, 0, 0, 0.18);
}

.panel-intro b {
  color: var(--tx-1);
  font-family: var(--serif);
  font-size: 12px;
  font-weight: 600;
}

.panel-intro p {
  margin: 3px 0 0;
  color: var(--tx-3);
  font-size: 10px;
  line-height: 1.6;
}

.attribute-editor {
  display: grid;
  gap: 7px;
}

.attribute-row {
  display: grid;
  grid-template-columns: 120px minmax(0, 1fr) 32px 48px;
  align-items: center;
  gap: 9px;
}

.dimension-input {
  width: 120px;
}

.attribute-slider {
  flex: 1;
}

.attribute-value {
  color: var(--gold-2);
  font-size: 11px;
  font-variant-numeric: tabular-nums;
  text-align: right;
}

.add-attribute {
  margin-top: 9px;
  border-style: dashed;
}

@media (max-width: 600px) {
  .form-grid.two {
    grid-template-columns: 1fr;
  }

  .profile-edit-head {
    align-items: flex-start;
    flex-wrap: wrap;
  }

  .color-field {
    width: 100%;
    margin-left: 0;
  }

  .attribute-row {
    grid-template-columns: 100px minmax(0, 1fr) 30px;
  }

  .attribute-row .el-button {
    grid-column: 2 / -1;
    justify-self: end;
  }
}
</style>
