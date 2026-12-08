import request from '@/utils/request'

export function pageWorlds(params) {
  return request.get('/user/worlds', { params })
}

export function getWorld(id) {
  return request.get(`/user/worlds/${id}`)
}

export function createWorld(data) {
  return request.post('/user/worlds', data)
}

export function updateWorld(id, data) {
  return request.put(`/user/worlds/${id}`, data)
}

export function deleteWorld(id) {
  return request.delete(`/user/worlds/${id}`)
}
