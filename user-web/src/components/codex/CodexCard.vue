<template>
  <article
    class="codex-card"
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
      <span class="category-badge" :style="{ color: meta.color, background: meta.soft }">{{ entry.category }}</span>
      <span v-if="entry.pinned" class="pinned-badge">置顶</span>
    </div>

    <div class="card-body">
      <div class="card-head">
        <h3>{{ entry.title }}</h3>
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
        <span v-for="tag in (entry.tags || []).slice(0, 4)" :key="tag">#{{ tag }}</span>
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
const coverStyle = computed(() => props.entry.coverUrl
  ? {}
  : { background: `linear-gradient(135deg, ${meta.value.color}, #2b2338)` })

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
  overflow: hidden;
  border: 1px solid rgba(150, 126, 178, 0.16);
  border-radius: 13px;
  background: #fff;
  cursor: pointer;
  transition: border-color 0.18s ease, box-shadow 0.18s ease, transform 0.18s ease;
}

.codex-card:hover {
  border-color: #cdc0e2;
  box-shadow: 0 12px 28px rgba(120, 100, 150, 0.12);
  transform: translateY(-2px);
}

.codex-card:focus-visible {
  outline: 2px solid #a996cf;
  outline-offset: 2px;
}

.codex-card.pinned {
  border-color: #dcd3ec;
}

.card-cover {
  position: relative;
  display: flex;
  align-items: flex-end;
  height: 86px;
  padding: 10px 12px;
  overflow: hidden;
  color: #fff;
}

.card-cover::after {
  position: absolute;
  inset: 0;
  background: linear-gradient(180deg, transparent 20%, rgba(0, 0, 0, 0.22));
  content: '';
}

.card-cover.has-image {
  background: rgba(150, 126, 178, 0.12);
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
  top: 18px;
  left: 16px;
  color: rgba(255, 255, 255, 0.22);
  font-size: 46px;
  font-weight: 900;
  line-height: 1;
}

.cover-word {
  position: relative;
  z-index: 1;
  color: rgba(255, 255, 255, 0.48);
  font-size: 8px;
  font-weight: 700;
  letter-spacing: 0.2em;
}

.category-badge,
.pinned-badge {
  position: absolute;
  z-index: 2;
  top: 9px;
  padding: 2px 6px;
  border-radius: 4px;
  font-size: 8px;
  font-weight: 650;
}

.category-badge {
  left: 10px;
}

.pinned-badge {
  right: 10px;
  color: #fef3c7;
  background: rgba(180, 83, 9, 0.62);
  backdrop-filter: blur(4px);
}

.card-body {
  padding: 10px 12px 9px;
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
  color: #4a3b5e;
  font-size: 14px;
  font-weight: 800;
  line-height: 1.35;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.more {
  flex: none;
  width: 22px;
  height: 22px;
  color: #a99cb8;
}

.summary {
  display: -webkit-box;
  min-height: 34px;
  margin: 5px 0 7px;
  overflow: hidden;
  color: #77688c;
  font-size: 10px;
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
  min-height: 17px;
}

.tags span {
  color: #a99cb8;
  font-size: 8px;
}

.tag-more {
  color: #c3b9d1;
}

.card-foot {
  display: flex;
  justify-content: space-between;
  gap: 6px;
  margin-top: 8px;
  padding-top: 6px;
  border-top: 1px solid rgba(150, 126, 178, 0.10);
  color: #c3b9d1;
  font-size: 8px;
}

.updated {
  margin-left: auto;
}

.codex-card.view-list {
  display: grid;
  grid-template-columns: 130px minmax(0, 1fr);
}

.codex-card.view-list .card-cover {
  height: 100%;
  min-height: 104px;
}

.codex-card.view-list .cover-icon {
  top: 24px;
}

.codex-card.view-list .summary {
  min-height: 0;
  -webkit-line-clamp: 1;
}

.codex-card.view-list .card-foot {
  margin-top: 5px;
}

@media (max-width: 700px) {
  .card-cover {
    height: 74px;
  }

  .codex-card.view-list {
    grid-template-columns: 92px minmax(0, 1fr);
  }

  .cover-icon {
    font-size: 36px;
  }
}
</style>
