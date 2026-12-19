<template>
  <article
    class="event-card"
    :class="[`density-${density}`, `importance-${event.importance || 0}`]"
    tabindex="0"
    @click="$emit('open', event)"
    @keydown.enter="$emit('open', event)"
  >
    <div class="date-column">
      <span class="year">{{ event.calendarYear }}</span>
      <span class="date">{{ event.displayDate || '时间未记' }}</span>
      <span class="node" :style="{ background: typeMeta.color }" />
    </div>

    <div class="card-content">
      <div class="card-head">
        <div class="title-line">
          <h3>{{ event.title }}</h3>
          <span class="type-chip" :style="{ color: typeMeta.color, borderColor: `${typeMeta.color}55`, background: `${typeMeta.color}10` }">
            {{ typeMeta.icon }} {{ typeMeta.label }}
          </span>
          <span v-if="event.importance" class="importance-chip" :class="{ core: event.importance === 2 }">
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
        <span v-if="era" class="era-chip" :style="{ color: era.color || '#9b86c8', background: `${era.color || '#9b86c8'}10` }">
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
  readonly: { type: Boolean, default: false }
})

const emit = defineEmits(['open', 'edit', 'delete', 'move-up', 'move-down'])

const typeMeta = computed(() => eventTypeMeta(props.event.eventType))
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
  position: relative;
  display: grid;
  grid-template-columns: 90px minmax(0, 1fr) auto;
  gap: 14px;
  padding: 16px 16px 14px 0;
  border: 1px solid #e5e7eb;
  border-radius: 14px;
  background: #fff;
  cursor: pointer;
  transition:
    border-color 0.18s ease,
    box-shadow 0.18s ease,
    transform 0.18s ease;
}

.event-card:hover {
  border-color: #cdc0e2;
  box-shadow: 0 10px 28px rgba(120, 100, 150, 0.12);
  transform: translateY(-1px);
}

.event-card:focus-visible {
  outline: 2px solid #a996cf;
  outline-offset: 2px;
}

.event-card.importance-1 {
  border-left: 3px solid #cdc0e2;
}

.event-card.importance-2 {
  border-left: 3px solid #9b86c8;
  background: linear-gradient(90deg, rgba(124, 58, 237, 0.035), #fff 38%);
}

.date-column {
  position: relative;
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 3px;
  padding-right: 20px;
  text-align: right;
}

.date-column .year {
  color: #5b4b70;
  font-variant-numeric: tabular-nums;
  font-size: 20px;
  font-weight: 800;
  line-height: 1.1;
}

.date-column .date {
  max-width: 86px;
  color: #a99cb8;
  font-size: 10px;
  line-height: 1.4;
}

.date-column .node {
  position: absolute;
  right: 8px;
  top: 8px;
  width: 8px;
  height: 8px;
  border: 2px solid #fff;
  border-radius: 50%;
  box-shadow: 0 0 0 2px rgba(148, 163, 184, 0.2);
}

.card-content {
  min-width: 0;
}

.card-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 10px;
}

.title-line {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 7px;
  min-width: 0;
}

.title-line h3 {
  margin: 0;
  color: #4a3b5e;
  font-size: 16px;
  font-weight: 750;
  line-height: 1.4;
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
  gap: 2px;
  padding: 2px 6px;
  border: 1px solid;
  border-radius: 999px;
  font-size: 10px;
  font-weight: 650;
}

.importance-chip {
  padding: 2px 6px;
  border-radius: 999px;
  color: #9b86c8;
  background: #f6f1fa;
  font-size: 10px;
  font-weight: 700;
}

.importance-chip.core {
  color: #fff;
  background: #9b86c8;
}

.more-button {
  flex: none;
  width: 26px;
  height: 26px;
  color: #a99cb8;
}

.description {
  display: -webkit-box;
  margin: 7px 0 9px;
  overflow: hidden;
  color: #77688c;
  font-size: 12px;
  line-height: 1.7;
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

.era-chip {
  gap: 3px;
  padding: 2px 7px;
  border-radius: 5px;
  font-size: 10px;
  font-weight: 650;
}

.character-chip {
  gap: 4px;
  padding: 1px 6px 1px 2px;
  border: 1px solid rgba(150, 126, 178, 0.14);
  border-radius: 999px;
  color: #77688c;
  background: #f6f1fa;
  font-size: 10px;
}

.character-chip :deep(.el-avatar) {
  background: #ede9fe;
  color: #8b76b8;
  font-size: 9px;
}

.tag {
  padding: 1px 5px;
  color: #a99cb8;
  font-size: 10px;
}

.meta-link {
  color: #a99cb8;
  font-size: 10px;
}

.more-characters {
  color: #a99cb8;
  font-size: 10px;
}

.event-thumb {
  align-self: center;
  width: 104px;
  height: 72px;
  overflow: hidden;
  border-radius: 9px;
  background: rgba(150, 126, 178, 0.12);
}

.event-thumb img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.25s ease;
}

.event-card:hover .event-thumb img {
  transform: scale(1.04);
}

.event-card.density-compact {
  grid-template-columns: 76px minmax(0, 1fr) auto;
  padding-top: 10px;
  padding-bottom: 10px;
}

.event-card.density-compact .date-column .year {
  font-size: 16px;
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

@media (max-width: 760px) {
  .event-card {
    grid-template-columns: 66px minmax(0, 1fr);
    gap: 8px;
    padding-right: 12px;
  }

  .date-column {
    padding-right: 14px;
  }

  .date-column .year {
    font-size: 16px;
  }

  .date-column .node {
    right: 5px;
  }

  .event-thumb {
    grid-column: 2;
    width: 100%;
    height: 140px;
  }

  .title-line h3 {
    font-size: 15px;
  }
}
</style>
