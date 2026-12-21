<template>
  <article
    class="character-card"
    :class="[`view-${viewMode}`, { pinned: character.pinned, 'oc-tcard': viewMode === 'grid' }]"
    tabindex="0"
    @click="$emit('open', character)"
    @keydown.enter="$emit('open', character)"
  >
    <!-- 牌阵模式：塔罗牌面 -->
    <template v-if="viewMode === 'grid'">
      <span class="num">ARCANA · {{ romanIndex }}</span>
      <div class="sigil-art">
        <img
          v-if="character.avatarUrl"
          class="portrait"
          :src="character.avatarUrl"
          :alt="character.name"
          loading="lazy"
        />
        <span v-else class="sigil-fallback" :style="{ background: color }">
          {{ initial }}
        </span>
        <span v-if="character.pinned" class="pin-dot">置顶</span>
        <el-dropdown v-if="!readonly" trigger="click" class="card-menu" @command="onCommand" @click.stop>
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

      <div class="body">
        <div class="tname">{{ character.name }}</div>
        <div class="tsub">{{ subtitle }}</div>

        <div class="facts">
          <span v-if="character.faction" class="faction">
            <i class="color-dot" :style="{ background: color }" />{{ character.faction }}
          </span>
          <span v-if="character.age" class="age">{{ character.age }} 岁</span>
        </div>

        <p v-if="character.intro" class="intro">{{ character.intro }}</p>
        <p v-else class="intro empty-intro">还没有填写角色简介。</p>

        <div class="tags">
          <el-tag v-for="tag in (character.personalityTags || []).slice(0, 3)" :key="tag" size="small" effect="plain">
            {{ tag }}
          </el-tag>
          <span v-if="(character.personalityTags || []).length > 3" class="tag-more">
            +{{ character.personalityTags.length - 3 }}
          </span>
        </div>

        <div class="character-foot">
          <span class="counter">⌘ {{ character.relationCount || 0 }}</span>
          <span class="counter">◷ {{ character.eventCount || 0 }}</span>
          <span class="updated">{{ formatTime(character.updateTime) }}</span>
        </div>
      </div>
    </template>

    <!-- 列表模式：暗色行卡片 -->
    <template v-else>
      <span class="color-rail" :style="{ background: color }" />
      <div class="avatar" :style="{ background: color }">
        <img v-if="character.avatarUrl" :src="character.avatarUrl" :alt="character.name" loading="lazy" />
        <span v-else>{{ initial }}</span>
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
          <span v-if="character.faction" class="faction">
            <i class="color-dot" :style="{ background: color }" />{{ character.faction }}
          </span>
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
    </template>
  </article>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  character: { type: Object, required: true },
  viewMode: { type: String, default: 'grid' },
  readonly: { type: Boolean, default: false },
  index: { type: Number, default: 0 }
})

const emit = defineEmits(['open', 'edit', 'delete', 'pin'])

const color = computed(() => props.character.themeColor || '#7c3aed')
const initial = computed(() => props.character.name?.slice(0, 1) || '?')
const romanIndex = computed(() => toRoman(props.index + 1))
const subtitle = computed(() => {
  const alias = (props.character.aliases || [])[0]
  return [props.character.identity, alias].filter(Boolean).join(' · ') || '身份未设定'
})

function toRoman(num) {
  const table = [
    [100, 'C'], [90, 'XC'], [50, 'L'], [40, 'XL'], [10, 'X'], [9, 'IX'], [5, 'V'], [4, 'IV'], [1, 'I']
  ]
  let rest = Math.max(1, Math.floor(num))
  let out = ''
  for (const [value, symbol] of table) {
    while (rest >= value) {
      out += symbol
      rest -= value
    }
  }
  return out
}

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
  cursor: pointer;
}

.character-card:focus-visible {
  outline: 2px solid var(--gold);
  outline-offset: 2px;
}

/* ---------- 牌阵模式：塔罗牌面 ---------- */
.character-card.view-grid {
  display: block;
  padding: 0;
  text-align: center;
}

.character-card.view-grid.pinned {
  border-color: var(--gold);
  box-shadow:
    0 14px 34px rgba(0, 0, 0, 0.5),
    inset 0 0 0 4px rgba(10, 8, 24, 0.7),
    inset 0 0 0 5px rgba(217, 183, 120, 0.32),
    var(--glow-gold);
}

