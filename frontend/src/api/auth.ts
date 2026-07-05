import request from '@/utils/request'

export interface LoginData {
  username: string
  password: string
  loginType?: string
}

export interface RegisterData {
  username: string
  password: string
  confirmPassword: string
  userType: 'student' | 'enterprise'
  realName?: string
  phone?: string
  email?: string
  studentNo?: string
  collegeId?: number
  majorId?: number
  grade?: string
  enrollmentYear?: number
  companyName?: string
  creditCode?: string
  contactName?: string
  contactPhone?: string
  licenseUrl?: string
}

export interface CaptchaData {
  target: string
  type: 'register' | 'forgot' | 'bind'
}

export interface ForgotPasswordData {
  phone: string
  code: string
  newPassword: string
  confirmPassword: string
}

export interface ChangePasswordData {
  oldPassword: string
  newPassword: string
  confirmPassword: string
}

export function register(data: RegisterData) {
  return request.post('/auth/register', data)
}

export function login(data: LoginData) {
  return request.post('/auth/login', data)
}

export function refreshToken(refreshToken: string) {
  return request.post('/auth/refresh', { refreshToken })
}

export function sendCaptcha(target: string, type: string) {
  return request.post('/auth/captcha/send', { target, type })
}

export function forgotPassword(data: ForgotPasswordData) {
  return request.post('/auth/forgot-password', data)
}

export function changePassword(data: ChangePasswordData) {
  return request.put('/auth/password', data)
}
