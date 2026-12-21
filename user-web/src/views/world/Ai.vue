<template>
  <div class="ai-page">
    <WorldTabs :world-id="worldId" :world-name="world?.name" active="ai" />

    <div class="oc-page-head">
      <div>
        <div class="oc-mini-label">ORACLE · AI 设定占卜</div>
        <h2>占卜 · 一致性检查</h2>
        <p>向水晶球输入剧情，让占卜师指出设定的裂隙与命运的矛盾。</p>
      </div>
      <div class="oc-filters">
        <span class="oc-chip gold">✦ 消耗 2 点 / 次</span>
        <span class="oc-chip">点数 {{ balance }}</span>
        <span class="head-note">失败自动退点</span>
      </div>
    </div>

    <el-alert
      v-if="aiUnavailable"
      title="AI 未配置：后端需要设置 DEEPSEEK_API_KEY 环境变量后重启。当前不会扣点，也不会返回模拟内容。"
      type="warning"
      :closable="false"
      show-icon
      class="hint"
    />

    <el-alert
      v-if="errorMessage"
      :title="errorMessage"
      type="error"
      :closable="true"
      show-icon
      class="hint"
      @close="errorMessage = ''"
    />

    <div class="divine-top">
      <section class="crystal oc-panel">
        <div class="oc-mini-label">聚焦角色</div>
        <div class="ball" />
        <div class="focus-name">{{ focusTitle }}</div>
        <div class="focus-sub">预设场景 · {{ activeSceneLabel }}</div>

        <div class="scene-row">
          <button
            v-for="item in scenePresets"
            :key="item.key"
            type="button"
            :class="{ on: activeScene === item.key }"
            @click="applyScenePreset(item)"
          >
            {{ item.label }}
          </button>
        </div>

        <div class="crystal-field">
          <div class="oc-mini-label">聚焦角色 · 可多选</div>
          <el-select
            v-model="selectedCharacterIds"
            multiple
            collapse-tags
            collapse-tags-tooltip
            clearable
            placeholder="不选则使用整个世界角色"
            style="width: 100%"
          >
            <el-option v-for="c in characters" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
        </div>

        <el-button type="primary" class="is-violet run-check" :loading="checking" :disabled="aiUnavailable" @click="runCheck">
          {{ checking ? '正在占卜…' : '开始占卜' }}
          <span class="run-cost">2 点</span>
        </el-button>

        <div class="oc-divider" />

        <div class="credit-mini">
          <span class="oc-mini-label">点数余额</span>
          <b>{{ balance }}</b>
          <p>一致性检查 2 点，灵感追问 1 点。调用失败自动退回。</p>
          <el-button text type="primary" @click="$router.push('/account')">查看点数明细 →</el-button>
        </div>
      </section>

      <section class="dialogue oc-panel">
        <div class="dialogue-head">
          <div class="oc-mini-label">对话预览 / DIALOGUE · AI 生成</div>
          <div v-if="checkResult" class="result-actions">
            <el-button text size="small" @click="copyReport">复制报告</el-button>
            <el-button text size="small" @click="runCheck">重新占卜</el-button>
          </div>
        </div>

        <div class="scene-editor">
          <el-input
            v-model="scene"
            type="textarea"
            :rows="5"
            maxlength="6000"
            show-word-limit
            resize="none"
            placeholder="粘贴一段剧情，例如：林见月在没有灯油的旧灯塔里点亮了灯，沈雾却对此毫不意外……"
          />
          <div class="scene-tools">
            <span>{{ scene.trim().length }} 字符</span>
            <el-button v-if="scene" text size="small" @click="scene = ''">清空</el-button>
          </div>
        </div>

        <div class="scope-block">
          <div class="scope-head">
            <span>检查重点</span>
            <small>不选则进行全方位检查</small>
          </div>
          <el-checkbox-group v-model="focusAreas" class="focus-grid">
            <el-checkbox v-for="item in focusOptions" :key="item" :value="item">{{ item }}</el-checkbox>
          </el-checkbox-group>
        </div>

        <div class="oc-divider" />

        <div v-if="checking" class="dialogue-loading">
          <div v-for="n in 2" :key="n" class="oc-dialogue-line is-loading">
            <div class="who">✦</div>
            <div class="bubble">水晶球正在推演，请稍候…</div>
          </div>
        </div>
        <template v-else-if="dialogueLines.length">
          <div v-for="(line, index) in dialogueLines" :key="`${line.text}-${index}`" class="oc-dialogue-line">
            <div class="who" :class="`who-${index % 3}`">{{ line.who }}</div>
            <div class="bubble">
              {{ line.text }}
              <span class="cite" :class="{ 'is-risk': line.risk }">✦ {{ line.cite }}</span>
            </div>
          </div>
        </template>
        <div v-else-if="checkResult" class="dialogue-empty">AI 未返回结构化对话，请查看右侧原始报告。</div>
        <div v-else class="dialogue-empty">
          <div class="oc-dialogue-line">
            <div class="who">命</div>
            <div class="bubble">向水晶球投入一段剧情，占卜师会在这里显影对话与设定引用。</div>
          </div>
        </div>
      </section>

      <aside class="result-col">
        <section class="oc-panel result-panel">
          <div class="result-title-row">
            <div class="oc-mini-label">占卜结果 / {{ issues.length }} 条启示</div>
          </div>

          <template v-if="checkResult">
            <div v-if="structured" class="result-summary">
              <div class="summary-icon">✦</div>
              <div class="summary-copy">
                <b>{{ checkResult.summary || '占卜完成' }}</b>
                <p v-if="issues.length">共发现 {{ issues.length }} 个需要留意的问题，按严重程度排列。</p>
                <p v-else>没有发现明确冲突，可以继续沿用当前设定。</p>
              </div>
              <div class="severity-summary">
                <span v-for="item in severitySummary" :key="item.key" class="oc-chip" :class="severityChip(item.key)">
                  <b>{{ item.count }}</b>{{ item.label }}
                </span>
              </div>
            </div>

            <template v-if="structured">
              <div v-if="issues.length" class="severity-tabs">
                <button
                  v-for="item in issueTabs"
                  :key="item.value"
                  type="button"
                  :class="{ active: issueTab === item.value }"
                  @click="issueTab = item.value"
                >
                  {{ item.label }} <b>{{ item.count }}</b>
                </button>
              </div>

              <div v-if="filteredIssues.length" class="issue-list">
                <article
                  v-for="(issue, index) in filteredIssues"
                  :key="`${issue.title}-${index}`"
                  class="oc-issue"
                  :class="severityIssue(issue.severity)"
                >
                  <div class="ih">
                    <span class="oc-chip" :class="severityChip(issue.severity)">{{ severityLabel(issue.severity) }}</span>
                    <span class="issue-title">{{ issue.title }}</span>
                  </div>
                  <div class="issue-meta">
                    <span class="issue-category">{{ issue.category || '设定' }}</span>
                    <span class="issue-index">0{{ filteredIssues.indexOf(issue) + 1 }}</span>
                  </div>
                  <div v-if="issue.quote" class="quote">「{{ issue.quote }}」</div>
                  <p v-if="issue.analysis" class="issue-analysis">{{ issue.analysis }}</p>
                  <div v-if="issue.suggestion" class="issue-suggestion">
                    <span>修改建议</span>
                    <p>{{ issue.suggestion }}</p>
                  </div>
                  <div v-if="issue.involved?.length" class="issue-involved">
                    <span>涉及</span>
                    <em v-for="item in issue.involved" :key="item">{{ item }}</em>
                  </div>
                </article>
              </div>
              <p v-else class="no-filtered">该严重程度下没有条目。</p>

              <div v-if="checkResult.suggestions?.length" class="suggestion-block">
                <div class="suggestion-title">整体优化建议</div>
                <ul>
                  <li v-for="(item, index) in checkResult.suggestions" :key="index">{{ item }}</li>
                </ul>
              </div>
            </template>

            <div v-else class="raw-result">
              <div class="raw-label">AI 原始报告（未返回结构化结果）</div>
              <pre>{{ checkResult.content }}</pre>
            </div>

            <div class="result-foot">
              消耗 {{ checkResult.creditCost }} 点 · 余额 {{ checkResult.balance }}
            </div>
          </template>
          <p v-else class="result-empty">向水晶球输入剧情后，占卜结果会在这里按严重 / 提醒 / 建议三级显现。</p>
        </section>

        <section class="oc-panel side-card">
          <div class="side-head">
            <div>
              <div class="side-title">灵感追问</div>
              <p>从设定里追问一个具体方向。</p>
            </div>
            <span class="side-cost">1 点</span>
          </div>
          <el-form label-position="top">
            <el-form-item label="聚焦角色（可选）">
              <el-select v-model="characterId" clearable placeholder="不选则基于整个世界" style="width: 100%">
                <el-option v-for="c in characters" :key="c.id" :label="c.name" :value="c.id" />
              </el-select>
            </el-form-item>
            <el-form-item label="想问什么">
              <el-input
                v-model="prompt"
                type="textarea"
                :rows="4"
                maxlength="2000"
                show-word-limit
                resize="none"
                placeholder="例如：给这个角色设计一个能贯穿主线的弱点"
              />
            </el-form-item>
          </el-form>
          <el-button type="primary" class="is-violet side-run" :loading="inspiring" :disabled="aiUnavailable" @click="runInspiration">
            获取建议 · 1 点
          </el-button>
          <div v-if="inspireResult" class="inspire-result">
            <div class="inspire-head">
              <span>建议</span>
              <el-button text size="small" @click="copyInspiration">复制</el-button>
            </div>
            <pre>{{ inspireResult.content }}</pre>
          </div>
        </section>

        <section class="oc-panel side-card tips-card">
          <div class="side-title">检查建议</div>
          <ul>
            <li>一次粘贴一个完整场景，AI 更容易定位矛盾。</li>
            <li>把关键角色加入“聚焦角色”，人物行为检查会更准。</li>
            <li>AI 只提供参考，最终设定仍由作者确认。</li>
          </ul>
        </section>
      </aside>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import WorldTabs from '@/components/WorldTabs.vue'
