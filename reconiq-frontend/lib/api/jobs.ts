/**
 * Reconciliation Jobs API
 * Endpoints: /api/v1/jobs/*
 */

import apiClient from './client';

export interface ReconciliationJob {
  id: string;
  fileName: string;
  uploadedBy: string;
  status: 'PENDING' | 'PROCESSING' | 'COMPLETED' | 'FAILED';
  totalRecords: number;
  processedRecords: number;
  matchedRecords: number;
  unmatchedRecords: number;
  exceptionsCount: number;
  errorMessage?: string;
  startedAt: string;
  completedAt?: string;
}

export interface JobStatistics {
  pending: number;
  processing: number;
  completed: number;
  failed: number;
  total: number;
}

export interface PaginatedJobs {
  content: ReconciliationJob[];
  totalElements: number;
  totalPages: number;
  size: number;
  number: number;
}

export const jobsApi = {
  /**
   * Create a new reconciliation job
   * POST /api/v1/jobs
   */
  createJob: async (request: {
    name: string;
    description?: string;
    fileIds: string[];
    autoStart?: boolean;
  }): Promise<ReconciliationJob> => {
    const response = await apiClient.post<ReconciliationJob>('/v1/jobs', request);
    return response.data;
  },

  /**
   * Get job by ID
   * GET /api/v1/jobs/{id}
   */
  getJobById: async (id: string): Promise<ReconciliationJob> => {
    const response = await apiClient.get<ReconciliationJob>(`/v1/jobs/${id}`);
    return response.data;
  },

  /**
   * Get all jobs (paginated)
   * GET /api/v1/jobs
   */
  getAllJobs: async (
    status?: string,
    page: number = 0,
    size: number = 20
  ): Promise<PaginatedJobs> => {
    const params = new URLSearchParams();
    if (status) params.append('status', status);
    params.append('page', page.toString());
    params.append('size', size.toString());

    const response = await apiClient.get<PaginatedJobs>(`/v1/jobs?${params.toString()}`);
    return response.data;
  },

  /**
   * Get jobs by user
   * GET /api/v1/jobs/user/{userId}
   */
  getJobsByUser: async (userId: string): Promise<ReconciliationJob[]> => {
    const response = await apiClient.get<ReconciliationJob[]>(`/v1/jobs/user/${userId}`);
    return response.data;
  },

  /**
   * Get job statistics
   * GET /api/v1/jobs/statistics
   */
  getStatistics: async (): Promise<JobStatistics> => {
    const response = await apiClient.get<JobStatistics>('/v1/jobs/statistics');
    return response.data;
  },

  /**
   * Start reconciliation job (trigger matching engine)
   * POST /api/v1/jobs/{id}/start
   */
  startJob: async (id: string): Promise<ReconciliationJob> => {
    const response = await apiClient.post<ReconciliationJob>(`/v1/jobs/${id}/start`);
    return response.data;
  },

  /**
   * Retry failed reconciliation job
   * POST /api/v1/jobs/{id}/retry
   */
  retryJob: async (id: string): Promise<ReconciliationJob> => {
    const response = await apiClient.post<ReconciliationJob>(`/v1/jobs/${id}/retry`);
    return response.data;
  },
};

