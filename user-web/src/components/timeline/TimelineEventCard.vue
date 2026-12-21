<template>
  <article
    class="event-card oc-tevent"
    :class="[`density-${density}`, `importance-${event.importance || 0}`]"
    tabindex="0"
    @click="$emit('open', event)"
    @keydown.enter="$emit('open', event)"
  >
    <span class="yr">{{ yearLabel }}</span>

    <div class="card-content">
      <div class="card-head">
        <div class="th title-line">
          <span class="type-chip oc-chip" :class="typeTone">{{ typeMeta.icon }} {{ typeMeta.label }}</span>
          <h3>{{ event.title }}</h3>
          <span
            v-if="event.importance"
            class="importance-chip"
            :class="event.importance === 2 ? 'oc-chip gold' : 'oc-tag'"
          >
            {{ importanceText(event.importance) }}
          </span>
        </div>
        <el-dropdown v-if="!readonly" trigger="click" @command="onCommand" @click.stop>
          <el-button class="more-button" text circle @click.stop>⋯</el-button>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="open">查看详情</el-dropdown-item>
              <el-dropdown-item command="edit">编辑事件</el-dropdown-item>
              <el-dropdown-item command="up" :disabled="!canMoveUp">上移</el-dropdown-item>
              <el-dropdown-item command="down" :disabled="!canMoveDown">下移</el-dropdown-item>
              <el-dropdown-item command="delete" divided>删除事件</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>

      <p v-if="event.description && density !== 'compact'" class="description">{{ event.description }}</p>

      <div class="card-meta">
        <span class="date-meta">{{ event.displayDate || '时间未记' }}</span>
        <span v-if="era" class="era-chip">
          <i :style="{ background: era.color || '#d9b778' }" />
          ◷ {{ era.name }}
        </span>
        <span v-for="character in visibleCharacters" :key="character.id" class="character-chip">
          <el-avatar :size="20" :src="character.avatarUrl || undefined">
            {{ character.name?.slice(0, 1) }}
          </el-avatar>
          <span>{{ character.name }}</span>
        </span>
        <span v-if="hiddenCharacterCount > 0" class="more-characters">+{{ hiddenCharacterCount }}</span>
        <span v-for="tag in visibleTags" :key="tag" class="tag">#{{ tag }}</span>
        <span v-if="event.locationMarkerId || markerName" class="meta-link">⌖ {{ markerName }}</span>
        <span v-if="event.imageUrl" class="meta-link">▧ 有图</span>
      </div>
    </div>

    <div v-if="event.imageUrl" class="event-thumb" @click.stop="$emit('open', event)">
      <img :src="event.imageUrl" :alt="event.title" loading="lazy" />
    </div>
  </article>
</template>

<script setup>
import { computed } from 'vue'
import { eventTypeMeta, importanceText } from '@/utils/timeline'

const props = defineProps({
  event: { type: Object, required: true },
  characters: { type: Array, default: () => [] },
  era: { type: Object, default: null },
  markerName: { type: String, default: '' },
  density: { type: String, default: 'comfortable' },
  canMoveUp: { type: Boolean, default: false },
  canMoveDown: { type: Boolean, default: false },
  readonly: { type: Boolean, default: false },
  calendarName: { type: String, default: '' }
})

const emit = defineEmits(['open', 'edit', 'delete', 'move-up', 'move-down'])

// 原型命运编年史的类型 chip 配色：金 / 玫红 / 青 / 紫（默认）/ 琥珀 / 薄荷
const TYPE_TONES = {
  POLITICS: 'gold',
  WAR: 'rose',
  DISASTER: 'amber',
  CHARACTER: 'cyan',
  MYSTERY: '',
  DAILY: 'mint',
  OTHER: ''
}

const typeMeta = computed(() => eventTypeMeta(props.event.eventType))
const typeTone = computed(() => TYPE_TONES[props.event.eventType] || '')
const yearLabel = computed(() => {
  const year = props.event.calendarYear ?? ''
  return props.calendarName ? `${props.calendarName} ${year}` : String(year)
})
const eventCharacters = computed(() => {
  const ids = props.event.characterIds || []
  return ids.map((id) => props.characters.find((item) => item.id === id)).filter(Boolean)
})
const visibleCharacters = computed(() => eventCharacters.value.slice(0, 3))
const hiddenCharacterCount = computed(() => Math.max(0, eventCharacters.value.length - 3))
const visibleTags = computed(() => (props.event.tags || []).slice(0, 2))