import { getWorld } from '@/api/world'
import { pageCharacters } from '@/api/character'
import { getCredits } from '@/api/account'
import { askInspiration, checkConsistency } from '@/api/ai'

const route = useRoute()
const worldId = Number(route.params.id)

const world = ref(null)
const characters = ref([])
const balance = ref(0)
const scene = ref('')
const prompt = ref('')
const characterId = ref(null)
const selectedCharacterIds = ref([])
const focusAreas = ref(['设定一致性', '人物行为', '时间线', '逻辑因果'])
const checking = ref(false)
const inspiring = ref(false)
const checkResult = ref(null)
const inspireResult = ref(null)
const errorMessage = ref('')
const aiUnavailable = ref(false)
const issueTab = ref('ALL')

const focusOptions = ['设定一致性', '人物行为', '时间线', '逻辑因果', '伏笔与信息缺失']
const severityMeta = {
  HIGH: { label: '严重', order: 0 },
  MEDIUM: { label: '提醒', order: 1 },
  LOW: { label: '轻微', order: 2 }
}

const issues = computed(() => checkResult.value?.issues || [])
const structured = computed(() => Boolean(checkResult.value?.summary || issues.value.length))
const severitySummary = computed(() => ['HIGH', 'MEDIUM', 'LOW'].map((key) => ({
  key,
  label: severityMeta[key].label,
  count: issues.value.filter((issue) => normalizeSeverity(issue.severity) === key).length
})))
const issueTabs = computed(() => [
  { value: 'ALL', label: '全部', count: issues.value.length },
  ...['HIGH', 'MEDIUM', 'LOW'].map((key) => ({
    value: key,
    label: severityMeta[key].label,
    count: issues.value.filter((issue) => normalizeSeverity(issue.severity) === key).length
  }))
])
const filteredIssues = computed(() => {
  if (issueTab.value === 'ALL') return issues.value
  return issues.value.filter((issue) => normalizeSeverity(issue.severity) === issueTab.value)
})

