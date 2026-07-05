import request from '@/utils/request'

export function listResumes(params?: any) {
  return request.get('/resumes', { params })
}

export function getResume(id: number) {
  return request.get(`/resumes/${id}`)
}

export function createResume(data: any) {
  return request.post('/resumes', data)
}

export function updateResume(id: number, data: any) {
  return request.put(`/resumes/${id}`, data)
}

export function setDefaultResume(id: number) {
  return request.put(`/resumes/${id}/default`)
}

export function deleteResume(id: number) {
  return request.delete(`/resumes/${id}`)
}

export function addEducation(resumeId: number, data: any) {
  return request.post(`/resumes/${resumeId}/educations`, data)
}

export function updateEducation(resumeId: number, eduId: number, data: any) {
  return request.put(`/resumes/${resumeId}/educations/${eduId}`, data)
}

export function deleteEducation(resumeId: number, eduId: number) {
  return request.delete(`/resumes/${resumeId}/educations/${eduId}`)
}

export function addExperience(resumeId: number, data: any) {
  return request.post(`/resumes/${resumeId}/experiences`, data)
}

export function updateExperience(resumeId: number, expId: number, data: any) {
  return request.put(`/resumes/${resumeId}/experiences/${expId}`, data)
}

export function deleteExperience(resumeId: number, expId: number) {
  return request.delete(`/resumes/${resumeId}/experiences/${expId}`)
}

export function addProject(resumeId: number, data: any) {
  return request.post(`/resumes/${resumeId}/projects`, data)
}

export function updateProject(resumeId: number, projId: number, data: any) {
  return request.put(`/resumes/${resumeId}/projects/${projId}`, data)
}

export function deleteProject(resumeId: number, projId: number) {
  return request.delete(`/resumes/${resumeId}/projects/${projId}`)
}

export function updateSkills(resumeId: number, skills: string[]) {
  return request.put(`/resumes/${resumeId}/skills`, { skills })
}

export function getCompleteness(resumeId: number) {
  return request.get(`/resumes/${resumeId}/completeness`)
}

export function ocrParse(file: FormData) {
  return request.post('/resumes/ocr-parse', file, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}

export function exportPdf(resumeId: number) {
  return request.get(`/resumes/${resumeId}/export-pdf`, { responseType: 'blob' })
}
