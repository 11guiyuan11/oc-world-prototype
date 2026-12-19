<template>
  <el-drawer
    :model-value="modelValue"
    :with-header="false"
    size="480px"
    class="character-detail-drawer"
    @update:model-value="$emit('update:modelValue', $event)"
  >
    <div v-if="character" class="character-detail">
      <div class="detail-cover" :style="{ background: `linear-gradient(135deg, ${color}, #2b2338)` }">
        <div class="cover-orb" />
        <div class="cover-top">
          <span class="cover-label">CHARACTER FILE</span>
          <el-button text circle class="close" @click="$emit('update:modelValue', false)">✕</el-button>
        </div>
        <div class="cover-main">
          <div class="cover-avatar" :style="{ background: color }">
            <img v-if="character.avatarUrl" :src="character.avatarUrl" :alt="character.name" />
            <span v-else>{{ character.name?.slice(0, 1) }}</span>
          </div>
          <div class="cover-copy">
            <div class="name-line">
              <h2>{{ character.name }}</h2>
              <span v-if="character.pinned" class="pin-badge">置顶</span>
            </div>
            <p>{{ character.identity || '身份未设定' }}</p>
            <div class="cover-meta">
              <span v-if="character.faction">{{ character.faction }}</span>
              <span v-if="character.age">{{ character.age }} 岁</span>
              <span v-for="alias in (character.aliases || []).slice(0, 2)" :key="alias">曾用名 · {{ alias }}</span>
            </div>
          </div>
        </div>
      </div>

      <div class="detail-actions">
        <el-button size="small" :type="character.pinned ? 'primary' : 'default'" plain @click="$emit('pin', character)">
          {{ character.pinned ? '取消置顶' : '置顶角色' }}
        </el-button>
        <el-button size="small" @click="$emit('edit', character)">编辑档案</el-button>
        <el-button size="small" type="danger" plain @click="$emit('delete', character)">删除</el-button>
      </div>

      <div v-if="loading" class="detail-loading">
        <el-skeleton :rows="6" animated />
      </div>

      <div v-else class="detail-body">
        <div class="profile-stats">
          <div><b>{{ character.relationCount || relations.length }}</b><span>关系</span></div>
          <div><b>{{ character.eventCount || events.length }}</b><span>关联事件</span></div>
          <div><b>{{ (character.attributes || []).length }}</b><span>人物维度</span></div>
        </div>

        <p class="intro">{{ character.intro || '这个角色还没有简介。' }}</p>
        <div class="tag-row">
          <el-tag v-for="tag in character.personalityTags || []" :key="tag" size="small" effect="plain">{{ tag }}</el-tag>
        </div>

        <section v-if="character.attributes?.length" class="detail-section">
          <div class="section-title">人物面板</div>
          <div class="attribute-list">
            <div v-for="attribute in character.attributes" :key="attribute.dimension" class="attribute-row">
              <span>{{ attribute.dimension }}</span>
              <div class="attribute-track"><i :style="{ width: `${clamp(attribute.value)}%`, background: color }" /></div>
              <b>{{ clamp(attribute.value) }}</b>
            </div>
          </div>
        </section>

        <section v-if="character.longBio" class="detail-section">
          <div class="section-title">长文设定</div>
          <p class="prose">{{ character.longBio }}</p>
        </section>

        <section v-if="character.appearance" class="detail-section">
          <div class="section-title">外貌描述</div>
          <p class="prose">{{ character.appearance }}</p>
        </section>

        <section v-if="character.taboos?.length" class="detail-section">
          <div class="section-title">禁忌点</div>
          <div class="tag-row">
            <span v-for="taboo in character.taboos" :key="taboo" class="taboo">× {{ taboo }}</span>
          </div>
        </section>

        <section class="detail-section">
          <div class="section-head">
            <div class="section-title">人物关系</div>
            <span class="section-count">{{ relations.length }}</span>
          </div>
          <div v-if="relations.length" class="relation-list">
            <button v-for="relation in relations" :key="relation.id" class="relation-row" @click="$emit('open-character', relation.otherId)">
              <el-avatar :size="28" :src="relation.otherAvatarUrl || undefined">
                {{ relation.otherName?.slice(0, 1) }}
              </el-avatar>
              <span class="relation-name">
                <b>{{ relation.otherName }}</b>
                <small>{{ relation.type || '关系' }}<template v-if="relation.label"> · {{ relation.label }}</template></small>
              </span>
              <span class="relation-direction">{{ relation.direction === 'OUT' ? '→' : '←' }}</span>
            </button>
          </div>
          <p v-else class="section-empty">还没有人物关系，去关系图连接第一个关系。</p>
        </section>

        <section class="detail-section">
          <div class="section-head">
            <div class="section-title">编年史足迹</div>
            <span class="section-count">{{ events.length }}</span>
          </div>
          <div v-if="events.length" class="event-list">
            <button v-for="event in events" :key="event.id" class="event-row" @click="$emit('open-timeline', event)">
              <span class="event-year">{{ event.calendarYear }}</span>
              <span class="event-copy">
                <b>{{ event.title }}</b>
                <small>{{ typeLabel(event.eventType) }}<template v-if="event.displayDate"> · {{ event.displayDate }}</template></small>
              </span>
              <span class="event-arrow">→</span>
            </button>
          </div>
          <p v-else class="section-empty">这个角色还没有进入时间轴。</p>
        </section>

        <div class="detail-footer">
          <span>创建于 {{ formatTime(character.createTime) }}</span>
          <span>最近更新 {{ formatTime(character.updateTime) }}</span>
        </div>
      </div>
    </div>
    <el-empty v-else description="选择一个角色查看档案" />
  </el-drawer>
