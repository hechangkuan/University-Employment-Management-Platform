import request from '@/utils/request'

export function listCooperations(params?: { page?: number; pageSize?: number; status?: string }) {
  return request.get('/admin/cooperations', { params })
}

export function applyCooperation(data: {
  enterpriseId?: number
  cooperationType: string
  description: string
  contactName: string
  contactPhone: string
  contactEmail: string
  attachments?: string[]
}) {
  return request.post('/enterprise/cooperations', data)
}

export function auditCooperation(id: number, data: { status: string; rejectReason?: string }) {
  return request.put(`/admin/cooperations/${id}/audit`, data)
}
