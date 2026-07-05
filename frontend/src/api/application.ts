import request from '@/utils/request'

export function apply(data: any) {
  return request.post('/applications', data)
}

export function listStudentApplications(params: any) {
  return request.get('/student/applications', { params })
}

export function listEnterpriseApplications(params: any) {
  return request.get('/enterprise/applications', { params })
}

export function withdrawApplication(id: number) {
  return request.put(`/student/applications/${id}/withdraw`)
}

export function updateApplicationStatus(id: number, data: any) {
  return request.put(`/enterprise/applications/${id}/status`, data)
}
