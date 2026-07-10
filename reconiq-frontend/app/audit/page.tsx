'use client';

import React, { useState, useEffect } from 'react';
import { DashboardLayout } from '@/components/layout/DashboardLayout';
import { Card, CardHeader, CardTitle, CardContent } from '@/components/ui/Card';
import { Badge } from '@/components/ui/Badge';
import { Button } from '@/components/ui/Button';
import { ToastContainer, type ToastType } from '@/components/ui/Toast';
import {
  FileSearch,
  Search,
  Filter,
  Download,
  Eye,
  X,
  Calendar,
  User,
  Activity
} from 'lucide-react';
import { formatDate } from '@/lib/utils';

interface ToastMessage {
  id: string;
  message: string;
  type: ToastType;
}

interface AuditLog {
  id: string;
  userId: string;
  userName: string;
  userEmail: string;
  action: string;
  actionType: 'CREATE' | 'UPDATE' | 'DELETE' | 'LOGIN' | 'LOGOUT' | 'RESOLVE' | 'UPLOAD' | 'DOWNLOAD' | 'CONFIG';
  entityType: 'USER' | 'TRANSACTION' | 'EXCEPTION' | 'JOB' | 'RULE' | 'REPORT' | 'SYSTEM';
  entityId?: string;
  details?: string;
  ipAddress?: string;
  timestamp: string;
  status: 'SUCCESS' | 'FAILURE';
}

