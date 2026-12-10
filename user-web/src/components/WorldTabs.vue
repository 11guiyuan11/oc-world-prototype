<template>
  <div class="world-crumb">
    <button class="back" @click="$router.push('/worlds')">
      <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
        <path d="M14 6l-6 6 6 6" />
      </svg>
      我的世界观
    </button>
    <span class="sep">/</span>
    <span class="name">{{ worldName || '世界观' }}</span>
    <template v-if="sectionLabel">
      <span class="sep">/</span>
      <span class="cur">{{ sectionLabel }}</span>
    </template>
  </div>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  worldId: { type: [Number, String], required: true },
  worldName: { type: String, default: '' },
  active: { type: String, default: 'overview' }
})

const SECTION_LABELS = {
  overview: '概览与角色',
  relations: '关系图',
  timeline: '时间轴',
  codex: '图鉴地图',
  share: '展示卡',
  ai: 'AI 检查'
}

const sectionLabel = computed(() => SECTION_LABELS[props.active] || '')
</script>

<style scoped>
.world-crumb {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 14px;
  font-size: 12.5px;
  color: var(--oc-text-2);
}

.back {
  display: inline-flex;
  align-items: center;
  flex: none;
  gap: 3px;
  white-space: nowrap;
  padding: 3px 10px 3px 6px;
  border: 1px solid var(--oc-border);
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.72);
  color: var(--oc-text-2);
  font-family: inherit;
  font-size: 12px;
  font-weight: 600;
  cursor: pointer;
  transition: color 0.18s ease, border-color 0.18s ease, background-color 0.18s ease;
}

.back svg {
  width: 14px;
  height: 14px;
}

.back:hover {
  color: var(--el-color-primary);
  border-color: color-mix(in srgb, var(--el-color-primary) 34%, transparent);
  background: #fff;
}

.sep {
  color: var(--oc-text-3);
}

.name {
  font-weight: 700;
  color: var(--oc-text);
}

.cur {
  font-weight: 700;
  color: var(--el-color-primary);
}

@media (max-width: 720px) {
  .world-crumb {
    font-size: 12px;
  }
}
</style>
