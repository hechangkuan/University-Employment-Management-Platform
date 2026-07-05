import request from '@/utils/request'

export function listStudentInterviews(params?: any) {
  return request.get('/student/interviews', { params })
}

export function listEnterpriseInterviews(params?: any) {
  return request.get('/enterprise/interviews', { params })
}

export function getStudentInterviewCalendar(startDate: string, endDate: string) {
  return request.get('/student/interviews/calendar', { params: { startDate, endDate } })
}

export function getEnterpriseInterviewCalendar(startDate: string, endDate: string) {
  return request.get('/enterprise/interviews/calendar', { params: { startDate, endDate } })
}

export function confirmInterview(id: number) {
  return request.put(`/student/interviews/${id}/confirm`)
}

export function rejectInterview(id: number, reason?: string) {
  return request.put(`/student/interviews/${id}/reject`, { reason })
}

export function scheduleInterview(data: any) {
  return request.post('/enterprise/interviews', data)
}

export function batchScheduleInterviews(data: any) {
  return request.post('/enterprise/interviews/batch', data)
}

export function submitFeedback(id: number, data: any) {
  return request.put(`/enterprise/interviews/${id}/feedback`, data)
}

export function rateInterview(id: number, data: any) {
  return request.post(`/student/interviews/${id}/rating`, data)
}
