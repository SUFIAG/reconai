'use client';

import { useEffect, useState } from 'react';
import { useRouter, useParams } from 'next/navigation';
import { DashboardLayout } from '@/components/layout/DashboardLayout';
import { Card, CardHeader, CardTitle, CardContent } from '@/components/ui/Card';
import { Badge } from '@/components/ui/Badge';
import { Button } from '@/components/ui/Button';
import { jobsApi, type ReconciliationJob } from '@/lib/api/jobs';
import { formatDateTime } from '@/lib/utils';
import {
  ArrowLeft,
  PlayCircle,
  CheckCircle,
  XCircle,
  Clock,
  Download,
  RefreshCw,
  AlertTriangle,
} from 'lucide-react';

export default function JobDetailsPage() {
  const router = useRouter();
  const params = useParams();
  const jobId = params.id as string;
  const [job, setJob] = useState<ReconciliationJob | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    loadJobDetails();
  }, [jobId]);

  const loadJobDetails = async () => {
    try {
      setLoading(true);
      const data = await jobsApi.getJobById(jobId);
      setJob(data);
      setError('');
    } catch (err: any) {
      setError('Failed to load job details');
      console.error(err);
    } finally {
      setLoading(false);
    }
  };

  const getStatusIcon = (status: string) => {
    const iconClass = 'w-6 h-6';
    switch (status) {
      case 'COMPLETED':
        return <CheckCircle className={`${iconClass} text-green-600`} />;
      case 'PROCESSING':
        return <PlayCircle className={`${iconClass} text-blue-600 animate-spin`} />;
      case 'FAILED':
        return <XCircle className={`${iconClass} text-red-600`} />;
      case 'PENDING':
        return <Clock className={`${iconClass} text-yellow-600`} />;
      default:
        return <Clock className={`${iconClass} text-gray-600`} />;
    }
  };

  const getStatusBadge = (status: string) => {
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

  const handleRetry = async () => {
    try {
      await jobsApi.retryJob(jobId);
      alert('Job retry started successfully!');
      await loadJobDetails();
    } catch (error) {
      console.error('Error retrying job:', error);
      alert('Failed to retry job. Please try again.');
    }
  };

  const handleDownloadReport = () => {
    if (!job) return;

    try {
      // Create comprehensive job report CSV
      const headers = ['Metric', 'Value'];

      const calculateProgress = () => {
        if (job.totalRecords === 0) return 0;
        return Math.round((job.processedRecords / job.totalRecords) * 100);
      };

      const calculateMatchRate = () => {
        if (job.totalRecords === 0) return 0;
        return Math.round((job.matchedRecords / job.totalRecords) * 100);
      };

      const rows = [
        ['Job Report', ''],
        ['Generated At', new Date().toLocaleString()],
        [''],
        ['Job Details', ''],
        ['Job ID', job.id],
        ['File Name', job.fileName || 'N/A'],
        ['Uploaded By', job.uploadedBy || 'N/A'],
        ['Status', job.status],
        ['Started At', job.startedAt ? formatDateTime(job.startedAt) : 'N/A'],
        ['Completed At', job.completedAt ? formatDateTime(job.completedAt) : 'N/A'],
        [''],
        ['Statistics', ''],
        ['Total Records', job.totalRecords?.toLocaleString() || '0'],
        ['Processed Records', job.processedRecords?.toLocaleString() || '0'],
        ['Matched Records', job.matchedRecords?.toLocaleString() || '0'],
        ['Unmatched Records', job.unmatchedRecords?.toLocaleString() || '0'],
        ['Exceptions Count', job.exceptionsCount?.toString() || '0'],
        [''],
        ['Performance Metrics', ''],
        ['Progress', `${calculateProgress()}%`],
        ['Match Rate', `${calculateMatchRate()}%`],
      ];

      if (job.errorMessage) {
        rows.push([''], ['Error Information', ''], ['Error Message', job.errorMessage]);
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
      console.error('Error downloading report:', error);
      alert('Failed to download report. Please try again.');
    }
  };

  if (loading) {
    return (
      <DashboardLayout>
        <div className="p-8">
          <div className="flex items-center justify-center h-64">
            <div className="text-center">
              <RefreshCw className="w-12 h-12 text-blue-600 animate-spin mx-auto mb-4" />
              <p className="text-gray-600">Loading job details...</p>
            </div>
          </div>
        </div>
      </DashboardLayout>
    );
  }

  if (error || !job) {
    return (
      <DashboardLayout>
        <div className="p-8">
          <Card>
            <CardContent className="p-12 text-center">
              <AlertTriangle className="w-16 h-16 text-red-600 mx-auto mb-4" />
              <h3 className="text-xl font-semibold text-gray-900 mb-2">Job Not Found</h3>
              <p className="text-gray-600 mb-6">{error || 'The requested job could not be found.'}</p>
              <Button onClick={() => router.push('/jobs')}>
                <ArrowLeft className="w-4 h-4 mr-2" />
                Back to Jobs
              </Button>
            </CardContent>
          </Card>
        </div>
      </DashboardLayout>
    );
  }

  return (
    <DashboardLayout>
      <div className="p-8">
        {/* Header */}
        <div className="mb-6">
          <Button
            variant="outline"
            size="sm"
            onClick={() => router.push('/jobs')}
            className="mb-4"
          >
            <ArrowLeft className="w-4 h-4 mr-2" />
            Back to Jobs
          </Button>
          <div className="flex items-start justify-between">
            <div>
              <h1 className="text-3xl font-bold text-gray-900 mb-2">Job Details</h1>
              <p className="text-gray-600">Job ID: {job.id}</p>
            </div>
            <div className="flex gap-3">
              {job.status === 'FAILED' && (
                <Button onClick={handleRetry} variant="outline">
                  <RefreshCw className="w-4 h-4 mr-2" />
                  Retry
                </Button>
              )}
              <Button onClick={handleDownloadReport}>
                <Download className="w-4 h-4 mr-2" />
                Download Report
              </Button>
            </div>
          </div>
        </div>

        {/* Status Overview */}
        <div className="grid grid-cols-1 md:grid-cols-4 gap-6 mb-8">
          <Card>
            <CardContent className="p-6">
              <div className="flex items-center gap-4">
                {getStatusIcon(job.status)}
                <div>
                  <p className="text-sm text-gray-600 mb-1">Status</p>
                  {getStatusBadge(job.status)}
                </div>
              </div>
            </CardContent>
          </Card>

          <Card>
            <CardContent className="p-6">
              <p className="text-sm text-gray-600 mb-1">Progress</p>
              <div className="flex items-center gap-3">
                <div className="flex-1 bg-gray-200 rounded-full h-3">
                  <div
                    className="bg-blue-600 h-3 rounded-full transition-all"
                    style={{
                      width: `${job.totalRecords > 0 
                        ? ((job.processedRecords / job.totalRecords) * 100).toFixed(0) 
                        : 0}%`
                    }}
                  />
                </div>
                <span className="text-lg font-bold text-gray-900">
                  {job.totalRecords > 0
                    ? ((job.processedRecords / job.totalRecords) * 100).toFixed(0)
                    : 0}%
                </span>
              </div>
            </CardContent>
          </Card>

          <Card>
            <CardContent className="p-6">
              <p className="text-sm text-gray-600 mb-1">Total Records</p>
              <p className="text-2xl font-bold text-gray-900">
                {job.totalRecords?.toLocaleString() || 0}
              </p>
            </CardContent>
          </Card>

          <Card>
            <CardContent className="p-6">
              <p className="text-sm text-gray-600 mb-1">Match Rate</p>
              <p className="text-2xl font-bold text-green-600">
                {job.matchedRecords && job.totalRecords
                  ? ((job.matchedRecords / job.totalRecords) * 100).toFixed(1)
                  : 0}%
              </p>
            </CardContent>
          </Card>
        </div>

        {/* Job Information */}
        <div className="grid grid-cols-1 lg:grid-cols-2 gap-6 mb-8">
          <Card>
            <CardHeader>
              <CardTitle>Job Information</CardTitle>
            </CardHeader>
            <CardContent>
              <dl className="space-y-4">
                <div>
                  <dt className="text-sm font-medium text-gray-600">File Name</dt>
                  <dd className="text-base text-gray-900 mt-1">{job.fileName || 'N/A'}</dd>
                </div>
                <div>
                  <dt className="text-sm font-medium text-gray-600">Uploaded By</dt>
                  <dd className="text-base text-gray-900 mt-1">{job.uploadedBy || 'N/A'}</dd>
                </div>
                <div>
                  <dt className="text-sm font-medium text-gray-600">Started At</dt>
                  <dd className="text-base text-gray-900 mt-1">
                    {job.startedAt ? formatDateTime(job.startedAt) : 'N/A'}
                  </dd>
                </div>
                {job.completedAt && (
                  <div>
                    <dt className="text-sm font-medium text-gray-600">Completed At</dt>
                    <dd className="text-base text-gray-900 mt-1">
                      {formatDateTime(job.completedAt)}
                    </dd>
                  </div>
                )}
              </dl>
            </CardContent>
          </Card>

          <Card>
            <CardHeader>
              <CardTitle>Statistics</CardTitle>
            </CardHeader>
            <CardContent>
              <dl className="space-y-4">
                <div>
                  <dt className="text-sm font-medium text-gray-600">Matched Records</dt>
                  <dd className="text-base text-green-600 font-semibold mt-1">
                    {job.matchedRecords?.toLocaleString() || 0}
                  </dd>
                </div>
                <div>
                  <dt className="text-sm font-medium text-gray-600">Unmatched Records</dt>
                  <dd className="text-base text-orange-600 font-semibold mt-1">
                    {job.unmatchedRecords?.toLocaleString() || 0}
                  </dd>
                </div>
                <div>
                  <dt className="text-sm font-medium text-gray-600">Exceptions</dt>
                  <dd className="text-base text-red-600 font-semibold mt-1">
                    {job.exceptionsCount?.toLocaleString() || 0}
                  </dd>
                </div>
              </dl>
            </CardContent>
          </Card>
        </div>

        {/* Execution Logs */}
        {job.errorMessage && (
          <Card>
            <CardHeader>
              <CardTitle>Error Details</CardTitle>
            </CardHeader>
            <CardContent>
              <div className="bg-red-50 border border-red-200 text-red-800 p-4 rounded-lg">
                <p className="font-medium mb-2">Error Message:</p>
                <p className="text-sm">{job.errorMessage}</p>
              </div>
            </CardContent>
          </Card>
        )}
      </div>
    </DashboardLayout>
  );
}

