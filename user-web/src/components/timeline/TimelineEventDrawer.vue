<template>
  <el-drawer
    :model-value="modelValue"
    direction="rtl"
    size="440px"
    class="timeline-detail-drawer"
    :with-header="false"
    @update:model-value="$emit('update:modelValue', $event)"
  >
    <template v-if="event">
      <div class="detail-head">
        <div class="detail-date">
          <b>{{ event.calendarYear }}</b>
          <span>{{ event.displayDate || '时间未记' }}</span>
        </div>
        <div class="head-actions">
          <el-button text circle title="关闭" @click="$emit('update:modelValue', false)">✕</el-button>
        </div>
      </div>

      <div class="detail-body">
        <div class="chips">
          <span class="type-chip oc-chip" :class="typeTone">
            {{ typeMeta.icon }} {{ typeMeta.label }}
          </span>
          <span
            v-if="event.importance"
            class="importance-chip"
            :class="event.importance === 2 ? 'oc-chip gold' : 'oc-tag'"
          >
            {{ importanceText(event.importance) }}
          </span>
          <span v-if="era" class="era-chip oc-tag">
            <i :style="{ background: era.color || '#d9b778' }" />
            {{ era.name }} · {{ era.startYear }}–{{ era.endYear }}
          </span>
        </div>

        <h2>{{ event.title }}</h2>
        <p class="detail-meta-line">
          {{ world?.calendarName || '纪年' }} {{ event.calendarYear }}
          <template v-if="event.displayDate"> · {{ event.displayDate }}</template>
          <template v-if="event.updateTime"> · 更新于 {{ formatTime(event.updateTime) }}</template>
        </p>

        <el-image
          v-if="event.imageUrl"
          :src="event.imageUrl"
          :preview-src-list="[event.imageUrl]"
          fit="cover"
          class="detail-image"
          preview-teleported
        />

        <div v-if="event.description" class="description-block oc-panel-soft">
          <p v-for="(paragraph, index) in paragraphs" :key="index">{{ paragraph }}</p>
        </div>
        <p v-else class="empty-description oc-panel-soft">这个事件还没有正文描述。</p>

        <div v-if="event.tags?.length" class="tag-row">
          <span v-for="tag in event.tags" :key="tag" class="tag oc-tag">#{{ tag }}</span>
        </div>

        <section v-if="characters.length" class="detail-section">
          <div class="section-title">关联角色 <span>{{ characters.length }}</span></div>
          <div class="character-list">
            <div v-for="character in characters" :key="character.id" class="character-card">
              <el-avatar :size="36" :src="character.avatarUrl || undefined">
                {{ character.name?.slice(0, 1) }}
              </el-avatar>
              <div>
                <b>{{ character.name }}</b>
                <span>{{ character.identity || character.faction || '未填写身份' }}</span>
              </div>
            </div>
          </div>
        </section>

        <section v-if="links.length" class="detail-section">
          <div class="section-title">关联内容</div>
          <div class="link-list">
            <button v-for="link in links" :key="link.key" class="link-item" @click="$emit('open-link', link)">
              <span class="link-icon">{{ link.icon }}</span>
              <span class="link-text">
                <b>{{ link.label }}</b>
                <small>{{ link.value }}</small>
              </span>
              <span class="link-arrow">→</span>
            </button>
          </div>
        </section>

        <section v-if="relatedEvents.length" class="detail-section">
          <div class="section-title">相关事件</div>
          <div class="related-list">
            <button v-for="item in relatedEvents" :key="item.id" class="related-item" @click="$emit('open-event', item)">
              <span>{{ item.calendarYear }}</span>
              <b>{{ item.title }}</b>
            </button>
          </div>
        </section>

        <div class="detail-footer">
          <div class="nav-actions">
            <el-button size="small" :disabled="!prev" @click="$emit('prev')">← 上一条</el-button>
            <el-button size="small" :disabled="!next" @click="$emit('next')">下一条 →</el-button>
          </div>
          <el-button v-if="!readonly" size="small" text @click="$emit('history', event)">版本历史</el-button>
          <span v-else class="readonly-mark">只读分享</span>
        </div>
      </div>

      <div v-if="!readonly" class="drawer-actions">
        <el-button type="danger" plain @click="$emit('delete', event)">删除</el-button>
        <el-button type="primary" @click="$emit('edit', event)">编辑事件</el-button>
      </div>
    </template>
    <el-empty v-else description="选择一条事件查看详情" />
  </el-drawer>
