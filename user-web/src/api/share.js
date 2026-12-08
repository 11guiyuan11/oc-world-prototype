import request from '@/utils/request'

export function getShareCard(characterId) {
  return request.get(`/user/characters/${characterId}/share-card`)
}

export function saveShareCard(characterId, data) {
  return request.post(`/user/characters/${characterId}/share-card`, data)
}

export function getPublicShare(slug) {
  return request.get(`/public/shares/${slug}`)
}
