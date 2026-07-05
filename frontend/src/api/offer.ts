import request from '@/utils/request'

export function listStudentOffers(params?: any) {
  return request.get('/student/offers', { params })
}

export function listEnterpriseOffers(params?: any) {
  return request.get('/enterprise/offers', { params })
}

export function sendOffer(data: any) {
  return request.post('/enterprise/offers', data)
}

export function acceptOffer(id: number) {
  return request.put(`/student/offers/${id}/accept`)
}

export function rejectOffer(id: number, reason?: string) {
  return request.put(`/student/offers/${id}/reject`, { reason })
}

export function compareOffers(ids: number[]) {
  return request.post('/student/offers/compare', ids)
}
