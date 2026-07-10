/**
 * AI API Client - ReconIQ Intelligence Engine
 * All data fetched from backend APIs - NO HARDCODED DATA
 */

import apiClient from '../api/client';

export interface AIInsight {
  id: string;
  type: 'prediction' | 'anomaly' | 'suggestion' | 'optimization';
  title: string;
  description: string;
  confidence: number;
  impact: 'high' | 'medium' | 'low';
  actionable: boolean;
  suggestedAction?: string;
  relatedEntityId?: string;
  createdAt: string;
}

export interface ExceptionAISuggestion {
  exceptionId: string;
  category: string;
  rootCause: string;
  resolution: string;
  confidence: number;
  similarCases: number;
  autoResolvable: boolean;
}

export interface MatchingSuggestion {
  transaction1Id: string;
  transaction2Id: string;
  confidence: number;
  matchingFields: string[];
  reasoning: string;
}

export interface RuleSuggestion {
  ruleName: string;
  ruleType: string;
  conditions: any[];
  expectedMatches: number;
  confidence: number;
  basedOnPatterns: string[];
}

export interface ChatMessage {
  id: string;
  role: 'user' | 'assistant';
  content: string;
  timestamp: string;
  suggestions?: string[];
}

export interface PredictiveAnalytics {
  exceptionForecast: {
    tomorrow: number;
    nextWeek: number;
    trend: 'increasing' | 'decreasing' | 'stable';
  };
  volumeForecast: {
    tomorrow: number;
    nextWeek: number;
    confidence: number;
  };
  riskScore: number;
  anomalies: Array<{
    type: string;
    description: string;
    severity: 'high' | 'medium' | 'low';
  }>;
}

export const aiApi = {
  /**
   * Get AI insights - fetched from backend AI engine
   * GET /api/v1/ai/insights
   */
  getInsights: async (): Promise<AIInsight[]> => {
    const response = await apiClient.get<AIInsight[]>('/v1/ai/insights');
    return response.data;
  },

  /**
   * Get AI suggestion for specific exception
   * GET /api/v1/ai/exceptions/{id}/suggestion
   */
  getExceptionSuggestion: async (exceptionId: string): Promise<ExceptionAISuggestion> => {
    const response = await apiClient.get<ExceptionAISuggestion>(`/v1/ai/exceptions/${exceptionId}/suggestion`);
    return response.data;
  },

  /**
   * Get AI matching suggestions
   * GET /api/v1/ai/matching/suggestions
   */
  getMatchingSuggestions: async (): Promise<MatchingSuggestion[]> => {
    const response = await apiClient.get<MatchingSuggestion[]>('/v1/ai/matching/suggestions');
    return response.data;
  },

  /**
   * Get AI-generated rule suggestions
   * GET /api/v1/ai/rules/suggestions
   */
  getRuleSuggestions: async (): Promise<RuleSuggestion[]> => {
    const response = await apiClient.get<RuleSuggestion[]>('/v1/ai/rules/suggestions');
    return response.data;
  },

  /**
   * Chat with AI assistant
   * POST /api/v1/ai/chat
   */
  chat: async (message: string, conversationId?: string): Promise<ChatMessage> => {
    const response = await apiClient.post<ChatMessage>('/v1/ai/chat', {
      message,
      conversationId
    });
    return response.data;
  },

  /**
   * Get predictive analytics
   * GET /api/v1/ai/analytics/predictive
   */
  getPredictiveAnalytics: async (): Promise<PredictiveAnalytics> => {
    const response = await apiClient.get<PredictiveAnalytics>('/v1/ai/analytics/predictive');
    return response.data;
  },

  /**
   * Validate CSV with AI
   * POST /api/v1/ai/validate-csv
   */
  validateCSV: async (file: File): Promise<{
    valid: boolean;
    issues: Array<{
      row: number;
      field: string;
      issue: string;
      suggestion: string;
    }>;
    mappingSuggestions: Record<string, string>;
  }> => {
    const formData = new FormData();
    formData.append('file', file);

    const response = await apiClient.post('/v1/ai/validate-csv', formData, {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    });
    return response.data;
  },

  /**
   * Auto-resolve exceptions with AI
   * POST /api/v1/ai/exceptions/auto-resolve
   */
  autoResolveExceptions: async (exceptionIds: string[]): Promise<{
    resolved: number;
    failed: number;
    details: Array<{ id: string; status: string; reason: string }>;
  }> => {
    const response = await apiClient.post('/v1/ai/exceptions/auto-resolve', {
      exceptionIds
    });
    return response.data;
  },

  /**
   * Get AI performance metrics
   * GET /api/v1/ai/metrics
   */
  getAIMetrics: async (): Promise<{
    accuracyRate: number;
    autoResolutionRate: number;
    timeSaved: number;
    confidenceAverage: number;
  }> => {
    const response = await apiClient.get('/v1/ai/metrics');
    return response.data;
  }
};