function onCommand(command) {
  if (command === 'open') emit('open', props.event)
  else if (command === 'edit') emit('edit', props.event)
  else if (command === 'delete') emit('delete', props.event)
  else if (command === 'up') emit('move-up', props.event)
  else if (command === 'down') emit('move-down', props.event)
}
</script>

<style scoped>
.event-card {
  display: flex;
  align-items: flex-start;
  gap: 16px;
  cursor: pointer;
}

.event-card:hover {
  box-shadow: 0 10px 28px rgba(0, 0, 0, 0.35);
}

.event-card:focus-visible {
  outline: 2px solid var(--gold-line);
  outline-offset: 2px;
}

.event-card.importance-1 {
  border-left: 3px solid var(--gold-3);
}

.event-card.importance-2 {
  border-left: 3px solid var(--gold);
  background:
    linear-gradient(90deg, rgba(217, 183, 120, 0.08), transparent 46%),
    var(--bg-panel);
}

.card-content {
  flex: 1;
  min-width: 0;
}

.card-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 10px;
}

.title-line {
  flex-wrap: wrap;
  min-width: 0;
}

.title-line h3 {
  margin: 0;
  color: var(--tx-1);
  font-family: var(--serif);
  font-size: 15px;
  font-weight: 600;
  line-height: 1.45;
}

.type-chip,
.importance-chip,
.era-chip,
.character-chip,
.tag,
.meta-link,
.more-characters {
  display: inline-flex;
  align-items: center;
  white-space: nowrap;
}

.type-chip {
  flex: none;
}

.importance-chip {
  flex: none;
  padding: 2px 8px;
  font-size: 9.5px;
}

.more-button {
  flex: none;
  width: 26px;
  height: 26px;
  color: var(--tx-3);
}

.more-button:hover {
  color: var(--gold-2);
}

.description {
  display: -webkit-box;
  margin: 7px 0 9px;
  overflow: hidden;
  color: var(--tx-3);
  font-size: 11px;
  line-height: 1.75;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
}

.card-meta {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 6px;
  min-height: 22px;
}

.date-meta {
  color: var(--tx-4);
  font-family: var(--mono);
  font-size: 9px;
  letter-spacing: 0.04em;
}

.era-chip {
  gap: 4px;
  padding: 2px 7px;
  border: 1px solid var(--line);
  border-radius: 6px;
  color: var(--tx-2);
  background: rgba(0, 0, 0, 0.18);
  font-size: 10px;
  font-weight: 600;
}

.era-chip i {
  flex: none;
  width: 5px;
  height: 5px;
  border-radius: 50%;
}

.character-chip {
  gap: 4px;
  padding: 1px 7px 1px 2px;
  border: 1px solid var(--line);
  border-radius: 999px;
  color: var(--tx-2);
  background: rgba(0, 0, 0, 0.18);
  font-size: 10px;
}

.character-chip :deep(.el-avatar) {
  border: 1px solid var(--line-2);
  background: linear-gradient(135deg, var(--nebula), var(--cyan));
  color: var(--tx-1);
  font-size: 9px;
}

.tag {
  padding: 1px 5px;
  color: var(--tx-3);
  font-family: var(--mono);
  font-size: 9.5px;
}

.meta-link,
.more-characters {
  color: var(--tx-4);
  font-size: 10px;
}

.event-thumb {
  flex: none;
  align-self: center;
  width: 104px;
  height: 72px;
  overflow: hidden;
  border: 1px solid var(--line);
  border-radius: 9px;
  background: var(--bg-input);
}

.event-thumb img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.25s var(--ease);
}

.event-card:hover .event-thumb img {
  transform: scale(1.04);
}

.event-card.density-compact {
  gap: 12px;
  padding-top: 10px;
  padding-bottom: 10px;
}

.event-card.density-compact .title-line h3 {
  font-size: 14px;
}

.event-card.density-compact .description {
  display: none;
}

.event-card.density-compact .event-thumb {
  width: 72px;
  height: 50px;
}

.event-card.density-compact .card-meta {
  margin-top: 5px;
}

@media (max-width: 700px) {
  .event-card {
    flex-wrap: wrap;
    gap: 8px 10px;
    padding: 14px 16px;
  }

  .event-card::before {
    top: 20px;
    left: -30px;
  }

  .event-card .yr {
    position: static;
    display: block;
    width: 100%;
    margin-bottom: -2px;
    transform: none;
  }

  .card-content {
    flex: 1 1 100%;
  }

  .event-thumb {
    order: 3;
    width: 100%;
    height: 140px;
  }

  .event-card.density-compact .event-thumb {
    width: 100%;
    height: 100px;
  }

  .title-line h3 {
    font-size: 14px;
  }
}
</style>
