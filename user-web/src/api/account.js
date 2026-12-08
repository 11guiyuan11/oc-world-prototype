import request from '@/utils/request'

export function getAccount() {
  return request.get('/user/account')
}

export function updateProfile(data) {
  return request.put('/user/account', data)
}

export function getCredits() {
  return request.get('/user/credits')
}

export function getCreditLedger(params) {
  return request.get('/user/credits/ledger', { params })
}
