import request from '@/utils/request'

export function getProfile() {
  return request.get('/student/profile')
}

export function updateProfile(data: any) {
  return request.put('/student/profile', data)
}

export function getDashboard() {
  return request.get('/student/dashboard')
}

export function registerDestination(data: {
  destinationType: string
  companyName?: string
  position?: string
  salary?: string
  city?: string
  industry?: string
}) {
  return request.post('/student/employment-destination', data)
}
