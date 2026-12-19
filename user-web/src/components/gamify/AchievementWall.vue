<template>
  <section class="panel gxp-wall-panel">
    <div class="gxp-wall-head">
      <h3>
        <span class="wall-ico">👑</span>
        成就徽章墙
      </h3>
      <span class="gxp-count">已解锁 {{ summary.unlocked }} / {{ summary.total }}</span>
    </div>

    <div class="gxp-wall">
      <div
        v-for="item in items"
        :key="item.key"
        class="gxp-medal-wrap"
        :class="{ locked: !item.unlocked }"
        :title="item.hint"
      >
        <div class="gxp-medal" :class="item.unlocked ? item.rarity : 'locked'">
          <div class="core">{{ item.unlocked ? item.icon : '🔒' }}</div>
        </div>
        <div class="gxp-medal-name">{{ item.unlocked ? item.name : '未解锁' }}</div>
        <span class="gxp-rarity" :class="item.unlocked ? item.rarity : 'common'">
          {{ item.unlocked ? RARITY_LABEL[item.rarity] : 'LOCKED' }}
        </span>
      </div>
    </div>

    <p v-if="summary.next" class="wall-next">
      下一个目标：<b>{{ summary.next.name }}</b> · {{ summary.next.hint }}
    </p>
  </section>
</template>

<script setup>
import { computed } from 'vue'
import { achievementSummary } from '@/utils/gamify'

const RARITY_LABEL = { legend: '传说', epic: '史诗', rare: '稀有', common: '普通' }

const props = defineProps({
  items: { type: Array, default: () => [] }
})

const summary = computed(() => achievementSummary(props.items))
</script>

<style scoped>
.gxp-wall-panel {
  margin-top: 18px;
  padding: 18px 20px 20px;
  border: 1px solid var(--oc-border);
  border-radius: var(--oc-radius);
  background: var(--oc-surface);
  box-shadow: var(--oc-shadow-xs);
}

.wall-ico {
  font-size: 15px;
}

.wall-next {
  margin: 18px 0 0;
  padding-top: 14px;
  border-top: 1px solid var(--oc-border);
  color: var(--oc-text-3);
  font-size: 11.5px;
}

.wall-next b {
  color: var(--oc-text-2);
  font-weight: 700;
}
</style>
