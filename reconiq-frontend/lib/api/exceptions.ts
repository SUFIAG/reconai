import apiClient from './client';
export interface ReconciliationException {
  id: string;
  externalId: string;
  transactionDate: string;
  amount: number;
  currency: string;
  source: string;
  status: string;
  description?: string;
  referenceNumber?: string;
  type: string;
  matchReason?: string;
  resolutionNotes?: string;
  assignedTo?: string;
  detectedAt?: string;
  resolvedAt?: string;
}
export interface ExceptionStatistics {
  total: number;
  critical: number;
  high: number;
  open: number;
  resolved: number;
}
export const exceptionsApi = {
  getAllExceptions: async (params?: {
    severity?: string;
    search?: string;
    page?: number;
    size?: number;
  }): Promise<any> => {
    const { severity, search, page = 0, size = 20 } = params || {};
    const queryParams = new URLSearchParams();
    if (severity && severity !== 'all') queryParams.append('severity', severity);
    if (search) queryParams.append('search', search);
    queryParams.append('page', page.toString());
    queryParams.append('size', size.toString());
    const response = await apiClient.get(`/v1/exceptions?${queryParams.toString()}`);
    return response.data;
  },
  resolveException: async (id: string, notes?: string): Promise<void> => {
    await apiClient.put(`/v1/exceptions/${id}/resolve`, { notes });
  },
  ignoreException: async (id: string): Promise<void> => {
    await apiClient.put(`/v1/exceptions/${id}/ignore`);
  },
  addComment: async (id: string, comment: string): Promise<void> => {
    await apiClient.post(`/v1/exceptions/${id}/comment`, { comment });
  },
  bulkResolve: async (ids: string[], notes?: string): Promise<any> => {
    const response = await apiClient.put('/v1/exceptions/bulk-resolve', { ids, notes });
    return response.data;
  },
  getStatistics: async (): Promise<ExceptionStatistics> => {
    const response = await apiClient.get<ExceptionStatistics>('/v1/exceptions/statistics');
    return response.data;
  },
};
