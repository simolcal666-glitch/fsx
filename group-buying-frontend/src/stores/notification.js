import { defineStore } from 'pinia'
import { ref } from 'vue'
import * as notificationApi from '@/api/notification'

export const useNotificationStore = defineStore('notification', () => {
  const unreadCount = ref(0)
  const list = ref([])

  async function fetchUnreadCount() {
    try {
      const res = await notificationApi.getUnreadCount()
      unreadCount.value = res?.count ?? res ?? 0
    } catch { unreadCount.value = 0 }
  }

  async function fetchList(params = { page: 1, size: 20 }) {
    try {
      const res = await notificationApi.getNotifications(params)
      list.value = res.records || res.list || res || []
    } catch { list.value = [] }
  }

  async function markRead(id) {
    await notificationApi.markRead(id)
    await fetchUnreadCount()
  }

  async function markAllRead() {
    await notificationApi.markAllRead()
    unreadCount.value = 0
  }

  return { unreadCount, list, fetchUnreadCount, fetchList, markRead, markAllRead }
})
