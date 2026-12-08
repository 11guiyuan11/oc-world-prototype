import request from '@/utils/request'

export function pageUsers(params) {
  return request.get('/admin/users', { params })
}

export function getUser(id) {
  return request.get(`/admin/users/${id}`)
}

export function updateUserStatus(id, status) {
  return request.put(`/admin/users/${id}/status`, { status })
}

export function resetUserPassword(id, newPassword) {
  return request.put(`/admin/users/${id}/password`, { newPassword })
}

export function grantLifetime(id) {
  return request.put(`/admin/users/${id}/grant-lifetime`)
}

export function grantCredits(id, points, remark) {
  return request.put(`/admin/users/${id}/credits`, { points, remark })
}

export function getDashboard() {
  return request.get('/admin/dashboard')
}
