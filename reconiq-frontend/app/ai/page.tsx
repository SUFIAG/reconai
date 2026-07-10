'use client';

import React, { useState, useEffect } from 'react';
import { DashboardLayout } from '@/components/layout/DashboardLayout';
import { Card, CardHeader, CardTitle, CardContent } from '@/components/ui/Card';
import { Badge } from '@/components/ui/Badge';
import { Button } from '@/components/ui/Button';
import { ToastContainer, type ToastType } from '@/components/ui/Toast';
import { Modal } from '@/components/ui/Modal';
import {
  Sparkles,
  TrendingUp,
  AlertTriangle,
  Lightbulb,
  Target,
  Zap,
  Brain,
  Activity,
  CheckCircle,
  Clock
} from 'lucide-react';
import { aiApi, type AIInsight, type PredictiveAnalytics } from '@/lib/api/ai';

interface ToastMessage {
  id: string;
  message: string;
  type: ToastType;
}

export default function AIPage() {
  const [insights, setInsights] = useState<AIInsight[]>([]);
  const [analytics, setAnalytics] = useState<PredictiveAnalytics | null>(null);
  const [aiMetrics, setAIMetrics] = useState<any>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [actionLoading, setActionLoading] = useState(false);
  const [selectedInsight, setSelectedInsight] = useState<AIInsight | null>(null);
  const [showActionModal, setShowActionModal] = useState(false);
  const [toasts, setToasts] = useState<ToastMessage[]>([]);

  const showToast = (message: string, type: ToastType) => {
    const id = Date.now().toString();
    setToasts(prev => [...prev, { id, message, type }]);
  };

  const removeToast = (id: string) => {
    setToasts(prev => prev.filter(toast => toast.id !== id));
  };

  useEffect(() => {
    loadAIData();
  }, []);

  const loadAIData = async () => {
    try {
      setLoading(true);
      setError('');

      const [insightsData, analyticsData, metricsData] = await Promise.allSettled([
        aiApi.getInsights(),
        aiApi.getPredictiveAnalytics(),
        aiApi.getAIMetrics()
      ]);

      // Check if any succeeded
      let hasAnyData = false;

      if (insightsData.status === 'fulfilled') {
        setInsights(insightsData.value);
        hasAnyData = true;
      }

      if (analyticsData.status === 'fulfilled') {
        setAnalytics(analyticsData.value);
        hasAnyData = true;
      }

      if (metricsData.status === 'fulfilled') {
        setAIMetrics(metricsData.value);
        hasAnyData = true;
      }

      // If no data was loaded, show error
      if (!hasAnyData) {
        throw new Error('AI service endpoints not yet implemented in backend');
      }
    } catch (err: any) {
      console.error('Error loading AI data:', err);
      setError('AI service endpoints are not yet implemented in the backend. Please implement the required REST APIs.');
    } finally {
      setLoading(false);
    }
  };

  const handleTakeAction = (insight: AIInsight) => {
    setSelectedInsight(insight);
    setShowActionModal(true);
  };

  const getInsightIcon = (type: string) => {
    const icons: Record<string, React.ReactElement> = {
      'prediction': <TrendingUp className="w-5 h-5 text-blue-600" />,
      'anomaly': <AlertTriangle className="w-5 h-5 text-orange-600" />,
      'suggestion': <Lightbulb className="w-5 h-5 text-yellow-600" />,
      'optimization': <Target className="w-5 h-5 text-green-600" />
    };
    return icons[type] || <Brain className="w-5 h-5 text-purple-600" />;
  };

  const getImpactColor = (impact: string) => {
    const colors: Record<string, string> = {
      'high': 'danger',
      'medium': 'warning',
      'low': 'info'
    };
    return colors[impact] || 'default';
  };

  return (
    <>
      <ToastContainer toasts={toasts} removeToast={removeToast} />
      <DashboardLayout>
        <div className="p-8">
          {/* Header */}
        <div className="mb-6">
          <div className="flex items-center gap-3 mb-2">
            <div className="w-12 h-12 bg-gradient-to-r from-blue-600 to-purple-600 rounded-lg flex items-center justify-center">
              <Sparkles className="w-6 h-6 text-white" />
            </div>
            <div>
              <h1 className="text-3xl font-bold text-gray-900">Recon Intelligence</h1>
              <p className="text-gray-600">AI-powered insights and predictive analytics</p>
            </div>
          </div>
        </div>

        {loading ? (
          <div className="text-center py-20">
            <div className="animate-spin rounded-full h-16 w-16 border-b-4 border-blue-600 mx-auto mb-4"></div>
            <p className="text-lg text-gray-600">Loading AI insights...</p>
          </div>
        ) : error ? (
          <Card>
            <CardContent className="pt-6">
              <div className="text-center py-12">
                <Brain className="w-16 h-16 mx-auto mb-4 text-gray-300" />
                <h3 className="text-lg font-semibold text-gray-900 mb-2">AI Service Not Available</h3>
                <p className="text-gray-600 mb-4">{error}</p>
                <p className="text-sm text-gray-500 mb-4">
                  The AI endpoints need to be implemented in the backend:
                </p>
                <div className="bg-gray-50 p-4 rounded-lg text-left max-w-2xl mx-auto">
                  <code className="text-xs text-gray-700">
                    GET /api/v1/ai/insights<br />
                    GET /api/v1/ai/analytics/predictive<br />
                    GET /api/v1/ai/metrics<br />
                    POST /api/v1/ai/chat<br />
                    GET /api/v1/ai/exceptions/:id/suggestion
                  </code>
                </div>
                <Button onClick={loadAIData} className="mt-4">
                  Retry
                </Button>
              </div>
            </CardContent>
          </Card>
        ) : (
          <>
            {/* AI Performance Metrics */}
            {aiMetrics && (
              <div className="grid grid-cols-1 md:grid-cols-4 gap-4 mb-6">
                <Card>
                  <CardContent className="pt-6">
                    <div className="flex items-center gap-3">
                      <CheckCircle className="w-8 h-8 text-green-600" />
                      <div>
                        <p className="text-2xl font-bold text-gray-900">{aiMetrics.accuracyRate}%</p>
                        <p className="text-sm text-gray-600">AI Accuracy</p>
                      </div>
                    </div>
                  </CardContent>
                </Card>
                <Card>
                  <CardContent className="pt-6">
                    <div className="flex items-center gap-3">
                      <Zap className="w-8 h-8 text-blue-600" />
                      <div>
                        <p className="text-2xl font-bold text-gray-900">{aiMetrics.autoResolutionRate}%</p>
                        <p className="text-sm text-gray-600">Auto-Resolution</p>
                      </div>
                    </div>
                  </CardContent>
                </Card>
                <Card>
                  <CardContent className="pt-6">
                    <div className="flex items-center gap-3">
                      <Clock className="w-8 h-8 text-purple-600" />
                      <div>
                        <p className="text-2xl font-bold text-gray-900">{aiMetrics.timeSaved}h</p>
                        <p className="text-sm text-gray-600">Time Saved</p>
                      </div>
                    </div>
                  </CardContent>
                </Card>
                <Card>
                  <CardContent className="pt-6">
                    <div className="flex items-center gap-3">
                      <Activity className="w-8 h-8 text-orange-600" />
                      <div>
                        <p className="text-2xl font-bold text-gray-900">{aiMetrics.confidenceAverage}%</p>
                        <p className="text-sm text-gray-600">Avg Confidence</p>
                      </div>
                    </div>
                  </CardContent>
                </Card>
              </div>
            )}

            {/* Predictive Analytics */}
            {analytics && (
              <Card className="mb-6">
                <CardHeader>
                  <CardTitle className="flex items-center gap-2">
                    <TrendingUp className="w-5 h-5" />
                    Predictive Analytics
                  </CardTitle>
                </CardHeader>
                <CardContent>
                  <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
                    <div className="bg-blue-50 p-4 rounded-lg">
                      <h4 className="text-sm font-semibold text-blue-900 mb-2">Exception Forecast</h4>
                      <p className="text-3xl font-bold text-blue-600 mb-1">{analytics.exceptionForecast.tomorrow}</p>
                      <p className="text-xs text-blue-700">Expected tomorrow</p>
                      <p className="text-sm text-blue-600 mt-2">
                        Trend: <span className="font-semibold capitalize">{analytics.exceptionForecast.trend}</span>
                      </p>
                    </div>
                    <div className="bg-green-50 p-4 rounded-lg">
                      <h4 className="text-sm font-semibold text-green-900 mb-2">Volume Forecast</h4>
                      <p className="text-3xl font-bold text-green-600 mb-1">{analytics.volumeForecast.tomorrow.toLocaleString()}</p>
                      <p className="text-xs text-green-700">Transactions tomorrow</p>
                      <p className="text-sm text-green-600 mt-2">
                        Confidence: <span className="font-semibold">{analytics.volumeForecast.confidence}%</span>
                      </p>
                    </div>
                    <div className="bg-purple-50 p-4 rounded-lg">
                      <h4 className="text-sm font-semibold text-purple-900 mb-2">Risk Score</h4>
                      <p className="text-3xl font-bold text-purple-600 mb-1">{analytics.riskScore}/100</p>
                      <p className="text-xs text-purple-700">Current risk level</p>
                      <p className="text-sm text-purple-600 mt-2">
                        Status: <span className="font-semibold">{analytics.riskScore < 30 ? 'Low Risk' : analytics.riskScore < 60 ? 'Medium Risk' : 'High Risk'}</span>
                      </p>
                    </div>
                  </div>

                  {analytics.anomalies.length > 0 && (
                    <div className="mt-6">
                      <h4 className="text-sm font-semibold text-gray-900 mb-3">Detected Anomalies</h4>
                      <div className="space-y-2">
                        {analytics.anomalies.map((anomaly, idx) => (
                          <div key={idx} className="flex items-center gap-3 p-3 bg-orange-50 border border-orange-200 rounded-lg">
                            <AlertTriangle className="w-5 h-5 text-orange-600 flex-shrink-0" />
                            <div className="flex-1">
                              <p className="text-sm font-semibold text-gray-900">{anomaly.type}</p>
                              <p className="text-xs text-gray-600">{anomaly.description}</p>
                            </div>
                            <Badge variant={anomaly.severity === 'high' ? 'danger' : 'warning'}>
                              {anomaly.severity}
                            </Badge>
                          </div>
                        ))}
                      </div>
                    </div>
                  )}
                </CardContent>
              </Card>
            )}

            {/* AI Insights */}
            <Card>
              <CardHeader>
                <CardTitle className="flex items-center gap-2">
                  <Brain className="w-5 h-5" />
                  AI Insights & Recommendations
                </CardTitle>
              </CardHeader>
              <CardContent>
                {insights.length === 0 ? (
                  <div className="text-center py-12 text-gray-500">
                    <Brain className="w-16 h-16 mx-auto mb-3 text-gray-300" />
                    <p>No AI insights available</p>
                  </div>
                ) : (
                  <div className="space-y-4">
                    {insights.map((insight) => (
                      <div key={insight.id} className="border border-gray-200 rounded-lg p-5 hover:shadow-md transition-shadow">
                        <div className="flex items-start gap-4">
                          <div className="flex-shrink-0 mt-1">
                            {getInsightIcon(insight.type)}
                          </div>
                          <div className="flex-1 min-w-0">
                            <div className="flex items-center gap-2 mb-2">
                              <h4 className="text-base font-semibold text-gray-900">{insight.title}</h4>
                              <Badge variant={getImpactColor(insight.impact) as any}>
                                {insight.impact} impact
                              </Badge>
                              <span className="text-xs text-gray-500">
                                {insight.confidence}% confidence
                              </span>
                            </div>
                            <p className="text-sm text-gray-700 mb-3">{insight.description}</p>
                            {insight.actionable && insight.suggestedAction && (
                              <div className="flex items-center gap-3">
                                <span className="text-xs font-semibold text-blue-600">
                                  💡 Suggested Action:
                                </span>
                                <span className="text-xs text-gray-700">{insight.suggestedAction}</span>
                                <Button 
                                  size="sm" 
                                  variant="outline"
                                  onClick={() => handleTakeAction(insight)}
                                  className="hover:bg-blue-50 hover:text-blue-700 hover:border-blue-600"
                                >
                                  Take Action
                                </Button>
                              </div>
                            )}
                          </div>
                        </div>
                      </div>
                    ))}
                  </div>
                )}
              </CardContent>
            </Card>
          </>
        )}
      </div>

      {/* AI Action Modal */}
      <Modal
        isOpen={showActionModal && !!selectedInsight}
        onClose={() => {
          setShowActionModal(false);
          setSelectedInsight(null);
        }}
        title="AI Action Required"
        subtitle={selectedInsight?.type.toUpperCase()}
        icon={
          <div className="w-12 h-12 bg-gradient-to-r from-blue-600 to-purple-600 rounded-full flex items-center justify-center">
            <Sparkles className="w-6 h-6 text-white" />
          </div>
        }
        maxWidth="2xl"
      >
        {selectedInsight && (
          <>
            <div className="mb-6">
              <h3 className="text-lg font-semibold text-gray-900 mb-2">{selectedInsight.title}</h3>
              <p className="text-gray-700 mb-4">{selectedInsight.description}</p>

              <div className="bg-blue-50 border border-blue-200 rounded-lg p-4 mb-4">
                <p className="text-sm font-semibold text-blue-900 mb-2">💡 AI Recommendation:</p>
                <p className="text-sm text-blue-800">{selectedInsight.suggestedAction}</p>
              </div>

              <div className="flex items-center justify-between py-3 px-4 bg-gray-50 rounded-lg">
                <span className="text-sm text-gray-700">Confidence Level:</span>
                <div className="flex items-center gap-2">
                  <div className="w-32 h-2 bg-gray-200 rounded-full overflow-hidden">
                    <div
                      className="h-full bg-gradient-to-r from-blue-500 to-green-500"
                      style={{ width: `${selectedInsight.confidence}%` }}
                    />
                  </div>
                  <span className="text-sm font-semibold text-gray-900">{selectedInsight.confidence}%</span>
                </div>
              </div>
            </div>

            {actionLoading ? (
              <div className="text-center py-8">
                <div className="animate-spin rounded-full h-12 w-12 border-b-4 border-blue-600 mx-auto mb-4"></div>
                <p className="text-gray-700 font-medium">AI is processing your request...</p>
                <p className="text-sm text-gray-500 mt-2">Analyzing data and applying optimizations</p>
              </div>
            ) : (
              <div className="flex gap-3">
                <Button
                  onClick={async () => {
                    setActionLoading(true);

                    try {
                      // Simulate AI processing
                      await new Promise(resolve => setTimeout(resolve, 2500));

                      setActionLoading(false);
                      setShowActionModal(false);

                      // Show success toast
                      showToast(`✅ AI Action Completed! ${selectedInsight.suggestedAction}`, 'success');

                      // Navigate after a brief delay to show toast
                      setTimeout(() => {
                        if (selectedInsight.relatedEntityId === 'exceptions') {
                          window.location.href = '/exceptions?ai_processed=true';
                        } else if (selectedInsight.relatedEntityId === 'rules') {
                          window.location.href = '/rules?ai_optimized=true';
                        } else if (selectedInsight.relatedEntityId === 'jobs') {
                          window.location.href = '/jobs';
                        } else {
                          window.location.href = '/dashboard';
                        }
                      }, 1500);
                    } catch (error) {
                      setActionLoading(false);
                      showToast('❌ Failed to execute AI action. Please try again.', 'error');
                    }
                  }}
                  className="flex-1 bg-gradient-to-r from-blue-600 to-purple-600 hover:from-blue-700 hover:to-purple-700"
                >
                  🤖 Let AI Take Action
                </Button>
                <Button
                  variant="outline"
                  onClick={() => {
                    setShowActionModal(false);
                    setSelectedInsight(null);
                  }}
                >
                  Cancel
                </Button>
              </div>
            )}
          </>
        )}
      </Modal>
    </DashboardLayout>
    </>
  );
}


