<template>
  <el-dialog
    :model-value="modelValue"
    title="纪元管理"
    width="min(760px, 94vw)"
    destroy-on-close
    @update:model-value="$emit('update:modelValue', $event)"
  >
    <div class="manager">
      <div class="era-list oc-panel-soft">
        <div class="list-head">
          <b>已建纪元</b>
          <span>{{ eras.length }} 个</span>
        </div>
        <div v-if="eras.length" class="rows">
          <button
            v-for="era in eras"
            :key="era.id"
            class="era-row"
            :class="{ active: editingId === era.id }"
            @click="startEdit(era)"
          >
            <i :style="{ background: era.color || '#d9b778' }" />
            <span class="era-copy">
              <b>{{ era.name }}</b>
              <small>{{ era.startYear }}–{{ era.endYear }} · {{ era.description || '暂无说明' }}</small>
            </span>
            <span class="row-actions" @click.stop>
              <el-button text size="small" @click="startEdit(era)">编辑</el-button>
              <el-button text size="small" type="danger" @click="removeEra(era)">删除</el-button>
            </span>
          </button>
        </div>
        <el-empty v-else description="还没有纪元" :image-size="70" />
        <el-button class="add-era" plain @click="startCreate">+ 新增纪元</el-button>
      </div>

      <div class="era-form oc-panel-soft">
        <div class="form-title">
          <b>{{ editingId ? '编辑纪元' : '新增纪元' }}</b>
          <span>纪元用于给事件分组和着色</span>
        </div>
        <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
          <el-form-item label="纪元名称" prop="name">
            <el-input v-model="form.name" maxlength="64" placeholder="例如：雾港旧纪" />
          </el-form-item>
          <div class="form-row">
            <el-form-item label="起始年份" prop="startYear">
              <el-input-number v-model="form.startYear" :min="0" :max="99999" controls-position="right" />
            </el-form-item>
            <el-form-item label="结束年份" prop="endYear">
              <el-input-number v-model="form.endYear" :min="0" :max="99999" controls-position="right" />
            </el-form-item>
          </div>
          <div class="form-row">
            <el-form-item label="纪元颜色">
              <el-color-picker v-model="form.color" />
            </el-form-item>
            <el-form-item label="排序">
              <el-input-number v-model="form.sortOrder" :min="0" :max="9999" controls-position="right" />
            </el-form-item>
          </div>
          <el-form-item label="纪元说明">
            <el-input v-model="form.description" type="textarea" :rows="3" maxlength="500" show-word-limit />
          </el-form-item>
        </el-form>
        <div class="form-actions">
          <el-button v-if="editingId" text @click="startCreate">取消编辑</el-button>
          <el-button type="primary" :loading="saving" @click="submit">
            {{ editingId ? '保存纪元' : '创建纪元' }}
          </el-button>
        </div>
      </div>
    </div>
  </el-dialog>
</template>

<script setup>
import { computed, reactive, ref, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  createTimelineEra,
  deleteTimelineEra,
  updateTimelineEra
} from '@/api/timeline'

const props = defineProps({
  modelValue: { type: Boolean, default: false },
  worldId: { type: Number, required: true },
  eras: { type: Array, default: () => [] },
  defaultYear: { type: Number, default: 0 }
})

const emit = defineEmits(['update:modelValue', 'changed'])

const formRef = ref()
const saving = ref(false)
const editingId = ref(null)
const editingVersion = ref(0)
const form = reactive({
  name: '',
  startYear: 0,
  endYear: 0,
  color: '#d9b778',
  sortOrder: 0,
  description: ''
})
const rules = {
  name: [{ required: true, message: '请输入纪元名称', trigger: 'blur' }],
  startYear: [{ required: true, message: '请输入起始年份', trigger: 'blur' }],
  endYear: [{ required: true, message: '请输入结束年份', trigger: 'blur' }]
}

watch(
  () => props.modelValue,
  (visible) => {
    if (visible) startCreate()
  }
)

function startCreate() {
  editingId.value = null
  editingVersion.value = 0
  form.name = ''
  form.startYear = props.defaultYear || 0
  form.endYear = (props.defaultYear || 0) + 9
  form.color = '#d9b778'
  form.sortOrder = props.eras.length
  form.description = ''
  formRef.value?.clearValidate?.()
}

