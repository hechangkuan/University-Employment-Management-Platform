import request from '@/utils/request'

export function listJobFairs(params?: any) {
  return request.get('/job-fairs', { params })
}

export function getJobFairDetail(id: number) {
  return request.get(`/job-fairs/${id}`)
}

export function registerEnterpriseForFair(fairId: number) {
  return request.post(`/enterprise/job-fairs/${fairId}/register`)
}

export function registerStudentForFair(fairId: number) {
  return request.post(`/student/job-fairs/${fairId}/register`)
}

export function createJobFair(data: any) {
  return request.post('/admin/job-fairs', data)
}

export function updateJobFairStatus(fairId: number, status: number) {
  return request.put(`/admin/job-fairs/${fairId}/status`, { status })
}

export function auditParticipant(fairId: number, participantId: number, auditStatus: number) {
  return request.put(`/admin/job-fairs/${fairId}/participants/${participantId}/audit`, { auditStatus })
}
