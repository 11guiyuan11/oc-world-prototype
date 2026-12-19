import request from '@/utils/request'

export function getPaymentConfig() {
  return request.get('/public/payments/config')
}

export function createPaymentOrder(data, idempotencyKey) {
  return request.post('/user/payments/orders', data, {
    headers: { 'Idempotency-Key': idempotencyKey }
  })
}

export function getPaymentOrder(orderNo) {
  return request.get(`/user/payments/orders/${encodeURIComponent(orderNo)}`)
}

export function resumePaymentOrder(orderNo) {
  return request.post(`/user/payments/orders/${encodeURIComponent(orderNo)}/pay`)
}

export function listPaymentOrders(params = {}) {
  return request.get('/user/payments/orders', { params })
}
