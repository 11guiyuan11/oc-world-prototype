<template>
  <div class="share-card" :class="[`theme-${theme || 'violet'}`, `layout-${layout || 'card'}`]">
    <div class="glow glow-a" />
    <div class="glow glow-b" />
    <div class="grid-lines" />

    <div class="card-top">
      <span class="dossier">CHARACTER DOSSIER</span>
      <span v-if="fields.world !== false" class="world-name">{{ data.worldName || '未命名世界' }}</span>
    </div>

    <div class="card-head">
      <div v-if="fields.avatar !== false" class="avatar" :style="{ background: data.themeColor || '#7c3aed' }">
        <img v-if="data.avatarUrl" :src="data.avatarUrl" :alt="data.characterName" />
        <span v-else>{{ (data.characterName || 'OC').slice(0, 1) }}</span>
      </div>
      <div class="title">
        <h1 v-if="fields.name !== false">{{ data.characterName || '未命名角色' }}</h1>
        <p v-if="fields.identity !== false && data.identity" class="identity">{{ data.identity }}</p>
        <div v-if="showFacts" class="facts">
          <span v-if="showFaction">{{ data.faction }}</span>
          <span v-if="showAge">{{ data.age }} 岁</span>
          <span v-if="showAlias">{{ data.aliases.join(' / ') }}</span>
        </div>
      </div>
    </div>

    <p v-if="fields.intro !== false && data.intro" class="intro">{{ data.intro }}</p>

    <div v-if="showAttributes" class="attributes">
      <div v-for="attribute in data.attributes.slice(0, layout === 'poster' ? 6 : 3)" :key="attribute.dimension" class="attribute">
        <span>{{ attribute.dimension }}</span>
        <i><b :style="{ width: `${clamp(attribute.value)}%` }" /></i>
        <em>{{ clamp(attribute.value) }}</em>
      </div>
    </div>

    <div v-if="fields.tags !== false && data.tags?.length" class="tags">
      <span v-for="tag in data.tags.slice(0, layout === 'card' ? 5 : 8)" :key="tag">{{ tag }}</span>
    </div>

    <div class="card-footer">
      <span class="meta">
        {{ data.calendarName || '未设定纪年' }}
        <template v-if="data.era"> · {{ data.era }}</template>
      </span>
      <span v-if="watermark" class="watermark">OCREATE · FREE</span>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  data: { type: Object, default: () => ({}) },
  fields: { type: Object, default: () => ({}) },
  theme: { type: String, default: 'violet' },
  layout: { type: String, default: 'card' },
  watermark: { type: Boolean, default: false }
})

const showFaction = computed(() => props.fields.faction !== false && props.data.faction)
const showAge = computed(() => props.fields.age !== false && props.data.age)
const showAlias = computed(() => props.fields.aliases !== false && props.data.aliases?.length)
const showFacts = computed(() => showFaction.value || showAge.value || showAlias.value)
const showAttributes = computed(() => props.fields.attributes !== false && props.data.attributes?.length)

function clamp(value) {
  return Math.max(0, Math.min(100, Number(value) || 0))
}
</script>

<style scoped>
.share-card {
  --accent: #a78bfa;
  --accent-strong: #7c3aed;
  position: relative;
  display: flex;
  flex-direction: column;
  min-height: 300px;
  overflow: hidden;
  padding: 24px 26px 20px;
  border-radius: 20px;
  color: #fff;
  isolation: isolate;
}

.share-card.layout-long {
  min-height: 470px;
  padding: 30px 30px 24px;
  border-radius: 9px;
}

.share-card.layout-poster {
  min-height: 520px;
  padding: 30px 30px 24px;
  border-radius: 14px;
}