</template>

<script setup>
import { computed } from 'vue'
import { eventTypeMeta } from '@/utils/timeline'

const props = defineProps({
  modelValue: { type: Boolean, default: false },
  character: { type: Object, default: null },
  profile: { type: Object, default: null },
  loading: { type: Boolean, default: false }
})

defineEmits(['update:modelValue', 'edit', 'delete', 'pin', 'open-character', 'open-timeline'])

const color = computed(() => props.character?.themeColor || '#7c3aed')
const relations = computed(() => props.profile?.relations || [])
const events = computed(() => props.profile?.events || [])

function clamp(value) {
  return Math.max(0, Math.min(100, Number(value) || 0))
}

function typeLabel(type) {
  return eventTypeMeta(type).label
}

function formatTime(value) {
  return value ? String(value).replace('T', ' ').slice(0, 10) : '—'
}
</script>

<style scoped>
.character-detail {
  min-height: 100%;
  background: #f6f1fa;
}

.detail-cover {
  position: relative;
  overflow: hidden;
  padding: 19px 22px 22px;
  color: #fff;
}

.cover-orb {
  position: absolute;
  right: -34px;
  bottom: -60px;
  width: 190px;
  height: 190px;
  border: 1px solid rgba(255, 255, 255, 0.14);
  border-radius: 50%;
}

.cover-top {
  position: relative;
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 22px;
}

.cover-label {
  color: rgba(255, 255, 255, 0.55);
  font-size: 8px;
  font-weight: 700;
  letter-spacing: 0.18em;
}

.close {
  color: rgba(255, 255, 255, 0.72);
}

.cover-main {
  position: relative;
  display: flex;
  align-items: flex-end;
  gap: 15px;
}

.cover-avatar {
  display: grid;
  place-items: center;
  flex: none;
  width: 82px;
  height: 82px;
  overflow: hidden;
  border: 2px solid rgba(255, 255, 255, 0.5);
  border-radius: 20px;
  color: #fff;
  font-size: 28px;
  font-weight: 800;
  box-shadow: 0 12px 28px rgba(0, 0, 0, 0.25);
}

.cover-avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.cover-copy {
  min-width: 0;
}

.name-line {
  display: flex;
  align-items: center;
  gap: 7px;
}

.name-line h2 {
  margin: 0;
  color: #fff;
  font-size: 24px;
  font-weight: 850;
  letter-spacing: -0.03em;
}

.pin-badge {
  padding: 2px 6px;
  border-radius: 4px;
  color: #ede9fe;
  background: rgba(124, 58, 237, 0.45);
  font-size: 9px;
}

.cover-copy > p {
  margin: 3px 0 7px;
  color: rgba(255, 255, 255, 0.7);
  font-size: 11px;
}

.cover-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  color: rgba(255, 255, 255, 0.5);
  font-size: 9px;
}

.detail-actions {
  display: flex;
  gap: 6px;
  padding: 10px 22px;
  border-bottom: 1px solid rgba(150, 126, 178, 0.14);
  background: #fff;
}

