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
          <span class="head-category">{{ meta.icon }} {{ entry.category }}</span>
          <el-button text circle class="close" @click="$emit('update:modelValue', false)">✕</el-button>
        </div>
        <div class="head-copy">
          <h2>{{ entry.title }}</h2>
          <p v-if="entry.summary">{{ entry.summary }}</p>
          <div class="head-tags">
            <span v-for="tag in entry.tags || []" :key="tag">#{{ tag }}</span>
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
const headStyle = computed(() => props.entry?.coverUrl
  ? {}
  : { background: `linear-gradient(135deg, ${meta.value.color}, #2b2338)` })

function formatDate(value) {
  return value ? String(value).replace('T', ' ').slice(0, 10) : '—'
}
</script>

<style scoped>
.codex-detail {
  min-height: 100%;
  background: #f6f1fa;
}

.detail-head {
  position: relative;
  min-height: 190px;
  overflow: hidden;
  padding: 18px 20px 20px;
  color: #fff;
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
  background: linear-gradient(180deg, rgba(4, 8, 18, 0.18), rgba(4, 8, 18, 0.8));
}

.head-top {
  position: relative;
  z-index: 1;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.head-category {
  padding: 3px 7px;
  border: 1px solid rgba(255, 255, 255, 0.18);
  border-radius: 999px;
  color: rgba(255, 255, 255, 0.78);
  background: rgba(255, 255, 255, 0.1);
  font-size: 9px;
  backdrop-filter: blur(5px);
}

.close {
  color: rgba(255, 255, 255, 0.7);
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
  color: #fff;
  font-size: 25px;
  font-weight: 850;
  letter-spacing: -0.03em;
  line-height: 1.2;
}

.head-copy p {
  display: -webkit-box;
  margin: 5px 0 0;
  overflow: hidden;
  color: rgba(255, 255, 255, 0.68);
  font-size: 10px;
  line-height: 1.6;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
}

.head-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 5px;
  margin-top: 7px;
}

.head-tags span {
  color: rgba(255, 255, 255, 0.62);
  font-size: 8px;
}

.detail-actions {
  display: flex;
  gap: 6px;
  padding: 9px 20px;
  border-bottom: 1px solid rgba(150, 126, 178, 0.14);
  background: #fff;
}

.detail-body {
  padding: 14px 20px 24px;
}

.cover-preview {
  margin-bottom: 13px;
  overflow: hidden;
  border-radius: 9px;
  background: rgba(150, 126, 178, 0.12);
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
  gap: 7px;
  padding: 9px 10px;
  border: 1px solid rgba(150, 126, 178, 0.14);
  border-radius: 8px;
  background: #fff;
}

.detail-meta span,
.detail-meta b {
  display: block;
}

.detail-meta span {
  color: #a99cb8;
  font-size: 8px;
}

.detail-meta b {
  margin-top: 2px;
  color: #77688c;
  font-size: 10px;
  font-weight: 600;
}

.content-block {
  margin-top: 15px;
}

.section-title {
  margin-bottom: 6px;
  color: #5b4b70;
  font-size: 10px;
  font-weight: 750;
}

.prose {
  margin: 0;
  color: #77688c;
  font-size: 11px;
  line-height: 1.95;
  white-space: pre-wrap;
}

.empty-content {
  margin: 18px 0;
  color: #c3b9d1;
  font-size: 10px;
}

.detail-footer {
  display: flex;
  justify-content: space-between;
  gap: 8px;
  margin-top: 22px;
  padding-top: 10px;
  border-top: 1px solid rgba(150, 126, 178, 0.14);
  color: #c3b9d1;
  font-size: 8px;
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
