import request from '@/utils/request'

export interface UserProfile {
  userId: number
  username: string
  realName: string
  email: string
  phone: string
  avatar: string
  roleType: number
}

export function getUserProfile() {
  return request.get('/user/me')
}

export function updateProfile(data: Partial<UserProfile>) {
  return request.put('/user/profile', data)
}

export function uploadAvatar(file: File) {
  const formData = new FormData()
  formData.append('file', file)
  return request.post('/user/avatar', formData, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}
