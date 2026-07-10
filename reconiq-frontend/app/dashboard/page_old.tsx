'use client';

import { useEffect, useState } from 'react';
import { useRouter } from 'next/navigation';
import { useAuthStore } from '@/lib/store/authStore';
import { dashboardApi, type DashboardMetrics } from '@/lib/api/dashboard';
import { formatCurrency, formatNumber, formatPercentage } from '@/lib/utils';
import { DashboardLayout } from '@/components/layout/DashboardLayout';
import { DashboardFilters, type DashboardFilterState } from '@/components/dashboard/DashboardFilters';
import { KPICard } from '@/components/dashboard/KPICard';
import {
  TransactionTrendChart,
  MatchDistributionChart,
  ExceptionTypesChart,
  VolumeTrendChart,
} from '@/components/dashboard/Charts';
import { RecentActivity, type ActivityItem } from '@/components/dashboard/RecentActivity';
import { AlertsPanel, type Alert } from '@/components/dashboard/AlertsPanel';
import { QuickActions } from '@/components/dashboard/QuickActions';
import { RecentJobsTable, type RecentJob } from '@/components/dashboard/RecentJobsTable';
import {
  Activity,
  TrendingUp,
  DollarSign,
  AlertTriangle,
  CheckCircle,
  XCircle,
  Clock,
  BarChart3,
} from 'lucide-react';

