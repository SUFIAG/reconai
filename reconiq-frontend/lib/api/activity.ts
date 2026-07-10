/**
 * Activity API - Wraps audit log data
 */

import apiClient from './client';

export interface AuditLogEntry {
  auditId: string;
  entityType: string;
  entityId: string;
  action: string;
  userId?: string;
  ipAddress?: string;
  beforeState?: any;
  afterState?: any;
  metadata?: any;
  timestamp: string;
}

export const activityApi = {
  /**
   * Get recent audit log entries
   */
  getRecentActivity: async (limit: number = 10): Promise<AuditLogEntry[]> => {
    // Note: Backend doesn't have a dedicated activity endpoint yet
    // This would need to be implemented in backend
    try {
      const response = await apiClient.get(`/v1/audit?limit=${limit}`);
      return response.data;
    } catch (error) {
      console.warn('Activity API not available, returning empty array');
      return [];
    }
  },
};

