'use client';

import React from 'react';
import { Card, CardHeader, CardTitle, CardContent } from '@/components/ui/Card';
import { Badge } from '@/components/ui/Badge';
import { Button } from '@/components/ui/Button';
import { formatDateTime } from '@/lib/utils';
import { Eye, PlayCircle, XCircle, CheckCircle, Clock } from 'lucide-react';

export interface RecentJob {
  id: string;
  fileName: string;
  status: 'COMPLETED' | 'PROCESSING' | 'FAILED' | 'PENDING';
  progress: number;
  totalRecords: number;
  matchedRecords: number;
  startedAt: string;
  completedAt?: string;
}

interface RecentJobsTableProps {
  jobs: RecentJob[];
  onViewJob?: (jobId: string) => void;
}

export function RecentJobsTable({ jobs, onViewJob }: RecentJobsTableProps) {
  const getStatusIcon = (status: RecentJob['status']) => {
    const iconClass = 'w-4 h-4';
    switch (status) {
      case 'COMPLETED':
        return <CheckCircle className={`${iconClass} text-green-600`} />;
      case 'PROCESSING':
        return <PlayCircle className={`${iconClass} text-blue-600`} />;
      case 'FAILED':
        return <XCircle className={`${iconClass} text-red-600`} />;
      case 'PENDING':
        return <Clock className={`${iconClass} text-yellow-600`} />;
      default:
        return <Clock className={`${iconClass} text-gray-600`} />;
    }
  };

  const getStatusBadge = (status: RecentJob['status']) => {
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
    <Card>
      <CardHeader>
        <CardTitle>Recent Jobs</CardTitle>
      </CardHeader>
      <CardContent>
        <div className="overflow-x-auto">
          {jobs.length === 0 ? (
            <div className="text-center py-12 text-gray-500">
              <PlayCircle className="w-16 h-16 mx-auto mb-3 text-gray-400" />
              <p className="text-lg font-medium">No jobs yet</p>
              <p className="text-sm mt-1">Start by uploading a file</p>
            </div>
          ) : (
            <table className="w-full">
              <thead>
                <tr className="border-b border-gray-200">
                  <th className="text-left py-3 px-4 text-sm font-semibold text-gray-700">
                    Job ID
                  </th>
                  <th className="text-left py-3 px-4 text-sm font-semibold text-gray-700">
                    File Name
                  </th>
                  <th className="text-left py-3 px-4 text-sm font-semibold text-gray-700">
                    Status
                  </th>
                  <th className="text-left py-3 px-4 text-sm font-semibold text-gray-700">
                    Progress
                  </th>
                  <th className="text-left py-3 px-4 text-sm font-semibold text-gray-700">
                    Records
                  </th>
                  <th className="text-left py-3 px-4 text-sm font-semibold text-gray-700">
                    Started
                  </th>
                  <th className="text-right py-3 px-4 text-sm font-semibold text-gray-700">
                    Actions
                  </th>
                </tr>
              </thead>
              <tbody>
                {jobs.map((job) => (
                  <tr
                    key={job.id}
                    className="border-b border-gray-100 hover:bg-gray-50 transition-colors"
                  >
                    <td className="py-4 px-4">
                      <span className="text-sm font-mono text-gray-900">
                        {job.id.slice(0, 8)}...
                      </span>
                    </td>
                    <td className="py-4 px-4">
                      <span className="text-sm text-gray-900">{job.fileName}</span>
                    </td>
                    <td className="py-4 px-4">
                      <div className="flex items-center gap-2">
                        {getStatusIcon(job.status)}
                        {getStatusBadge(job.status)}
                      </div>
                    </td>
                    <td className="py-4 px-4">
                      <div className="flex items-center gap-2">
                        <div className="flex-1 bg-gray-200 rounded-full h-2 max-w-[100px]">
                          <div
                            className="bg-blue-600 h-2 rounded-full transition-all"
                            style={{ width: `${job.progress}%` }}
                          />
                        </div>
                        <span className="text-xs text-gray-600">{job.progress}%</span>
                      </div>
                    </td>
                    <td className="py-4 px-4">
                      <span className="text-sm text-gray-900">
                        {job.matchedRecords} / {job.totalRecords}
                      </span>
                    </td>
                    <td className="py-4 px-4">
                      <span className="text-sm text-gray-600">
                        {formatDateTime(job.startedAt)}
                      </span>
                    </td>
                    <td className="py-4 px-4 text-right">
                      <Button
                        size="sm"
                        variant="outline"
                        onClick={() => onViewJob?.(job.id)}
                        className="inline-flex items-center gap-1"
                      >
                        <Eye className="w-3 h-3" />
                        View
                      </Button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          )}
        </div>
      </CardContent>
    </Card>
  );
}

