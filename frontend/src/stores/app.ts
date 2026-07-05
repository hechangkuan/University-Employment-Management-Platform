import { defineStore } from 'pinia'
import { ref } from 'vue'
import { listNotifications, getUnreadCount, markAsRead, markAllAsRead } from '@/api/notification'

export interface Notification {
  id: number
  type: string
  title: string
  content: string
  isRead: boolean
  relatedId?: number
  createdAt: string
}

export const useAppStore = defineStore('app', () => {
  const sidebarCollapsed = ref(false)
  const notifications = ref<Notification[]>([])
  const unreadCount = ref(0)

  function toggleSidebar() {
    sidebarCollapsed.value = !sidebarCollapsed.value
  }

  async function fetchNotifications(params?: { page?: number; pageSize?: number }) {
    try {
      const res = await listNotifications(params || { page: 1, pageSize: 20 })
      const data = res.data || res
      notifications.value = data.records || data.list || data
      return data
    } catch (error) {
      return null
    }
  }

  async function fetchUnreadCount() {
    try {
      const res = await getUnreadCount()
      const data = res.data || res
      unreadCount.value = typeof data === 'number' ? data : data.count || 0
      return unreadCount.value
    } catch (error) {
      return 0
    }
  }

  async function readNotification(id: number) {
    try {
      await markAsRead(id)
      const notification = notifications.value.find(n => n.id === id)
      if (notification) {
        notification.isRead = true
      }
      if (unreadCount.value > 0) {
        unreadCount.value--
      }
    } catch (error) {
      // Silently handle
    }
  }

  async function readAllNotifications() {
    try {
      await markAllAsRead()
      notifications.value.forEach(n => {
        n.isRead = true
      })
      unreadCount.value = 0
    } catch (error) {
      // Silently handle
    }
  }

  return {
    sidebarCollapsed,
    notifications,
    unreadCount,
    toggleSidebar,
    fetchNotifications,
    fetchUnreadCount,
    readNotification,
    readAllNotifications
  }
})
