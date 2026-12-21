<template>
  <article
    class="codex-card oc-tcard"
    :class="[`view-${viewMode}`, { pinned: entry.pinned }]"
    tabindex="0"
    @click="$emit('open', entry)"
    @keydown.enter="$emit('open', entry)"
  >
    <div class="card-cover" :class="{ 'has-image': entry.coverUrl }" :style="coverStyle">
      <img v-if="entry.coverUrl" :src="entry.coverUrl" :alt="entry.title" loading="lazy" />
      <template v-else>
        <span class="cover-icon">{{ meta.icon }}</span>
        <span class="cover-word">CODEX ENTRY</span>
      </template>
      <span class="oc-chip category-badge" :class="tone.chip">{{ meta.icon }} {{ entry.category }}</span>
      <span v-if="entry.pinned" class="oc-chip gold pinned-badge">置顶</span>
    </div>

    <div class="card-body">
      <div class="card-head">
        <h3 class="tname">{{ entry.title }}</h3>
        <el-dropdown trigger="click" @command="onCommand" @click.stop>
          <el-button text circle class="more" @click.stop>⋯</el-button>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="open">查看条目</el-dropdown-item>
              <el-dropdown-item command="edit">编辑</el-dropdown-item>
              <el-dropdown-item command="pin">{{ entry.pinned ? '取消置顶' : '置顶条目' }}</el-dropdown-item>
              <el-dropdown-item command="delete" divided>删除</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>

      <p class="summary">{{ entry.summary || excerpt(entry.content) || '还没有填写正文。' }}</p>

      <div class="tags">
        <span v-for="tag in (entry.tags || []).slice(0, 4)" :key="tag" class="oc-tag">#{{ tag }}</span>
        <span v-if="(entry.tags || []).length > 4" class="tag-more">+{{ entry.tags.length - 4 }}</span>
      </div>

      <div class="card-foot">
        <span>{{ entry.coverUrl ? '有封面' : '纯文本' }}</span>
        <span class="updated">{{ formatDate(entry.updateTime) }}</span>
      </div>
    </div>
  </article>
</template>

<script setup>
import { computed } from 'vue'
import { categoryMeta, excerpt } from '@/utils/codex'

const props = defineProps({
  entry: { type: Object, required: true },
  viewMode: { type: String, default: 'grid' }
})

const emit = defineEmits(['open', 'edit', 'delete', 'pin'])
const meta = computed(() => categoryMeta(props.entry.category))

const TONES = {
  角色: { color: '#d9b778', chip: 'gold' },
  地点: { color: '#4fd1e8', chip: 'cyan' },
  组织: { color: '#f472b6', chip: 'rose' },
  物品: { color: '#f5b971', chip: 'amber' },
  种族: { color: '#5eead4', chip: 'mint' },
  术语: { color: '#8b6cf6', chip: '' }
}
const tone = computed(() => TONES[props.entry.category] || { color: '#d9b778', chip: 'gold' })
const coverStyle = computed(() => (props.entry.coverUrl
  ? {}
  : { background: `linear-gradient(160deg, ${tone.value.color}40, #0e0c20 72%)` }))

function formatDate(value) {
  return value ? String(value).replace('T', ' ').slice(0, 10) : '—'
}

function onCommand(command) {
  if (command === 'open') emit('open', props.entry)
  else if (command === 'edit') emit('edit', props.entry)
  else if (command === 'pin') emit('pin', props.entry)
  else if (command === 'delete') emit('delete', props.entry)
}
</script>

<style scoped>
.codex-card {
  position: relative;
  cursor: pointer;
}

.codex-card:focus-visible {
  outline: 2px solid var(--gold);
  outline-offset: 2px;
}

.codex-card.pinned {
  border-color: var(--gold-line);
  box-shadow:
    0 14px 34px rgba(0, 0, 0, 0.5),
    inset 0 0 0 4px rgba(10, 8, 24, 0.7),
    inset 0 0 0 5px rgba(217, 183, 120, 0.32),
    0 0 24px rgba(217, 183, 120, 0.16);
}

.card-cover {
  position: relative;
  display: flex;
  align-items: flex-end;
  height: 96px;
  padding: 10px 12px;
  overflow: hidden;
  background:
    radial-gradient(circle at 50% 55%, rgba(124, 92, 246, 0.28), transparent 62%),
    linear-gradient(170deg, rgba(40, 32, 80, 0.9), rgba(14, 12, 32, 0.96));
  color: var(--tx-1);
}

.card-cover::after {
  position: absolute;
  inset: 0;
  background: linear-gradient(180deg, transparent 30%, rgba(5, 4, 12, 0.72));
  content: '';
}

.card-cover.has-image {
  background: var(--bg-raised);
}

.card-cover img {
  position: absolute;
  inset: 0;
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.cover-icon {
  position: absolute;
  top: 16px;
  left: 16px;
  color: var(--gold);
  opacity: 0.35;
  font-family: var(--serif);
  font-size: 44px;
  font-weight: 700;
  line-height: 1;
  filter: drop-shadow(0 0 12px rgba(217, 183, 120, 0.35));
}

.cover-word {
  position: relative;
  z-index: 1;
  color: var(--tx-3);
  font-family: var(--mono);
  font-size: 8px;
  font-weight: 600;
  letter-spacing: 0.18em;
}

.category-badge,
.pinned-badge {
  position: absolute;
  z-index: 2;
  top: 10px;
  padding: 2px 8px;
  font-size: 9px;
}

.category-badge {
  left: 10px;
  max-width: calc(100% - 86px);
  overflow: hidden;
  text-overflow: ellipsis;
}

.pinned-badge {
  right: 10px;
}

.card-body {
  padding: 10px 14px 12px;
}

.card-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 4px;
}

.card-head h3 {
  margin: 0;
  overflow: hidden;
  color: var(--gold-2);
  font-family: var(--serif);
  font-size: 15px;
  font-weight: 600;
  letter-spacing: 0.04em;
  line-height: 1.4;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.more {
  flex: none;
  width: 24px;
  height: 24px;
  color: var(--tx-3);
}

.more:hover {
  color: var(--gold-2);
}

.summary {
  display: -webkit-box;
  min-height: 36px;
  margin: 5px 0 8px;
  overflow: hidden;
  color: var(--tx-3);
  font-size: 11px;
  line-height: 1.65;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
  white-space: pre-wrap;
}

.tags {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 5px;
  min-height: 18px;
}

.tags .oc-tag {
  padding: 2px 6px;
  font-size: 8.5px;
  font-weight: 500;
}

.tag-more {
  color: var(--tx-4);
  font-size: 8.5px;
}

.card-foot {
  display: flex;
  justify-content: space-between;
  gap: 6px;
  margin-top: 9px;
  padding-top: 7px;
  border-top: 1px solid var(--line);
  color: var(--tx-4);
  font-family: var(--mono);
  font-size: 8.5px;
  letter-spacing: 0.04em;
}

.updated {
  margin-left: auto;
}

.codex-card.view-list {
  display: grid;
  grid-template-columns: 150px minmax(0, 1fr);
}

.codex-card.view-list .card-cover {
  height: 100%;
  min-height: 112px;
}

.codex-card.view-list .cover-icon {
  top: 22px;
}

.codex-card.view-list .summary {
  min-height: 0;
  -webkit-line-clamp: 1;
}

.codex-card.view-list .card-foot {
  margin-top: 6px;
}

@media (max-width: 700px) {
  .card-cover {
    height: 78px;
  }

  .codex-card.view-list {
    grid-template-columns: 100px minmax(0, 1fr);
  }

  .cover-icon {
    font-size: 34px;
  }
}
</style>
