import request from '@/utils/request'

export function checkConsistency(worldId, text, options = {}) {
  return request.post('/user/ai/consistency-checks', { worldId, text, ...options })
}

export function askInspiration(worldId, prompt, characterId) {
  return request.post('/user/ai/inspirations', { worldId, prompt, characterId })
}

export function getAiUsage(params) {
  return request.get('/user/ai/usage', { params })
}

export function generateTimelineDrafts(data) {
  return request.post('/user/ai/timeline-drafts', data)
}
