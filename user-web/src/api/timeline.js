import request from '@/utils/request'

export function listTimeline(worldId, params = {}) {
  return request.get(`/user/worlds/${worldId}/timeline-events`, { params })
}

export function getTimelineEvent(id) {
  return request.get(`/user/timeline-events/${id}`)
}

export function createTimelineEvent(worldId, data) {
  return request.post(`/user/worlds/${worldId}/timeline-events`, data)
}

export function updateTimelineEvent(id, data) {
  return request.put(`/user/timeline-events/${id}`, data)
}

export function deleteTimelineEvent(id) {
  return request.delete(`/user/timeline-events/${id}`)
}

export function getTimelineHistory(id) {
  return request.get(`/user/timeline-events/${id}/history`)
}

export function restoreTimelineHistory(id, historyId) {
  return request.post(`/user/timeline-events/${id}/history/${historyId}/restore`)
}

export function listTimelineEras(worldId) {
  return request.get(`/user/worlds/${worldId}/timeline-eras`)
}

export function createTimelineEra(worldId, data) {
  return request.post(`/user/worlds/${worldId}/timeline-eras`, data)
}

export function updateTimelineEra(id, data) {
  return request.put(`/user/timeline-eras/${id}`, data)
}

export function deleteTimelineEra(id) {
  return request.delete(`/user/timeline-eras/${id}`)
}

export function getTimelineShare(worldId) {
  return request.get(`/user/worlds/${worldId}/timeline-share`)
}

export function saveTimelineShare(worldId, data) {
  return request.put(`/user/worlds/${worldId}/timeline-share`, data)
}

export function getPublicTimeline(slug) {
  return request.get(`/public/timelines/${slug}`)
}
