/**
 * Reconciliation Rules API
 * Endpoints: /api/v1/rules/*
 */

import apiClient from './client';

export interface MatchingRule {
  id: string;
  name: string;
  description: string;
  ruleType: 'EXACT_MATCH' | 'FUZZY_MATCH' | 'TOLERANCE_MATCH' | 'CUSTOM';
  priority: number;
  enabled: boolean;
  conditions: RuleCondition[];
  createdAt: string;
  updatedAt: string;
  createdBy: string;
}

export interface RuleCondition {
  field: string;
  operator: 'EQUALS' | 'CONTAINS' | 'GREATER_THAN' | 'LESS_THAN' | 'BETWEEN' | 'SIMILARITY';
  value: string | number;
  tolerance?: number; // For numeric tolerances (e.g., ±2 days, ±0.01 amount)
  similarityThreshold?: number; // For fuzzy matching (0-100%)
}

export interface CreateRuleRequest {
  name: string;
  description: string;
  ruleType: string;
  priority: number;
  enabled: boolean;
  conditions: RuleCondition[];
}

export interface UpdateRuleRequest extends Partial<CreateRuleRequest> {}

export interface RuleStatistics {
  total: number;
  enabled: number;
  disabled: number;
}

export const rulesApi = {
  /**
   * Get all rules
   * GET /api/v1/rules
   */
  getAllRules: async (): Promise<MatchingRule[]> => {
    const response = await apiClient.get<MatchingRule[]>('/v1/rules');
    return response.data;
  },

  /**
   * Get rule by ID
   * GET /api/v1/rules/{id}
   */
  getRuleById: async (id: string): Promise<MatchingRule> => {
    const response = await apiClient.get<MatchingRule>(`/v1/rules/${id}`);
    return response.data;
  },

  /**
   * Create new rule
   * POST /api/v1/rules
   */
  createRule: async (rule: CreateRuleRequest): Promise<MatchingRule> => {
    const response = await apiClient.post<MatchingRule>('/v1/rules', rule);
    return response.data;
  },

  /**
   * Update existing rule
   * PUT /api/v1/rules/{id}
   */
  updateRule: async (id: string, rule: UpdateRuleRequest): Promise<MatchingRule> => {
    const response = await apiClient.put<MatchingRule>(`/v1/rules/${id}`, rule);
    return response.data;
  },

  /**
   * Delete rule
   * DELETE /api/v1/rules/{id}
   */
  deleteRule: async (id: string): Promise<void> => {
    await apiClient.delete(`/v1/rules/${id}`);
  },

  /**
   * Toggle rule enabled status
   * PATCH /api/v1/rules/{id}/toggle
   */
  toggleRule: async (id: string): Promise<MatchingRule> => {
    const response = await apiClient.patch<MatchingRule>(`/v1/rules/${id}/toggle`);
    return response.data;
  },

  /**
   * Reorder rules (update priorities)
   * PUT /api/v1/rules/reorder
   */
  reorderRules: async (ruleIds: string[]): Promise<void> => {
    await apiClient.put('/v1/rules/reorder', { ruleIds });
  },

  /**
   * Get rule statistics
   * GET /api/v1/rules/statistics
   */
  getStatistics: async (): Promise<RuleStatistics> => {
    const response = await apiClient.get<RuleStatistics>('/v1/rules/statistics');
    return response.data;
  },

  /**
   * Test rule against sample data
   * POST /api/v1/rules/test
   */
  testRule: async (rule: CreateRuleRequest, sampleData: any): Promise<any> => {
    const response = await apiClient.post('/v1/rules/test', { rule, sampleData });
    return response.data;
  },
};

