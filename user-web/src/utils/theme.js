const FALLBACK = '#7c3aed'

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

export function themeVars(value) {
  const color = normalizeHex(value)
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
