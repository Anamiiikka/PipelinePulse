import { defineStore } from 'pinia'
import { getUnreadCount } from '@/services/updates'

export const useUpdatesStore = defineStore('updates', {
  state() {
    return {
      unread: 0,
    }
  },
  actions: {
    async loadUnread() {
      try {
        const response = await getUnreadCount()
        this.unread = response.data.count
      } catch {
        this.unread = 0
      }
    },
  },
})
