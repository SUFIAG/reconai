/**
 * Dashboard API
 * Endpoints: /api/v1/dashboard/*
 */

import apiClient from './client';

export interface DashboardMetrics {
  totalTransactions: number;
  matchedTransactions: number;
  unmatchedTransactions: number;
  exceptionsCount: number;
  matchRate: number;
  exceptionRate: number;
  criticalExceptions: number;
  totalVolume: string;
  currency: string;
}

export interface DailyTrend {
  date: string;
  matched: number;
  unmatched: number;
  total: number;
  exceptions: number;
}

export interface ExceptionByType {
  type: string;
  count: number;
  severity: string;
}

export interface JobSummary {
  jobId: string;
  fileName: string;
  status: string;
  totalRecords: number;
  matchedRecords: number;
  exceptionsCount: number;
  startedAt: string;
  completedAt?: string;
}

export interface FinancialSummary {
  totalVolume: {
    amount: string;
    currency: string;
  };
  matchedAmount: {
    amount: string;
    currency: string;
  };
  unreconciledAmount: {
    amount: string;
    currency: string;
  };
  exceptionValue: {
    amount: string;
    currency: string;
  };
  matchRate: number;
}

export const dashboardApi = {
  /**
   * Get dashboard metrics
   * GET /api/v1/dashboard/metrics
   */
  getMetrics: async (startDate?: string, endDate?: string): Promise<DashboardMetrics> => {
    const params = new URLSearchParams();
    if (startDate) params.append('startDate', startDate);
    if (endDate) params.append('endDate', endDate);

    const response = await apiClient.get<DashboardMetrics>(
      `/v1/dashboard/metrics?${params.toString()}`
    );
    return response.data;
  },

  /**
   * Get recent jobs
   * GET /api/v1/dashboard/jobs/recent
   */
  getRecentJobs: async (limit: number = 10): Promise<JobSummary[]> => {
    const response = await apiClient.get<JobSummary[]>(
      `/v1/dashboard/jobs/recent?limit=${limit}`
    );
    return response.data;
  },

  /**
   * Get financial summary
   * GET /api/v1/dashboard/financial
   */
  getFinancialSummary: async (startDate?: string, endDate?: string): Promise<FinancialSummary> => {
    const params = new URLSearchParams();
    if (startDate) params.append('startDate', startDate);
    if (endDate) params.append('endDate', endDate);

    const response = await apiClient.get<FinancialSummary>(
      `/v1/dashboard/financial?${params.toString()}`
    );
    return response.data;
  },

  /**
   * Get transaction trends for charts
   * GET /api/v1/dashboard/trends
   */
  getTransactionTrends: async (startDate?: string, endDate?: string): Promise<DailyTrend[]> => {
    const params = new URLSearchParams();
    if (startDate) params.append('startDate', startDate);
    if (endDate) params.append('endDate', endDate);

    const response = await apiClient.get<DailyTrend[]>(
      `/v1/dashboard/trends?${params.toString()}`
    );
    return response.data;
  },

  /**
   * Get exceptions by type for charts
   * GET /api/v1/dashboard/exceptions/by-type
   */
  getExceptionsByType: async (startDate?: string, endDate?: string): Promise<ExceptionByType[]> => {
    const params = new URLSearchParams();
    if (startDate) params.append('startDate', startDate);
    if (endDate) params.append('endDate', endDate);

    const response = await apiClient.get<ExceptionByType[]>(
      `/v1/dashboard/exceptions/by-type?${params.toString()}`
    );
    return response.data;
  },
};



