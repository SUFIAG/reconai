import { create } from 'zustand';
import { exceptionsApi } from '@/lib/api/exceptions';

interface ExceptionStore {
  exceptionCount: number;
  fetchExceptionCount: () => Promise<void>;
  refreshExceptionCount: () => void;
}

export const useExceptionStore = create<ExceptionStore>((set) => ({
  exceptionCount: 0,

  fetchExceptionCount: async () => {
    try {
      const data = await exceptionsApi.getStatistics();
      // Use 'open' count to show only unresolved exceptions
      set({ exceptionCount: data.open || 0 });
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

