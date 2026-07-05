import request from '@/utils/request'

export function getColleges() {
  return request.get('/common/colleges')
}

export function getMajors(college?: string) {
  return request.get('/common/majors', { params: { college } })
}

export function uploadFile(file: File) {
  const formData = new FormData()
  formData.append('file', file)
  return request.post('/upload/file', formData, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}
