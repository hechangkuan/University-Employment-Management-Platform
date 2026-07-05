import request from '@/utils/request'

export function listAnnouncements(params?: { page?: number; size?: number }) {
  return request.get('/announcements', { params })
}

export function getAnnouncement(id: number) {
  return request.get(`/announcements/${id}`)
}
