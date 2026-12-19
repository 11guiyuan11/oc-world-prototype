<template>
  <div class="gxp-achv-strip">
    <div class="gxa-title"><span class="em">👑</span>本世界成就</div>
    <div class="gxa-sep" />
    <div class="gxa-item">
      <span class="em">🏅</span>
      已解锁 {{ summary.unlocked }} / {{ summary.total }}
    </div>
    <div v-if="summary.legend || summary.epic" class="gxa-item">
      <span class="em">✨</span>
      {{ summary.legend }} 传说 · {{ summary.epic }} 史诗
    </div>
    <div v-if="summary.next" class="gxa-item gxa-next">
      <span class="em">🎯</span>
      下一个：{{ summary.next.name }}
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { achievementSummary } from '@/utils/gamify'

const props = defineProps({
  items: { type: Array, default: () => [] }
})

const summary = computed(() => achievementSummary(props.items))
</script>

<style scoped>
.gxa-next {
  color: var(--oc-text-3);
}
</style>
