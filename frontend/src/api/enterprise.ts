import request from '@/utils/request'

// Profile
export function getProfile() {
  return request.get('/enterprise/profile')
}

export function updateProfile(data: any) {
  return request.put('/enterprise/profile', data)
}

// Dashboard
export function getDashboard() {
  return request.get('/enterprise/dashboard')
}

// Position management
export function listPositions(params?: any) {
  return request.get('/enterprise/positions', { params })
}

export function createPosition(data: any) {
  return request.post('/enterprise/positions', data)
}

export function updatePosition(id: number, data: any) {
  return request.put(`/enterprise/positions/${id}`, data)
}

export function offlinePosition(id: number) {
  return request.put(`/enterprise/positions/${id}/offline`)
}

export function republishPosition(id: number) {
  return request.put(`/enterprise/positions/${id}/republish`)
}

// Application management
export function listApplications(params?: any) {
  return request.get('/enterprise/applications', { params })
}

export function updateApplicationStatus(id: number, status: string, remark?: string) {
  return request.put(`/enterprise/applications/${id}/status`, { status, remark })
}

// Interview management
export function listInterviews(params?: any) {
  return request.get('/enterprise/interviews', { params })
}

export function scheduleInterview(data: any) {
  return request.post('/enterprise/interviews', data)
}

export function batchScheduleInterviews(data: any) {
  return request.post('/enterprise/interviews/batch', data)
}

export function getInterviewCalendar(start: string, end: string) {
  return request.get('/enterprise/interviews/calendar', { params: { start, end } })
}

export function submitFeedback(id: number, data: any) {
  return request.put(`/enterprise/interviews/${id}/feedback`, data)
}

// Offer management
export function listOffers(params?: any) {
  return request.get('/enterprise/offers', { params })
}

export function sendOffer(data: any) {
  return request.post('/enterprise/offers', data)
}

// Recruit plans
export function listRecruitPlans(params?: any) {
  return request.get('/enterprise/recruit-plans', { params })
}

export function createRecruitPlan(data: any) {
  return request.post('/enterprise/recruit-plans', data)
}

export function updateRecruitPlan(id: number, data: any) {
  return request.put(`/enterprise/recruit-plans/${id}`, data)
}

export function deleteRecruitPlan(id: number) {
  return request.delete(`/enterprise/recruit-plans/${id}`)
}

// Public info
export function getPublicInfo(id: number) {
  return request.get(`/enterprise/${id}/public`)
}

// Job fair registration
export function registerJobFair(fairId: number) {
  return request.post(`/enterprise/job-fairs/${fairId}/register`)
}