const focusTitle = computed(() => {
  const names = selectedCharacterIds.value
    .map((id) => characters.value.find((c) => c.id === id)?.name)
    .filter(Boolean)
  return names.length ? names.join(' · ') : '整个世界'
})

const heroName = computed(() => {
  const first = selectedCharacterIds.value
    .map((id) => characters.value.find((c) => c.id === id))
    .find(Boolean)
  return first?.name || '主角'
})

const scenePresets = computed(() => [
  { key: 'daily', label: '日常', text: `${heroName.value}像往常一样处理手头的事务，一切看似平静，却有一处细节与设定不符……` },
  { key: 'conflict', label: '冲突', text: `${heroName.value}与旧识在众人面前爆发争执，立场彻底对立……` },
  { key: 'help', label: '求助', text: `${heroName.value}陷入困境，向最不可能求助的人发出了讯息……` },
  { key: 'confess', label: '告白', text: `${heroName.value}终于说出藏在心底的那句话，对方却陷入了沉默……` },
  { key: 'battle', label: '战前', text: `大战将至，${heroName.value}站在城墙上，回望自己走过的路……` }
])

const activeScene = computed(() => scenePresets.value.find((item) => item.text === scene.value)?.key || '')
const activeSceneLabel = computed(() => scenePresets.value.find((item) => item.text === scene.value)?.label || '自定义剧情')

