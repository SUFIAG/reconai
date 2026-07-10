'use client';

import React, { useState, useEffect } from 'react';
import { DashboardLayout } from '@/components/layout/DashboardLayout';
import { Card, CardHeader, CardTitle, CardContent } from '@/components/ui/Card';
import { Button } from '@/components/ui/Button';
import { Badge } from '@/components/ui/Badge';
import { ToastContainer, type ToastType } from '@/components/ui/Toast';
import { Modal } from '@/components/ui/Modal';
import {
  Sliders,
  Plus,
  Edit,
  Trash,
  Power,
  Save,
  AlertTriangle,
  Info,
  ArrowUp,
  ArrowDown,
  X as XIcon
} from 'lucide-react';
import { type MatchingRule, type CreateRuleRequest } from '@/lib/api/rules';

interface ToastMessage {
  id: string;
  message: string;
  type: ToastType;
}

export default function RulesPage() {
  const [rules, setRules] = useState<MatchingRule[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [showCreateModal, setShowCreateModal] = useState(false);
  const [showEditModal, setShowEditModal] = useState(false);
  const [showDeleteModal, setShowDeleteModal] = useState(false);
  const [selectedRule, setSelectedRule] = useState<MatchingRule | null>(null);
  const [toasts, setToasts] = useState<ToastMessage[]>([]);

  // Form state
  const [formData, setFormData] = useState<CreateRuleRequest>({
    name: '',
    description: '',
    ruleType: 'EXACT_MATCH',
    priority: 1,
    enabled: true,
    conditions: []
  });

  useEffect(() => {
    loadRules();
  }, []);

  const showToast = (message: string, type: ToastType) => {
    const id = Date.now().toString();
    setToasts(prev => [...prev, { id, message, type }]);
  };

  const removeToast = (id: string) => {
    setToasts(prev => prev.filter(toast => toast.id !== id));
  };

  const loadRules = async () => {
    try {
      setLoading(true);
      setError('');
      // For now, use mock data since backend doesn't have rules endpoint yet
      const mockRules: MatchingRule[] = [
        {
          id: '1',
          name: 'Exact Amount Match',
          description: 'Match transactions with identical amounts and same currency',
          ruleType: 'EXACT_MATCH',
          priority: 1,
          enabled: true,
          conditions: [
            { field: 'amount', operator: 'EQUALS', value: 0 },
            { field: 'currency', operator: 'EQUALS', value: '' }
          ],
          createdAt: new Date().toISOString(),
          updatedAt: new Date().toISOString(),
          createdBy: 'system'
        },
        {
          id: '2',
          name: 'Reference Number Match',
          description: 'Match by reference number with 95% similarity threshold',
          ruleType: 'FUZZY_MATCH',
          priority: 2,
          enabled: true,
          conditions: [
            { field: 'referenceNumber', operator: 'SIMILARITY', value: '', similarityThreshold: 95 }
          ],
          createdAt: new Date().toISOString(),
          updatedAt: new Date().toISOString(),
          createdBy: 'system'
        },
        {
          id: '3',
          name: 'Date Tolerance (±2 days)',
          description: 'Allow 2 days difference in transaction dates',
          ruleType: 'TOLERANCE_MATCH',
          priority: 3,
          enabled: true,
          conditions: [
            { field: 'transactionDate', operator: 'BETWEEN', value: 0, tolerance: 2 }
          ],
          createdAt: new Date().toISOString(),
          updatedAt: new Date().toISOString(),
          createdBy: 'system'
        },
        {
          id: '4',
          name: 'Amount Tolerance (±0.50)',
          description: 'Match transactions with amount difference up to 0.50',
          ruleType: 'TOLERANCE_MATCH',
          priority: 4,
          enabled: false,
          conditions: [
            { field: 'amount', operator: 'BETWEEN', value: 0, tolerance: 0.50 }
          ],
          createdAt: new Date().toISOString(),
          updatedAt: new Date().toISOString(),
          createdBy: 'system'
        }
      ];
      setRules(mockRules);
    } catch (err: any) {
      console.error('Error loading rules:', err);
      setError(err.message || 'Failed to load rules');
    } finally {
      setLoading(false);
    }
  };

  const handleCreateRule = async () => {
    if (!formData.name.trim()) {
      showToast('Rule name is required', 'error');
      return;
    }

    try {
      const newRule: MatchingRule = {
        id: Date.now().toString(),
        ...formData,
        ruleType: formData.ruleType as any,
        priority: rules.length + 1,
        createdAt: new Date().toISOString(),
        updatedAt: new Date().toISOString(),
        createdBy: 'current-user'
      };

      setRules(prev => [...prev, newRule]);
      showToast('Rule created successfully', 'success');
      setShowCreateModal(false);
      resetForm();
    } catch (error) {
      console.error('Error creating rule:', error);
      showToast('Failed to create rule', 'error');
    }
  };

  const handleUpdateRule = async () => {
    if (!selectedRule || !formData.name.trim()) {
      showToast('Rule name is required', 'error');
      return;
    }

    try {
      const updatedRule: MatchingRule = {
        ...selectedRule,
        ...formData,
        ruleType: formData.ruleType as any,
        updatedAt: new Date().toISOString()
      };

      setRules(prev => prev.map(r => r.id === selectedRule.id ? updatedRule : r));
      showToast('Rule updated successfully', 'success');
      setShowEditModal(false);
      setSelectedRule(null);
      resetForm();
    } catch (error) {
      console.error('Error updating rule:', error);
      showToast('Failed to update rule', 'error');
    }
  };

  const handleDeleteRule = async () => {
    if (!selectedRule) return;

    try {
      setRules(prev => prev.filter(r => r.id !== selectedRule.id));
      showToast('Rule deleted successfully', 'success');
      setShowDeleteModal(false);
      setSelectedRule(null);
    } catch (error) {
      console.error('Error deleting rule:', error);
      showToast('Failed to delete rule', 'error');
    }
  };

  const handleToggleRule = async (rule: MatchingRule) => {
    try {
      const updatedRule = { ...rule, enabled: !rule.enabled };
      setRules(prev => prev.map(r => r.id === rule.id ? updatedRule : r));
      showToast(`Rule ${updatedRule.enabled ? 'enabled' : 'disabled'}`, 'success');
    } catch (error) {
      console.error('Error toggling rule:', error);
      showToast('Failed to toggle rule', 'error');
    }
  };

  const handleMovePriority = (rule: MatchingRule, direction: 'up' | 'down') => {
    const currentIndex = rules.findIndex(r => r.id === rule.id);
    if (
      (direction === 'up' && currentIndex === 0) ||
      (direction === 'down' && currentIndex === rules.length - 1)
    ) {
      return;
    }

    const newRules = [...rules];
    const targetIndex = direction === 'up' ? currentIndex - 1 : currentIndex + 1;
    [newRules[currentIndex], newRules[targetIndex]] = [newRules[targetIndex], newRules[currentIndex]];

    // Update priorities
    newRules.forEach((r, index) => {
      r.priority = index + 1;
    });

    setRules(newRules);
    showToast('Rule priority updated', 'success');
  };

  const openEditModal = (rule: MatchingRule) => {
    setSelectedRule(rule);
    setFormData({
      name: rule.name,
      description: rule.description,
      ruleType: rule.ruleType,
      priority: rule.priority,
      enabled: rule.enabled,
      conditions: rule.conditions
    });
    setShowEditModal(true);
  };

  const openDeleteModal = (rule: MatchingRule) => {
    setSelectedRule(rule);
    setShowDeleteModal(true);
  };

  const resetForm = () => {
    setFormData({
      name: '',
      description: '',
      ruleType: 'EXACT_MATCH',
      priority: 1,
      enabled: true,
      conditions: []
    });
  };

  const addCondition = () => {
    setFormData(prev => ({
      ...prev,
      conditions: [...prev.conditions, { field: 'amount', operator: 'EQUALS', value: '' }]
    }));
  };

  const removeCondition = (index: number) => {
    setFormData(prev => ({
      ...prev,
      conditions: prev.conditions.filter((_, i) => i !== index)
    }));
  };

  const updateCondition = (index: number, updates: Partial<any>) => {
    setFormData(prev => ({
      ...prev,
      conditions: prev.conditions.map((cond, i) => i === index ? { ...cond, ...updates } : cond)
    }));
  };

  const getRuleTypeLabel = (type: string) => {
    const labels: Record<string, string> = {
      'EXACT_MATCH': 'Exact Match',
      'FUZZY_MATCH': 'Fuzzy Match',
      'TOLERANCE_MATCH': 'Tolerance Match',
      'CUSTOM': 'Custom Rule'
    };
    return labels[type] || type;
  };

  const getRuleTypeBadgeColor = (type: string) => {
    const colors: Record<string, string> = {
      'EXACT_MATCH': 'bg-blue-100 text-blue-800',
      'FUZZY_MATCH': 'bg-purple-100 text-purple-800',
      'TOLERANCE_MATCH': 'bg-orange-100 text-orange-800',
      'CUSTOM': 'bg-gray-100 text-gray-800'
    };
    return colors[type] || 'bg-gray-100 text-gray-800';
  };

  return (
    <>
      <ToastContainer toasts={toasts} removeToast={removeToast} />
      <DashboardLayout>
        <div className="p-8">
          {/* Header */}
          <div className="mb-6 flex items-center justify-between">
            <div>
              <h1 className="text-3xl font-bold text-gray-900">Rules Engine</h1>
              <p className="text-gray-600 mt-1">Define and manage matching rules for reconciliation</p>
            </div>
            <Button
              className="flex items-center gap-2"
              onClick={() => setShowCreateModal(true)}
            >
              <Plus className="w-4 h-4" />
              Create Rule
            </Button>
          </div>

          {/* Info Card */}
          <div className="mb-6 bg-blue-50 border border-blue-200 rounded-lg p-4 flex items-start gap-3">
            <Info className="w-5 h-5 text-blue-600 flex-shrink-0 mt-0.5" />
            <div>
              <h3 className="text-sm font-semibold text-blue-900 mb-1">Rule Priority</h3>
              <p className="text-sm text-blue-800">
                Rules are applied in priority order (1 is highest). Once a match is found, subsequent rules are skipped for that transaction.
              </p>
            </div>
          </div>

          {/* Rules List */}
          <Card>
            <CardHeader>
              <div className="flex items-center justify-between">
                <CardTitle className="flex items-center gap-2">
                  <Sliders className="w-5 h-5" />
                  Matching Rules ({rules.length})
                </CardTitle>
                <div className="text-sm text-gray-600">
                  {rules.filter(r => r.enabled).length} enabled • {rules.filter(r => !r.enabled).length} disabled
                </div>
              </div>
            </CardHeader>
            <CardContent>
              {loading ? (
                <div className="text-center py-12">
                  <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-blue-600 mx-auto mb-4"></div>
                  <p className="text-gray-600">Loading rules...</p>
                </div>
              ) : error ? (
                <div className="text-center py-12">
                  <AlertTriangle className="w-12 h-12 text-red-600 mx-auto mb-4" />
                  <p className="text-red-600 mb-4">{error}</p>
                  <Button onClick={loadRules}>Retry</Button>
                </div>
              ) : rules.length === 0 ? (
                <div className="text-center py-12">
                  <Sliders className="w-16 h-16 mx-auto mb-4 text-gray-400" />
                  <p className="text-lg font-medium text-gray-900 mb-2">No rules defined</p>
                  <p className="text-sm text-gray-600 mb-4">Create your first matching rule to get started</p>
                  <Button onClick={() => setShowCreateModal(true)}>
                    <Plus className="w-4 h-4 mr-2" />
                    Create Rule
                  </Button>
                </div>
              ) : (
                <div className="space-y-3">
                  {rules.map((rule, index) => (
                    <div
                      key={rule.id}
                      className={`flex items-center justify-between p-4 border-2 rounded-lg transition-all ${
                        rule.enabled 
                          ? 'border-gray-200 hover:border-blue-300 hover:shadow-md' 
                          : 'border-gray-100 bg-gray-50 opacity-75'
                      }`}
                    >
                      <div className="flex items-center gap-4 flex-1">
                        {/* Priority & Toggle */}
                        <div className="flex flex-col gap-1">
                          <button
                            onClick={() => handleMovePriority(rule, 'up')}
                            disabled={index === 0}
                            className="p-1 hover:bg-gray-200 rounded disabled:opacity-30 disabled:cursor-not-allowed"
                            title="Move up"
                          >
                            <ArrowUp className="w-3 h-3" />
                          </button>
                          <span className="text-sm font-bold bg-gray-200 px-2 py-1 rounded text-center">
                            #{rule.priority}
                          </span>
                          <button
                            onClick={() => handleMovePriority(rule, 'down')}
                            disabled={index === rules.length - 1}
                            className="p-1 hover:bg-gray-200 rounded disabled:opacity-30 disabled:cursor-not-allowed"
                            title="Move down"
                          >
                            <ArrowDown className="w-3 h-3" />
                          </button>
                        </div>

                        {/* Rule Info */}
                        <div className="flex-1">
                          <div className="flex items-center gap-2 mb-1">
                            <h3 className="font-semibold text-gray-900">{rule.name}</h3>
                            <span className={`text-xs px-2 py-0.5 rounded-full ${getRuleTypeBadgeColor(rule.ruleType)}`}>
                              {getRuleTypeLabel(rule.ruleType)}
                            </span>
                            {rule.enabled ? (
                              <Badge variant="success">Enabled</Badge>
                            ) : (
                              <Badge variant="default">Disabled</Badge>
                            )}
                          </div>
                          <p className="text-sm text-gray-600">{rule.description}</p>
                          <p className="text-xs text-gray-500 mt-1">
                            {rule.conditions.length} condition(s) • Updated {new Date(rule.updatedAt).toLocaleDateString()}
                          </p>
                        </div>
                      </div>

                      {/* Actions */}
                      <div className="flex gap-2">
                        <Button
                          size="sm"
                          variant="outline"
                          onClick={() => handleToggleRule(rule)}
                          className={rule.enabled ? 'text-green-600 hover:text-green-700' : 'text-gray-400'}
                          title={rule.enabled ? 'Disable rule' : 'Enable rule'}
                        >
                          <Power className="w-4 h-4" />
                        </Button>
                        <Button
                          size="sm"
                          variant="outline"
                          onClick={() => openEditModal(rule)}
                        >
                          <Edit className="w-4 h-4" />
                        </Button>
                        <Button
                          size="sm"
                          variant="outline"
                          onClick={() => openDeleteModal(rule)}
                          className="text-red-600 hover:text-red-700"
                        >
                          <Trash className="w-4 h-4" />
                        </Button>
                      </div>
                    </div>
                  ))}
                </div>
              )}
            </CardContent>
          </Card>
        </div>

        {/* Create/Edit Modal */}
        <Modal
          isOpen={showCreateModal || showEditModal}
          onClose={() => {
            setShowCreateModal(false);
            setShowEditModal(false);
            setSelectedRule(null);
            resetForm();
          }}
          title={showCreateModal ? 'Create New Rule' : 'Edit Rule'}
          icon={<Sliders className="w-6 h-6 text-blue-600" />}
          maxWidth="2xl"
        >
          <div className="space-y-4">
                  <div>
                    <label className="block text-sm font-semibold text-gray-900 mb-2">
                      Rule Name *
                    </label>
                    <input
                      type="text"
                      value={formData.name}
                      onChange={(e) => setFormData({ ...formData, name: e.target.value })}
                      placeholder="e.g., Exact Amount and Date Match"
                      className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent text-gray-900"
                    />
                  </div>

                  <div>
                    <label className="block text-sm font-semibold text-gray-900 mb-2">
                      Description
                    </label>
                    <textarea
                      value={formData.description}
                      onChange={(e) => setFormData({ ...formData, description: e.target.value })}
                      placeholder="Describe what this rule does..."
                      rows={3}
                      className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent text-gray-900"
                    />
                  </div>

                  <div>
                    <label className="block text-sm font-semibold text-gray-900 mb-2">
                      Rule Type *
                    </label>
                    <select
                      value={formData.ruleType}
                      onChange={(e) => setFormData({ ...formData, ruleType: e.target.value as any })}
                      className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent text-gray-900"
                    >
                      <option value="EXACT_MATCH">Exact Match</option>
                      <option value="FUZZY_MATCH">Fuzzy Match (Similarity-based)</option>
                      <option value="TOLERANCE_MATCH">Tolerance Match (Range-based)</option>
                      <option value="CUSTOM">Custom Rule</option>
                    </select>
                  </div>

                  {/* Conditions Section */}
                  <div>
                    <div className="flex items-center justify-between mb-2">
                      <label className="block text-sm font-semibold text-gray-900">
                        Conditions ({formData.conditions.length})
                      </label>
                      <Button
                        size="sm"
                        variant="outline"
                        onClick={addCondition}
                        className="flex items-center gap-1"
                      >
                        <Plus className="w-3 h-3" />
                        Add Condition
                      </Button>
                    </div>

                    {formData.conditions.length === 0 ? (
                      <div className="text-center py-4 bg-gray-50 rounded-lg border-2 border-dashed border-gray-300">
                        <p className="text-sm text-gray-500">No conditions added yet</p>
                        <p className="text-xs text-gray-400 mt-1">Click "Add Condition" to define matching criteria</p>
                      </div>
                    ) : (
                      <div className="space-y-3">
                        {formData.conditions.map((condition, index) => (
                          <div key={index} className="bg-gray-50 rounded-lg p-3 border border-gray-200">
                            <div className="flex items-start gap-2">
                              <div className="flex-1 grid grid-cols-3 gap-2">
                                <div>
                                  <label className="block text-xs text-gray-600 mb-1">Field</label>
                                  <select
                                    value={condition.field}
                                    onChange={(e) => updateCondition(index, { field: e.target.value })}
                                    className="w-full px-2 py-1.5 text-sm border border-gray-300 rounded focus:ring-2 focus:ring-blue-500 focus:border-transparent text-gray-900"
                                  >
                                    <option value="amount">Amount</option>
                                    <option value="currency">Currency</option>
                                    <option value="referenceNumber">Reference Number</option>
                                    <option value="transactionDate">Transaction Date</option>
                                    <option value="description">Description</option>
                                    <option value="source">Source</option>
                                  </select>
                                </div>
                                <div>
                                  <label className="block text-xs text-gray-600 mb-1">Operator</label>
                                  <select
                                    value={condition.operator}
                                    onChange={(e) => updateCondition(index, { operator: e.target.value })}
                                    className="w-full px-2 py-1.5 text-sm border border-gray-300 rounded focus:ring-2 focus:ring-blue-500 focus:border-transparent text-gray-900"
                                  >
                                    <option value="EQUALS">Equals</option>
                                    <option value="CONTAINS">Contains</option>
                                    <option value="GREATER_THAN">Greater Than</option>
                                    <option value="LESS_THAN">Less Than</option>
                                    <option value="BETWEEN">Between</option>
                                    <option value="SIMILARITY">Similarity</option>
                                  </select>
                                </div>
                                <div>
                                  <label className="block text-xs text-gray-600 mb-1">Value</label>
                                  <input
                                    type="text"
                                    value={condition.value || ''}
                                    onChange={(e) => updateCondition(index, { value: e.target.value })}
                                    placeholder="Enter value..."
                                    className="w-full px-2 py-1.5 text-sm border border-gray-300 rounded focus:ring-2 focus:ring-blue-500 focus:border-transparent text-gray-900"
                                  />
                                </div>
                              </div>
                              <button
                                onClick={() => removeCondition(index)}
                                className="mt-5 p-1.5 hover:bg-red-100 rounded transition-colors"
                                title="Remove condition"
                              >
                                <XIcon className="w-4 h-4 text-red-600" />
                              </button>
                            </div>

                            {/* Additional fields for specific operators */}
                            {condition.operator === 'BETWEEN' && (
                              <div className="mt-2">
                                <label className="block text-xs text-gray-600 mb-1">Tolerance / Range</label>
                                <input
                                  type="number"
                                  value={condition.tolerance || ''}
                                  onChange={(e) => updateCondition(index, { tolerance: parseFloat(e.target.value) })}
                                  placeholder="e.g., 0.5 or 2"
                                  className="w-full px-2 py-1.5 text-sm border border-gray-300 rounded focus:ring-2 focus:ring-blue-500 focus:border-transparent text-gray-900"
                                />
                              </div>
                            )}
                            {condition.operator === 'SIMILARITY' && (
                              <div className="mt-2">
                                <label className="block text-xs text-gray-600 mb-1">Similarity Threshold (%)</label>
                                <input
                                  type="number"
                                  min="0"
                                  max="100"
                                  value={condition.similarityThreshold || 80}
                                  onChange={(e) => updateCondition(index, { similarityThreshold: parseInt(e.target.value) })}
                                  className="w-full px-2 py-1.5 text-sm border border-gray-300 rounded focus:ring-2 focus:ring-blue-500 focus:border-transparent text-gray-900"
                                />
                              </div>
                            )}
                          </div>
                        ))}
                      </div>
                    )}
                  </div>

                  <div className="flex items-center gap-3">
                    <input
                      type="checkbox"
                      id="enabled"
                      checked={formData.enabled}
                      onChange={(e) => setFormData({ ...formData, enabled: e.target.checked })}
                      className="w-5 h-5"
                    />
                    <label htmlFor="enabled" className="text-sm font-medium text-gray-900">
                      Enable this rule immediately
                    </label>
                  </div>
                </div>

                <div className="mt-6 flex gap-3">
                  <Button
                    onClick={showCreateModal ? handleCreateRule : handleUpdateRule}
                    className="flex-1 flex items-center justify-center gap-2"
                  >
                    <Save className="w-4 h-4" />
                    {showCreateModal ? 'Create Rule' : 'Update Rule'}
                  </Button>
                  <Button
                    variant="outline"
                    onClick={() => {
                      setShowCreateModal(false);
                      setShowEditModal(false);
                      setSelectedRule(null);
                      resetForm();
                    }}
                  >
                    Cancel
                  </Button>
                </div>
            </Modal>

        {/* Delete Confirmation Modal */}
        <Modal
          isOpen={showDeleteModal && !!selectedRule}
          onClose={() => {
            setShowDeleteModal(false);
            setSelectedRule(null);
          }}
          title="Delete Rule"
          subtitle="This action cannot be undone"
          icon={
            <div className="w-12 h-12 bg-red-100 rounded-full flex items-center justify-center">
              <AlertTriangle className="w-6 h-6 text-red-600" />
            </div>
          }
          maxWidth="md"
        >
          <p className="text-sm text-gray-700 mb-6">
            Are you sure you want to delete the rule <strong>"{selectedRule?.name}"</strong>?
            This will affect future reconciliation processes.
          </p>

          <div className="flex gap-3">
            <Button
              onClick={handleDeleteRule}
              className="flex-1 bg-red-600 hover:bg-red-700"
            >
              Delete Rule
            </Button>
            <Button
              variant="outline"
              onClick={() => {
                setShowDeleteModal(false);
                setSelectedRule(null);
              }}
            >
              Cancel
            </Button>
          </div>
        </Modal>
      </DashboardLayout>
    </>
  );
}

