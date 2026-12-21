<template>
  <div class="share-card" :class="[`theme-${theme || 'violet'}`, `layout-${layout || 'card'}`]">
    <span class="corner tl" />
    <span class="corner tr" />
    <span class="corner bl" />
    <span class="corner br" />

    <div class="pnum">{{ arcanaLabel }}</div>
    <div v-if="fields.world !== false" class="pworld">{{ data.worldName || '未命名世界' }}</div>

    <div class="part">
      <svg class="sigil" viewBox="0 0 100 100" fill="none" stroke="#d9b778" stroke-width="1" aria-hidden="true">
        <circle cx="50" cy="50" r="38" stroke-dasharray="2 5" opacity="0.6" />
        <path d="M50 12l6 16 16 6-16 6-6 16-6-16-16-6 16-6 6-16z" fill="rgba(217,183,120,0.18)" />
        <circle cx="50" cy="50" r="10" fill="#f0d9a0" stroke="none" opacity="0.85" />
        <path d="M50 2v10M50 88v10M2 50h10M88 50h10" />
      </svg>
      <div v-if="fields.avatar !== false" class="avatar">
        <img v-if="data.avatarUrl" :src="data.avatarUrl" :alt="data.characterName || '角色头像'" />
        <span v-else>{{ (data.characterName || 'OC').slice(0, 1) }}</span>
      </div>
    </div>

    <div v-if="fields.name !== false" class="pname">{{ data.characterName || '未命名角色' }}</div>
    <div v-if="aliasParts.length" class="palias">{{ aliasParts.join(' · ') }}</div>

    <div class="pdiv">✦ ✦ ✦</div>

    <p v-if="fields.intro !== false && data.intro" class="pquote">“{{ data.intro }}”</p>

    <div v-if="showAttributes" class="attributes">
      <div v-for="attribute in visibleAttributes" :key="attribute.dimension" class="attribute">
        <span>{{ attribute.dimension }}</span>
        <i><b :style="{ width: `${clamp(attribute.value)}%` }" /></i>
        <em>{{ clamp(attribute.value) }}</em>
      </div>
    </div>

    <div v-if="fields.tags !== false && data.tags?.length" class="tags">
      <span v-for="tag in visibleTags" :key="tag">{{ tag }}</span>
    </div>

    <div class="pmeta">
      {{ data.calendarName || '未设定纪年' }}
      <template v-if="data.era"> · {{ data.era }}</template>
    </div>

    <div class="pfoot">
      <span>OCREATE · CELESTIAL TAROT</span>
      <span v-if="watermark" class="watermark">FREE</span>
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

const ROMAN = ['0', 'I', 'II', 'III', 'IV', 'V', 'VI', 'VII', 'VIII', 'IX', 'X', 'XI', 'XII', 'XIII', 'XIV', 'XV', 'XVI', 'XVII', 'XVIII', 'XIX', 'XX', 'XXI', 'XXII']

const arcanaLabel = computed(() => {
  const name = props.data.characterName || 'OC'
  let sum = 0
  for (const ch of name) sum += ch.codePointAt(0) || 0
  return `ARCANA · ${ROMAN[(sum % 22) + 1]}`
})

const aliasParts = computed(() => {
  const parts = []
  if (props.fields.identity !== false && props.data.identity) parts.push(props.data.identity)
  if (props.fields.faction !== false && props.data.faction) parts.push(props.data.faction)
  if (props.fields.age !== false && props.data.age) parts.push(`${props.data.age} 岁`)
  if (props.fields.aliases !== false && props.data.aliases?.length) parts.push(props.data.aliases.join(' / '))
  return parts
})

const showAttributes = computed(() => props.fields.attributes !== false && props.data.attributes?.length)
const visibleAttributes = computed(() => (props.data.attributes || []).slice(0, props.layout === 'poster' ? 6 : 3))
const visibleTags = computed(() => (props.data.tags || []).slice(0, props.layout === 'card' ? 5 : 8))

