/**
 * 游戏化等级 / 成就推导
 *
 * 全部数值来自后端真实聚合字段，不做任何虚构：
 *   AccountVO  -> worldCount / characterCount / workspaceCount / storageUsed / storageLimit / planCode
 *   世界详情   -> 角色数、置顶数、头像数、关系数、事件数、图鉴数、地图标记数
 */

const RANK_TITLES = [
  { min: 1, title: '见习造物者' },
  { min: 3, title: '造物师' },
  { min: 6, title: '织梦人' },
  { min: 10, title: '筑界者' },
  { min: 16, title: '创世主' }
]

/** 每级所需经验随等级递增：第 n 级需要 200 + 60 * (n - 1) */
function needForLevel(level) {
  return 200 + 60 * (level - 1)
}

/** 创作量折算经验：世界 40 / 角色 12 / 工作区 30 */
export function computeXp({ worldCount = 0, characterCount = 0, workspaceCount = 0 } = {}) {
  return worldCount * 40 + characterCount * 12 + workspaceCount * 30
}

export function levelFromXp(xp) {
  let level = 1
  let rest = Math.max(0, Math.floor(xp))
  let need = needForLevel(level)
  while (rest >= need) {
    rest -= need
    level += 1
    need = needForLevel(level)
  }
  const title = [...RANK_TITLES].reverse().find((item) => level >= item.min)?.title || '见习造物者'
  return {
    level,
    title,
    current: rest,
    need,
    percent: Math.round((rest / need) * 100)
  }
}

export function accountProgress(account) {
  const source = {
    worldCount: Number(account?.worldCount || 0),
    characterCount: Number(account?.characterCount || 0),
    workspaceCount: Number(account?.workspaceCount || 0)
  }
  const xp = computeXp(source)
  return { ...levelFromXp(xp), xp, source }
}

const MB = 1024 * 1024

function medal(key, name, icon, rarity, unlocked, hint) {
  return { key, name, icon, rarity, unlocked: Boolean(unlocked), hint }
}

/** 全局成就：由账户聚合字段判定 */
export function accountAchievements(account) {
  const worldCount = Number(account?.worldCount || 0)
  const characterCount = Number(account?.characterCount || 0)
  const workspaceCount = Number(account?.workspaceCount || 0)
  const used = Number(account?.storageUsed || 0)
  const limit = Number(account?.storageLimit || 0)
  const ratio = limit > 0 ? used / limit : 0

  return [
    medal('first-world', '启程', '🌱', 'common', worldCount >= 1, '创建第一个世界'),
    medal('three-worlds', '世界建筑师', '🏛️', 'rare', worldCount >= 3, '拥有 3 个世界'),
    medal('ten-worlds', '造物主', '👑', 'legend', worldCount >= 10, '拥有 10 个世界'),
    medal('ten-chars', '捏泥人', '🎭', 'common', characterCount >= 10, '累计 10 位角色'),
    medal('fifty-chars', '角色宗师', '🕸️', 'epic', characterCount >= 50, '累计 50 位角色'),
    medal('team', '协作者', '🤝', 'rare', workspaceCount >= 2, '加入或创建 2 个工作区'),
    medal('storage', '收藏家', '📦', 'rare', used >= 50 * MB, '存储用量达到 50 MB'),
    medal('storage-full', '满仓', '🔮', 'legend', ratio >= 0.8, '存储用量达到上限的 80%'),
    medal('lifetime', '买断支持者', '💎', 'epic', account?.planCode === 'LIFETIME', '升级到买断版')
  ]
}

/** 世界内成就：由该世界真实计数判定 */
export function worldAchievements({ facets, overview } = {}) {
  const total = Number(facets?.total || 0)
  const pinned = Number(facets?.pinned || 0)
  const withAvatar = Number(facets?.withAvatar || 0)
  const relations = Number(overview?.relations || 0)
  const events = Number(overview?.events || 0)
  const codex = Number(overview?.codex || 0)
  const markers = Number(overview?.markers || 0)

  return [
    medal('roster', '档案起步', '🌱', 'common', total >= 1, '创建第一位角色'),
    medal('roster-10', '角色阵容', '🎭', 'rare', total >= 10, '角色达到 10 位'),
    medal('avatar-all', '形象完整', '🖼️', 'epic', total > 0 && withAvatar >= total, '所有角色都有头像'),
    medal('pin-3', '核心人物', '⭐', 'rare', pinned >= 3, '置顶 3 位角色'),
    medal('rel-10', '关系织网', '🕸️', 'common', relations >= 10, '连接 10 条关系'),
    medal('rel-50', '关系密网', '🔗', 'epic', relations >= 50, '连接 50 条关系'),
    medal('event-10', '编年史官', '⏳', 'rare', events >= 10, '记录 10 个事件'),
    medal('codex-10', '设定沉淀', '📖', 'rare', codex >= 10, '沉淀 10 条图鉴'),
    medal('map-5', '地图绘制', '🗺️', 'epic', markers >= 5, '标注 5 个地图地点')
  ]
}

export function achievementSummary(list = []) {
  const unlocked = list.filter((item) => item.unlocked)
  const byRarity = (rarity) => unlocked.filter((item) => item.rarity === rarity).length
  return {
    total: list.length,
    unlocked: unlocked.length,
    legend: byRarity('legend'),
    epic: byRarity('epic'),
    rare: byRarity('rare'),
    common: byRarity('common'),
    next: list.find((item) => !item.unlocked) || null
  }
}
