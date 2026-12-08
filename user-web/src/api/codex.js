import request from '@/utils/request'

export function listCodex(worldId, params = {}) {
  return request.get(`/user/worlds/${worldId}/codex-entries`, { params })
}

export function getCodexFacets(worldId) {
  return request.get(`/user/worlds/${worldId}/codex-facets`)
}

export function createCodex(worldId, data) {
  return request.post(`/user/worlds/${worldId}/codex-entries`, data)
}

export function updateCodex(id, data) {
  return request.put(`/user/codex-entries/${id}`, data)
}

export function deleteCodex(id) {
  return request.delete(`/user/codex-entries/${id}`)
}