const dialogueLines = computed(() => {
  if (!checkResult.value) return []
  if (!structured.value) return []
  if (!issues.value.length) {
    return [{
      who: '✦',
      text: checkResult.value.summary || '占卜完成，未发现明确冲突。',
      cite: '引用设定 · 全量检索',
      risk: false
    }]
  }
  return issues.value.map((issue) => {
    const level = normalizeSeverity(issue.severity)
    const involved = issue.involved && issue.involved.length ? issue.involved[0] : ''
    return {
      who: (involved || issue.category || '命').slice(0, 1),
      text: issue.quote ? `“${issue.quote}”` : issue.title,
      cite: level === 'HIGH'
        ? `OOC 风险 · ${severityLabel(issue.severity)}`
        : `引用设定 · ${issue.category || '设定'}`,
      risk: level === 'HIGH'
    }
  })
})

function applyScenePreset(preset) {
  scene.value = preset.text
}

function normalizeSeverity(value) {
  const normalized = String(value || 'MEDIUM').toUpperCase()
  return ['HIGH', 'MEDIUM', 'LOW'].includes(normalized) ? normalized : 'MEDIUM'
}

function severityLabel(value) {
  return severityMeta[normalizeSeverity(value)].label
}

function severityIssue(value) {
  return { HIGH: 'sev', MEDIUM: 'warn', LOW: 'tip' }[normalizeSeverity(value)]
}

function severityChip(value) {
  return { HIGH: 'rose', MEDIUM: 'amber', LOW: 'cyan' }[normalizeSeverity(value)]
}

async function loadBalance() {
  const credits = await getCredits()
  balance.value = credits.balance
}

function handleError(e) {
  errorMessage.value = e?.response?.data?.message || 'AI 调用失败'
  if (errorMessage.value.includes('AI 未配置')) {
    aiUnavailable.value = true
  }
  loadBalance().catch(() => {})
}

async function runCheck() {
  if (!scene.value.trim()) {
    errorMessage.value = '请先粘贴剧情片段'
    return
  }
  checking.value = true
  errorMessage.value = ''
  issueTab.value = 'ALL'
  try {
    checkResult.value = await checkConsistency(worldId, scene.value, {
      focusAreas: focusAreas.value,
      characterIds: selectedCharacterIds.value
    })
    await loadBalance()
  } catch (e) {
    handleError(e)
  } finally {
    checking.value = false
  }
}

async function runInspiration() {
  if (!prompt.value.trim()) {
    errorMessage.value = '请先输入追问'
    return
  }
  inspiring.value = true
  errorMessage.value = ''
  try {
    inspireResult.value = await askInspiration(worldId, prompt.value, characterId.value)
    await loadBalance()
  } catch (e) {
    handleError(e)
  } finally {
    inspiring.value = false
  }
}

async function copyText(text) {
  try {
    await navigator.clipboard.writeText(text)
    ElMessage.success('已复制')
  } catch {
    ElMessage.warning('浏览器不允许自动复制')
  }
}

function copyReport() {
  if (!checkResult.value) return
  const lines = []
  if (checkResult.value.summary) lines.push(checkResult.value.summary, '')
  issues.value.forEach((issue, index) => {
    lines.push(`${index + 1}. [${severityLabel(issue.severity)}] ${issue.title}`)
    if (issue.quote) lines.push(`原文：${issue.quote}`)
    if (issue.analysis) lines.push(`分析：${issue.analysis}`)
    if (issue.suggestion) lines.push(`建议：${issue.suggestion}`)
    lines.push('')
  })
  if (checkResult.value.suggestions?.length) {
    lines.push('整体建议：')
    checkResult.value.suggestions.forEach((item) => lines.push(`- ${item}`))
  }
  copyText(lines.join('\n') || checkResult.value.content || '')
}

