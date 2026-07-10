import { create } from 'zustand';

interface ExceptionStore {
  exceptionCount: number;
  fetchExceptionCount: () => Promise<void>;
  refreshExceptionCount: () => void;
}

export const useExceptionStore = create<ExceptionStore>((set) => ({
  exceptionCount: 0,

  fetchExceptionCount: async () => {
    try {
      const response = await fetch('/api/v1/exceptions/statistics', {
        headers: {
          'Authorization': `Bearer ${localStorage.getItem('token')}`,
        },
      });
      if (response.ok) {
        const data = await response.json();
        // Use 'open' count to show only unresolved exceptions
        set({ exceptionCount: data.open || 0 });
      }
    } catch (error) {
      console.error('Failed to fetch exception count:', error);
    }
  },

  refreshExceptionCount: () => {
    // Trigger a refresh by calling fetchExceptionCount
    const store = useExceptionStore.getState();
    store.fetchExceptionCount();
  },
}));

