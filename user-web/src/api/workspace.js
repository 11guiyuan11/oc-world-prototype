import request from '@/utils/request'

export function listWorkspaces() {
  return request.get('/user/workspaces')
}