function copyInspiration() {
  if (inspireResult.value?.content) copyText(inspireResult.value.content)
}

onMounted(async () => {
  const [worldData, characterPage] = await Promise.all([
    getWorld(worldId),
    pageCharacters(worldId, { current: 1, size: 100 })
  ])
  world.value = worldData
  characters.value = characterPage.records
  await loadBalance()
})
</script>

<style scoped>
.ai-page {
  width: 100%;
  max-width: 1180px;
  min-width: 0;
  margin: 0 auto;
  color: var(--tx-2);
}

.head-note {
  color: var(--tx-4);
  font-family: var(--mono);
  font-size: 9px;
  letter-spacing: 0.08em;
}

.hint {
  margin-bottom: 12px;
}

.divine-top {
  display: grid;
  grid-template-columns: 230px minmax(0, 1fr) 320px;
  gap: 18px;
  align-items: start;
}

.crystal {
  position: sticky;
  top: 80px;
  padding: 20px 18px;
  text-align: center;
}

.ball {
  position: relative;
  width: 140px;
  height: 140px;
  margin: 8px auto 14px;
  border: 1px solid var(--gold-line);
  border-radius: 50%;
  background: radial-gradient(circle at 35% 30%, rgba(255, 255, 255, 0.35), rgba(124, 92, 246, 0.6) 40%, rgba(20, 12, 50, 0.9) 75%);
  box-shadow:
    0 0 40px rgba(124, 92, 246, 0.45),
    inset 0 0 30px rgba(0, 0, 0, 0.5);
}

.ball::after {
  content: '✦';
  position: absolute;
  inset: 0;
  display: grid;
  place-items: center;
  color: var(--gold-2);
  font-size: 36px;
  animation: crystal-twinkle 3s ease-in-out infinite;
}

@keyframes crystal-twinkle {
  0%,
  100% {
    opacity: 0.55;
  }

  50% {
    opacity: 1;
  }
}

.focus-name {
  color: var(--gold-2);
  font-family: var(--serif);
  font-size: 16px;
  line-height: 1.4;
  word-break: break-word;
}

.focus-sub {
  margin-top: 4px;
  color: var(--tx-3);
  font-size: 10px;
}

.scene-row {
  display: flex;
  flex-wrap: wrap;
  justify-content: center;
  gap: 7px;
  margin-top: 12px;
}

.scene-row button {
  padding: 6px 10px;
  border: 1px solid var(--line);
  border-radius: 8px;
  background: rgba(0, 0, 0, 0.25);
  color: var(--tx-2);
  font-size: 10px;
  cursor: pointer;
  transition: all 0.2s var(--ease);
}

.scene-row button:hover {
  border-color: var(--line-2);
  color: var(--tx-1);
}

.scene-row button.on {
  border-color: var(--gold-line);
  background: var(--gold-soft);
  color: var(--gold-2);
}

.crystal-field {
  margin-top: 14px;
  text-align: left;
}

.crystal-field .oc-mini-label {
  display: block;
  margin-bottom: 6px;
}

.run-check {
  width: 100%;
  margin-top: 16px;
}

.run-cost {
  margin-left: 7px;
  padding-left: 7px;
  border-left: 1px solid rgba(255, 255, 255, 0.25);
  font-size: 8px;
  opacity: 0.75;
}

.credit-mini {
  text-align: center;
}

.credit-mini b {
  display: block;
  margin: 4px 0 2px;
  color: var(--gold-2);
  font-family: var(--serif);
  font-size: 24px;
  font-variant-numeric: tabular-nums;
}

.credit-mini p {
  margin: 0 0 4px;
  color: var(--tx-3);
  font-size: 10px;
  line-height: 1.6;
}

.dialogue {
  padding: 20px 22px;
}

.dialogue-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 8px;
  margin-bottom: 14px;
}

.result-actions {
  display: flex;
  gap: 2px;
}

.result-actions :deep(.el-button) {
  padding: 4px 6px;
  font-size: 10.5px;
}

.scene-editor {
  overflow: hidden;
  border: 1px solid var(--line);
  border-radius: 12px;
  background: rgba(0, 0, 0, 0.22);
}

.scene-editor :deep(.el-textarea__inner) {
  padding: 12px;
  border: 0;
  background: transparent;
  box-shadow: none;
  color: var(--tx-1);
  font-size: 12px;
  line-height: 1.8;
}

