export type NotificationType = 'success' | 'warning' | 'error' | 'info';
export interface Notification {
  id: string;
  type: NotificationType;
  title: string;
  message: string;
  read: boolean;
  link?: string;
  linkText?: string;
  createdAt: string;
  readAt?: string;
}
const STORAGE_KEY = 'reconiq_notifications';
const getInitialMockData = (): Notification[] => [
  {
    id: '1',
    type: 'success',
    title: 'Job Completed',
    message: 'Reconciliation job completed successfully with 1,250 matched transactions',
    read: false,
    link: '/dashboard',
    linkText: 'View Dashboard',
    createdAt: new Date(Date.now() - 5 * 60 * 1000).toISOString(),
  },
  {
    id: '2',
    type: 'warning',
    title: 'High Exception Rate',
    message: 'Exception rate increased to 15% in the last reconciliation batch',
    read: false,
    link: '/exceptions',
    linkText: 'View Exceptions',
    createdAt: new Date(Date.now() - 60 * 60 * 1000).toISOString(),
  },
  {
    id: '3',
    type: 'error',
    title: 'Job Failed',
    message: 'Reconciliation job failed due to invalid data format',
    read: false,
    link: '/jobs',
    linkText: 'View Jobs',
    createdAt: new Date(Date.now() - 90 * 60 * 1000).toISOString(),
  },
  {
    id: '4',
    type: 'info',
    title: 'File Uploaded',
    message: 'bank_transactions.csv uploaded successfully',
    read: true,
    link: '/upload',
    linkText: 'View Upload',
    createdAt: new Date(Date.now() - 2 * 60 * 60 * 1000).toISOString(),
    readAt: new Date(Date.now() - 90 * 60 * 1000).toISOString(),
  },
  {
    id: '5',
    type: 'success',
    title: 'Report Generated',
    message: 'Monthly reconciliation report is ready for download',
    read: true,
    link: '/reports',
    linkText: 'Download Report',
    createdAt: new Date(Date.now() - 24 * 60 * 60 * 1000).toISOString(),
    readAt: new Date(Date.now() - 23 * 60 * 60 * 1000).toISOString(),
  },
];
const loadNotifications = (): Notification[] => {
  if (typeof window === 'undefined') {
    return [];
  }
  try {
    const stored = localStorage.getItem(STORAGE_KEY);
    if (stored) {
      return JSON.parse(stored);
    }
  } catch (error) {
    console.error('Failed to load notifications from localStorage:', error);
  }
  const initialData = getInitialMockData();
  saveNotifications(initialData);
  return initialData;
};
const saveNotifications = (notifications: Notification[]): void => {
  if (typeof window === 'undefined') {
    return;
  }
  try {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(notifications));
  } catch (error) {
    console.error('Failed to save notifications to localStorage:', error);
  }
};
export const notificationsApi = {
  getAll: async (): Promise<Notification[]> => {
    return loadNotifications();
  },
  getUnreadCount: async (): Promise<number> => {
    const notifications = await notificationsApi.getAll();
    return notifications.filter((n: Notification) => !n.read).length;
  },
  markAsRead: async (id: string): Promise<void> => {
    const notifications = loadNotifications();
    const updated = notifications.map((n: Notification) =>
      n.id === id ? { ...n, read: true, readAt: new Date().toISOString() } : n
    );
    saveNotifications(updated);
  },
  markAsUnread: async (id: string): Promise<void> => {
    const notifications = loadNotifications();
    const updated = notifications.map((n: Notification) =>
      n.id === id ? { ...n, read: false, readAt: undefined } : n
    );
    saveNotifications(updated);
  },
  markAllAsRead: async (): Promise<void> => {
    const notifications = loadNotifications();
    const now = new Date().toISOString();
    const updated = notifications.map((n: Notification) => ({ 
      ...n, 
      read: true, 
      readAt: n.readAt || now 
    }));
    saveNotifications(updated);
  },
  delete: async (id: string): Promise<void> => {
    const notifications = loadNotifications();
    const updated = notifications.filter((n: Notification) => n.id !== id);
    saveNotifications(updated);
  },
  deleteAllRead: async (): Promise<void> => {
    const notifications = loadNotifications();
    const updated = notifications.filter((n: Notification) => !n.read);
    saveNotifications(updated);
  },
};