</template>

<script setup>
import { computed } from 'vue'
import { eventTypeMeta, importanceText } from '@/utils/timeline'

const props = defineProps({
  modelValue: { type: Boolean, default: false },
  event: { type: Object, default: null },
  world: { type: Object, default: null },
  characters: { type: Array, default: () => [] },
  eras: { type: Array, default: () => [] },
  allEvents: { type: Array, default: () => [] },
  codexList: { type: Array, default: () => [] },
  markers: { type: Array, default: () => [] },
  prev: { type: Object, default: null },
  next: { type: Object, default: null },
  readonly: { type: Boolean, default: false }
})

defineEmits(['update:modelValue', 'edit', 'delete', 'prev', 'next', 'history', 'open-link', 'open-event'])

const TYPE_TONES = {
  POLITICS: 'gold',
  WAR: 'rose',
  DISASTER: 'amber',
  CHARACTER: 'cyan',
  MYSTERY: '',
  DAILY: 'mint',
  OTHER: ''
}

const typeMeta = computed(() => eventTypeMeta(props.event?.eventType))
const typeTone = computed(() => TYPE_TONES[props.event?.eventType] || '')
const era = computed(() => props.eras.find((item) => item.id === props.event?.eraId) || null)
const characters = computed(() => {
  const ids = props.event?.characterIds || []
  return ids.map((id) => props.characters.find((item) => item.id === id)).filter(Boolean)
})
const paragraphs = computed(() => (props.event?.description || '').split(/\n+/).filter(Boolean))
const codex = computed(() => props.codexList.find((item) => item.id === props.event?.codexId) || null)
const marker = computed(() => props.markers.find((item) => item.id === props.event?.locationMarkerId) || null)
const links = computed(() => {
  const result = []
  if (marker.value) {
    result.push({
      key: 'map',
      type: 'map',
      icon: '⌖',
      label: '地图地点',
      value: marker.value.name
    })
  }
  if (codex.value) {
    result.push({
      key: 'codex',
      type: 'codex',
      icon: '▤',
      label: '关联图鉴',
      value: codex.value.title
    })
  }
  return result
})
const relatedEvents = computed(() => {
  const ids = props.event?.relatedEventIds || []
  return ids.map((id) => props.allEvents.find((item) => item.id === id)).filter(Boolean)
})

function formatTime(value) {
  return value ? String(value).replace('T', ' ').slice(0, 16) : ''
}
</script>

<style scoped>
.detail-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  padding: 20px 22px 0;
}

.head-actions :deep(.el-button) {
  color: var(--tx-3);
}

.head-actions :deep(.el-button:hover) {
  color: var(--gold-2);
}

.detail-date {
  display: flex;
  align-items: baseline;
  gap: 7px;
}

.detail-date b {
  color: var(--gold-2);
  font-family: var(--serif);
  font-size: 26px;
  font-variant-numeric: tabular-nums;
  font-weight: 600;
  letter-spacing: 0.02em;
}

.detail-date span {
  color: var(--tx-4);
  font-family: var(--mono);
  font-size: 10px;
}

.detail-body {
  padding: 10px 22px 20px;
}

.chips {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 6px;
  margin-bottom: 10px;
}

.type-chip,
.importance-chip,
.era-chip {
  white-space: nowrap;
}

.importance-chip {
  padding: 2px 8px;
  font-size: 9.5px;
}

.era-chip {
  gap: 5px;
}

.era-chip i {
  display: inline-block;
  width: 5px;
  height: 5px;
  border-radius: 50%;
}

.detail-body h2 {
  margin: 0 0 6px;
  color: var(--tx-1);
  font-family: var(--serif);
  font-size: 22px;
  font-weight: 600;
  line-height: 1.35;
}

.detail-meta-line {
  margin: 0 0 16px;
  color: var(--tx-4);
  font-family: var(--mono);
  font-size: 9px;
  letter-spacing: 0.04em;
  line-height: 1.7;
}

.detail-image {
  display: block;
  width: 100%;
  max-height: 240px;
  margin-bottom: 16px;
  border: 1px solid var(--line);
  border-radius: var(--r-m);
  background: var(--bg-input);
}

.description-block {
  padding: 14px 16px;
  color: var(--tx-2);
  font-size: 12px;
  line-height: 1.9;
}

.description-block p {
  margin: 0 0 8px;
  white-space: pre-wrap;
}

