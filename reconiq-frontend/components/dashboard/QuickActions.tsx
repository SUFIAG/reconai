'use client';

import React from 'react';
import { Card, CardHeader, CardTitle, CardContent } from '@/components/ui/Card';
import {
  Upload,
  PlayCircle,
  AlertCircle,
  FileText,
  Settings,
  BarChart3,
} from 'lucide-react';
import { useRouter } from 'next/navigation';

export function QuickActions() {
  const router = useRouter();

  const actions = [
    {
      id: 'upload',
      title: 'Upload File',
      description: 'Upload CSV for reconciliation',
      icon: <Upload className="w-6 h-6" />,
      color: 'bg-blue-600 hover:bg-blue-700',
      onClick: () => router.push('/upload'),
    },
    {
      id: 'reconcile',
      title: 'Start Job',
      description: 'Upload files & reconcile',
      icon: <PlayCircle className="w-6 h-6" />,
      color: 'bg-green-600 hover:bg-green-700',
      onClick: () => router.push('/upload'),
    },
    {
      id: 'exceptions',
      title: 'Exceptions',
      description: 'Review exceptions',
      icon: <AlertCircle className="w-6 h-6" />,
      color: 'bg-orange-600 hover:bg-orange-700',
      onClick: () => router.push('/exceptions'),
    },
    {
      id: 'rules',
      title: 'Create Rule',
      description: 'Define rules',
      icon: <Settings className="w-6 h-6" />,
      color: 'bg-purple-600 hover:bg-purple-700',
      onClick: () => router.push('/rules'),
    },
    {
      id: 'reports',
      title: 'Reports',
      description: 'Download reports',
      icon: <BarChart3 className="w-6 h-6" />,
      color: 'bg-indigo-600 hover:bg-indigo-700',
      onClick: () => router.push('/reports'),
    },
    {
      id: 'transactions',
      title: 'Transactions',
      description: 'Browse all',
      icon: <FileText className="w-6 h-6" />,
      color: 'bg-teal-600 hover:bg-teal-700',
      onClick: () => router.push('/transactions'),
    },
  ];

  return (
    <Card>
      <CardHeader>
        <CardTitle>Quick Actions</CardTitle>
      </CardHeader>
      <CardContent>
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
          {actions.map((action) => (
            <button
              key={action.id}
              onClick={action.onClick}
              className={`${action.color} text-white p-5 rounded-lg shadow hover:shadow-lg transition-all transform hover:scale-105 text-left flex flex-col gap-2 min-h-[110px]`}
            >
              <div>{action.icon}</div>
              <div>
                <h3 className="text-sm font-bold mb-0.5">{action.title}</h3>
                <p className="text-xs opacity-90">{action.description}</p>
              </div>
            </button>
          ))}
        </div>
      </CardContent>
    </Card>
  );
}

