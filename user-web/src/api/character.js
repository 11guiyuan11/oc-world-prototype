import request from '@/utils/request'

export function pageCharacters(worldId, params) {
  return request.get(`/user/worlds/${worldId}/characters`, { params })
}

export function getCharacter(id) {
  return request.get(`/user/characters/${id}`)
}

export function getCharacterProfile(id) {
  return request.get(`/user/characters/${id}/profile`)
}

export function getCharacterFacets(worldId) {
  return request.get(`/user/worlds/${worldId}/character-facets`)
}

export function createCharacter(worldId, data) {
  return request.post(`/user/worlds/${worldId}/characters`, data)
}

export function updateCharacter(id, data) {
  return request.put(`/user/characters/${id}`, data)
}

export function deleteCharacter(id) {
  return request.delete(`/user/characters/${id}`)
}
