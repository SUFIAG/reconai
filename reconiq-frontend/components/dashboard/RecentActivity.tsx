'use client';

import React from 'react';
import { Card, CardHeader, CardTitle, CardContent } from '@/components/ui/Card';
import { Badge } from '@/components/ui/Badge';
import { formatDateTime } from '@/lib/utils';
import {
  CheckCircle,
  XCircle,
  AlertCircle,
  Upload,
  PlayCircle,
  FileText,
} from 'lucide-react';

export interface ActivityItem {
  id: string;
  type: 'job_completed' | 'job_failed' | 'file_uploaded' | 'exception_resolved' | 'job_started';
  message: string;
  timestamp: string;
  details?: string;
}

interface RecentActivityProps {
  activities: ActivityItem[];
}

export function RecentActivity({ activities }: RecentActivityProps) {
  const getIcon = (type: ActivityItem['type']) => {
    const iconClass = 'w-5 h-5';
    switch (type) {
      case 'job_completed':
        return <CheckCircle className={`${iconClass} text-green-600`} />;
      case 'job_failed':
        return <XCircle className={`${iconClass} text-red-600`} />;
      case 'file_uploaded':
        return <Upload className={`${iconClass} text-blue-600`} />;
      case 'exception_resolved':
        return <AlertCircle className={`${iconClass} text-orange-600`} />;
      case 'job_started':
        return <PlayCircle className={`${iconClass} text-purple-600`} />;
      default:
        return <FileText className={`${iconClass} text-gray-600`} />;
    }
  };

  const getStatusBadge = (type: ActivityItem['type']) => {
    switch (type) {
      case 'job_completed':
        return <Badge variant="success">Completed</Badge>;
      case 'job_failed':
        return <Badge variant="danger">Failed</Badge>;
      case 'file_uploaded':
        return <Badge variant="info">Uploaded</Badge>;
      case 'exception_resolved':
        return <Badge variant="warning">Resolved</Badge>;
      case 'job_started':
        return <Badge variant="info">Started</Badge>;
      default:
        return <Badge variant="default">Event</Badge>;
    }
  };

  return (
    <Card>
      <CardHeader>
        <CardTitle>Recent Activity</CardTitle>
      </CardHeader>
      <CardContent>
        <div className="space-y-4">
          {activities.length === 0 ? (
            <div className="text-center py-8 text-gray-500">
              <FileText className="w-12 h-12 mx-auto mb-2 text-gray-400" />
              <p>No recent activity</p>
            </div>
          ) : (
            activities.map((activity) => (
              <div
                key={activity.id}
                className="flex items-start gap-4 p-4 rounded-lg hover:bg-gray-50 transition-colors"
              >
                <div className="flex-shrink-0 mt-1">{getIcon(activity.type)}</div>
                <div className="flex-1 min-w-0">
                  <div className="flex items-center justify-between gap-2 mb-1">
                    <p className="text-sm font-medium text-gray-900 truncate">
                      {activity.message}
                    </p>
                    {getStatusBadge(activity.type)}
                  </div>
                  {activity.details && (
                    <p className="text-xs text-gray-600 mb-1">{activity.details}</p>
                  )}
                  <p className="text-xs text-gray-500">{formatDateTime(activity.timestamp)}</p>
                </div>
              </div>
            ))
          )}
        </div>
      </CardContent>
    </Card>
  );
}

