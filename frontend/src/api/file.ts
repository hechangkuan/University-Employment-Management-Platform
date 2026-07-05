import request from '@/utils/request'

export function uploadFile(file: File, bucket?: string) {
  const formData = new FormData()
  formData.append('file', file)
  if (bucket) {
    formData.append('bucket', bucket)
  }
  return request.post('/files/upload', formData, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}

export function getPresignedUrl(fileUrl: string, expires: number = 3600) {
  return request.get('/files/presigned-url', { params: { fileUrl, expires } })
}
