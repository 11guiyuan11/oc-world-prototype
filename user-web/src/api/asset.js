import request from '@/utils/request'

export function uploadAsset(file, workspaceId, bizType) {
  const form = new FormData()
  form.append('file', file)
  form.append('workspaceId', workspaceId)
  form.append('bizType', bizType)
  return request.post('/user/assets/upload', form)
}

export function deleteAsset(id) {
  return request.delete(`/user/assets/${id}`)
}