.description-block p:last-child {
  margin-bottom: 0;
}

.empty-description {
  padding: 12px 14px;
  color: var(--tx-4);
  font-size: 11px;
}

.tag-row {
  display: flex;
  flex-wrap: wrap;
  gap: 5px;
  margin-top: 10px;
}

.tag {
  font-family: var(--mono);
}

.detail-section {
  margin-top: 20px;
  padding-top: 16px;
  border-top: 1px solid var(--line);
}

.section-title {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-bottom: 9px;
  color: var(--gold-2);
  font-family: var(--mono);
  font-size: 10px;
  font-weight: 600;
  letter-spacing: 0.1em;
  text-transform: uppercase;
}

.section-title span {
  color: var(--tx-4);
  font-size: 9px;
  font-weight: 400;
}

.character-list {
  display: grid;
  gap: 7px;
}

.character-card {
  display: flex;
  align-items: center;
  gap: 9px;
  padding: 8px 10px;
  border: 1px solid var(--line);
  border-radius: var(--r-s);
  background: rgba(0, 0, 0, 0.18);
}

.character-card :deep(.el-avatar) {
  border: 1px solid var(--line-2);
  color: var(--tx-1);
  background: linear-gradient(135deg, var(--nebula), var(--cyan));
}

.character-card b,
.character-card span {
  display: block;
}

.character-card b {
  color: var(--tx-1);
  font-size: 12px;
}

.character-card span {
  margin-top: 2px;
  color: var(--tx-4);
  font-size: 10px;
}

.link-list {
  display: grid;
  gap: 6px;
}

.link-item {
  display: flex;
  align-items: center;
  gap: 9px;
  width: 100%;
  padding: 8px 10px;
  border: 1px solid var(--line);
  border-radius: var(--r-s);
  color: var(--tx-2);
  background: rgba(0, 0, 0, 0.18);
  text-align: left;
  cursor: pointer;
  transition: border-color 0.18s var(--ease), background 0.18s var(--ease), color 0.18s var(--ease);
}

.link-item:hover {
  border-color: var(--gold-line);
  color: var(--gold-2);
  background: var(--gold-soft);
}

.link-icon {
  display: grid;
  place-items: center;
  flex: none;
  width: 24px;
  height: 24px;
  border-radius: 6px;
  color: var(--gold-2);
  background: var(--gold-soft);
  font-size: 12px;
}

.link-text {
  flex: 1;
  min-width: 0;
}

.link-text b,
.link-text small {
  display: block;
}

.link-text b {
  color: inherit;
  font-size: 11px;
}

.link-text small {
  margin-top: 1px;
  color: var(--tx-4);
  font-size: 10px;
}

.link-arrow {
  color: var(--gold-3);
  font-size: 12px;
}

.related-list {
  display: grid;
  gap: 5px;
}

.related-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 7px 9px;
  border: 1px solid var(--line);
  border-radius: var(--r-s);
  color: var(--tx-2);
  background: rgba(0, 0, 0, 0.18);
  text-align: left;
  cursor: pointer;
  transition: border-color 0.18s var(--ease), color 0.18s var(--ease);
}

.related-item:hover {
  border-color: var(--gold-line);
  color: var(--gold-2);
}

.related-item span {
  flex: none;
  color: var(--tx-4);
  font-family: var(--mono);
  font-size: 9px;
  font-variant-numeric: tabular-nums;
}

.related-item b {
  overflow: hidden;
  color: inherit;
  font-size: 11px;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.detail-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
  margin-top: 22px;
  padding-top: 12px;
  border-top: 1px solid var(--line);
}

.nav-actions {
  display: flex;
  gap: 4px;
}

.readonly-mark {
  color: var(--tx-4);
  font-family: var(--mono);
  font-size: 9px;
  letter-spacing: 0.06em;
}

.drawer-actions {
  position: sticky;
  bottom: 0;
  display: flex;
  justify-content: flex-end;
  gap: 8px;
  padding: 12px 22px;
  border-top: 1px solid var(--line);
  background: rgba(10, 8, 24, 0.92);
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(10px);
}

@media (max-width: 600px) {
  :global(.timeline-detail-drawer) {
    width: 100% !important;
  }

  .detail-head,
  .detail-body,
  .drawer-actions {
    padding-left: 16px;
    padding-right: 16px;
  }

  .detail-body h2 {
    font-size: 19px;
  }
}
</style>