.scene-editor :deep(.el-input__count) {
  background: transparent;
  color: var(--tx-4);
  font-size: 9px;
}

.scene-tools {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 4px 10px;
  border-top: 1px solid var(--line);
  color: var(--tx-4);
  font-family: var(--mono);
  font-size: 9px;
}

.scope-block {
  margin-top: 12px;
}

.scope-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
  margin-bottom: 6px;
  color: var(--tx-2);
  font-size: 11px;
  font-weight: 600;
}

.scope-head small {
  color: var(--tx-4);
  font-size: 9.5px;
  font-weight: 400;
}

.focus-grid {
  display: flex;
  flex-wrap: wrap;
  gap: 4px 12px;
}

.focus-grid :deep(.el-checkbox) {
  height: auto;
  margin-right: 0;
}

.focus-grid :deep(.el-checkbox__label) {
  color: var(--tx-2);
  font-size: 11px;
}

.dialogue-loading .bubble,
.oc-dialogue-line.is-loading .bubble {
  color: var(--tx-3);
  animation: dialogue-pulse 1.4s ease-in-out infinite;
}

@keyframes dialogue-pulse {
  0%,
  100% {
    opacity: 0.5;
  }

  50% {
    opacity: 1;
  }
}

.oc-dialogue-line .bubble {
  white-space: pre-wrap;
}

.oc-dialogue-line .cite.is-risk {
  border-color: rgba(244, 114, 182, 0.3);
  background: rgba(244, 114, 182, 0.1);
  color: var(--rose);
}

.oc-dialogue-line .who.who-1 {
  background: linear-gradient(135deg, var(--gold-2), var(--cyan));
}

.oc-dialogue-line .who.who-2 {
  background: linear-gradient(135deg, var(--gold-2), var(--nebula));
}

.dialogue-empty {
  padding: 6px 0 2px;
  color: var(--tx-3);
  font-size: 11.5px;
  line-height: 1.7;
}

.result-col {
  display: grid;
  gap: 14px;
  min-width: 0;
}

.result-panel,
.side-card {
  padding: 18px;
}

.result-title-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
  margin-bottom: 14px;
}

.result-summary {
  display: flex;
  align-items: flex-start;
  flex-wrap: wrap;
  gap: 10px;
  margin-bottom: 12px;
  padding: 12px;
  border: 1px solid var(--line);
  border-radius: 12px;
  background: rgba(0, 0, 0, 0.22);
}

.summary-icon {
  display: grid;
  place-items: center;
  flex: none;
  width: 26px;
  height: 26px;
  border: 1px solid var(--gold-line);
  border-radius: 8px;
  background: var(--gold-soft);
  color: var(--gold-2);
  font-size: 12px;
}

.summary-copy {
  flex: 1;
  min-width: 140px;
}

.summary-copy b {
  color: var(--gold-2);
  font-family: var(--serif);
  font-size: 13px;
}

.summary-copy p {
  margin: 3px 0 0;
  color: var(--tx-3);
  font-size: 10.5px;
  line-height: 1.6;
}

.severity-summary {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  width: 100%;
}

.severity-summary .oc-chip {
  padding: 3px 8px;
  font-size: 9px;
}

.severity-summary b {
  margin-right: 4px;
  font-size: 11px;
}

.severity-tabs {
  display: flex;
  flex-wrap: wrap;
  gap: 5px;
  margin-bottom: 10px;
}

.severity-tabs button {
  padding: 5px 9px;
  border: 1px solid var(--line);
  border-radius: 7px;
  background: rgba(0, 0, 0, 0.22);
  color: var(--tx-3);
  font-size: 10px;
  cursor: pointer;
  transition: all 0.2s var(--ease);
}

.severity-tabs button:hover {
  border-color: var(--line-2);
  color: var(--tx-1);
}

.severity-tabs button.active {
  border-color: var(--gold-line);
  background: var(--gold-soft);
  color: var(--gold-2);
}

.severity-tabs b {
  margin-left: 2px;
  font-size: 10px;
}

.issue-list {
  display: grid;
  gap: 10px;
}

.issue-list .oc-issue {
  min-width: 0;
}

.issue-list .ih {
  flex-wrap: wrap;
}

.issue-title {
  min-width: 0;
  word-break: break-word;
}

