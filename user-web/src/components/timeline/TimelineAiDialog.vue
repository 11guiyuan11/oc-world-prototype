<template>
  <el-dialog
    :model-value="modelValue"
    title="AI 生成编年史事件"
    width="min(780px, 94vw)"
    destroy-on-close
    @update:model-value="$emit('update:modelValue', $event)"
  >
    <div class="ai-dialog">
      <div class="ai-intro oc-panel-soft">
        <div class="ai-mark">AI</div>
        <div>
          <b>让 AI 基于现有设定补充时间轴</b>
          <p>结合世界观、角色、纪元与既有事件生成草稿；采用前仍由你确认和编辑，每次消耗 2 点。</p>
        </div>
      </div>

      <el-form label-position="top">
        <el-form-item label="想补充什么？">
          <el-input
            v-model="form.prompt"
            type="textarea"
            :rows="3"
            maxlength="1000"
            show-word-limit
            placeholder="例如：围绕旧灯塔的熄灭，补一段 297 年灰帆会与守灯人之间的秘密交易。"
          />
        </el-form-item>
        <div class="form-row four">
          <el-form-item label="语气">
            <el-select v-model="form.tone" style="width: 100%">
              <el-option label="史诗 / 转折" value="EPIC" />
              <el-option label="悬疑 / 谜团" value="MYSTERY" />
              <el-option label="政治 / 权谋" value="POLITICAL" />
              <el-option label="人物 / 情感" value="PERSONAL" />
            </el-select>
          </el-form-item>
          <el-form-item label="优先纪元">
            <el-select v-model="form.eraId" clearable style="width: 100%" placeholder="自动匹配">
              <el-option v-for="era in eras" :key="era.id" :label="era.name" :value="era.id" />
            </el-select>
          </el-form-item>
          <el-form-item label="起始年">
            <el-input-number v-model="form.fromYear" :min="0" :max="99999" controls-position="right" />
          </el-form-item>
          <el-form-item label="结束年">
            <el-input-number v-model="form.toYear" :min="0" :max="99999" controls-position="right" />
          </el-form-item>
        </div>
        <div class="form-row two">
          <el-form-item label="聚焦角色">
            <el-select v-model="form.characterIds" multiple clearable filterable placeholder="可多选" style="width: 100%">
              <el-option v-for="character in characters" :key="character.id" :label="character.name" :value="character.id" />
            </el-select>
          </el-form-item>
          <el-form-item label="生成数量">
            <el-select v-model="form.count" style="width: 100%">
              <el-option v-for="n in 3" :key="n" :label="`${n} 条`" :value="n" />
            </el-select>
          </el-form-item>
        </div>
      </el-form>

      <div class="ai-actions">
        <span>每次生成消耗 2 点 · 结果不会自动写入时间轴</span>
        <el-button type="primary" class="is-violet" :loading="generating" @click="generate">
          {{ result ? '重新生成' : '生成草稿' }}
        </el-button>
      </div>

      <el-alert
        v-if="errorMessage"
        type="warning"
        :closable="false"
        show-icon
        :title="errorMessage"
        class="ai-error"
      />

      <div v-if="result" class="draft-area">
        <div class="draft-head">
          <b>AI 草稿</b>
          <span>已消耗 {{ result.creditCost }} 点 · 余额 {{ result.balance }}</span>
        </div>
        <div class="draft-list">
          <article v-for="(draft, index) in result.drafts" :key="index" class="draft-card oc-panel-soft">
            <div class="draft-meta">
              <span class="draft-year">{{ draft.calendarYear }}</span>
              <span v-if="draft.displayDate">{{ draft.displayDate }}</span>
              <span class="draft-type oc-chip" :class="typeTone(draft.eventType)">
                {{ typeMeta(draft.eventType).icon }} {{ typeMeta(draft.eventType).label }}
              </span>
              <span
                v-if="draft.importance"
                class="draft-importance"
                :class="draft.importance === 2 ? 'oc-chip gold' : 'oc-tag'"
              >
                {{ importanceText(draft.importance) }}
              </span>
            </div>
            <h4>{{ draft.title }}</h4>
            <p class="draft-desc">{{ draft.description }}</p>
            <div class="draft-foot">
              <div class="draft-tags">
                <span v-for="tag in draft.tags || []" :key="tag">#{{ tag }}</span>
                <span v-for="id in draft.characterIds || []" :key="`c-${id}`" class="draft-character">
                  {{ characterName(id) }}
                </span>
              </div>
              <el-button type="primary" plain size="small" @click="$emit('adopt', draft)">采用并编辑</el-button>
            </div>
            <p v-if="draft.reason" class="draft-reason">关联：{{ draft.reason }}</p>
          </article>
        </div>
      </div>

      <div v-else-if="!generating && !errorMessage" class="ai-placeholder">
        <span>◇</span>
        <p>AI 会在这里给出 1–3 条完整事件草稿，包含纪年、类型、描述和关联角色。</p>
      </div>
    </div>
  </el-dialog>
</template>

