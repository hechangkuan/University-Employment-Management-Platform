import request from '@/utils/request'

// Dashboard
export function getDashboard() {
  return request.get('/admin/analytics/dashboard')
}

// Enterprise audit
export function listPendingEnterprises(params?: any) {
  return request.get('/admin/audit/enterprises', { params })
}

export function auditEnterprise(id: number, data: { status: string; rejectReason?: string }) {
  return request.put(`/admin/audit/enterprises/${id}`, data)
}

// Position audit
export function listPendingPositions(params?: any) {
  return request.get('/admin/audit/positions', { params })
}

export function auditPosition(id: number, data: { status: string; rejectReason?: string }) {
  return request.put(`/admin/audit/positions/${id}`, data)
}

// Audit logs
export function getAuditLogs(params?: any) {
  return request.get('/admin/audit/records', { params })
}

// Job fair management
export function createJobFair(data: any) {
  return request.post('/admin/job-fairs', data)
}

export function updateJobFairStatus(id: number, status: string) {
  return request.put(`/admin/job-fairs/${id}/status`, { status })
}

export function auditParticipant(fairId: number, participantId: number, status: string) {
  return request.put(`/admin/job-fairs/${fairId}/participants/${participantId}/audit`, { status })
}

// Announcement management
export function listAnnouncements(params?: any) {
  return request.get('/admin/announcements', { params })
}

export function createAnnouncement(data: any) {
  return request.post('/admin/announcements', data)
}

export function updateAnnouncement(id: number, data: any) {
  return request.put(`/admin/announcements/${id}`, data)
}

export function toggleTop(id: number) {
  return request.put(`/admin/announcements/${id}/top`)
}

export function offlineAnnouncement(id: number) {
  return request.put(`/admin/announcements/${id}/offline`)
}

// Data analytics
export function getEmploymentRate(params?: any) {
  return request.get('/admin/analytics/employment-rate', { params })
}

export function getDestinationDistribution(params?: any) {
  return request.get('/admin/analytics/destination-distribution', { params })
}

export function getSalaryDistribution(params?: any) {
  return request.get('/admin/analytics/salary-distribution', { params })
}

export function getTrend(params?: any) {
  return request.get('/admin/analytics/trend', { params })
}

export function exportReport(type: string, format: string) {
  return request.get(`/admin/analytics/export`, {
    params: { type, format },
    responseType: 'blob'
  })
}

export function generateReport(year: number) {
  return request.post('/admin/analytics/generate-report', { year })
}

// Cooperation management
export function listCooperations(params?: any) {
  return request.get('/admin/cooperations', { params })
}

export function auditCooperation(id: number, data: { status: string; rejectReason?: string }) {
  return request.put(`/admin/cooperations/${id}/audit`, data)
}