export default function AuditPage() {
  const [toasts, setToasts] = useState<ToastMessage[]>([]);
  const [logs, setLogs] = useState<AuditLog[]>([]);
  const [filteredLogs, setFilteredLogs] = useState<AuditLog[]>([]);
  const [loading, setLoading] = useState(false);
  const [searchTerm, setSearchTerm] = useState('');
  const [actionTypeFilter, setActionTypeFilter] = useState('all');
  const [entityTypeFilter, setEntityTypeFilter] = useState('all');
  const [dateFilter, setDateFilter] = useState('7d');
  const [showFilters, setShowFilters] = useState(false);
  const [selectedLog, setSelectedLog] = useState<AuditLog | null>(null);
  const [page, setPage] = useState(0);
  const [pageSize] = useState(20);

  const showToast = (message: string, type: ToastType) => {
    const id = Date.now().toString();
    setToasts(prev => [...prev, { id, message, type }]);
  };

  const removeToast = (id: string) => {
    setToasts(prev => prev.filter(toast => toast.id !== id));
  };

  useEffect(() => {
    loadLogs();
  }, [dateFilter]);

  useEffect(() => {
    applyFilters();
  }, [searchTerm, actionTypeFilter, entityTypeFilter, logs]);

  const loadLogs = () => {
    setLoading(true);
    // Mock data - in production, this would be an API call
    const mockLogs: AuditLog[] = [
      {
        id: '1',
        userId: 'user-1',
        userName: 'Admin User',
        userEmail: 'admin@reconiq.com',
        action: 'Resolved exception EXC-001',
        actionType: 'RESOLVE',
        entityType: 'EXCEPTION',
        entityId: 'EXC-001',
        details: 'Exception resolved with note: Duplicate transaction identified and removed',
        ipAddress: '192.168.1.100',
        timestamp: new Date().toISOString(),
        status: 'SUCCESS'
      },
      {
        id: '2',
        userId: 'user-2',
        userName: 'John Doe',
        userEmail: 'john@reconiq.com',
        action: 'Started reconciliation job JOB-12346',
        actionType: 'CREATE',
        entityType: 'JOB',
        entityId: 'JOB-12346',
        details: 'Uploaded bank_statement_july_2026.csv (1520 records)',
        ipAddress: '192.168.1.101',
        timestamp: new Date(Date.now() - 3600000).toISOString(),
        status: 'SUCCESS'
      },
      {
        id: '3',
        userId: 'user-1',
        userName: 'Admin User',
        userEmail: 'admin@reconiq.com',
        action: 'Created new matching rule',
        actionType: 'CONFIG',
        entityType: 'RULE',
        entityId: 'rule-5',
        details: 'Rule: "Amount Tolerance Match" with ±0.50 tolerance',
        ipAddress: '192.168.1.100',
        timestamp: new Date(Date.now() - 7200000).toISOString(),
        status: 'SUCCESS'
      },
      {
        id: '4',
        userId: 'user-3',
        userName: 'Jane Smith',
        userEmail: 'jane@reconiq.com',
        action: 'User login',
        actionType: 'LOGIN',
        entityType: 'SYSTEM',
        details: 'Successful login from web application',
        ipAddress: '192.168.1.102',
        timestamp: new Date(Date.now() - 10800000).toISOString(),
        status: 'SUCCESS'
      },
      {
        id: '5',
        userId: 'user-2',
        userName: 'John Doe',
        userEmail: 'john@reconiq.com',
        action: 'Downloaded transaction report',
        actionType: 'DOWNLOAD',
        entityType: 'REPORT',
        entityId: 'report-123',
        details: 'Exception Analysis Report (PDF)',
        ipAddress: '192.168.1.101',
        timestamp: new Date(Date.now() - 14400000).toISOString(),
        status: 'SUCCESS'
      },
      {
        id: '6',
        userId: 'user-1',
        userName: 'Admin User',
        userEmail: 'admin@reconiq.com',
        action: 'Updated user permissions',
        actionType: 'UPDATE',
        entityType: 'USER',
        entityId: 'user-4',
        details: 'Changed role from ANALYST to MANAGER',
        ipAddress: '192.168.1.100',
        timestamp: new Date(Date.now() - 18000000).toISOString(),
        status: 'SUCCESS'
      }
    ];

    setLogs(mockLogs);
    setFilteredLogs(mockLogs);
    setLoading(false);
  };

  const applyFilters = () => {
    let filtered = [...logs];

    // Search filter
    if (searchTerm) {
      const term = searchTerm.toLowerCase();
      filtered = filtered.filter(log =>
        log.action.toLowerCase().includes(term) ||
        log.userName.toLowerCase().includes(term) ||
        log.userEmail.toLowerCase().includes(term) ||
        log.details?.toLowerCase().includes(term)
      );
    }

    // Action type filter
    if (actionTypeFilter !== 'all') {
      filtered = filtered.filter(log => log.actionType === actionTypeFilter);
    }

    // Entity type filter
    if (entityTypeFilter !== 'all') {
      filtered = filtered.filter(log => log.entityType === entityTypeFilter);
    }

    setFilteredLogs(filtered);
    setPage(0);
  };

  const handleExport = () => {
    try {
      const csvContent = [
        ['Timestamp', 'User', 'Action', 'Type', 'Entity', 'Status', 'IP Address', 'Details'].join(','),
        ...filteredLogs.map(log => [
          formatDate(log.timestamp),
          log.userName,
          log.action,
          log.actionType,
          log.entityType,
          log.status,
          log.ipAddress || 'N/A',
          `"${log.details || 'N/A'}"`
        ].join(','))
      ].join('\n');

      const blob = new Blob([csvContent], { type: 'text/csv' });
      const url = URL.createObjectURL(blob);
      const link = document.createElement('a');
      link.href = url;
      link.download = `audit_logs_${new Date().toISOString().split('T')[0]}.csv`;
      document.body.appendChild(link);
      link.click();
      document.body.removeChild(link);
      URL.revokeObjectURL(url);

      showToast('Audit logs exported successfully', 'success');
    } catch (error) {
      showToast('Failed to export audit logs', 'error');
    }
  };

  const getActionTypeColor = (type: string) => {
    const colors: Record<string, string> = {
      'CREATE': 'bg-green-100 text-green-800',
      'UPDATE': 'bg-blue-100 text-blue-800',
      'DELETE': 'bg-red-100 text-red-800',
      'LOGIN': 'bg-purple-100 text-purple-800',
      'LOGOUT': 'bg-gray-100 text-gray-800',
      'RESOLVE': 'bg-cyan-100 text-cyan-800',
      'UPLOAD': 'bg-indigo-100 text-indigo-800',
      'DOWNLOAD': 'bg-orange-100 text-orange-800',
      'CONFIG': 'bg-yellow-100 text-yellow-800'
    };
    return colors[type] || 'bg-gray-100 text-gray-800';
  };

  const paginatedLogs = filteredLogs.slice(page * pageSize, (page + 1) * pageSize);
  const totalPages = Math.ceil(filteredLogs.length / pageSize);

  return (
    <>
      <ToastContainer toasts={toasts} removeToast={removeToast} />
      <DashboardLayout>
        <div className="p-8">
          {/* Header */}
          <div className="mb-6">
            <h1 className="text-3xl font-bold text-gray-900">Audit Logs</h1>
            <p className="text-gray-600 mt-1">Track all system activities and changes</p>
          </div>

          {/* Filters Bar */}
          <Card className="mb-6">
            <CardContent className="pt-6">
              <div className="flex flex-col md:flex-row gap-4">
                {/* Search */}
                <div className="flex-1 relative">
                  <Search className="absolute left-3 top-1/2 transform -translate-y-1/2 w-4 h-4 text-gray-400" />
                  <input
                    type="text"
                    placeholder="Search logs..."
                    value={searchTerm}
                    onChange={(e) => setSearchTerm(e.target.value)}
                    className="w-full pl-10 pr-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent text-gray-900"
                  />
                </div>

                {/* Date Range */}
                <select
                  value={dateFilter}
                  onChange={(e) => setDateFilter(e.target.value)}
                  className="px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent bg-white text-gray-900"
                >
                  <option value="24h">Last 24 Hours</option>
                  <option value="7d">Last 7 Days</option>
                  <option value="30d">Last 30 Days</option>
                  <option value="90d">Last 90 Days</option>
                </select>

                {/* Toggle Filters */}
                <Button
                  variant="outline"
                  onClick={() => setShowFilters(!showFilters)}
                  className="flex items-center gap-2"
                >
                  <Filter className="w-4 h-4" />
                  Filters
                </Button>

                {/* Export */}
                <Button
                  variant="outline"
                  onClick={handleExport}
                  className="flex items-center gap-2"
                >
                  <Download className="w-4 h-4" />
                  Export
                </Button>
              </div>

              {/* Advanced Filters */}
              {showFilters && (
                <div className="mt-4 pt-4 border-t grid grid-cols-1 md:grid-cols-2 gap-4">
                  <div>
                    <label className="block text-sm font-semibold text-gray-900 mb-2">
                      Action Type
                    </label>
                    <select
                      value={actionTypeFilter}
                      onChange={(e) => setActionTypeFilter(e.target.value)}
                      className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent bg-white text-gray-900"
                    >
                      <option value="all">All Actions</option>
                      <option value="CREATE">Create</option>
                      <option value="UPDATE">Update</option>
                      <option value="DELETE">Delete</option>
                      <option value="LOGIN">Login</option>
                      <option value="LOGOUT">Logout</option>
                      <option value="RESOLVE">Resolve</option>
                      <option value="UPLOAD">Upload</option>
                      <option value="DOWNLOAD">Download</option>
                      <option value="CONFIG">Configuration</option>
                    </select>
                  </div>
                  <div>
                    <label className="block text-sm font-semibold text-gray-900 mb-2">
                      Entity Type
                    </label>
                    <select
                      value={entityTypeFilter}
                      onChange={(e) => setEntityTypeFilter(e.target.value)}
                      className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent bg-white text-gray-900"
                    >
                      <option value="all">All Entities</option>
                      <option value="USER">User</option>
                      <option value="TRANSACTION">Transaction</option>
                      <option value="EXCEPTION">Exception</option>
                      <option value="JOB">Job</option>
                      <option value="RULE">Rule</option>
                      <option value="REPORT">Report</option>
                      <option value="SYSTEM">System</option>
                    </select>
                  </div>
                </div>
              )}
            </CardContent>
          </Card>

          {/* Statistics */}
          <div className="grid grid-cols-1 md:grid-cols-4 gap-4 mb-6">
            <Card>
              <CardContent className="pt-6">
                <div className="flex items-center gap-3">
                  <Activity className="w-8 h-8 text-blue-600" />
                  <div>
                    <p className="text-2xl font-bold text-gray-900">{filteredLogs.length}</p>
                    <p className="text-sm text-gray-600">Total Activities</p>
                  </div>
                </div>
              </CardContent>
            </Card>
            <Card>
              <CardContent className="pt-6">
                <div className="flex items-center gap-3">
                  <User className="w-8 h-8 text-green-600" />
                  <div>
                    <p className="text-2xl font-bold text-gray-900">{new Set(logs.map(l => l.userId)).size}</p>
                    <p className="text-sm text-gray-600">Active Users</p>
                  </div>
                </div>
              </CardContent>
            </Card>
            <Card>
              <CardContent className="pt-6">
                <div className="flex items-center gap-3">
                  <Calendar className="w-8 h-8 text-purple-600" />
                  <div>
                    <p className="text-2xl font-bold text-gray-900">{logs.filter(l => new Date(l.timestamp) > new Date(Date.now() - 86400000)).length}</p>
                    <p className="text-sm text-gray-600">Last 24 Hours</p>
                  </div>
                </div>
              </CardContent>
            </Card>
            <Card>
              <CardContent className="pt-6">
                <div className="flex items-center gap-3">
                  <FileSearch className="w-8 h-8 text-orange-600" />
                  <div>
                    <p className="text-2xl font-bold text-gray-900">{logs.filter(l => l.status === 'FAILURE').length}</p>
                    <p className="text-sm text-gray-600">Failed Actions</p>
                  </div>
                </div>
              </CardContent>
            </Card>
          </div>

          {/* Audit Logs Table */}
          <Card>
            <CardHeader>
              <CardTitle className="flex items-center justify-between">
                <span className="flex items-center gap-2">
                  <FileSearch className="w-5 h-5" />
                  Activity Log ({filteredLogs.length} entries)
                </span>
              </CardTitle>
            </CardHeader>
            <CardContent>
              {loading ? (
                <div className="text-center py-12">
                  <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-blue-600 mx-auto mb-4"></div>
                  <p className="text-gray-600">Loading audit logs...</p>
                </div>
              ) : paginatedLogs.length === 0 ? (
                <div className="text-center py-12 text-gray-500">
                  <FileSearch className="w-16 h-16 mx-auto mb-3 text-gray-300" />
                  <p className="text-lg font-medium">No audit logs found</p>
                  <p className="text-sm mt-1">Try adjusting your filters</p>
                </div>
              ) : (
                <>
                  <div className="space-y-3">
                    {paginatedLogs.map((log) => (
                      <div
                        key={log.id}
                        className="flex items-center justify-between p-4 border border-gray-200 rounded-lg hover:bg-gray-50 cursor-pointer"
                        onClick={() => setSelectedLog(log)}
                      >
                        <div className="flex items-center gap-4 flex-1">
                          <div className={`w-2 h-2 rounded-full ${log.status === 'SUCCESS' ? 'bg-green-600' : 'bg-red-600'}`} />
                          <div className="flex-1 min-w-0">
                            <div className="flex items-center gap-2 mb-1">
                              <p className="text-sm font-medium text-gray-900">{log.action}</p>
                              <span className={`text-xs px-2 py-0.5 rounded-full ${getActionTypeColor(log.actionType)}`}>
                                {log.actionType}
                              </span>
                            </div>
                            <p className="text-xs text-gray-500">
                              by {log.userName} • {formatDate(log.timestamp)}
                              {log.ipAddress && ` • ${log.ipAddress}`}
                            </p>
                          </div>
                        </div>
                        <div className="flex items-center gap-3">
                          <Badge variant={log.entityType === 'EXCEPTION' ? 'danger' : 'info'}>
                            {log.entityType}
                          </Badge>
                          <Button size="sm" variant="outline">
                            <Eye className="w-4 h-4" />
                          </Button>
                        </div>
                      </div>
                    ))}
                  </div>

                  {/* Pagination */}
                  {totalPages > 1 && (
                    <div className="flex items-center justify-between mt-6">
                      <p className="text-sm text-gray-600">
                        Showing {page * pageSize + 1}-{Math.min((page + 1) * pageSize, filteredLogs.length)} of {filteredLogs.length}
                      </p>
                      <div className="flex gap-2">
                        <Button
                          variant="outline"
                          size="sm"
                          disabled={page === 0}
                          onClick={() => setPage(p => p - 1)}
                        >
                          Previous
                        </Button>
                        <span className="px-4 py-2 text-sm text-gray-600">
                          Page {page + 1} of {totalPages}
                        </span>
                        <Button
                          variant="outline"
                          size="sm"
                          disabled={page >= totalPages - 1}
                          onClick={() => setPage(p => p + 1)}
                        >
                          Next
                        </Button>
                      </div>
                    </div>
                  )}
                </>
              )}
            </CardContent>
          </Card>
        </div>

        {/* Details Modal */}
        {selectedLog && (
          <div className="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50 p-4">
            <div className="bg-white rounded-lg shadow-xl max-w-2xl w-full max-h-[90vh] overflow-y-auto">
              <div className="p-6">
                <div className="flex items-center justify-between mb-6">
                  <h2 className="text-2xl font-bold text-gray-900">Audit Log Details</h2>
                  <button
                    onClick={() => setSelectedLog(null)}
                    className="text-gray-400 hover:text-gray-600"
                  >
                    <X className="w-6 h-6" />
                  </button>
                </div>

                <div className="space-y-4">
                  <div>
                    <label className="text-sm font-semibold text-gray-700">Action</label>
                    <p className="text-gray-900 mt-1">{selectedLog.action}</p>
                  </div>
                  <div className="grid grid-cols-2 gap-4">
                    <div>
                      <label className="text-sm font-semibold text-gray-700">Action Type</label>
                      <p className="text-gray-900 mt-1">
                        <span className={`text-xs px-2 py-1 rounded-full ${getActionTypeColor(selectedLog.actionType)}`}>
                          {selectedLog.actionType}
                        </span>
                      </p>
                    </div>
                    <div>
                      <label className="text-sm font-semibold text-gray-700">Entity Type</label>
                      <p className="text-gray-900 mt-1">
                        <Badge variant="info">{selectedLog.entityType}</Badge>
                      </p>
                    </div>
                  </div>
                  <div>
                    <label className="text-sm font-semibold text-gray-700">User</label>
                    <p className="text-gray-900 mt-1">{selectedLog.userName} ({selectedLog.userEmail})</p>
                  </div>
                  <div>
                    <label className="text-sm font-semibold text-gray-700">Timestamp</label>
                    <p className="text-gray-900 mt-1">{formatDate(selectedLog.timestamp)}</p>
                  </div>
                  {selectedLog.ipAddress && (
                    <div>
                      <label className="text-sm font-semibold text-gray-700">IP Address</label>
                      <p className="text-gray-900 mt-1">{selectedLog.ipAddress}</p>
                    </div>
                  )}
                  {selectedLog.entityId && (
                    <div>
                      <label className="text-sm font-semibold text-gray-700">Entity ID</label>
                      <p className="text-gray-900 mt-1 font-mono text-sm">{selectedLog.entityId}</p>
                    </div>
                  )}
                  {selectedLog.details && (
                    <div>
                      <label className="text-sm font-semibold text-gray-700">Details</label>
                      <p className="text-gray-900 mt-1 bg-gray-50 p-3 rounded">{selectedLog.details}</p>
                    </div>
                  )}
                  <div>
                    <label className="text-sm font-semibold text-gray-700">Status</label>
                    <p className="text-gray-900 mt-1">
                      <Badge variant={selectedLog.status === 'SUCCESS' ? 'success' : 'danger'}>
                        {selectedLog.status}
                      </Badge>
                    </p>
                  </div>
                </div>

                <div className="mt-6 flex justify-end">
                  <Button onClick={() => setSelectedLog(null)}>
                    Close
                  </Button>
                </div>
              </div>
            </div>
          </div>
        )}
      </DashboardLayout>
    </>
  );
}