export default function DashboardPage() {
  const router = useRouter();
  const { user, isAuthenticated } = useAuthStore();
  const [metrics, setMetrics] = useState<DashboardMetrics | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [filters, setFilters] = useState<DashboardFilterState>({
    dateRange: '30d',
    sourceSystem: 'all',
    jobStatus: 'all',
  });

  useEffect(() => {
    if (!isAuthenticated) {
      router.push('/login');
      return;
    }

    loadMetrics();
  }, [isAuthenticated, router]);

  const loadMetrics = async () => {
    try {
      setLoading(true);
      const data = await dashboardApi.getMetrics();
      setMetrics(data);
      setError('');
    } catch (err: any) {
      setError('Failed to load dashboard metrics');
      console.error(err);
      setMetrics(null);
    } finally {
      setLoading(false);
    }
  };

  // Generate sparkline data from metrics
  const generateSparklineData = (value: number, trend: 'up' | 'down' | 'neutral') => {
    const baseData = [];
    const variance = value * 0.1; // 10% variance
    for (let i = 0; i < 7; i++) {
      const val = trend === 'up'
        ? value * (0.85 + (i * 0.025))
        : trend === 'down'
        ? value * (1.15 - (i * 0.025))
        : value * (0.95 + Math.random() * 0.1);
      baseData.push({ value: Math.round(val) });
    }
    return baseData;
  };

  // Calculate trend based on exception rate
  const calculateTrend = (rate: number): 'up' | 'down' | 'neutral' => {
    if (rate > 0.08) return 'up'; // High exceptions = bad trend
    if (rate < 0.03) return 'down'; // Low exceptions = good trend
    return 'neutral';
  };

  const handleFilterChange = (newFilters: DashboardFilterState) => {
    setFilters(newFilters);
    // Reload metrics with new filters
    console.log('Applying filters:', newFilters);
    loadMetrics();
  };

  // Generate mock data for charts (replace with real API data)
  const transactionTrendData = [
    { date: '01 Jun', matched: 120, unmatched: 20, total: 140 },
    { date: '02 Jun', matched: 150, unmatched: 15, total: 165 },
    { date: '03 Jun', matched: 180, unmatched: 25, total: 205 },
    { date: '04 Jun', matched: 160, unmatched: 18, total: 178 },
    { date: '05 Jun', matched: 200, unmatched: 30, total: 230 },
    { date: '06 Jun', matched: 185, unmatched: 22, total: 207 },
    { date: '07 Jun', matched: 210, unmatched: 28, total: 238 },
  ];

  const matchDistributionData = [
    { name: 'Matched', value: metrics?.matchedTransactions || 0, color: '#22C55E' },
    { name: 'Unmatched', value: metrics?.unmatchedTransactions || 0, color: '#EF4444' },
  ];

  const exceptionTypesData = [
    { type: 'Amount Mismatch', count: 45, severity: 'high' },
    { type: 'Missing Record', count: 32, severity: 'critical' },
    { type: 'Date Error', count: 18, severity: 'medium' },
    { type: 'Duplicate', count: 12, severity: 'low' },
    { type: 'Reference Error', count: 8, severity: 'medium' },
  ];

  const volumeTrendData = [
    { date: '01 Jun', volume: 125000, currency: 'SAR' },
    { date: '02 Jun', volume: 145000, currency: 'SAR' },
    { date: '03 Jun', volume: 165000, currency: 'SAR' },
    { date: '04 Jun', volume: 152000, currency: 'SAR' },
    { date: '05 Jun', volume: 178000, currency: 'SAR' },
    { date: '06 Jun', volume: 195000, currency: 'SAR' },
    { date: '07 Jun', volume: 210000, currency: 'SAR' },
  ];

  const sparklineData = [
    { value: 100 },
    { value: 120 },
    { value: 115 },
    { value: 140 },
    { value: 135 },
    { value: 160 },
    { value: 180 },
  ];

  const activities: ActivityItem[] = [
    {
      id: '1',
      type: 'job_completed',
      message: 'Reconciliation Job #12345 completed successfully',
      details: 'Processed 1,250 transactions with 98% match rate',
      timestamp: new Date().toISOString(),
    },
    {
      id: '2',
      type: 'file_uploaded',
      message: 'New file uploaded: transactions_june_2026.csv',
      details: '2,500 records detected',
      timestamp: new Date(Date.now() - 1800000).toISOString(),
    },
    {
      id: '3',
      type: 'exception_resolved',
      message: '15 exceptions resolved by Admin',
      timestamp: new Date(Date.now() - 3600000).toISOString(),
    },
  ];

  const alerts: Alert[] = [
    {
      id: '1',
      type: 'warning',
      title: 'High Exception Rate',
      message: 'Exception rate is at 8.5%, above the normal threshold of 5%',
      timestamp: '2 hours ago',
    },
    {
      id: '2',
      type: 'info',
      title: 'Weekly Report Ready',
      message: 'Your weekly reconciliation report is ready for download',
      timestamp: '5 hours ago',
    },
  ];

  const recentJobs: RecentJob[] = [
    {
      id: 'job-12345',
      fileName: 'transactions_june_2026.csv',
      status: 'COMPLETED',
      progress: 100,
      totalRecords: 1250,
      matchedRecords: 1225,
      startedAt: new Date(Date.now() - 7200000).toISOString(),
    },
    {
      id: 'job-12346',
      fileName: 'bank_statements_q2.csv',
      status: 'PROCESSING',
      progress: 65,
      totalRecords: 2500,
      matchedRecords: 1625,
      startedAt: new Date(Date.now() - 1800000).toISOString(),
    },
  ];

  if (loading) {
    return (
      <div className="min-h-screen flex items-center justify-center bg-gray-50">
        <div className="text-center">
          <div className="animate-spin rounded-full h-16 w-16 border-b-2 border-blue-600 mx-auto mb-4"></div>
          <p className="text-lg text-gray-600">Loading dashboard...</p>
        </div>
      </div>
    );
  }

  if (error) {
    return (
      <div className="min-h-screen flex items-center justify-center bg-gray-50">
        <div className="text-center">
          <AlertTriangle className="w-16 h-16 text-red-600 mx-auto mb-4" />
          <p className="text-xl text-red-600 font-semibold">{error}</p>
          <button
            onClick={loadMetrics}
            className="mt-4 px-6 py-2 bg-blue-600 text-white rounded-lg hover:bg-blue-700"
          >
            Retry
          </button>
        </div>
      </div>
    );
  }

  return (
    <DashboardLayout>
      <div className="p-8">
        {/* Filters */}
        <DashboardFilters onFilterChange={handleFilterChange} />

        {/* KPI Cards */}
        {metrics && (
          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6 mb-8">
            <KPICard
              title="Total Transactions"
              value={formatNumber(metrics.totalTransactions)}
              change={12.5}
              trend="up"
              icon={<Activity className="w-5 h-5" />}
              sparklineData={sparklineData}
            />
            <KPICard
              title="Match Rate"
              value={formatPercentage(metrics.matchRate)}
              change={2.3}
              trend="up"
              icon={<CheckCircle className="w-5 h-5" />}
              valueColor="text-green-600"
              sparklineData={sparklineData}
            />
            <KPICard
              title="Total Volume"
              value={formatCurrency(metrics.totalVolume, metrics.currency)}
              change={8.7}
              trend="up"
              icon={<DollarSign className="w-5 h-5" />}
              valueColor="text-blue-600"
              sparklineData={sparklineData}
            />
            <KPICard
              title="Exceptions"
              value={formatNumber(metrics.exceptionsCount)}
              change={-5.2}
              trend="down"
              icon={<AlertTriangle className="w-5 h-5" />}
              valueColor="text-orange-600"
              sparklineData={sparklineData.map((d) => ({ value: 200 - d.value }))}
            />
            <KPICard
              title="Exception Rate"
              value={formatPercentage(metrics.exceptionRate)}
              change={-3.1}
              trend="down"
              icon={<TrendingUp className="w-5 h-5" />}
              valueColor="text-orange-600"
            />
            <KPICard
              title="Matched"
              value={formatNumber(metrics.matchedTransactions)}
              change={15.2}
              trend="up"
              icon={<CheckCircle className="w-5 h-5" />}
              valueColor="text-green-600"
            />
            <KPICard
              title="Unmatched"
              value={formatNumber(metrics.unmatchedTransactions)}
              change={-8.4}
              trend="down"
              icon={<XCircle className="w-5 h-5" />}
              valueColor="text-red-600"
            />
            <KPICard
              title="Critical Issues"
              value={formatNumber(metrics.criticalExceptions)}
              change={-12.5}
              trend="down"
              icon={<AlertTriangle className="w-5 h-5" />}
              valueColor="text-red-600"
            />
          </div>
        )}

        {/* Alerts Panel */}
        <div className="mb-8">
          <AlertsPanel alerts={alerts} />
        </div>

        {/* Charts Section */}
        <div className="grid grid-cols-1 lg:grid-cols-2 gap-6 mb-8">
          <TransactionTrendChart data={transactionTrendData} />
          <MatchDistributionChart data={matchDistributionData} />
          <ExceptionTypesChart data={exceptionTypesData} />
          <VolumeTrendChart data={volumeTrendData} />
        </div>

        {/* Recent Activity and Quick Actions */}
        <div className="grid grid-cols-1 lg:grid-cols-2 gap-6 mb-8">
          <RecentActivity activities={activities} />
          <QuickActions />
        </div>

        {/* Recent Jobs Table */}
        <RecentJobsTable
          jobs={recentJobs}
          onViewJob={(jobId) => router.push(`/jobs/${jobId}`)}
        />
      </div>
    </DashboardLayout>
  );
}

