<template>
  <div class="world-tabs">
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

    <nav class="section-tabs" aria-label="世界分区">
      <a
        v-for="tab in tabs"
        :key="tab.key"
        class="navitem"
        :class="{ on: tab.key === active }"
        @click="$router.push(tab.path)"
      >
        <span class="nav-ico" v-html="tab.icon" />
        <span class="nav-text">{{ tab.label }}</span>
      </a>
    </nav>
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
  overview: '角色牌库',
  relations: '关系星图',
  timeline: '命运编年史',
  codex: '图鉴地图',
  share: '塔罗展示卡',
  ai: 'AI 占卜'
}

const SECTION_ICONS = {
  overview: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round"><circle cx="9" cy="8.5" r="3.2"/><path d="M3.5 19.5c0-3 2.5-5 5.5-5s5.5 2 5.5 5"/><path d="M16 6.2a3 3 0 0 1 0 5.8"/><path d="M17.5 14.9c2 .7 3 2.2 3 4.6"/></svg>',
  relations: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round"><circle cx="6" cy="6.5" r="2.4"/><circle cx="18" cy="6.5" r="2.4"/><circle cx="12" cy="17.5" r="2.4"/><path d="M7.7 8.3 10.6 15.4"/><path d="M16.3 8.3 13.4 15.4"/><path d="M8.4 6.5h7.2"/></svg>',
  timeline: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round"><circle cx="12" cy="12" r="8.5"/><path d="M12 7v5.2l3.4 2"/></svg>',
  codex: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round"><path d="M4 5.5A1.5 1.5 0 0 1 5.5 4H10a2 2 0 0 1 2 2 2 2 0 0 1 2-2h4.5A1.5 1.5 0 0 1 20 5.5v13a1.5 1.5 0 0 1-1.5 1.5H14a2 2 0 0 0-2 2 2 2 0 0 0-2-2H5.5A1.5 1.5 0 0 1 4 18.5Z"/><path d="M12 6v14"/></svg>',
  share: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round"><rect x="3.5" y="5" width="17" height="14" rx="2.5"/><circle cx="9" cy="10" r="1.8"/><path d="M4.5 17.5 10 12l3.5 3.5L16 13l3.5 4"/></svg>',
  ai: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round"><path d="M12 3.5 14.3 9l5.9.4-4.6 3.9 1.5 5.8L12 15.8 7 19.1l1.5-5.8L3.9 9.4 9.8 9Z"/></svg>'
}

const ORDER = ['overview', 'relations', 'timeline', 'codex', 'share', 'ai']

const sectionLabel = computed(() => SECTION_LABELS[props.active] || '')

const tabs = computed(() => {
  const id = props.worldId
  const paths = {
    overview: `/worlds/${id}`,
    relations: `/worlds/${id}/relations`,
    timeline: `/worlds/${id}/timeline`,
    codex: `/worlds/${id}/codex`,
    share: `/worlds/${id}/share-card`,
    ai: `/worlds/${id}/ai`
  }
  return ORDER.map((key) => ({
    key,
    label: SECTION_LABELS[key],
    path: paths[key],
    icon: SECTION_ICONS[key]
  }))
})
</script>

<style scoped>
.world-tabs {
  margin-bottom: 16px;
}

.world-crumb {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 8px;
  margin-bottom: 12px;
  color: var(--tx-3);
  font-size: 12px;
}

.back {
  display: inline-flex;
  align-items: center;
  flex: none;
  gap: 4px;
  white-space: nowrap;
  padding: 5px 12px 5px 8px;
  border: 1px solid var(--line-2);
  border-radius: 999px;
  background: var(--bg-glass);
  color: var(--tx-2);
  font-family: inherit;
  font-size: 11.5px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.2s var(--ease);
}

.back svg {
  width: 14px;
  height: 14px;
}

.back:hover {
  color: var(--gold-2);
  border-color: var(--gold-line);
  background: var(--gold-soft);
}

.sep {
  color: var(--tx-4);
}

.name {
  color: var(--tx-1);
  font-family: var(--serif);
  font-weight: 600;
}

.cur {
  color: var(--gold-2);
  font-weight: 600;
}

.section-tabs {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 4px;
  padding: 6px;
  border: 1px solid var(--line);
  border-radius: var(--r-m);
  background: var(--bg-panel);
  backdrop-filter: blur(12px);
  -webkit-backdrop-filter: blur(12px);
}

.navitem {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 12px;
  border-radius: 10px;
  color: var(--tx-2);
  font-size: 12px;
  font-weight: 600;
  white-space: nowrap;
  cursor: pointer;
  transition: all 0.2s var(--ease);
}

.navitem:hover {
  background: rgba(124, 92, 246, 0.1);
  color: var(--tx-1);
}

.navitem.on {
  background: linear-gradient(90deg, var(--gold-soft), transparent);
  color: var(--gold-2);
  box-shadow: inset 2px 0 0 var(--gold);
}

.nav-ico {
  display: inline-flex;
  flex: none;
  width: 15px;
  height: 15px;
}

.nav-ico :deep(svg) {
  display: block;
  width: 100%;
  height: 100%;
}

.nav-text {
  flex: 1;
  min-width: 0;
}

@media (max-width: 720px) {
  .section-tabs {
    flex-wrap: nowrap;
    overflow-x: auto;
    scrollbar-width: none;
  }

  .section-tabs::-webkit-scrollbar {
    display: none;
  }
}
</style>
