<template>
  <div
    class="character-node"
    :class="{
      'is-selected': selected,
      'is-dimmed': data.dimmed,
      'is-search-hit': data.searchHit,
      'is-compact': data.compact
    }"
    :style="{ '--node-color': color }"
    :title="character.name"
  >
    <Handle type="target" :position="Position.Left" class="node-handle node-handle-left" />

    <div class="node-avatar">
      <img v-if="character.avatarUrl" :src="character.avatarUrl" :alt="character.name" />
      <span v-else>{{ initials }}</span>
    </div>

    <div class="node-copy">
      <div class="node-name">{{ character.name }}</div>
      <div v-if="!data.compact" class="node-identity">{{ character.identity || '身份未设定' }}</div>
    </div>

    <div v-if="!data.compact" class="node-meta">
      <span class="node-degree">{{ data.degree || 0 }}</span>
    </div>

    <div v-if="data.compact" class="node-mini-dot" />
    <Handle type="source" :position="Position.Right" class="node-handle node-handle-right" />
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { Handle, Position } from '@vue-flow/core'

const props = defineProps({
  selected: { type: Boolean, default: false },
  data: { type: Object, default: () => ({}) }
})

const character = computed(() => props.data.character || {})
const color = computed(() => character.value.themeColor || '#9b86c8')
const initials = computed(() => (character.value.name || '?').slice(0, 1))
</script>

<style scoped>
.character-node {
  position: relative;
  display: flex;
  align-items: center;
  gap: 10px;
  width: 188px;
  min-height: 62px;
  padding: 9px 11px;
  border-radius: 13px;
  background: rgba(255, 255, 255, 0.96);
  border: 1px solid color-mix(in srgb, var(--node-color) 30%, #e2e8f0);
  box-shadow: 0 8px 22px rgba(15, 23, 42, 0.08);
  transition: opacity 0.2s ease, box-shadow 0.2s ease, transform 0.2s ease, border-color 0.2s ease;
}

.character-node::before {
  content: '';
  position: absolute;
  left: 0;
  top: 10px;
  bottom: 10px;
  width: 3px;
  border-radius: 0 3px 3px 0;
  background: var(--node-color);
}

.character-node:hover,
.character-node.is-selected {
  border-color: color-mix(in srgb, var(--node-color) 65%, #fff);
  box-shadow:
    0 0 0 2px color-mix(in srgb, var(--node-color) 18%, transparent),
    0 12px 28px rgba(120, 100, 150, 0.16);
  transform: translateY(-1px);
}

.character-node.is-dimmed {
  opacity: 0.18;
  filter: saturate(0.45);
}

.character-node.is-search-hit {
  border-color: #f59e0b;
  box-shadow:
    0 0 0 3px rgba(245, 158, 11, 0.18),
    0 12px 26px rgba(15, 23, 42, 0.1);
}

.node-avatar {
  display: grid;
  place-items: center;
  width: 36px;
  height: 36px;
  flex: 0 0 36px;
  border-radius: 11px;
  overflow: hidden;
  color: #fff;
  background: var(--node-color);
  font-size: 14px;
  font-weight: 800;
}

.node-avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.node-copy {
  min-width: 0;
  flex: 1;
}

.node-name {
  overflow: hidden;
  color: #4a3b5e;
  font-size: 13px;
  font-weight: 750;
  line-height: 1.3;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.node-identity {
  overflow: hidden;
  margin-top: 3px;
  color: #a99cb8;
  font-size: 10px;
  line-height: 1.3;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.node-meta {
  display: flex;
  align-items: flex-start;
}

.node-degree {
  display: inline-grid;
  place-items: center;
  min-width: 20px;
  height: 20px;
  padding: 0 5px;
  border-radius: 999px;
  color: var(--node-color);
  background: color-mix(in srgb, var(--node-color) 10%, #fff);
  font-size: 10px;
  font-weight: 800;
}

.node-mini-dot {
  width: 7px;
  height: 7px;
  border-radius: 50%;
  background: var(--node-color);
}

.is-compact {
  width: 52px;
  min-height: 38px;
  padding: 6px;
  gap: 6px;
  border-radius: 10px;
}

.is-compact .node-avatar {
  width: 26px;
  height: 26px;
  flex-basis: 26px;
  border-radius: 8px;
  font-size: 11px;
}

.is-compact .node-copy {
  flex: 0;
}

.is-compact .node-name {
  max-width: 38px;
  font-size: 10px;
}

.node-handle {
  width: 10px !important;
  height: 10px !important;
  border: 2px solid #fff !important;
  background: var(--node-color) !important;
  opacity: 0.7;
  transition: opacity 0.15s ease, transform 0.15s ease;
}

.character-node:hover .node-handle,
.character-node.is-selected .node-handle {
  opacity: 1;
  transform: scale(1.15);
}

.node-handle-left {
  left: -5px !important;
}

.node-handle-right {
  right: -5px !important;
}
</style>
