'use client';

import React from 'react';
import { Card, CardHeader, CardTitle, CardContent } from '@/components/ui/Card';
import { Badge } from '@/components/ui/Badge';
import { AlertTriangle, AlertCircle, TrendingUp, Info } from 'lucide-react';

export interface Alert {
  id: string;
  type: 'critical' | 'warning' | 'info';
  title: string;
  message: string;
  timestamp: string;
}

interface AlertsPanelProps {
  alerts: Alert[];
}

export function AlertsPanel({ alerts }: AlertsPanelProps) {
  const getIcon = (type: Alert['type']) => {
    const iconClass = 'w-5 h-5';
    switch (type) {
      case 'critical':
        return <AlertTriangle className={`${iconClass} text-red-600`} />;
      case 'warning':
        return <AlertCircle className={`${iconClass} text-yellow-600`} />;
      case 'info':
        return <Info className={`${iconClass} text-blue-600`} />;
      default:
        return <Info className={`${iconClass} text-gray-600`} />;
    }
  };

  const getBadgeVariant = (type: Alert['type']): 'danger' | 'warning' | 'info' => {
    switch (type) {
      case 'critical':
        return 'danger';
      case 'warning':
        return 'warning';
      case 'info':
        return 'info';
      default:
        return 'info';
    }
  };

  return (
    <Card>
      <CardHeader>
        <CardTitle className="flex items-center gap-2">
          <AlertTriangle className="w-5 h-5 text-orange-600" />
          Alerts & Notifications
        </CardTitle>
      </CardHeader>
      <CardContent>
        <div className="space-y-3">
          {alerts.length === 0 ? (
            <div className="text-center py-8 text-gray-500">
              <Info className="w-12 h-12 mx-auto mb-2 text-gray-400" />
              <p>No active alerts</p>
              <p className="text-xs mt-1">All systems operating normally</p>
            </div>
          ) : (
            alerts.map((alert) => (
              <div
                key={alert.id}
                className="flex items-start gap-3 p-4 rounded-lg border-l-4 bg-gray-50 hover:bg-gray-100 transition-colors"
                style={{
                  borderLeftColor:
                    alert.type === 'critical'
                      ? '#EF4444'
                      : alert.type === 'warning'
                      ? '#F59E0B'
                      : '#3B82F6',
                }}
              >
                <div className="flex-shrink-0">{getIcon(alert.type)}</div>
                <div className="flex-1 min-w-0">
                  <div className="flex items-center justify-between gap-2 mb-1">
                    <h4 className="text-sm font-semibold text-gray-900">{alert.title}</h4>
                    <Badge variant={getBadgeVariant(alert.type)}>
                      {alert.type.toUpperCase()}
                    </Badge>
                  </div>
                  <p className="text-sm text-gray-600 mb-1">{alert.message}</p>
                  <p className="text-xs text-gray-500">{alert.timestamp}</p>
                </div>
              </div>
            ))
          )}
        </div>
      </CardContent>
    </Card>
  );
}