function startEdit(era) {
  editingId.value = era.id
  editingVersion.value = era.version
  form.name = era.name
  form.startYear = era.startYear
  form.endYear = era.endYear
  form.color = era.color || '#d9b778'
  form.sortOrder = era.sortOrder || 0
  form.description = era.description || ''
  formRef.value?.clearValidate?.()
}

async function submit() {
  try {
    await formRef.value.validate()
  } catch {
    return
  }
  if (form.startYear > form.endYear) {
    ElMessage.warning('起始年份不能晚于结束年份')
    return
  }
  saving.value = true
  try {
    const payload = {
      name: form.name,
      startYear: form.startYear,
      endYear: form.endYear,
      color: form.color,
      sortOrder: form.sortOrder,
      description: form.description
    }
    if (editingId.value) {
      await updateTimelineEra(editingId.value, { ...payload, version: editingVersion.value })
      ElMessage.success('纪元已保存')
    } else {
      await createTimelineEra(props.worldId, payload)
      ElMessage.success('纪元已创建')
    }
    editingId.value = null
    startCreate()
    emit('changed')
  } catch {
    ElMessage.error('保存纪元失败，请刷新后重试')
  } finally {
    saving.value = false
  }
}

async function removeEra(era) {
  try {
    await ElMessageBox.confirm(
      `删除纪元「${era.name}」后，该纪元下的事件会变为“未分纪元”。`,
      '删除纪元',
      { type: 'warning' }
    )
  } catch {
    return
  }
  try {
    await deleteTimelineEra(era.id)
    ElMessage.success('纪元已删除')
    if (editingId.value === era.id) startCreate()
    emit('changed')
  } catch {
    ElMessage.error('删除纪元失败')
  }
}
</script>

<style scoped>
.manager {
  display: grid;
  grid-template-columns: 1fr 0.9fr;
  gap: 14px;
  min-height: 360px;
}

.era-list {
  min-width: 0;
  padding: 12px;
}

.list-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 9px;
  color: var(--gold-2);
  font-family: var(--serif);
  font-size: 13px;
}

.list-head span {
  color: var(--tx-4);
  font-family: var(--mono);
  font-size: 9px;
}

.rows {
  display: grid;
  gap: 6px;
  max-height: 330px;
  overflow: auto;
}

.era-row {
  display: flex;
  align-items: center;
  gap: 8px;
  width: 100%;
  padding: 9px;
  border: 1px solid var(--line);
  border-radius: var(--r-s);
  color: var(--tx-2);
  background: rgba(0, 0, 0, 0.18);
  text-align: left;
  cursor: pointer;
  transition: border-color 0.16s var(--ease), background 0.16s var(--ease);
}

.era-row:hover,
.era-row.active {
  border-color: var(--gold-line);
  background: var(--gold-soft);
}

.era-row > i {
  flex: none;
  width: 4px;
  height: 32px;
  border-radius: 4px;
}

.era-copy {
  flex: 1;
  min-width: 0;
}

.era-copy b,
.era-copy small {
  display: block;
}

.era-copy b {
  color: var(--tx-1);
  font-size: 12px;
}

.era-copy small {
  margin-top: 2px;
  overflow: hidden;
  color: var(--tx-4);
  font-size: 10px;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.row-actions {
  display: flex;
  flex: none;
}

.add-era {
  width: 100%;
  margin-top: 8px;
  border-style: dashed;
}

.era-form {
  min-width: 0;
  padding: 14px;
}

.form-title {
  margin-bottom: 12px;
}

.form-title b,
.form-title span {
  display: block;
}

.form-title b {
  color: var(--gold-2);
  font-family: var(--serif);
  font-size: 14px;
  font-weight: 600;
}

.form-title span {
  margin-top: 3px;
  color: var(--tx-4);
  font-size: 10px;
}

.form-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 10px;
}

.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: 8px;
}

@media (max-width: 700px) {
  .manager {
    grid-template-columns: 1fr;
  }

  .rows {
    max-height: 240px;
  }
}
</style>