.theme-violet {
  --accent: #c4b5fd;
  --accent-strong: #7c3aed;
  background: linear-gradient(145deg, #24104f, #4c1d95 45%, #111827);
}

.theme-ocean {
  --accent: #67e8f9;
  --accent-strong: #0891b2;
  background: linear-gradient(145deg, #062c3d, #0e7490 48%, #0b1120);
}

.theme-ink {
  --accent: #cbd5e1;
  --accent-strong: #64748b;
  background: linear-gradient(145deg, #0b1120, #1f2937 55%, #030712);
}

.theme-rose {
  --accent: #fda4af;
  --accent-strong: #e11d48;
  background: linear-gradient(145deg, #3f0718, #9f1239 48%, #111827);
}

.theme-ember {
  --accent: #fdba74;
  --accent-strong: #ea580c;
  background: linear-gradient(145deg, #2c1206, #9a3412 48%, #111827);
}

.theme-forest {
  --accent: #86efac;
  --accent-strong: #059669;
  background: linear-gradient(145deg, #041f18, #065f46 48%, #0b1120);
}

.glow {
  position: absolute;
  z-index: -1;
  border-radius: 50%;
  filter: blur(12px);
  opacity: 0.45;
}

.glow-a {
  top: -110px;
  right: -70px;
  width: 250px;
  height: 250px;
  background: var(--accent);
}

.glow-b {
  bottom: -90px;
  left: -70px;
  width: 190px;
  height: 190px;
  background: var(--accent-strong);
}

.grid-lines {
  position: absolute;
  inset: 0;
  z-index: -1;
  opacity: 0.13;
  background-image:
    linear-gradient(rgba(255, 255, 255, 0.22) 1px, transparent 1px),
    linear-gradient(90deg, rgba(255, 255, 255, 0.22) 1px, transparent 1px);
  background-size: 34px 34px;
  mask-image: linear-gradient(180deg, #000, transparent 72%);
}

.card-top {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
  margin-bottom: 23px;
}

.dossier {
  color: var(--accent);
  font-size: 7px;
  font-weight: 750;
  letter-spacing: 0.22em;
}

.world-name {
  max-width: 55%;
  overflow: hidden;
  color: rgba(255, 255, 255, 0.55);
  font-size: 8px;
  letter-spacing: 0.1em;
  text-overflow: ellipsis;
  text-transform: uppercase;
  white-space: nowrap;
}

.card-head {
  display: flex;
  align-items: center;
  gap: 15px;
}

.avatar {
  display: grid;
  place-items: center;
  flex: none;
  width: 74px;
  height: 74px;
  overflow: hidden;
  border: 2px solid rgba(255, 255, 255, 0.3);
  border-radius: 18px;
  color: #fff;
  font-size: 26px;
  font-weight: 850;
  box-shadow: 0 12px 24px rgba(0, 0, 0, 0.28);
}

.avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.title {
  min-width: 0;
}

h1 {
  margin: 0;
  color: #fff;
  font-size: 27px;
  font-weight: 850;
  letter-spacing: -0.04em;
  line-height: 1.15;
}

.identity {
  margin: 4px 0 0;
  color: rgba(255, 255, 255, 0.7);
  font-size: 11px;
}

.facts {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  margin-top: 7px;
}

.facts span {
  padding: 2px 6px;
  border: 1px solid rgba(255, 255, 255, 0.12);
  border-radius: 4px;
  color: rgba(255, 255, 255, 0.56);
  background: rgba(255, 255, 255, 0.06);
  font-size: 7px;
}

.intro {
  flex: 1;
  margin: 19px 0 12px;
  color: rgba(255, 255, 255, 0.76);
  font-size: 11px;
  line-height: 1.9;
  white-space: pre-wrap;
}

.attributes {
  display: grid;
  gap: 5px;
  margin: 2px 0 13px;
  padding: 9px 10px;
  border: 1px solid rgba(255, 255, 255, 0.09);
  border-radius: 7px;
  background: rgba(255, 255, 255, 0.04);
}

.attribute {
  display: grid;
  grid-template-columns: 48px minmax(0, 1fr) 20px;
  align-items: center;
  gap: 7px;
  color: rgba(255, 255, 255, 0.5);
  font-size: 7px;
}

.attribute i {
  display: block;
  height: 3px;
  overflow: hidden;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.12);
}

.attribute i b {
  display: block;
  height: 100%;
  border-radius: inherit;
  background: var(--accent);
}

.attribute em {
  color: rgba(255, 255, 255, 0.42);
  font-size: 7px;
  font-style: normal;
  text-align: right;
}

.tags {
  display: flex;
  flex-wrap: wrap;
  gap: 5px;
  margin-bottom: 13px;
}

.tags span {
  padding: 2px 7px;
  border: 1px solid rgba(255, 255, 255, 0.14);
  border-radius: 999px;
  color: rgba(255, 255, 255, 0.62);
  background: rgba(255, 255, 255, 0.06);
  font-size: 7px;
}

.card-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
  margin-top: auto;
  padding-top: 11px;
  border-top: 1px solid rgba(255, 255, 255, 0.1);
  color: rgba(255, 255, 255, 0.42);
  font-size: 7px;
  letter-spacing: 0.03em;
}

.watermark {
  color: rgba(255, 255, 255, 0.32);
  letter-spacing: 0.1em;
}

.layout-long .intro,
.layout-poster .intro {
  font-size: 13px;
  line-height: 2;
}

.layout-long h1,
.layout-poster h1 {
  font-size: 32px;
}

.layout-poster .avatar {
  width: 92px;
  height: 92px;
  border-radius: 22px;
  font-size: 32px;
}

.layout-poster .card-head {
  flex-direction: column;
  align-items: flex-start;
  gap: 12px;
}

@media (max-width: 480px) {
  .share-card {
    min-height: 280px;
    padding: 20px;
  }

  h1 {
    font-size: 24px;
  }

  .avatar {
    width: 60px;
    height: 60px;
    border-radius: 15px;
    font-size: 22px;
  }
}
</style>
