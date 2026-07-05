import axios, { AxiosError, InternalAxiosRequestConfig, AxiosResponse } from 'axios'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getToken, removeToken, removeRefreshToken, removeUserInfo } from './auth'

const request = axios.create({
  baseURL: '/api',
  timeout: 30000,
  headers: {
    'Content-Type': 'application/json'
  }
})

// Request interceptor - attach Bearer token
request.interceptors.request.use(
  (config: InternalAxiosRequestConfig) => {
    const token = getToken()
    if (token && config.headers) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  (error: AxiosError) => {
    return Promise.reject(error)
  }
)

// Response interceptor - unwrap data and handle errors
request.interceptors.response.use(
  (response: AxiosResponse) => {
    const res = response.data
    if (res.code !== undefined && res.code !== 200) {
      ElMessage.error(res.message || 'Request failed')
      return Promise.reject(new Error(res.message || 'Request failed'))
    }
    return res
  },
  (error: AxiosError) => {
    if (error.response) {
      const status = error.response.status
      const data = error.response.data as any

      switch (status) {
        case 401:
          removeToken()
          removeRefreshToken()
          removeUserInfo()

          ElMessageBox.confirm(
            'Your session has expired. Please log in again.',
            'Session Expired',
            {
              confirmButtonText: 'Go to Login',
              cancelButtonText: 'Cancel',
              type: 'warning'
            }
          ).then(() => {
            window.location.href = '/login'
          })
          break
        case 403:
          ElMessage.error('You do not have permission to perform this action')
          break
        case 404:
          ElMessage.error('The requested resource was not found')
          break
        case 422:
          ElMessage.warning(data?.message || 'Validation failed')
          break
        case 429:
          ElMessage.error('Too many requests. Please try again later.')
          break
        case 500:
          ElMessage.error('Server error. Please try again later.')
          break
        default:
          ElMessage.error(data?.message || `Request failed with status ${status}`)
      }
    } else if (error.request) {
      ElMessage.error('Network error. Please check your connection.')
    } else {
      ElMessage.error('An unexpected error occurred')
    }

    return Promise.reject(error)
  }
)

export default request
