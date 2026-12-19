<template>
  <div class="ai-page">
    <WorldTabs :world-id="worldId" :world-name="world?.name" active="ai" />

    <section class="ai-hero">
      <div>
        <p class="hero-kicker">AI STORY DESK · 设定检查</p>
        <h2>在写下去之前，先检查一次世界</h2>
        <p>把剧情片段交给 AI，对照世界观、角色、时间线检查冲突与逻辑缺口，再决定怎么改。</p>
      </div>
      <div class="hero-side">
        <span class="credit-pill">点数 {{ balance }}</span>
        <span class="hero-note">一致性检查 2 点 / 次 · 失败自动退点</span>
      </div>
    </section>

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

    <div class="ai-layout">
      <section class="check-panel">
        <div class="panel-head">
          <div>
            <h3>一致性检查</h3>
            <p>粘贴一段正在写的剧情，AI 会给出可定位的问题与修改建议。</p>
          </div>
          <span class="panel-cost">2 点 / 次</span>
        </div>

        <div class="scene-editor">
          <el-input
            v-model="scene"
            type="textarea"
            :rows="9"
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

        <div class="scope-block">
          <div class="scope-head">
            <span>聚焦角色</span>
            <small>可多选，帮助 AI 对照人物设定</small>
          </div>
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

        <el-button type="primary" class="run-check" :loading="checking" :disabled="aiUnavailable" @click="runCheck">
          {{ checking ? '正在检查…' : '开始一致性检查' }}
          <span class="run-cost">2 点</span>
        </el-button>

        <div v-if="checkResult" class="check-result">
          <div class="result-head">
            <div>
              <b>检查报告</b>
              <span>消耗 {{ checkResult.creditCost }} 点 · 余额 {{ checkResult.balance }}</span>
            </div>
            <div class="result-actions">
              <el-button text size="small" @click="copyReport">复制报告</el-button>
              <el-button text size="small" @click="runCheck">重新检查</el-button>
            </div>
          </div>

          <div v-if="structured" class="result-summary">
            <div class="summary-icon">✓</div>
            <div class="summary-copy">
              <b>{{ checkResult.summary || '检查完成' }}</b>
              <p v-if="issues.length">共发现 {{ issues.length }} 个需要留意的问题，按严重程度排列。</p>
              <p v-else>没有发现明确冲突，可以继续沿用当前设定。</p>
            </div>
            <div class="severity-summary">
              <span v-for="item in severitySummary" :key="item.key" :class="`severity-${item.key.toLowerCase()}`">
                <b>{{ item.count }}</b>{{ item.label }}
              </span>
            </div>
          </div>

          <template v-if="structured">
            <div v-if="issues.length" class="severity-tabs">
              <button
                v-for="item in issueTabs"
                :key="item.value"
                :class="{ active: issueTab === item.value }"
                @click="issueTab = item.value"
              >
                {{ item.label }} <b>{{ item.count }}</b>
              </button>
            </div>

            <div v-if="filteredIssues.length" class="issue-list">
              <article v-for="(issue, index) in filteredIssues" :key="`${issue.title}-${index}`" class="issue-card" :class="`severity-${(issue.severity || 'MEDIUM').toLowerCase()}`">
                <div class="issue-head">
                  <span class="severity-badge">{{ severityLabel(issue.severity) }}</span>
                  <span class="issue-category">{{ issue.category || '设定' }}</span>
                  <span class="issue-index">0{{ filteredIssues.indexOf(issue) + 1 }}</span>
                </div>
                <h4>{{ issue.title }}</h4>
                <blockquote v-if="issue.quote">「{{ issue.quote }}」</blockquote>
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
        </div>
      </section>

      <aside class="ai-side">
        <div class="side-card credit-card">
          <div class="side-title">点数余额</div>
          <b>{{ balance }}</b>
          <p>一致性检查 2 点，灵感追问 1 点。调用失败自动退回。</p>
          <el-button text type="primary" @click="$router.push('/account')">查看点数明细 →</el-button>
        </div>

        <div class="side-card">
          <div class="side-head">
            <div>
              <div class="side-title">灵感追问</div>
              <p>从设定里追问一个具体方向。</p>
            </div>
            <span class="side-cost">1 点</span>
          </div>
          <el-form label-position="top">
            <el-form-item label="聚焦角色（可选）">
              <el-select v-model="characterId" clearable placeholder="不选则基于整个世界">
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
          <el-button class="side-run" :loading="inspiring" :disabled="aiUnavailable" @click="runInspiration">
            获取建议 · 1 点
          </el-button>
          <div v-if="inspireResult" class="inspire-result">
            <div class="inspire-head">
              <span>建议</span>
              <el-button text size="small" @click="copyInspiration">复制</el-button>
            </div>
            <pre>{{ inspireResult.content }}</pre>
          </div>
        </div>

        <div class="side-card tips-card">
          <div class="side-title">检查建议</div>
          <ul>
            <li>一次粘贴一个完整场景，AI 更容易定位矛盾。</li>
            <li>把关键角色加入“聚焦角色”，人物行为检查会更准。</li>
            <li>AI 只提供参考，最终设定仍由作者确认。</li>
          </ul>
        </div>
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