function clamp(value) {
  return Math.max(0, Math.min(100, Number(value) || 0))
}
</script>

<style scoped>
.share-card {
  position: relative;
  display: flex;
  flex-direction: column;
  align-items: center;
  width: 300px;
  max-width: 100%;
  min-height: 480px;
  padding: 24px 20px 18px;
  overflow: hidden;
  border: 1px solid rgba(217, 183, 120, 0.34);
  border-radius: 18px;
  background: linear-gradient(165deg, #2e245a 0%, #0c0a1e 100%);
  box-shadow:
    0 30px 70px rgba(0, 0, 0, 0.65),
    inset 0 0 0 6px rgba(10, 8, 24, 0.85),
    inset 0 0 0 7px rgba(217, 183, 120, 0.32);
  color: #efeaff;
  font-family: 'Inter', -apple-system, BlinkMacSystemFont, 'Segoe UI', 'PingFang SC', 'Microsoft YaHei', sans-serif;
  isolation: isolate;
}

.theme-ocean {
  background: linear-gradient(165deg, #123247 0%, #070c18 100%);
}

.theme-ink {
  background: linear-gradient(165deg, #1e1c38 0%, #05040c 100%);
}

.theme-rose {
  background: linear-gradient(165deg, #3a1733 0%, #100a1a 100%);
}

.theme-ember {
  background: linear-gradient(165deg, #3a2a1c 0%, #120c08 100%);
}

.theme-forest {
  background: linear-gradient(165deg, #143630 0%, #07110f 100%);
}

.corner {
  position: absolute;
  width: 14px;
  height: 14px;
  border-color: rgba(217, 183, 120, 0.75);
  pointer-events: none;
}

.corner.tl {
  top: 9px;
  left: 9px;
  border-top: 1px solid;
  border-left: 1px solid;
}

.corner.tr {
  top: 9px;
  right: 9px;
  border-top: 1px solid;
  border-right: 1px solid;
}

.corner.bl {
  bottom: 9px;
  left: 9px;
  border-bottom: 1px solid;
  border-left: 1px solid;
}

.corner.br {
  bottom: 9px;
  right: 9px;
  border-bottom: 1px solid;
  border-right: 1px solid;
}

.pnum {
  color: #f0d9a0;
  font-family: 'Iowan Old Style', 'Palatino Linotype', 'Songti SC', 'STSong', 'Noto Serif SC', 'Source Han Serif SC', 'SimSun', Georgia, serif;
  font-size: 13px;
  letter-spacing: 0.2em;
  line-height: 1.4;
  text-align: center;
}

.pworld {
  max-width: 100%;
  margin-top: 2px;
  overflow: hidden;
  color: #8a83ad;
  font-family: 'IBM Plex Mono', 'SFMono-Regular', Consolas, monospace;
  font-size: 8px;
  letter-spacing: 0.12em;
  text-overflow: ellipsis;
  text-transform: uppercase;
  white-space: nowrap;
}

.part {
  position: relative;
  display: grid;
  place-items: center;
  flex: none;
  width: 134px;
  height: 134px;
  margin: 14px 0 8px;
}

.sigil {
  position: absolute;
  inset: 0;
  width: 100%;
  height: 100%;
}

.avatar {
  position: relative;
  z-index: 1;
  display: grid;
  place-items: center;
  width: 52px;
  height: 52px;
  overflow: hidden;
  border: 2px solid rgba(240, 217, 160, 0.72);
  border-radius: 50%;
  background: linear-gradient(135deg, #f0d9a0, #8b6cf6);
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.45);
  color: #0a0818;
  font-family: 'Iowan Old Style', 'Palatino Linotype', 'Songti SC', 'STSong', 'Noto Serif SC', 'SimSun', Georgia, serif;
  font-size: 20px;
  font-weight: 700;
}

.avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.pname {
  max-width: 100%;
  color: #f0d9a0;
  font-family: 'Iowan Old Style', 'Palatino Linotype', 'Songti SC', 'STSong', 'Noto Serif SC', 'Source Han Serif SC', 'SimSun', Georgia, serif;
  font-size: 24px;
  font-weight: 600;
  letter-spacing: 0.1em;
  line-height: 1.2;
  text-align: center;
  word-break: break-word;
}

.palias {
  max-width: 100%;
  margin-top: 5px;
  color: #8a83ad;
  font-size: 10.5px;
  line-height: 1.5;
  text-align: center;
}

.pdiv {
  margin: 10px 0;
  color: #b8914f;
  font-size: 11px;
  letter-spacing: 0.25em;
  text-align: center;
}

.pquote {
  display: -webkit-box;
  max-width: 100%;
  margin: 0;
  overflow: hidden;
  color: #b9b2d6;
  font-family: 'Iowan Old Style', 'Palatino Linotype', 'Songti SC', 'STSong', 'Noto Serif SC', 'SimSun', Georgia, serif;
  font-size: 12px;
  font-style: italic;
  line-height: 1.75;
  text-align: center;
  white-space: pre-wrap;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 4;
}

.attributes {
  display: grid;
  gap: 5px;
  width: 100%;
  margin-top: 12px;
  padding: 8px 10px;
  border: 1px solid rgba(176, 160, 235, 0.14);
  border-radius: 8px;
  background: rgba(0, 0, 0, 0.22);
}

.attribute {
  display: grid;
  grid-template-columns: 54px minmax(0, 1fr) 22px;
  align-items: center;
  gap: 7px;
  color: #8a83ad;
  font-size: 8px;
}

.attribute span {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.attribute i {
  display: block;
  height: 3px;
  overflow: hidden;
  border-radius: 999px;
  background: rgba(176, 160, 235, 0.16);
}

.attribute i b {
  display: block;
  height: 100%;
  border-radius: inherit;
  background: #f0d9a0;
}

.attribute em {
  color: #8a83ad;
  font-size: 8px;
  font-style: normal;
  text-align: right;
}

.tags {
  display: flex;
  flex-wrap: wrap;
  justify-content: center;
  gap: 5px;
  width: 100%;
  margin-top: 10px;
}

.tags span {
  padding: 3px 8px;
  border: 1px solid rgba(217, 183, 120, 0.34);
  border-radius: 6px;
  background: rgba(217, 183, 120, 0.14);
  color: #f0d9a0;
  font-size: 9px;
}

.pmeta {
  margin-top: auto;
  padding-top: 12px;
  color: #625c85;
  font-family: 'IBM Plex Mono', 'SFMono-Regular', Consolas, monospace;
  font-size: 8px;
  letter-spacing: 0.05em;
  text-align: center;
}

.pfoot {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  width: 100%;
  margin-top: 6px;
  color: #625c85;
  font-family: 'IBM Plex Mono', 'SFMono-Regular', Consolas, monospace;
  font-size: 8px;
  letter-spacing: 0.2em;
  text-align: center;
}

.watermark {
  color: #8a83ad;
  letter-spacing: 0.12em;
}

.layout-long,
.layout-poster {
  padding: 28px 22px 20px;
}

.layout-long {
  min-height: 600px;
}

.layout-poster {
  min-height: 560px;
}

.layout-long .part,
.layout-poster .part {
  width: 156px;
  height: 156px;
  margin: 18px 0 12px;
}

.layout-long .pname,
.layout-poster .pname {
  font-size: 28px;
}

.layout-long .pquote,
.layout-poster .pquote {
  font-size: 13px;
  -webkit-line-clamp: 8;
}

.layout-poster .avatar {
  width: 68px;
  height: 68px;
  font-size: 26px;
}

@media (max-width: 360px) {
  .share-card {
    min-height: 440px;
    padding: 20px 16px 16px;
  }

  .part {
    width: 112px;
    height: 112px;
  }

  .pname {
    font-size: 21px;
  }
}
</style>