.character-card.view-grid .num {
  padding: 0 10px;
  font-size: 11px;
  letter-spacing: 0.14em;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.character-card.view-grid .sigil-art {
  height: 120px;
}

.character-card.view-grid .portrait {
  width: 100%;
  height: 100%;
  object-fit: cover;
  opacity: 0.92;
}

.sigil-fallback {
  position: relative;
  z-index: 1;
  display: grid;
  place-items: center;
  width: 52px;
  height: 52px;
  border: 1px solid var(--gold-line);
  border-radius: 50%;
  color: var(--tx-1);
  font-family: var(--serif);
  font-size: 22px;
  font-weight: 600;
  box-shadow: 0 0 22px rgba(124, 92, 246, 0.35);
}

.pin-dot {
  position: absolute;
  top: 8px;
  left: 8px;
  z-index: 3;
  padding: 2px 7px;
  border: 1px solid var(--gold-line);
  border-radius: 999px;
  background: rgba(10, 8, 26, 0.78);
  color: var(--gold-2);
  font-size: 9px;
  font-weight: 600;
  letter-spacing: 0.04em;
}

.card-menu {
  position: absolute;
  top: 4px;
  right: 4px;
  z-index: 4;
}

.character-card.view-grid .more {
  width: 24px;
  height: 24px;
  color: var(--tx-2);
  background: rgba(10, 8, 26, 0.6);
}

.character-card.view-grid .more:hover {
  color: var(--gold-2);
}

.character-card.view-grid .body {
  padding: 8px 12px 14px;
}

.character-card.view-grid .tname {
  overflow: hidden;
  font-size: 14px;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.character-card.view-grid .tsub {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.character-card.view-grid .facts {
  display: flex;
  align-items: center;
  justify-content: center;
  flex-wrap: wrap;
  gap: 5px;
  margin-top: 8px;
}

.character-card.view-grid .intro {
  min-height: 30px;
  margin: 8px 0 7px;
  font-size: 10.5px;
}

.character-card.view-grid .tags {
  justify-content: center;
}

.character-card.view-grid .character-foot {
  gap: 8px;
  justify-content: center;
}

.character-card.view-grid .updated {
  margin-left: 0;
}

/* ---------- 列表模式：暗色行卡片 ---------- */
.character-card.view-list {
  position: relative;
  display: grid;
  grid-template-columns: 52px minmax(0, 1fr);
  gap: 13px;
  padding: 12px 15px 12px 18px;
  overflow: hidden;
  border: 1px solid var(--line);
  border-radius: var(--r-m);
  background: var(--bg-panel);
  backdrop-filter: blur(12px);
  -webkit-backdrop-filter: blur(12px);
  transition:
    border-color 0.2s var(--ease),
    box-shadow 0.2s var(--ease),
    transform 0.2s var(--ease);
}

.character-card.view-list:hover {
  border-color: var(--gold-line);
  box-shadow: var(--shadow);
  transform: translateY(-2px);
}

.character-card.view-list.pinned {
  border-color: var(--gold-line);
  background: linear-gradient(100deg, var(--gold-soft), var(--bg-panel) 58%);
}

.color-rail {
  position: absolute;
  top: 0;
  bottom: 0;
  left: 0;
  width: 3px;
}

.avatar {
  display: grid;
  place-items: center;
  width: 52px;
  height: 52px;
  margin-top: 2px;
  overflow: hidden;
  border: 1px solid var(--line-2);
  border-radius: 13px;
  color: var(--tx-1);
  font-family: var(--serif);
  font-size: 19px;
  font-weight: 600;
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
  color: var(--tx-1);
  font-family: var(--serif);
  font-size: 15px;
  font-weight: 600;
  letter-spacing: 0.02em;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.pin-badge {
  flex: none;
  padding: 2px 7px;
  border: 1px solid var(--gold-line);
  border-radius: 999px;
  background: var(--gold-soft);
  color: var(--gold-2);
  font-size: 9px;
  font-weight: 600;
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

.identity {
  margin: 3px 0 0;
  overflow: hidden;
  color: var(--tx-3);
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
  display: inline-flex;
  align-items: center;
  gap: 4px;
  padding: 2px 7px;
  border: 1px solid var(--line);
  border-radius: 6px;
  background: rgba(176, 160, 235, 0.1);
  color: var(--tx-2);
  font-size: 9.5px;
  font-weight: 600;
}

.color-dot {
  display: inline-block;
  width: 6px;
  height: 6px;
  border-radius: 50%;
}

.intro {
  display: -webkit-box;
  min-height: 30px;
  margin: 8px 0 7px;
  overflow: hidden;
  color: var(--tx-3);
  font-size: 10.5px;
  line-height: 1.6;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
}

.empty-intro {
  color: var(--tx-4);
}

.tags {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 4px;
  min-height: 20px;
}

.tags :deep(.el-tag) {
  padding: 0 6px;
  border-color: var(--line);
  background: rgba(176, 160, 235, 0.08);
  color: var(--tx-3);
  font-size: 9px;
}

.tag-more {
  color: var(--tx-4);
  font-size: 9px;
}

.character-foot {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-top: 9px;
  padding-top: 7px;
  border-top: 1px solid var(--line);
  color: var(--tx-4);
  font-family: var(--mono);
  font-size: 9px;
}

.updated {
  margin-left: auto;
}

.character-card.view-list .intro {
  min-height: 0;
  margin: 5px 0 4px;
  -webkit-line-clamp: 1;
}

.character-card.view-list .facts,
.character-card.view-list .tags {
  margin-top: 5px;
}

.character-card.view-list .character-foot {
  margin-top: 6px;
  padding-top: 5px;
}

@media (max-width: 700px) {
  .character-card.view-list {
    grid-template-columns: 46px minmax(0, 1fr);
    gap: 10px;
    padding: 11px 12px 10px 16px;
  }

  .avatar {
    width: 46px;
    height: 46px;
    border-radius: 12px;
    font-size: 17px;
  }

  .name-line h3 {
    font-size: 14px;
  }
}
</style>
