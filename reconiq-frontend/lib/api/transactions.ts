/**
 * Transactions API
 * Endpoints: /api/v1/transactions/*
 */

import apiClient from './client';

export interface Transaction {
  id: string;
  externalId: string;
  type: string;
  source: string;
  amount: number;
  currency: string;
  transactionDate: string;
  description?: string;
  referenceNumber?: string;
  status: 'PENDING' | 'MATCHED' | 'UNMATCHED' | 'EXCEPTION';
  matchConfidenceScore?: number;
  matchReason?: string;
  matchType?: string;
  matchedAt?: string;
  matchedTransactionId?: string;
  createdAt: string;
  updatedAt: string;
}

export interface TransactionStatistics {
  pending: number;
  matched: number;
  unmatched: number;
  exception: number;
  total: number;
}

export const transactionsApi = {
  /** Get all transactions with optional filters */
  getAllTransactions: async (params?: {
    status?: string;
    startDate?: string;
    endDate?: string;
    page?: number;
    size?: number;
  }): Promise<any> => {
    const { status, startDate, endDate, page = 0, size = 20 } = params || {};

    const queryParams = new URLSearchParams();
    if (status && status !== 'all') queryParams.append('status', status);
    if (startDate) queryParams.append('startDate', startDate);
    if (endDate) queryParams.append('endDate', endDate);
    queryParams.append('page', page.toString());
    queryParams.append('size', size.toString());

    const response = await apiClient.get(`/v1/transactions?${queryParams.toString()}`);
    return response.data;
  },

  /** Get transaction by ID */
  getTransactionById: async (id: string): Promise<Transaction> => {
    const response = await apiClient.get<Transaction>(`/v1/transactions/${id}`);
    return response.data;
  },

  /** Get unmatched transactions */
  getUnmatchedTransactions: async (page: number = 0, size: number = 20): Promise<any> => {
    const params = new URLSearchParams();
    params.append('page', page.toString());
    params.append('size', size.toString());

    const response = await apiClient.get(`/v1/transactions/unmatched?${params.toString()}`);
    return response.data;
  },

  /** Get transaction statistics */
  getStatistics: async (): Promise<TransactionStatistics> => {
    const response = await apiClient.get<TransactionStatistics>('/v1/transactions/statistics');
    return response.data;
  },
};

