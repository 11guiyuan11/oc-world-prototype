<template>
  <BaseEdge :id="id" :path="path" :marker-end="markerEnd" :style="edgeStyle" />
</template>

<script setup>
import { computed } from 'vue'
import { BaseEdge, getBezierPath } from '@vue-flow/core'

const props = defineProps({
  id: { type: String, required: true },
  sourceX: { type: Number, required: true },
  sourceY: { type: Number, required: true },
  targetX: { type: Number, required: true },
  targetY: { type: Number, required: true },
  sourcePosition: { type: String, default: 'right' },
  targetPosition: { type: String, default: 'left' },
  data: { type: Object, default: () => ({}) },
  markerEnd: { type: [String, Object], default: undefined },
  selected: { type: Boolean, default: false }
})

const color = computed(() => props.data.color || 'var(--gold)')

const geometry = computed(() => {
  if (props.data.isSelfLoop) {
    const x = props.sourceX
    const y = props.sourceY
    return {
      path: `M ${x} ${y} C ${x + 62} ${y - 78}, ${x + 116} ${y + 18}, ${x} ${y}`
    }
  }
  const parallel = Number(props.data.parallelIndex || 0)
  const curvature = 0.22 + parallel * 0.18
  return getBezierPath({
    sourceX: props.sourceX,
    sourceY: props.sourceY,
    sourcePosition: props.sourcePosition,
    targetX: props.targetX,
    targetY: props.targetY,
    targetPosition: props.targetPosition,
    curvature
  })
})

const path = computed(() => geometry.value[0])

const edgeStyle = computed(() => ({
  ...(props.data.style || {}),
  stroke: color.value,
  strokeWidth: props.selected || props.data.highlighted ? 3 : 1.8,
  strokeDasharray: props.data.lineStyle === 'dashed' ? '7 5' : props.data.lineStyle === 'dotted' ? '2 5' : undefined,
  opacity: props.data.dimmed ? 0.1 : props.data.hovered || props.selected ? 1 : 0.72,
  transition: 'opacity .18s ease, stroke-width .18s ease'
}))
</script>
