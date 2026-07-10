import { create } from 'zustand';
import { notificationsApi, type Notification } from '@/lib/api/notifications';

interface NotificationState {
  notifications: Notification[];
  unreadCount: number;
  loading: boolean;

  // Actions
  fetchNotifications: () => Promise<void>;
  markAsRead: (id: string) => Promise<void>;
  markAsUnread: (id: string) => Promise<void>;
  markAllAsRead: () => Promise<void>;
  deleteNotification: (id: string) => Promise<void>;
  deleteAllRead: () => Promise<void>;
}

export const useNotificationStore = create<NotificationState>((set, get) => ({
  notifications: [],
  unreadCount: 0,
  loading: false,

  fetchNotifications: async () => {
    set({ loading: true });
    try {
      const notifications = await notificationsApi.getAll();
      const unreadCount = notifications.filter(n => !n.read).length;
      set({ notifications, unreadCount, loading: false });
    } catch (error) {
      console.error('Failed to fetch notifications:', error);
      set({ loading: false });
    }
  },

  markAsRead: async (id: string) => {
    try {
      await notificationsApi.markAsRead(id);
      const notifications = get().notifications.map(n =>
        n.id === id ? { ...n, read: true, readAt: new Date().toISOString() } : n
      );
      const unreadCount = notifications.filter(n => !n.read).length;
      set({ notifications, unreadCount });
    } catch (error) {
      console.error('Failed to mark notification as read:', error);
    }
  },

  markAsUnread: async (id: string) => {
    try {
      await notificationsApi.markAsUnread(id);
      const notifications = get().notifications.map(n =>
        n.id === id ? { ...n, read: false, readAt: undefined } : n
      );
      const unreadCount = notifications.filter(n => !n.read).length;
      set({ notifications, unreadCount });
    } catch (error) {
      console.error('Failed to mark notification as unread:', error);
    }
  },

  markAllAsRead: async () => {
    try {
      await notificationsApi.markAllAsRead();
      const now = new Date().toISOString();
      const notifications = get().notifications.map(n => ({
        ...n,
        read: true,
        readAt: now,
      }));
      set({ notifications, unreadCount: 0 });
    } catch (error) {
      console.error('Failed to mark all notifications as read:', error);
    }
  },

  deleteNotification: async (id: string) => {
    try {
      await notificationsApi.delete(id);
      const notifications = get().notifications.filter(n => n.id !== id);
      const unreadCount = notifications.filter(n => !n.read).length;
      set({ notifications, unreadCount });
    } catch (error) {
      console.error('Failed to delete notification:', error);
    }
  },

  deleteAllRead: async () => {
    try {
      await notificationsApi.deleteAllRead();
      const notifications = get().notifications.filter(n => !n.read);
      set({ notifications });
    } catch (error) {
      console.error('Failed to delete read notifications:', error);
    }
  },
}));

