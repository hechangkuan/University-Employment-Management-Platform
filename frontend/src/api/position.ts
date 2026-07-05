import request from '@/utils/request'

export function searchPositions(params: any) {
  return request.get('/positions', { params })
}

export function getRecommended() {
  return request.get('/positions/recommended')
}

export function getSmartRecommend() {
  return request.get('/positions/smart-recommend')
}

export function getPositionDetail(id: number) {
  return request.get(`/positions/${id}`)
}

export function getCategories() {
  return request.get('/position-categories')
}

export function bookmarkPosition(id: number) {
  return request.post(`/student/bookmarks/${id}`)
}

export function unbookmarkPosition(id: number) {
  return request.delete(`/student/bookmarks/${id}`)
}

export function getBookmarks(params?: any) {
  return request.get('/student/bookmarks', { params })
}