<script setup>
import { reactive, ref, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { generateTimelineDrafts } from '@/api/ai'
import { eventTypeMeta, importanceText } from '@/utils/timeline'

const props = defineProps({
  modelValue: { type: Boolean, default: false },
  worldId: { type: Number, required: true },
  eras: { type: Array, default: () => [] },
  characters: { type: Array, default: () => [] },
  defaultYear: { type: Number, default: 0 }
})

const emit = defineEmits(['update:modelValue', 'adopt'])

const TYPE_TONES = {
  POLITICS: 'gold',
  WAR: 'rose',
  DISASTER: 'amber',
  CHARACTER: 'cyan',
  MYSTERY: '',
  DAILY: 'mint',
  OTHER: ''
}

const form = reactive({
  prompt: '',
  tone: 'EPIC',
  eraId: null,
  fromYear: 0,
  toYear: 0,
  characterIds: [],
  count: 1
})
const generating = ref(false)
const errorMessage = ref('')
const result = ref(null)

watch(
  () => props.modelValue,
  (visible) => {
    if (visible) {
      form.prompt = ''
      form.tone = 'EPIC'
      form.eraId = null
      form.fromYear = props.defaultYear || 0
      form.toYear = (props.defaultYear || 0) + 10
      form.characterIds = []
      form.count = 1
      errorMessage.value = ''
      result.value = null
    }
  }
)

function typeMeta(type) {
  return eventTypeMeta(type)
}

function typeTone(type) {
  return TYPE_TONES[type] || ''
}

function characterName(id) {
  return props.characters.find((character) => character.id === id)?.name || `角色 #${id}`
}

async function generate() {
  if (form.fromYear > form.toYear) {
    ElMessage.warning('起始年份不能晚于结束年份')
    return
  }
  generating.value = true
  errorMessage.value = ''
  try {
    result.value = await generateTimelineDrafts({
      worldId: props.worldId,
      prompt: form.prompt,
      eraId: form.eraId,
      fromYear: form.fromYear,
      toYear: form.toYear,
      characterIds: form.characterIds,
      tone: form.tone,
      count: form.count
    })
  } catch (error) {
    errorMessage.value = error?.response?.data?.message || 'AI 服务暂不可用，请稍后重试'
    result.value = null
  } finally {
    generating.value = false
  }
}
</script>

<style scoped>
.ai-dialog {
  min-height: 200px;
}

.ai-intro {
  display: flex;
  gap: 11px;
  margin-bottom: 18px;
  padding: 12px 14px;
}

.ai-mark {
  display: grid;
  place-items: center;
  flex: none;
  width: 30px;
  height: 30px;
  border-radius: var(--r-s);
  color: var(--tx-1);
  background: linear-gradient(135deg, var(--violet), var(--nebula));
  box-shadow: var(--glow-violet);
  font-family: var(--mono);
  font-size: 10px;
  font-weight: 700;
  letter-spacing: 0.06em;
}

.ai-intro b {
  color: var(--gold-2);
  font-family: var(--serif);
  font-size: 13px;
  font-weight: 600;
}

.ai-intro p {
  margin: 4px 0 0;
  color: var(--tx-3);
  font-size: 10.5px;
  line-height: 1.7;
}

.form-row {
  display: grid;
  gap: 10px;
}

.form-row.four {
  grid-template-columns: 1fr 1fr 0.9fr 0.9fr;
}

.form-row.two {
  grid-template-columns: 1fr 1fr;
}

.ai-actions {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
  padding-top: 4px;
}

.ai-actions span {
  color: var(--tx-4);
  font-family: var(--mono);
  font-size: 9px;
  letter-spacing: 0.03em;
}

.ai-error {
  margin-top: 14px;
}

.draft-area {
  margin-top: 18px;
  padding-top: 15px;
  border-top: 1px solid var(--line);
}

.draft-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 8px;
  color: var(--gold-2);
  font-family: var(--serif);
  font-size: 14px;
}

.draft-head span {
  color: var(--tx-4);
  font-family: var(--mono);
  font-size: 9px;
}

.draft-list {
  display: grid;
  gap: 9px;
}

.draft-card {
  padding: 13px 15px;
}

.draft-meta {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 6px;
  color: var(--tx-4);
  font-family: var(--mono);
  font-size: 9px;
}

.draft-year {
  color: var(--gold-2);
  font-family: var(--mono);
  font-size: 12px;
  font-variant-numeric: tabular-nums;
  font-weight: 600;
}

.draft-type,
.draft-importance {
  white-space: nowrap;
}

.draft-importance {
  padding: 2px 8px;
  font-size: 9.5px;
}

.draft-card h4 {
  margin: 5px 0 4px;
  color: var(--tx-1);
  font-family: var(--serif);
  font-size: 15px;
  font-weight: 600;
}

.draft-desc {
  margin: 0;
  color: var(--tx-3);
  font-size: 11px;
  line-height: 1.75;
}

.draft-foot {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 10px;
  margin-top: 9px;
}

.draft-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 4px;
  color: var(--tx-4);
  font-family: var(--mono);
  font-size: 9px;
}

.draft-character {
  padding: 1px 6px;
  border: 1px solid var(--gold-line);
  border-radius: 5px;
  color: var(--gold-2);
  background: var(--gold-soft);
}

.draft-reason {
  margin: 7px 0 0;
  padding-top: 6px;
  border-top: 1px dashed var(--line);
  color: var(--tx-4);
  font-size: 9px;
}

.ai-placeholder {
  display: grid;
  place-items: center;
  min-height: 110px;
  color: var(--gold-3);
  text-align: center;
}

.ai-placeholder span {
  font-size: 22px;
}

.ai-placeholder p {
  max-width: 300px;
  margin: 4px 0 0;
  color: var(--tx-4);
  font-size: 10px;
  line-height: 1.6;
}

@media (max-width: 700px) {
  .form-row.four,
  .form-row.two {
    grid-template-columns: 1fr 1fr;
  }

  .draft-foot {
    align-items: flex-start;
    flex-direction: column;
  }
}

@media (max-width: 480px) {
  .form-row.four,
  .form-row.two {
    grid-template-columns: 1fr;
  }
}
</style>
