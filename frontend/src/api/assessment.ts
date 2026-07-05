import request from '@/utils/request'

export function listAssessments(params?: any) {
  return request.get('/assessments', { params })
}

export function startAssessment(id: number) {
  return request.post(`/assessments/${id}/start`)
}

export function submitAssessment(id: number, answers: Record<number, string>) {
  return request.post(`/assessments/${id}/submit`, answers)
}

export function getAssessmentResult(id: number) {
  return request.get(`/assessments/${id}/result`)
}
