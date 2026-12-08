<template>
  <div class="world-tabs">
    <div class="head">
      <button class="back" @click="$router.push('/worlds')">
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
          <path d="M14 6l-6 6 6 6" />
        </svg>
        我的世界观
      </button>
      <span class="sep">/</span>
      <span class="name">{{ worldName || '世界观' }}</span>
    </div>

    <nav class="tabbar">
      <button
        v-for="tab in tabs"
        :key="tab.name"
        class="tab"
        :class="{ active: tab.name === active }"
        @click="go(tab.name)"
      >
        <span class="tab-icon" v-html="tab.icon" />
        <span>{{ tab.label }}</span>
      </button>
    </nav>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'

const props = defineProps({
  worldId: { type: [Number, String], required: true },
  worldName: { type: String, default: '' },
  active: { type: String, default: 'overview' }
})

const router = useRouter()

const icon = (paths) =>
  `<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round">${paths}</svg>`

const tabs = [
  {
    name: 'overview',
    label: '概览与角色',
    icon: icon('<circle cx="9" cy="8.5" r="3.2"/><path d="M3.5 19.5c0-3 2.5-5 5.5-5s5.5 2 5.5 5"/><path d="M16 6.2a3 3 0 0 1 0 5.8"/><path d="M17.5 14.9c2 .7 3 2.2 3 4.6"/>')
  },
  {
    name: 'relations',
    label: '关系图',
    icon: icon('<circle cx="6" cy="6.5" r="2.4"/><circle cx="18" cy="6.5" r="2.4"/><circle cx="12" cy="17.5" r="2.4"/><path d="M7.7 8.3 10.6 15.4"/><path d="M16.3 8.3 13.4 15.4"/><path d="M8.4 6.5h7.2"/>')
  },
  {
    name: 'timeline',
    label: '时间轴',
    icon: icon('<circle cx="12" cy="12" r="8.5"/><path d="M12 7v5.2l3.4 2"/>')
  },
  {
    name: 'codex',
    label: '图鉴地图',
    icon: icon('<path d="M4 5.5A1.5 1.5 0 0 1 5.5 4H10a2 2 0 0 1 2 2 2 2 0 0 1 2-2h4.5A1.5 1.5 0 0 1 20 5.5v13a1.5 1.5 0 0 1-1.5 1.5H14a2 2 0 0 0-2 2 2 2 0 0 0-2-2H5.5A1.5 1.5 0 0 1 4 18.5Z"/><path d="M12 6v14"/>')
  },
  {
    name: 'share',
    label: '展示卡',
    icon: icon('<rect x="3.5" y="5" width="17" height="14" rx="2.5"/><circle cx="9" cy="10" r="1.8"/><path d="M4.5 17.5 10 12l3.5 3.5L16 13l3.5 4"/>')
  },
  {
    name: 'ai',
    label: 'AI 检查',
    icon: icon('<path d="M12 3.5 14.3 9l5.9.4-4.6 3.9 1.5 5.8L12 15.8 7 19.1l1.5-5.8L3.9 9.4 9.8 9Z"/>')
  }
]

function go(name) {
  if (name === 'overview') {
    router.push(`/worlds/${props.worldId}`)
  } else {
    const path = name === 'share' ? 'share-card' : name
    router.push(`/worlds/${props.worldId}/${path}`)
  }
}
</script>

<style scoped>
.world-tabs {
  margin-bottom: 20px;
}

.head {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 12px;
  font-size: 13px;
}

.back {
  display: inline-flex;
  align-items: center;
  gap: 3px;
  padding: 4px 10px 4px 6px;
  border: 1px solid var(--oc-border);
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.72);
  color: var(--oc-text-2);
  font-size: 12.5px;
  font-weight: 600;
  cursor: pointer;
  transition: background-color 0.18s ease, color 0.18s ease, border-color 0.18s ease;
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

.tabbar {
  display: inline-flex;
  gap: 3px;
  padding: 4px;
  border-radius: 14px;
  background: rgba(226, 232, 240, 0.62);
  border: 1px solid var(--oc-border);
  max-width: 100%;
  overflow-x: auto;
  scrollbar-width: none;
}

.tabbar::-webkit-scrollbar {
  display: none;
}

.tab {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 8px 14px;
  border: 0;
  border-radius: 11px;
  background: transparent;
  color: var(--oc-text-2);
  font-size: 13px;
  font-weight: 600;
  white-space: nowrap;
  cursor: pointer;
  transition: background-color 0.2s ease, color 0.2s ease, box-shadow 0.2s ease;
}

.tab:hover {
  color: var(--el-color-primary);
}

.tab.active {
  background: #fff;
  color: var(--el-color-primary);
  box-shadow: 0 2px 8px rgba(15, 23, 42, 0.08);
}

.tab-icon {
  width: 15px;
  height: 15px;
  display: inline-flex;
  flex: 0 0 auto;
  opacity: 0.85;
}

.tab-icon :deep(svg) {
  width: 100%;
  height: 100%;
}

.tab.active .tab-icon {
  opacity: 1;
}

@media (max-width: 720px) {
  .tab {
    padding: 7px 11px;
    font-size: 12.5px;
  }
}
</style>
