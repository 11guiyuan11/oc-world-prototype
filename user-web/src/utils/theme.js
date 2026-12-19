const FALLBACK = '#9b86c8'

export function normalizeHex(value) {
  const color = String(value || '').trim()
  return /^#[0-9a-fA-F]{6}$/.test(color) ? color : FALLBACK
}

export function hexToRgba(value, alpha = 1) {
  const hex = normalizeHex(value).slice(1)
  const r = parseInt(hex.slice(0, 2), 16)
  const g = parseInt(hex.slice(2, 4), 16)
  const b = parseInt(hex.slice(4, 6), 16)
  return `rgba(${r}, ${g}, ${b}, ${alpha})`
}

export function mixHex(value, target, weight) {
  const source = normalizeHex(value).slice(1)
  const other = normalizeHex(target).slice(1)
  const ratio = Math.min(Math.max(weight, 0), 1)
  const channel = (index) => {
    const a = parseInt(source.slice(index, index + 2), 16)
    const b = parseInt(other.slice(index, index + 2), 16)
    return Math.round(a * (1 - ratio) + b * ratio)
      .toString(16)
      .padStart(2, '0')
  }
  return `#${channel(0)}${channel(2)}${channel(4)}`
}

/** 保留色相，把饱和度封顶到低饱和区间（设计语言统一，不改变用户选的色相） */
export function muteHex(value, maxSaturation = 0.4) {
  const hex = normalizeHex(value).slice(1)
  const r = parseInt(hex.slice(0, 2), 16) / 255
  const g = parseInt(hex.slice(2, 4), 16) / 255
  const b = parseInt(hex.slice(4, 6), 16) / 255
  const max = Math.max(r, g, b)
  const min = Math.min(r, g, b)
  const delta = max - min
  const l = (max + min) / 2
  if (delta === 0) return normalizeHex(value)

  const s = delta / (1 - Math.abs(2 * l - 1))
  if (s <= maxSaturation) return normalizeHex(value)

  let h = 0
  if (max === r) h = ((g - b) / delta) % 6
  else if (max === g) h = (b - r) / delta + 2
  else h = (r - g) / delta + 4
  h = (h * 60 + 360) % 360

  const c = (1 - Math.abs(2 * l - 1)) * maxSaturation
  const x = c * (1 - Math.abs(((h / 60) % 2) - 1))
  const m = l - c / 2
  const [pr, pg, pb] =
    h < 60 ? [c, x, 0]
    : h < 120 ? [x, c, 0]
    : h < 180 ? [0, c, x]
    : h < 240 ? [0, x, c]
    : h < 300 ? [x, 0, c]
    : [c, 0, x]

  const channel = (v) =>
    Math.round(Math.min(Math.max(v + m, 0), 1) * 255)
      .toString(16)
      .padStart(2, '0')
  return `#${channel(pr)}${channel(pg)}${channel(pb)}`
}

export function themeVars(value) {
  const color = muteHex(normalizeHex(value))
  return {
    '--el-color-primary': color,
    '--el-color-primary-light-3': mixHex(color, '#ffffff', 0.3),
    '--el-color-primary-light-5': mixHex(color, '#ffffff', 0.5),
    '--el-color-primary-light-7': mixHex(color, '#ffffff', 0.7),
    '--el-color-primary-light-8': mixHex(color, '#ffffff', 0.8),
    '--el-color-primary-light-9': mixHex(color, '#ffffff', 0.9),
    '--el-color-primary-dark-2': mixHex(color, '#000000', 0.2)
  }
}
