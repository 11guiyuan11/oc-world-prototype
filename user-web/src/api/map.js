import request from '@/utils/request'

export function getWorldMap(worldId) {
  return request.get(`/user/worlds/${worldId}/map`)
}

export function listMapNodes(worldId) {
  return request.get(`/user/worlds/${worldId}/map-nodes`)
}

export function getMapNode(id) {
  return request.get(`/user/map-nodes/${id}`)
}

export function createMapNode(worldId, data) {
  return request.post(`/user/worlds/${worldId}/map-nodes`, data)
}

export function updateMapNode(id, data) {
  return request.put(`/user/map-nodes/${id}`, data)
}

export function addMapMarker(nodeId, data) {
  return request.post(`/user/map-nodes/${nodeId}/markers`, data)
}

export function updateMapMarker(id, data) {
  return request.put(`/user/markers/${id}`, data)
}

export function deleteMapMarker(id) {
  return request.delete(`/user/markers/${id}`)
}

export function addMapShape(nodeId, data) {
  return request.post(`/user/map-nodes/${nodeId}/shapes`, data)
}

export function updateMapShape(id, data) {
  return request.put(`/user/shapes/${id}`, data)
}

export function deleteMapShape(id) {
  return request.delete(`/user/shapes/${id}`)
}

export function addMapRoute(nodeId, data) {
  return request.post(`/user/map-nodes/${nodeId}/routes`, data)
}

export function updateMapRoute(id, data) {
  return request.put(`/user/routes/${id}`, data)
}

export function deleteMapRoute(id) {
  return request.delete(`/user/routes/${id}`)
}

export function getMapHistory(nodeId) {
  return request.get(`/user/map-nodes/${nodeId}/history`)
}

export function restoreMapHistory(nodeId, historyId) {
  return request.post(`/user/map-nodes/${nodeId}/history/${historyId}/restore`)
}
