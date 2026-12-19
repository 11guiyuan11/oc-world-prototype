<template>
  <div class="gxp-level">
    <div class="gxp-ring" :style="{ '--gxp-percent': percent }">
      <span>{{ level }}</span>
    </div>
    <div class="gxp-lv-txt">
      <b>Lv.{{ level }} {{ title }}</b>
      <small>距离下一级还差 {{ Math.max(0, need - current) }} XP</small>
    </div>
    <div class="gxp-xp">
      <div class="xp-track"><i :style="{ width: percent + '%' }" /></div>
      <small>{{ percent }}%</small>
    </div>
  </div>
</template>

<script setup>
defineProps({
  level: { type: Number, default: 1 },
  title: { type: String, default: '见习造物者' },
  current: { type: Number, default: 0 },
  need: { type: Number, default: 200 },
  percent: { type: Number, default: 0 }
})
</script>