.detail-loading,
.detail-body {
  padding: 16px 22px 24px;
}

.profile-stats {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 8px;
  margin-bottom: 14px;
}

.profile-stats > div {
  padding: 9px 10px;
  border: 1px solid rgba(150, 126, 178, 0.14);
  border-radius: 9px;
  background: #fff;
}

.profile-stats b,
.profile-stats span {
  display: block;
}

.profile-stats b {
  color: #5b4b70;
  font-size: 18px;
  font-variant-numeric: tabular-nums;
}

.profile-stats span {
  margin-top: 2px;
  color: #a99cb8;
  font-size: 9px;
}

.intro {
  margin: 0;
  color: #77688c;
  font-size: 12px;
  line-height: 1.8;
  white-space: pre-wrap;
}

.tag-row {
  display: flex;
  flex-wrap: wrap;
  gap: 4px;
  margin-top: 9px;
}

.tag-row :deep(.el-tag) {
  border-color: rgba(150, 126, 178, 0.14);
  color: #77688c;
  font-size: 9px;
}

.taboo {
  padding: 2px 6px;
  border-radius: 4px;
  color: #b45309;
  background: #fffbeb;
  font-size: 9px;
}

.detail-section {
  margin-top: 17px;
  padding-top: 14px;
  border-top: 1px solid rgba(150, 126, 178, 0.14);
}

.section-title {
  color: #5b4b70;
  font-size: 11px;
  font-weight: 750;
}

.section-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.section-count {
  color: #a99cb8;
  font-size: 9px;
}

.prose {
  margin: 7px 0 0;
  color: #77688c;
  font-size: 11px;
  line-height: 1.85;
  white-space: pre-wrap;
}

.attribute-list {
  display: grid;
  gap: 7px;
  margin-top: 9px;
}

.attribute-row {
  display: grid;
  grid-template-columns: 58px minmax(0, 1fr) 28px;
  align-items: center;
  gap: 7px;
  color: #77688c;
  font-size: 10px;
}

.attribute-track {
  height: 5px;
  overflow: hidden;
  border-radius: 999px;
  background: rgba(150, 126, 178, 0.12);
}

.attribute-track i {
  display: block;
  height: 100%;
  border-radius: inherit;
}

.attribute-row b {
  color: #a99cb8;
  font-size: 9px;
  font-weight: 500;
  text-align: right;
}

.relation-list,
.event-list {
  display: grid;
  gap: 5px;
  margin-top: 8px;
}

.relation-row,
.event-row {
  display: flex;
  align-items: center;
  gap: 8px;
  width: 100%;
  padding: 7px;
  border: 1px solid rgba(150, 126, 178, 0.14);
  border-radius: 8px;
  color: #77688c;
  background: #fff;
  text-align: left;
  cursor: pointer;
}

.relation-row:hover,
.event-row:hover {
  border-color: #dcd3ec;
  background: #f6f1fa;
}

.relation-name,
.event-copy {
  flex: 1;
  min-width: 0;
}

.relation-name b,
.relation-name small,
.event-copy b,
.event-copy small {
  display: block;
}

.relation-name b,
.event-copy b {
  overflow: hidden;
  color: #5b4b70;
  font-size: 10px;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.relation-name small,
.event-copy small {
  margin-top: 2px;
  color: #a99cb8;
  font-size: 8px;
}

.relation-direction,
.event-arrow {
  color: #cdc0e2;
  font-size: 12px;
}

.event-year {
  flex: none;
  width: 30px;
  color: #9b86c8;
  font-size: 13px;
  font-variant-numeric: tabular-nums;
  font-weight: 800;
}

.section-empty {
  margin: 8px 0 0;
  color: #b3a8c4;
  font-size: 10px;
}

.detail-footer {
  display: flex;
  justify-content: space-between;
  gap: 8px;
  margin-top: 20px;
  padding-top: 10px;
  border-top: 1px solid rgba(150, 126, 178, 0.14);
  color: #c3b9d1;
  font-size: 8px;
}

@media (max-width: 600px) {
  :global(.character-detail-drawer) {
    width: 100% !important;
  }

  .detail-cover,
  .detail-loading,
  .detail-body {
    padding-left: 16px;
    padding-right: 16px;
  }

  .detail-actions {
    padding-left: 16px;
    padding-right: 16px;
  }
}
</style>
