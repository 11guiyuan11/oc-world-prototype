import request from '@/utils/request'

export function listRelations(worldId) {
  return request.get(`/user/worlds/${worldId}/relations`)
}

export function createRelation(worldId, data) {
  return request.post(`/user/worlds/${worldId}/relations`, data)
}

export function updateRelation(id, data) {
  return request.put(`/user/relations/${id}`, data)
}

export function deleteRelation(id) {
  return request.delete(`/user/relations/${id}`)
}

export function getRelationLayout(worldId, scope = 'TEAM', view = '3D') {
  return request.get(`/user/worlds/${worldId}/relation-layout`, { params: { scope, view } })
}

export function saveRelationLayout(worldId, data, scope = 'TEAM', view = '3D') {
  return request.put(`/user/worlds/${worldId}/relation-layout`, data, { params: { scope, view } })
}

export function resetRelationLayout(worldId, scope = 'TEAM', view = '3D') {
  return request.delete(`/user/worlds/${worldId}/relation-layout`, { params: { scope, view } })
}

export function getRelationLayoutHistory(worldId, scope = 'TEAM', view = '3D') {
  return request.get(`/user/worlds/${worldId}/relation-layout/history`, { params: { scope, view } })
}

export function restoreRelationLayout(worldId, historyId, scope = 'TEAM', view = '3D') {
  return request.post(`/user/worlds/${worldId}/relation-layout/history/${historyId}/restore`, null, {
    params: { scope, view }
  })
}
