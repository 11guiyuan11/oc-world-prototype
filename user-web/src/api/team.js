import request from '@/utils/request'

export function createTeam(data) {
  return request.post('/user/teams', data)
}

export function listMembers(workspaceId) {
  return request.get(`/user/workspaces/${workspaceId}/members`)
}

export function inviteMember(workspaceId, data) {
  return request.post(`/user/workspaces/${workspaceId}/invitations`, data)
}

export function acceptInvitation(token) {
  return request.post(`/user/invitations/${token}/accept`)
}

export function updateMemberRole(workspaceId, userId, role) {
  return request.put(`/user/workspaces/${workspaceId}/members/${userId}`, { role })
}

export function removeMember(workspaceId, userId) {
  return request.delete(`/user/workspaces/${workspaceId}/members/${userId}`)
}