.issue-meta {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
  margin-top: 6px;
  color: var(--tx-4);
  font-family: var(--mono);
  font-size: 9px;
  letter-spacing: 0.04em;
}

.issue-analysis {
  white-space: pre-wrap;
}

.issue-suggestion {
  margin-top: 8px;
  padding: 8px 10px;
  border: 1px solid var(--line);
  border-radius: 8px;
  background: rgba(0, 0, 0, 0.22);
}

.issue-suggestion span {
  display: block;
  color: var(--gold-2);
  font-size: 9px;
  font-weight: 600;
  letter-spacing: 0.08em;
}

.issue-suggestion p {
  margin: 4px 0 0;
  color: var(--tx-2);
  font-size: 10.5px;
  line-height: 1.7;
  white-space: pre-wrap;
}

.issue-involved {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 5px;
  margin-top: 8px;
}

.issue-involved span {
  color: var(--tx-4);
  font-size: 9px;
}

.issue-involved em {
  padding: 2px 6px;
  border: 1px solid var(--line);
  border-radius: 6px;
  background: rgba(217, 183, 120, 0.1);
  color: var(--gold-2);
  font-size: 9px;
  font-style: normal;
}

.no-filtered {
  margin: 10px 0;
  color: var(--tx-3);
  font-size: 10.5px;
  text-align: center;
}

.suggestion-block {
  margin-top: 12px;
  padding: 12px;
  border: 1px solid var(--line);
  border-radius: 12px;
  background: rgba(0, 0, 0, 0.22);
}

.suggestion-title {
  color: var(--gold-2);
  font-family: var(--serif);
  font-size: 12px;
}

.suggestion-block ul {
  margin: 6px 0 0;
  padding-left: 16px;
  color: var(--tx-2);
  font-size: 10.5px;
  line-height: 1.8;
}

.result-foot {
  margin-top: 12px;
  padding-top: 10px;
  border-top: 1px solid var(--line);
  color: var(--tx-4);
  font-family: var(--mono);
  font-size: 9px;
}

.result-empty {
  margin: 4px 0 0;
  color: var(--tx-3);
  font-size: 11px;
  line-height: 1.8;
}

.raw-result {
  margin-top: 6px;
}

.raw-label {
  margin-bottom: 6px;
  color: var(--tx-4);
  font-family: var(--mono);
  font-size: 9px;
}

.raw-result pre,
.inspire-result pre {
  max-height: 420px;
  margin: 0;
  overflow: auto;
  color: var(--tx-2);
  font-family: var(--font);
  font-size: 10.5px;
  line-height: 1.8;
  white-space: pre-wrap;
  word-break: break-word;
}

.side-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 8px;
  margin-bottom: 10px;
}

.side-head p {
  margin: 3px 0 0;
  color: var(--tx-3);
  font-size: 10px;
}

.side-title {
  color: var(--gold-2);
  font-family: var(--serif);
  font-size: 15px;
}

.side-cost {
  flex: none;
  padding: 3px 8px;
  border: 1px solid var(--gold-line);
  border-radius: 999px;
  background: var(--gold-soft);
  color: var(--gold-2);
  font-size: 9px;
}

.side-card :deep(.el-form-item) {
  margin-bottom: 10px;
}

.side-card :deep(.el-form-item__label) {
  color: var(--tx-2);
  font-size: 10.5px;
}

.side-run {
  width: 100%;
  margin-top: 2px;
}

.inspire-result {
  margin-top: 12px;
  padding-top: 10px;
  border-top: 1px solid var(--line);
}

.inspire-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 5px;
  color: var(--gold-2);
  font-size: 10.5px;
  font-weight: 600;
}

.tips-card ul {
  margin: 8px 0 0;
  padding-left: 16px;
  color: var(--tx-2);
  font-size: 10.5px;
  line-height: 1.8;
}

@media (max-width: 1100px) {
  .divine-top {
    grid-template-columns: 1fr;
  }

  .crystal {
    position: static;
  }
}

@media (max-width: 700px) {
  .dialogue {
    padding: 16px;
  }

  .result-panel,
  .side-card {
    padding: 16px;
  }

  .crystal {
    padding: 18px 16px;
  }

  .scope-head {
    align-items: flex-start;
    flex-direction: column;
    gap: 2px;
  }

  .summary-copy {
    min-width: 0;
  }
}
</style>