function normalizeSeverity(value) {
  const normalized = String(value || 'MEDIUM').toUpperCase()
  return ['HIGH', 'MEDIUM', 'LOW'].includes(normalized) ? normalized : 'MEDIUM'
}

function severityLabel(value) {
  return severityMeta[normalizeSeverity(value)].label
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
  color: #4a3b5e;
}

.ai-hero {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 13px;
  padding: 18px 20px;
  border: 1px solid rgba(150, 126, 178, 0.14);
  border-radius: 14px;
  background:
    radial-gradient(circle at 88% 12%, rgba(14, 165, 233, 0.12), transparent 36%),
    #fff;
}

.hero-kicker {
  margin: 0 0 4px;
  color: #8fa8c4;
  font-size: 8px;
  font-weight: 750;
  letter-spacing: 0.16em;
}

.ai-hero h2 {
  margin: 0;
  color: #4a3b5e;
  font-size: 22px;
  font-weight: 850;
  letter-spacing: -0.03em;
}

.ai-hero p {
  max-width: 580px;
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

.credit-pill {
  padding: 4px 10px;
  border: 1px solid #bae6fd;
  border-radius: 999px;
  color: #0369a1;
  background: #f0f9ff;
  font-size: 11px;
  font-weight: 650;
  white-space: nowrap;
}

.hero-note {
  color: #a99cb8;
  font-size: 11px;
}

.hint {
  margin-bottom: 12px;
}

.ai-layout {
  display: grid;
  grid-template-columns: minmax(0, 1.45fr) minmax(280px, 0.72fr);
  gap: 12px;
  align-items: start;
}

.check-panel,
.side-card {
  border: 1px solid rgba(150, 126, 178, 0.14);
  border-radius: 13px;
  background: #fff;
}

.check-panel {
  padding: 16px;
}

.panel-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 10px;
  margin-bottom: 12px;
}

.panel-head h3 {
  margin: 0 0 3px;
  color: #4a3b5e;
  font-size: 15px;
  font-weight: 800;
}

.panel-head p {
  margin: 0;
  color: #a99cb8;
  font-size: 9px;
}

.panel-cost {
  flex: none;
  padding: 3px 7px;
  border-radius: 5px;
  color: #0369a1;
  background: #f0f9ff;
  font-size: 8px;
}

.scene-editor {
  border: 1px solid rgba(150, 126, 178, 0.16);
  border-radius: 9px;
  overflow: hidden;
}

.scene-editor :deep(.el-textarea__inner) {
  padding: 11px;
  border: 0;
  box-shadow: none;
  color: #5b4b70;
  font-size: 11px;
  line-height: 1.8;
}

.scene-tools {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 3px 9px;
  border-top: 1px solid rgba(150, 126, 178, 0.10);
  color: #c3b9d1;
  font-size: 8px;
}

.scope-block {
  margin-top: 11px;
}

.scope-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
  margin-bottom: 5px;
  color: #77688c;
  font-size: 9px;
  font-weight: 700;
}

.scope-head small {
  color: #c3b9d1;
  font-size: 8px;
  font-weight: 400;
}

.focus-grid {
  display: flex;
  flex-wrap: wrap;
  gap: 2px 10px;
}

.focus-grid :deep(.el-checkbox__label) {
  color: #77688c;
  font-size: 9px;
}

