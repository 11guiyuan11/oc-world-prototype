<template>
  <el-drawer
    :model-value="modelValue"
    :with-header="false"
    size="460px"
    class="codex-detail-drawer"
    @update:model-value="$emit('update:modelValue', $event)"
  >
    <div v-if="entry" class="codex-detail">
      <div class="detail-head" :style="headStyle">
        <img v-if="entry.coverUrl" class="head-cover" :src="entry.coverUrl" :alt="entry.title" />
        <div class="head-shade" />
        <div class="head-top">
          <span class="oc-chip head-category" :class="tone.chip">{{ meta.icon }} {{ entry.category }}</span>
          <el-button text circle class="close" @click="$emit('update:modelValue', false)">✕</el-button>
        </div>
        <div class="head-copy">
          <h2>{{ entry.title }}</h2>
          <p v-if="entry.summary">{{ entry.summary }}</p>
          <div class="head-tags">
            <span v-for="tag in entry.tags || []" :key="tag" class="oc-tag">#{{ tag }}</span>
          </div>
        </div>
      </div>

      <div class="detail-actions">
        <el-button size="small" :type="entry.pinned ? 'primary' : 'default'" plain @click="$emit('pin', entry)">
          {{ entry.pinned ? '取消置顶' : '置顶条目' }}
        </el-button>
        <el-button size="small" @click="$emit('edit', entry)">编辑条目</el-button>
        <el-button size="small" type="danger" plain @click="$emit('delete', entry)">删除</el-button>
      </div>

      <div class="detail-body">
        <div v-if="entry.coverUrl" class="cover-preview">
          <img :src="entry.coverUrl" :alt="entry.title" />
        </div>

        <div class="detail-meta">
          <div><span>分类</span><b>{{ entry.category }}</b></div>
          <div><span>最近更新</span><b>{{ formatDate(entry.updateTime) }}</b></div>
          <div><span>版本</span><b>v{{ entry.version }}</b></div>
        </div>

        <div v-if="entry.content" class="content-block">
          <div class="section-title">条目正文</div>
          <p class="prose">{{ entry.content }}</p>
        </div>
        <p v-else class="empty-content">这个条目还没有正文。</p>

        <div class="detail-footer">
          <span>{{ meta.icon }} {{ entry.category }} · CODEX</span>
          <span>{{ entry.tags?.length || 0 }} 个标签</span>
        </div>
      </div>
    </div>
    <el-empty v-else description="选择一个图鉴条目" />
  </el-drawer>
</template>

<script setup>
import { computed } from 'vue'
import { categoryMeta } from '@/utils/codex'

const props = defineProps({
  modelValue: { type: Boolean, default: false },
  entry: { type: Object, default: null }
})

defineEmits(['update:modelValue', 'edit', 'delete', 'pin'])

const meta = computed(() => categoryMeta(props.entry?.category))

const TONES = {
  角色: { color: '#d9b778', chip: 'gold' },
  地点: { color: '#4fd1e8', chip: 'cyan' },
  组织: { color: '#f472b6', chip: 'rose' },
  物品: { color: '#f5b971', chip: 'amber' },
  种族: { color: '#5eead4', chip: 'mint' },
  术语: { color: '#8b6cf6', chip: '' }
}
const tone = computed(() => TONES[props.entry?.category] || { color: '#d9b778', chip: 'gold' })
const headStyle = computed(() => (props.entry?.coverUrl
  ? {}
  : { background: `linear-gradient(160deg, ${tone.value.color}40, #0e0c20 72%)` }))

function formatDate(value) {
  return value ? String(value).replace('T', ' ').slice(0, 10) : '—'
}
</script>

<style scoped>
.codex-detail {
  min-height: 100%;
  color: var(--tx-1);
  background: transparent;
}

.detail-head {
  position: relative;
  min-height: 200px;
  overflow: hidden;
  padding: 18px 20px 20px;
  color: var(--tx-1);
  background:
    radial-gradient(circle at 50% 20%, rgba(124, 92, 246, 0.24), transparent 60%),
    linear-gradient(170deg, rgba(40, 32, 80, 0.9), rgba(14, 12, 32, 0.96));
}

.head-cover {
  position: absolute;
  inset: 0;
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.head-shade {
  position: absolute;
  inset: 0;
  background: linear-gradient(180deg, rgba(5, 4, 12, 0.2), rgba(5, 4, 12, 0.88));
}

.head-top {
  position: relative;
  z-index: 1;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.head-category {
  font-size: 9px;
  backdrop-filter: blur(8px);
  -webkit-backdrop-filter: blur(8px);
}

.close {
  color: var(--tx-2);
}

.close:hover {
  color: var(--gold-2);
}

.head-copy {
  position: absolute;
  right: 20px;
  bottom: 18px;
  left: 20px;
  z-index: 1;
}

.head-copy h2 {
  margin: 0;
  color: var(--gold-2);
  font-family: var(--serif);
  font-size: 24px;
  font-weight: 600;
  letter-spacing: 0.04em;
  line-height: 1.25;
}

.head-copy p {
  display: -webkit-box;
  margin: 6px 0 0;
  overflow: hidden;
  color: var(--tx-2);
  font-size: 11px;
  line-height: 1.6;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
}

.head-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 5px;
  margin-top: 8px;
}

.head-tags .oc-tag {
  padding: 2px 6px;
  font-size: 8.5px;
  font-weight: 500;
}

.detail-actions {
  display: flex;
  gap: 6px;
  padding: 10px 20px;
  border-bottom: 1px solid var(--line);
  background: rgba(10, 8, 26, 0.55);
}

.detail-body {
  padding: 16px 20px 24px;
}

.cover-preview {
  margin-bottom: 14px;
  overflow: hidden;
  border: 1px solid var(--line);
  border-radius: var(--r-m);
  background: var(--bg-raised);
}

.cover-preview img {
  display: block;
  width: 100%;
  max-height: 190px;
  object-fit: cover;
}

.detail-meta {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 8px;
  padding: 10px 12px;
  border: 1px solid var(--line);
  border-radius: var(--r-m);
  background: rgba(0, 0, 0, 0.18);
}

.detail-meta span,
.detail-meta b {
  display: block;
}

.detail-meta span {
  color: var(--tx-4);
  font-family: var(--mono);
  font-size: 8.5px;
  letter-spacing: 0.06em;
}

.detail-meta b {
  margin-top: 3px;
  color: var(--tx-1);
  font-size: 11px;
  font-weight: 600;
}

.content-block {
  margin-top: 16px;
}

.section-title {
  margin-bottom: 8px;
  color: var(--gold-2);
  font-family: var(--serif);
  font-size: 14px;
  font-weight: 600;
  letter-spacing: 0.04em;
}

.prose {
  margin: 0;
  color: var(--tx-2);
  font-size: 12px;
  line-height: 1.95;
  white-space: pre-wrap;
}

.empty-content {
  margin: 18px 0;
  color: var(--tx-3);
  font-size: 11px;
}

.detail-footer {
  display: flex;
  justify-content: space-between;
  gap: 8px;
  margin-top: 22px;
  padding-top: 10px;
  border-top: 1px solid var(--line);
  color: var(--tx-4);
  font-family: var(--mono);
  font-size: 8.5px;
  letter-spacing: 0.04em;
}

@media (max-width: 600px) {
  :global(.codex-detail-drawer) {
    width: 100% !important;
  }

  .detail-head,
  .detail-body,
  .detail-actions {
    padding-right: 15px;
    padding-left: 15px;
  }
}
</style>
