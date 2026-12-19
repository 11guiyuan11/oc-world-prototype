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
          <span class="type-chip" :style="{ color: typeMeta.color, background: `${typeMeta.color}12` }">
            {{ typeMeta.icon }} {{ typeMeta.label }}
          </span>
          <span v-if="event.importance" class="importance-chip">{{ importanceText(event.importance) }}</span>
          <span v-if="era" class="era-chip" :style="{ color: era.color || '#9b86c8', background: `${era.color || '#9b86c8'}12` }">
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

        <div v-if="event.description" class="description-block">
          <p v-for="(paragraph, index) in paragraphs" :key="index">{{ paragraph }}</p>
        </div>
        <p v-else class="empty-description">这个事件还没有正文描述。</p>

        <div v-if="event.tags?.length" class="tag-row">
          <span v-for="tag in event.tags" :key="tag" class="tag">#{{ tag }}</span>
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
        <el-button @click="$emit('delete', event)">删除</el-button>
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

const typeMeta = computed(() => eventTypeMeta(props.event?.eventType))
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

.detail-date {
  display: flex;
  align-items: baseline;
  gap: 7px;
}

.detail-date b {
  color: #4a3b5e;
  font-size: 26px;
  font-variant-numeric: tabular-nums;
  font-weight: 850;
  letter-spacing: -0.03em;
}

.detail-date span {
  color: #a99cb8;
  font-size: 11px;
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
  padding: 3px 8px;
  border-radius: 999px;
  font-size: 10px;
  font-weight: 700;
}

.importance-chip {
  color: #9b86c8;
  background: #f6f1fa;
}

.era-chip {
  font-weight: 650;
}

.detail-body h2 {
  margin: 0 0 6px;
  color: #4a3b5e;
  font-size: 22px;
  font-weight: 850;
  line-height: 1.35;
}

.detail-meta-line {
  margin: 0 0 16px;
  color: #a99cb8;
  font-size: 10px;
  line-height: 1.6;
}

.detail-image {
  display: block;
  width: 100%;
  max-height: 240px;
  margin-bottom: 16px;
  border-radius: 11px;
}

.description-block {
  color: #77688c;
  font-size: 13px;
  line-height: 1.9;
}

.description-block p {
  margin: 0 0 8px;
  white-space: pre-wrap;
}

.empty-description {
  color: #a99cb8;
  font-size: 12px;
}

.tag-row {
  display: flex;
  flex-wrap: wrap;
  gap: 5px;
  margin-top: 10px;
}

.tag {
  padding: 2px 6px;
  border-radius: 4px;
  color: #77688c;
  background: #f6f1fa;
  font-size: 10px;
}

.detail-section {
  margin-top: 20px;
  padding-top: 16px;
  border-top: 1px solid rgba(150, 126, 178, 0.12);
}

.section-title {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-bottom: 9px;
  color: #5b4b70;
  font-size: 11px;
  font-weight: 750;
}

.section-title span {
  color: #a99cb8;
  font-size: 10px;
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
  padding: 7px;
  border: 1px solid rgba(150, 126, 178, 0.12);
  border-radius: 9px;
}

.character-card :deep(.el-avatar) {
  color: #8b76b8;
  background: #ede9fe;
}

.character-card b,
.character-card span {
  display: block;
}

.character-card b {
  color: #5b4b70;
  font-size: 12px;
}

.character-card span {
  margin-top: 2px;
  color: #a99cb8;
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
  padding: 8px 9px;
  border: 1px solid rgba(150, 126, 178, 0.12);
  border-radius: 8px;
  color: #77688c;
  background: #fff;
  text-align: left;
  cursor: pointer;
}

.link-item:hover {
  border-color: #dcd3ec;
  background: #f6f1fa;
}

.link-icon {
  display: grid;
  place-items: center;
  width: 24px;
  height: 24px;
  border-radius: 6px;
  color: #9b86c8;
  background: #f6f1fa;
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
  font-size: 11px;
}

.link-text small {
  margin-top: 1px;
  color: #a99cb8;
  font-size: 10px;
}

.link-arrow {
  color: #cdc0e2;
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
  padding: 6px 8px;
  border: 1px solid rgba(150, 126, 178, 0.12);
  border-radius: 7px;
  color: #77688c;
  background: #fff;
  text-align: left;
  cursor: pointer;
}

.related-item:hover {
  border-color: #dcd3ec;
}

.related-item span {
  color: #a99cb8;
  font-size: 10px;
  font-variant-numeric: tabular-nums;
}

.related-item b {
  overflow: hidden;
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
  border-top: 1px solid rgba(150, 126, 178, 0.12);
}

.nav-actions {
  display: flex;
  gap: 4px;
}

.readonly-mark {
  color: #a99cb8;
  font-size: 10px;
  letter-spacing: 0.04em;
}

.drawer-actions {
  position: sticky;
  bottom: 0;
  display: flex;
  justify-content: flex-end;
  gap: 8px;
  padding: 12px 22px;
  border-top: 1px solid rgba(150, 126, 178, 0.12);
  background: rgba(255, 255, 255, 0.96);
  backdrop-filter: blur(8px);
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
