export const EVENT_TYPES = [
  { value: 'POLITICS', label: '政治', color: '#7c3aed', icon: '⚖' },
  { value: 'WAR', label: '战争', color: '#dc2626', icon: '⚔' },
  { value: 'DISASTER', label: '灾害', color: '#ea580c', icon: '⚠' },
  { value: 'CHARACTER', label: '人物', color: '#0ea5e9', icon: '◉' },
  { value: 'MYSTERY', label: '谜团', color: '#0891b2', icon: '◈' },
  { value: 'DAILY', label: '日常', color: '#64748b', icon: '·' },
  { value: 'OTHER', label: '其他', color: '#94a3b8', icon: '◇' }
]

export const EVENT_TYPE_MAP = Object.fromEntries(EVENT_TYPES.map((item) => [item.value, item]))

export function eventTypeMeta(type) {
  return EVENT_TYPE_MAP[type] || EVENT_TYPE_MAP.OTHER
}

export function importanceText(value) {
  return value === 2 ? '核心' : value === 1 ? '重要' : '普通'
}

export function eventYearLabel(event, world) {
  const calendar = world?.calendarName ? ` ${world.calendarName}` : ''
  return `${event.calendarYear}${calendar}`
}

export function eventDateLabel(event, world) {
  return [eventYearLabel(event, world), event.displayDate].filter(Boolean).join(' · ')
}
