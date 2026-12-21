<template>
  <div
    class="character-node"
    :class="{
      'is-selected': selected,
      'is-dimmed': data.dimmed,
      'is-search-hit': data.searchHit,
      'is-compact': data.compact,
      'is-center': data.isCenter
    }"
    :style="{ '--node-color': color }"
    :title="nodeTitle"
  >
    <Handle type="target" :position="Position.Left" class="node-handle node-handle-left" />

    <div class="node-orb">
      <img v-if="character.avatarUrl" :src="character.avatarUrl" :alt="character.name" />
      <span v-else class="node-dot" />
      <svg
        v-if="data.isCenter"
        class="node-star"
        viewBox="0 0 24 24"
        fill="currentColor"
        aria-hidden="true"
      >
        <path d="M12 2l1.8 5.2L19 9l-5.2 1.8L12 16l-1.8-5.2L5 9l5.2-1.8L12 2z" />
      </svg>
    </div>

    <div class="node-copy">
      <div class="node-name-row">
        <span class="node-name">{{ character.name }}</span>
        <span v-if="!data.compact" class="node-degree">{{ data.degree || 0 }}</span>
      </div>
      <div v-if="!data.compact && character.identity" class="node-identity">
        {{ character.identity }}
      </div>
    </div>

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
const color = computed(() =>
  props.data.isCenter ? 'var(--gold-2)' : character.value.themeColor || 'var(--gold)'
)
const nodeTitle = computed(() =>
  [character.value.name, character.value.identity].filter(Boolean).join(' · ')
)
</script>

<style scoped>
.character-node {
  --node-color: var(--gold);
  position: relative;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6px;
  width: 120px;
  padding: 6px 4px 2px;
  background: transparent;
  border: 0;
  cursor: pointer;
  transition: opacity 0.2s var(--ease), transform 0.2s var(--ease);
}

.character-node:hover {
  transform: translateY(-1px);
}

.character-node.is-dimmed {
  opacity: 0.16;
  filter: saturate(0.4);
}

.node-orb {
  position: relative;
  display: grid;
  place-items: center;
  width: 48px;
  height: 48px;
}

.node-orb::before {
  content: '';
  position: absolute;
  inset: -8px;
  border-radius: 50%;
  background: radial-gradient(circle, color-mix(in srgb, var(--node-color) 24%, transparent), transparent 68%);
  pointer-events: none;
}

.node-orb img {
  position: relative;
  width: 46px;
  height: 46px;
  border: 1.5px solid color-mix(in srgb, var(--node-color) 70%, transparent);
  border-radius: 50%;
  box-shadow: 0 0 14px color-mix(in srgb, var(--node-color) 42%, transparent);
  object-fit: cover;
}

.node-dot {
  position: relative;
  width: 18px;
  height: 18px;
  border-radius: 50%;
  background: var(--node-color);
  box-shadow:
    0 0 0 5px color-mix(in srgb, var(--node-color) 14%, transparent),
    0 0 16px color-mix(in srgb, var(--node-color) 55%, transparent);
}

.is-center .node-orb {
  width: 60px;
  height: 60px;
}

.is-center .node-orb::before {
  inset: -6px;
  background: radial-gradient(circle, rgba(217, 183, 120, 0.28), transparent 68%);
}

.is-center .node-dot {
  width: 23px;
  height: 23px;
  background: var(--gold-2);
  box-shadow:
    0 0 0 7px rgba(217, 183, 120, 0.14),
    0 0 22px var(--gold);
}

.is-center .node-orb img {
  width: 56px;
  height: 56px;
  border-color: var(--gold-2);
  box-shadow: 0 0 18px rgba(217, 183, 120, 0.55);
}

.node-star {
  position: absolute;
  top: -17px;
  left: 50%;
  width: 20px;
  height: 20px;
  color: var(--gold-2);
  filter: drop-shadow(0 0 6px rgba(217, 183, 120, 0.8));
  transform: translateX(-50%);
  pointer-events: none;
  animation: node-twinkle 3s ease-in-out infinite;
}

@keyframes node-twinkle {
  0%,
  100% {
    opacity: 0.75;
  }
  50% {
    opacity: 1;
  }
}

.node-copy {
  min-width: 0;
  max-width: 100%;
  text-align: center;
}

.node-name-row {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 4px;
  min-width: 0;
}

.node-name {
  overflow: hidden;
  max-width: 100%;
  color: var(--tx-2);
  font-family: var(--serif);
  font-size: 13px;
  font-weight: 600;
  line-height: 1.3;
  text-overflow: ellipsis;
  white-space: nowrap;
  transition: color 0.18s var(--ease);
}

.is-center .node-name {
  color: var(--tx-1);
  font-size: 14.5px;
}

.character-node:hover .node-name,
.character-node.is-selected .node-name {
  color: var(--gold-2);
}

.is-search-hit .node-name,
.is-search-hit .node-dot {
  color: var(--gold-2);
  background: var(--gold-2);
}

.node-degree {
  flex: none;
  padding: 0 4px;
  border: 1px solid var(--line);
  border-radius: 999px;
  color: var(--tx-4);
  font-family: var(--mono);
  font-size: 8.5px;
  line-height: 1.5;
}

.node-identity {
  overflow: hidden;
  margin-top: 2px;
  color: var(--tx-4);
  font-size: 9.5px;
  line-height: 1.3;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.character-node.is-selected .node-orb::before {
  box-shadow: 0 0 0 1px var(--gold-line);
}

.character-node.is-search-hit .node-orb::before {
  box-shadow: 0 0 0 2px var(--gold-line), 0 0 20px rgba(240, 217, 160, 0.4);
}

.is-compact {
  width: 84px;
  gap: 4px;
  padding: 4px 2px 0;
}

.is-compact .node-orb {
  width: 32px;
  height: 32px;
}

.is-compact .node-dot {
  width: 12px;
  height: 12px;
}

.is-compact .node-orb img {
  width: 30px;
  height: 30px;
}

.is-compact .node-name {
  max-width: 80px;
  font-size: 10px;
}

.node-handle {
  top: 30px !important;
  width: 8px !important;
  height: 8px !important;
  border: 1.5px solid var(--bg-deep) !important;
  background: var(--node-color) !important;
  opacity: 0.6;
  transition: opacity 0.15s var(--ease);
}

.character-node:hover .node-handle,
.character-node.is-selected .node-handle {
  opacity: 1;
}

.is-center .node-handle {
  top: 36px !important;
}

.is-compact .node-handle {
  top: 20px !important;
}

.node-handle-left {
  left: -4px !important;
}

.node-handle-right {
  right: -4px !important;
}
</style>