.run-check {
  width: 100%;
  margin-top: 14px;
}

.run-cost {
  margin-left: 7px;
  padding-left: 7px;
  border-left: 1px solid rgba(255, 255, 255, 0.25);
  font-size: 8px;
  opacity: 0.7;
}

.check-result {
  margin-top: 17px;
  padding-top: 14px;
  border-top: 1px solid rgba(150, 126, 178, 0.12);
}

.result-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 8px;
  margin-bottom: 9px;
}

.result-head b {
  display: block;
  color: #5b4b70;
  font-size: 11px;
}

.result-head span {
  display: block;
  margin-top: 2px;
  color: #c3b9d1;
  font-size: 8px;
}

.result-actions {
  display: flex;
  gap: 2px;
}

.result-actions :deep(.el-button) {
  font-size: 8px;
}

.result-summary {
  display: flex;
  align-items: flex-start;
  gap: 9px;
  padding: 11px;
  border: 1px solid #e0f2fe;
  border-radius: 9px;
  background: #f8fdff;
}

.summary-icon {
  display: grid;
  place-items: center;
  flex: none;
  width: 23px;
  height: 23px;
  border-radius: 6px;
  color: #fff;
  background: #8fa8c4;
  font-size: 11px;
}

.summary-copy {
  flex: 1;
  min-width: 0;
}

.summary-copy b {
  color: #4a3b5e;
  font-size: 11px;
}

.summary-copy p {
  margin: 3px 0 0;
  color: #a99cb8;
  font-size: 8px;
  line-height: 1.6;
}

.severity-summary {
  display: flex;
  flex: none;
  gap: 5px;
}

.severity-summary span {
  padding: 3px 5px;
  border-radius: 4px;
  font-size: 8px;
}

.severity-summary b {
  margin-right: 2px;
  font-size: 11px;
}

.severity-high {
  color: #b91c1c;
  background: #fef2f2;
}

.severity-medium {
  color: #b45309;
  background: #fffbeb;
}

.severity-low {
  color: #0369a1;
  background: #f0f9ff;
}

.severity-tabs {
  display: flex;
  gap: 4px;
  margin: 13px 0 7px;
}

.severity-tabs button {
  padding: 4px 8px;
  border: 1px solid rgba(150, 126, 178, 0.14);
  border-radius: 6px;
  color: #a99cb8;
  background: #fff;
  font-size: 8px;
  cursor: pointer;
}

.severity-tabs button.active {
  border-color: #cdc0e2;
  color: #8b76b8;
  background: #f6f1fa;
}

.severity-tabs b {
  margin-left: 2px;
  font-size: 9px;
}

.issue-list {
  display: grid;
  gap: 7px;
}

.issue-card {
  padding: 10px 11px;
  border: 1px solid rgba(150, 126, 178, 0.14);
  border-left: 3px solid #f59e0b;
  border-radius: 7px;
  background: #fff;
}

.issue-card.severity-high {
  border-left-color: #ef4444;
}

.issue-card.severity-medium {
  border-left-color: #f59e0b;
}

.issue-card.severity-low {
  border-left-color: #8fa8c4;
}

.issue-head {
  display: flex;
  align-items: center;
  gap: 5px;
}

.severity-badge {
  padding: 1px 5px;
  border-radius: 3px;
  color: #b45309;
  background: #fffbeb;
  font-size: 7px;
}

.severity-high .severity-badge {
  color: #b91c1c;
  background: #fef2f2;
}

.severity-low .severity-badge {
  color: #0369a1;
  background: #f0f9ff;
}

.issue-category {
  color: #a99cb8;
  font-size: 8px;
}

.issue-index {
  margin-left: auto;
  color: #e2e8f0;
  font-size: 9px;
  font-variant-numeric: tabular-nums;
}

.issue-card h4 {
  margin: 5px 0 4px;
  color: #5b4b70;
  font-size: 11px;
  font-weight: 750;
}

.issue-card blockquote {
  margin: 0 0 5px;
  padding: 4px 7px;
  border-left: 2px solid rgba(150, 126, 178, 0.12);
  color: #a99cb8;
  font-size: 9px;
  line-height: 1.6;
}

