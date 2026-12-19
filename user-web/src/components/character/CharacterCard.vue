<template>
  <article
    class="character-card"
    :class="[`view-${viewMode}`, { pinned: character.pinned }]"
    tabindex="0"
    @click="$emit('open', character)"
    @keydown.enter="$emit('open', character)"
  >
    <span class="color-rail" :style="{ background: character.themeColor || '#7c3aed' }" />
    <div class="avatar" :style="{ background: character.themeColor || '#7c3aed' }">
      <img v-if="character.avatarUrl" :src="character.avatarUrl" :alt="character.name" loading="lazy" />
      <span v-else>{{ character.name?.slice(0, 1) || '?' }}</span>
    </div>

    <div class="character-main">
      <div class="character-head">
        <div class="name-line">
          <h3>{{ character.name }}</h3>
          <span v-if="character.pinned" class="pin-badge">置顶</span>
        </div>
        <el-dropdown v-if="!readonly" trigger="click" @command="onCommand" @click.stop>
          <el-button text circle class="more" @click.stop>⋯</el-button>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="edit">编辑角色</el-dropdown-item>
              <el-dropdown-item command="pin">{{ character.pinned ? '取消置顶' : '置顶角色' }}</el-dropdown-item>
              <el-dropdown-item command="delete" divided>删除角色</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>
      <p class="identity">{{ character.identity || '身份未设定' }}</p>

      <div class="facts">
        <span v-if="character.faction" class="faction">{{ character.faction }}</span>
        <span v-if="character.age" class="age">{{ character.age }} 岁</span>
      </div>

      <p v-if="character.intro" class="intro">{{ character.intro }}</p>
      <p v-else class="intro empty-intro">还没有填写角色简介。</p>

      <div class="tags">
        <el-tag v-for="tag in (character.personalityTags || []).slice(0, 4)" :key="tag" size="small" effect="plain">
          {{ tag }}
        </el-tag>
        <span v-if="(character.personalityTags || []).length > 4" class="tag-more">
          +{{ character.personalityTags.length - 4 }}
        </span>
      </div>

      <div class="character-foot">
        <span class="counter">⌘ {{ character.relationCount || 0 }} 关系</span>
        <span class="counter">◷ {{ character.eventCount || 0 }} 事件</span>
        <span class="updated">{{ formatTime(character.updateTime) }}</span>
      </div>
    </div>
  </article>
</template>

<script setup>
const props = defineProps({
  character: { type: Object, required: true },
  viewMode: { type: String, default: 'grid' },
  readonly: { type: Boolean, default: false }
})

const emit = defineEmits(['open', 'edit', 'delete', 'pin'])

function formatTime(value) {
  if (!value) return ''
  return String(value).replace('T', ' ').slice(0, 10)
}

function onCommand(command) {
  if (command === 'edit') emit('edit', props.character)
  else if (command === 'pin') emit('pin', props.character)
  else if (command === 'delete') emit('delete', props.character)
}
</script>

<style scoped>
.character-card {
  position: relative;
  display: grid;
  grid-template-columns: 62px minmax(0, 1fr);
  gap: 13px;
  padding: 16px 15px 13px 18px;
  overflow: hidden;
  border: 1px solid rgba(150, 126, 178, 0.16);
  border-radius: 14px;
  background: #fff;
  cursor: pointer;
  transition:
    border-color 0.18s ease,
    box-shadow 0.18s ease,
    transform 0.18s ease;
}

.character-card:hover {
  border-color: #cdc0e2;
  box-shadow: 0 12px 30px rgba(120, 100, 150, 0.12);
  transform: translateY(-2px);
}

.character-card:focus-visible {
  outline: 2px solid #a996cf;
  outline-offset: 2px;
}

.character-card.pinned {
  border-color: #dcd3ec;
  background: linear-gradient(140deg, #fbf9ff, #fff 56%);
}

.color-rail {
  position: absolute;
  top: 0;
  bottom: 0;
  left: 0;
  width: 4px;
}

.avatar {
  display: grid;
  place-items: center;
  width: 62px;
  height: 62px;
  margin-top: 2px;
  overflow: hidden;
  border-radius: 15px;
  color: #fff;
  font-size: 21px;
  font-weight: 800;
  box-shadow: 0 6px 16px rgba(120, 100, 150, 0.16);
}

.avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.character-main {
  min-width: 0;
}

.character-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 6px;
}

.name-line {
  display: flex;
  align-items: center;
  gap: 6px;
  min-width: 0;
}

.name-line h3 {
  margin: 0;
  overflow: hidden;
  color: #4a3b5e;
  font-size: 16px;
  font-weight: 800;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.pin-badge {
  flex: none;
  padding: 1px 5px;
  border-radius: 4px;
  color: #9b86c8;
  background: #f6f1fa;
  font-size: 9px;
  font-weight: 650;
}

.more {
  flex: none;
  width: 24px;
  height: 24px;
  color: #a99cb8;
}

.identity {
  margin: 3px 0 0;
  overflow: hidden;
  color: #77688c;
  font-size: 11px;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.facts {
  display: flex;
  flex-wrap: wrap;
  gap: 5px;
  margin-top: 7px;
}

.faction,
.age {
  padding: 2px 6px;
  border-radius: 4px;
  color: #77688c;
  background: #f6f1fa;
  font-size: 9px;
}

.faction {
  color: #8b76b8;
  background: #f6f1fa;
}

.intro {
  display: -webkit-box;
  min-height: 34px;
  margin: 8px 0 7px;
  overflow: hidden;
  color: #77688c;
  font-size: 11px;
  line-height: 1.6;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
}

.empty-intro {
  color: #c3b9d1;
}

.tags {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 4px;
  min-height: 20px;
}

.tags :deep(.el-tag) {
  padding: 0 5px;
  border-color: rgba(150, 126, 178, 0.14);
  color: #a99cb8;
  font-size: 9px;
}

.tag-more {
  color: #a99cb8;
  font-size: 9px;
}

.character-foot {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-top: 9px;
  padding-top: 7px;
  border-top: 1px solid rgba(150, 126, 178, 0.10);
  color: #b3a8c4;
  font-size: 9px;
}

.updated {
  margin-left: auto;
}

.character-card.view-list {
  grid-template-columns: 52px minmax(0, 1fr) auto;
  padding: 12px 15px 12px 18px;
}

.character-card.view-list .avatar {
  width: 52px;
  height: 52px;
  border-radius: 13px;
  font-size: 18px;
}

.character-card.view-list .intro {
  min-height: 0;
  margin: 5px 0 4px;
  -webkit-line-clamp: 1;
}

.character-card.view-list .facts,
.character-card.view-list .tags {
  display: inline-flex;
  margin-top: 5px;
}

.character-card.view-list .character-foot {
  margin-top: 5px;
  padding-top: 5px;
}

@media (max-width: 700px) {
  .character-card {
    grid-template-columns: 54px minmax(0, 1fr);
    gap: 10px;
    padding: 13px 12px 11px 16px;
  }

  .avatar {
    width: 54px;
    height: 54px;
    border-radius: 13px;
    font-size: 19px;
  }

  .name-line h3 {
    font-size: 15px;
  }
}
</style>
