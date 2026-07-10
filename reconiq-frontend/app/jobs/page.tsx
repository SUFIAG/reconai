'use client';

import React, { useState, useEffect, useCallback } from 'react';
import { DashboardLayout } from '@/components/layout/DashboardLayout';
import { Card, CardHeader, CardTitle, CardContent } from '@/components/ui/Card';
import { Badge } from '@/components/ui/Badge';
import { Button } from '@/components/ui/Button';
import { PlayCircle, RefreshCw, Eye, Download, Plus } from 'lucide-react';
import { useRouter } from 'next/navigation';
import { jobsApi, type ReconciliationJob } from '@/lib/api/jobs';

export default function JobsPage() {
  const router = useRouter();
  const [statusFilter, setStatusFilter] = useState('all');
  const [jobs, setJobs] = useState<ReconciliationJob[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [actionLoading, setActionLoading] = useState<string | null>(null);

  const loadJobs = useCallback(async () => {
    try {
      setLoading(true);
      setError('');
      const response = await jobsApi.getAllJobs(statusFilter === 'all' ? undefined : statusFilter);
      setJobs(response.content || []);
    } catch (err) {
      console.error('Error loading jobs:', err);
      setError(err instanceof Error ? err.message : 'Failed to load jobs');
    } finally {
      setLoading(false);
    }
  }, [statusFilter]);

  useEffect(() => {
    loadJobs();
  }, [loadJobs]);

  const handleStartJob = async (jobId: string) => {
    try {
      setActionLoading(jobId);
      await jobsApi.startJob(jobId);
      // Show success toast
      alert('Job started successfully! Matching engine is running...');
      // Refresh jobs list
      await loadJobs();
    } catch (err) {
      console.error('Error starting job:', err);
      alert('Failed to start job: ' + (err instanceof Error ? err.message : 'Unknown error'));
    } finally {
      setActionLoading(null);
    }
  };

  const handleRetryJob = async (jobId: string) => {
    try {
      setActionLoading(jobId);
      await jobsApi.retryJob(jobId);
      alert('Job retry started successfully!');
      await loadJobs();
    } catch (err) {
      console.error('Error retrying job:', err);
      alert('Failed to retry job: ' + (err instanceof Error ? err.message : 'Unknown error'));
    } finally {
      setActionLoading(null);
    }
  };

  const calculateProgress = (job: ReconciliationJob) => {
    if (job.totalRecords === 0) return 0;
    return Math.round((job.processedRecords / job.totalRecords) * 100);
  };

  const calculateMatchRate = (job: ReconciliationJob) => {
    if (job.processedRecords === 0) return 0;
    return Math.round((job.matchedRecords / job.processedRecords) * 100);
  };

  const downloadJobReport = (job: ReconciliationJob) => {
    try {
      // Create comprehensive job report CSV
      const headers = ['Metric', 'Value'];
      
      const rows = [
        ['Job ID', job.id],
        ['File Name', job.fileName],
        ['Uploaded By', job.uploadedBy],
        ['Status', job.status],
        ['Started At', new Date(job.startedAt).toLocaleString()],
        ['Completed At', job.completedAt ? new Date(job.completedAt).toLocaleString() : 'N/A'],
        [''],
        ['Total Records', job.totalRecords.toString()],
        ['Processed Records', job.processedRecords.toString()],
        ['Matched Records', job.matchedRecords.toString()],
        ['Unmatched Records', job.unmatchedRecords.toString()],
        ['Exceptions Count', job.exceptionsCount.toString()],
        [''],
        ['Progress', `${calculateProgress(job)}%`],
        ['Match Rate', `${calculateMatchRate(job)}%`],
      ];

      if (job.errorMessage) {
        rows.push([''], ['Error Message', job.errorMessage]);
      }

      const csvContent = [
        headers.join(','),
        ...rows.map(row => row.map(cell => `"${cell}"`).join(','))
      ].join('\n');

      const blob = new Blob([csvContent], { type: 'text/csv;charset=utf-8;' });
      const link = document.createElement('a');
      const url = URL.createObjectURL(blob);
      
      link.setAttribute('href', url);
      link.setAttribute('download', `job_report_${job.id.substring(0, 8)}_${new Date().toISOString().split('T')[0]}.csv`);
      link.style.visibility = 'hidden';
      
      document.body.appendChild(link);
      link.click();
      document.body.removeChild(link);
      
      console.log(`Downloaded report for job ${job.id}`);
    } catch (error) {
      console.error('Error downloading job report:', error);
      alert('Failed to download report. Please try again.');
    }
  };

  const getStatusBadge = (status: ReconciliationJob['status']) => {
    switch (status) {
      case 'COMPLETED':
        return <Badge variant="success">Completed</Badge>;
      case 'PROCESSING':
        return <Badge variant="info">Processing</Badge>;
      case 'FAILED':
        return <Badge variant="danger">Failed</Badge>;
      case 'PENDING':
        return <Badge variant="warning">Pending</Badge>;
      default:
        return <Badge variant="default">{status}</Badge>;
    }
  };

  return (
    <DashboardLayout>
      <div className="p-8">
        <div className="mb-6 flex items-center justify-between">
          <div>
            <h1 className="text-3xl font-bold text-gray-900">Reconciliation Jobs</h1>
            <p className="text-gray-600 mt-1">Monitor and manage reconciliation jobs</p>
          </div>
          <Button className="flex items-center gap-2" onClick={() => router.push('/upload')}>
            <Plus className="w-4 h-4" />
            New Job
          </Button>
        </div>

        <Card>
          <CardHeader>
            <div className="flex items-center justify-between">
              <CardTitle>Job List</CardTitle>
              <div className="flex items-center gap-4">
                <select
                  value={statusFilter}
                  onChange={(e) => setStatusFilter(e.target.value)}
                  className="px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent bg-white"
                >
                  <option value="all">All Status</option>
                  <option value="COMPLETED">Completed</option>
                  <option value="PROCESSING">Processing</option>
                  <option value="FAILED">Failed</option>
                  <option value="PENDING">Pending</option>
                </select>
                <Button variant="outline" size="sm" onClick={loadJobs}>
                  <RefreshCw className="w-4 h-4" />
                </Button>
              </div>
            </div>
          </CardHeader>
          <CardContent>
            {loading ? (
              <div className="text-center py-12">
                <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-blue-600 mx-auto mb-4"></div>
                <p className="text-gray-600">Loading jobs...</p>
              </div>
            ) : error ? (
              <div className="text-center py-12">
                <p className="text-red-600 mb-4">{error}</p>
                <Button onClick={loadJobs}>Retry</Button>
              </div>
            ) : jobs.length === 0 ? (
              <div className="text-center py-12 text-gray-500">
                <PlayCircle className="w-16 h-16 mx-auto mb-3 text-gray-400" />
                <p className="text-lg font-medium">No jobs found</p>
                <p className="text-sm mt-1">Start by uploading a file</p>
              </div>
            ) : (
              <div className="space-y-4">
                {jobs.map((job) => {
                  const progress = calculateProgress(job);
                  const matchRate = calculateMatchRate(job);

                  return (
                    <div
                      key={job.id}
                      className="border border-gray-200 rounded-lg p-6 hover:shadow-md transition-shadow"
                    >
                      <div className="flex items-start justify-between mb-4">
                        <div className="flex items-center gap-3">
                          <PlayCircle className="w-6 h-6 text-blue-600" />
                          <div>
                            <div className="flex items-center gap-2 mb-1">
                              <h3 className="text-lg font-semibold text-gray-900">{job.fileName}</h3>
                              {getStatusBadge(job.status)}
                            </div>
                            <p className="text-sm text-gray-500">
                              {job.id.substring(0, 20)}... • Started: {new Date(job.startedAt).toLocaleString()}
                              {job.completedAt && ` • Completed: ${new Date(job.completedAt).toLocaleString()}`}
                            </p>
                          </div>
                        </div>
                        <div className="flex gap-2">
                          <Button
                            size="sm"
                            variant="outline"
                            className="flex items-center gap-1"
                            onClick={() => router.push(`/jobs/${job.id}`)}
                          >
                            <Eye className="w-4 h-4" />
                            View Details
                          </Button>
                          {job.status === 'PENDING' && (
                            <Button
                              size="sm"
                              variant="primary"
                              className="flex items-center gap-1"
                              onClick={() => handleStartJob(job.id)}
                              disabled={actionLoading === job.id}
                            >
                              {actionLoading === job.id ? (
                                <div className="animate-spin rounded-full h-4 w-4 border-b-2 border-white"></div>
                              ) : (
                                <PlayCircle className="w-4 h-4" />
                              )}
                              Start Matching
                            </Button>
                          )}
                          {job.status === 'FAILED' && (
                            <Button
                              size="sm"
                              variant="outline"
                              className="flex items-center gap-1"
                              onClick={() => handleRetryJob(job.id)}
                              disabled={actionLoading === job.id}
                            >
                              {actionLoading === job.id ? (
                                <div className="animate-spin rounded-full h-4 w-4 border-b-2 border-gray-600"></div>
                              ) : (
                                <RefreshCw className="w-4 h-4" />
                              )}
                              Retry
                            </Button>
                          )}
                          {job.status === 'COMPLETED' && (
                            <Button
                              size="sm"
                              variant="outline"
                              className="flex items-center gap-1"
                              onClick={() => downloadJobReport(job)}
                            >
                              <Download className="w-4 h-4" />
                              Download
                            </Button>
                          )}
                        </div>
                      </div>

                      {/* Progress Bar */}
                      <div className="mb-4">
                        <div className="flex items-center justify-between mb-2">
                          <span className="text-sm text-gray-600">Progress</span>
                          <span className="text-sm font-semibold text-gray-900">{progress}%</span>
                        </div>
                        <div className="w-full bg-gray-200 rounded-full h-3">
                          <div
                            className={`h-3 rounded-full transition-all ${
                              job.status === 'COMPLETED'
                                ? 'bg-green-600'
                                : job.status === 'FAILED'
                                ? 'bg-red-600'
                                : 'bg-blue-600'
                            }`}
                            style={{ width: `${progress}%` }}
                          />
                        </div>
                      </div>

                      {/* Stats Grid */}
                      <div className="grid grid-cols-4 gap-4">
                        <div className="bg-gray-50 p-3 rounded-lg">
                          <p className="text-xs text-gray-500 mb-1">Total Records</p>
                          <p className="text-lg font-bold text-gray-900">
                            {job.totalRecords?.toLocaleString() || 0}
                          </p>
                        </div>
                        <div className="bg-green-50 p-3 rounded-lg">
                          <p className="text-xs text-gray-500 mb-1">Matched</p>
                          <p className="text-lg font-bold text-green-600">
                            {job.matchedRecords?.toLocaleString() || 0}
                          </p>
                        </div>
                        <div className="bg-orange-50 p-3 rounded-lg">
                          <p className="text-xs text-gray-500 mb-1">Exceptions</p>
                          <p className="text-lg font-bold text-orange-600">{job.exceptionsCount || 0}</p>
                        </div>
                        <div className="bg-blue-50 p-3 rounded-lg">
                          <p className="text-xs text-gray-500 mb-1">Match Rate</p>
                          <p className="text-lg font-bold text-blue-600">{matchRate}%</p>
                        </div>
                      </div>

                      {/* Error Message for Failed Jobs */}
                      {job.status === 'FAILED' && job.errorMessage && (
                        <div className="mt-4 p-3 bg-red-50 border border-red-200 rounded-lg">
                          <p className="text-sm text-red-800">
                            Job failed: {job.errorMessage}
                          </p>
                        </div>
                      )}
                    </div>
                  );
                })}
              </div>
            )}
          </CardContent>
        </Card>
      </div>
    </DashboardLayout>
  );
}

