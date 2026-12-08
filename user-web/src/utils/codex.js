export const CODEX_CATEGORIES = ['角色', '地点', '组织', '物品', '种族', '术语']

export const CODEX_CATEGORY_META = {
  角色: { color: '#7c3aed', soft: '#f5f3ff', icon: '人' },
  地点: { color: '#0891b2', soft: '#ecfeff', icon: '⌖' },
  组织: { color: '#ea580c', soft: '#fff7ed', icon: '⌘' },
  物品: { color: '#d97706', soft: '#fffbeb', icon: '◇' },
  种族: { color: '#059669', soft: '#ecfdf5', icon: '✧' },
  术语: { color: '#475569', soft: '#f8fafc', icon: '§' }
}

export function categoryMeta(category) {
  return CODEX_CATEGORY_META[category] || { color: '#64748b', soft: '#f8fafc', icon: '▤' }
}

export function excerpt(text, max = 120) {
  if (!text) return ''
  const normalized = String(text).replace(/\s+/g, ' ').trim()
  return normalized.length > max ? `${normalized.slice(0, max)}…` : normalized
}