.issue-analysis {
  margin: 0;
  color: #77688c;
  font-size: 9px;
  line-height: 1.75;
  white-space: pre-wrap;
}

.issue-suggestion {
  margin-top: 5px;
  padding: 5px 7px;
  border-radius: 5px;
  background: #f6f1fa;
}

.issue-suggestion span {
  color: #a996cf;
  font-size: 7px;
  font-weight: 700;
}

.issue-suggestion p {
  margin: 2px 0 0;
  color: #77688c;
  font-size: 9px;
  line-height: 1.7;
  white-space: pre-wrap;
}

.issue-involved {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 3px;
  margin-top: 5px;
}

.issue-involved span {
  color: #c3b9d1;
  font-size: 7px;
}

.issue-involved em {
  padding: 1px 4px;
  border-radius: 3px;
  color: #9b86c8;
  background: #f6f1fa;
  font-size: 7px;
  font-style: normal;
}

.suggestion-block {
  margin-top: 11px;
  padding: 9px 10px;
  border: 1px solid rgba(150, 126, 178, 0.14);
  border-radius: 7px;
  background: #f6f1fa;
}

.suggestion-title {
  color: #77688c;
  font-size: 9px;
  font-weight: 700;
}

.suggestion-block ul {
  margin: 5px 0 0;
  padding-left: 13px;
  color: #77688c;
  font-size: 9px;
  line-height: 1.8;
}

.no-filtered {
  margin: 10px 0;
  color: #c3b9d1;
  font-size: 9px;
  text-align: center;
}

.raw-result {
  margin-top: 8px;
}

.raw-label {
  margin-bottom: 5px;
  color: #c3b9d1;
  font-size: 8px;
}

.raw-result pre,
.inspire-result pre {
  max-height: 420px;
  margin: 0;
  overflow: auto;
  color: #77688c;
  font-family: inherit;
  font-size: 9px;
  line-height: 1.8;
  white-space: pre-wrap;
  word-break: break-word;
}

.ai-side {
  display: grid;
  gap: 8px;
}

.side-card {
  padding: 12px 13px;
}

.credit-card b {
  display: block;
  margin: 2px 0;
  color: #4a3b5e;
  font-size: 26px;
  font-variant-numeric: tabular-nums;
}

.credit-card p {
  margin: 0 0 3px;
  color: #a99cb8;
  font-size: 8px;
  line-height: 1.6;
}

.side-title {
  color: #5b4b70;
  font-size: 10px;
  font-weight: 750;
}

.side-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 6px;
  margin-bottom: 8px;
}

.side-head p {
  margin: 3px 0 0;
  color: #c3b9d1;
  font-size: 8px;
}

.side-cost {
  flex: none;
  padding: 2px 5px;
  border-radius: 4px;
  color: #0369a1;
  background: #f0f9ff;
  font-size: 7px;
}

.side-card :deep(.el-form-item__label) {
  color: #77688c;
  font-size: 9px;
}

.side-card :deep(.el-form-item) {
  margin-bottom: 8px;
}

.side-run {
  width: 100%;
  margin-top: 1px;
}

.inspire-result {
  margin-top: 9px;
  padding-top: 8px;
  border-top: 1px solid rgba(150, 126, 178, 0.10);
}

.inspire-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 4px;
  color: #77688c;
  font-size: 8px;
  font-weight: 700;
}

.tips-card ul {
  margin: 5px 0 0;
  padding-left: 13px;
  color: #a99cb8;
  font-size: 8px;
  line-height: 1.8;
}

@media (max-width: 950px) {
  .ai-layout {
    grid-template-columns: 1fr;
  }

  .ai-side {
    grid-template-columns: 1fr 1fr;
  }

  .tips-card {
    grid-column: 1 / -1;
  }
}

@media (max-width: 700px) {
  .ai-hero {
    align-items: flex-start;
    flex-direction: column;
    padding: 15px;
  }

  .hero-side {
    align-items: flex-start;
  }

  .ai-side {
    grid-template-columns: 1fr;
  }

  .result-head {
    flex-direction: column;
  }

  .result-summary {
    flex-wrap: wrap;
  }

  .severity-summary {
    width: 100%;
  }

  .scope-head {
    align-items: flex-start;
    flex-direction: column;
    gap: 1px;
  }
}
</style>
