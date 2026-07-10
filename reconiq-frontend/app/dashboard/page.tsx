'use client';

import { useEffect, useState } from 'react';
import { useRouter } from 'next/navigation';
import { useAuthStore } from '@/lib/store/authStore';
import { dashboardApi, type DashboardMetrics, type DailyTrend, type ExceptionByType, type JobSummary } from '@/lib/api/dashboard';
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
import { MatchedTransactionsViewer } from '@/components/dashboard/MatchedTransactionsViewer';
import {
  Activity,
  DollarSign,
  AlertTriangle,
  CheckCircle,
  XCircle,
  BarChart3,
} from 'lucide-react';

export default function DashboardPage() {
  const router = useRouter();
  const { user, isAuthenticated } = useAuthStore();
  const [metrics, setMetrics] = useState<DashboardMetrics | null>(null);
  const [trends, setTrends] = useState<DailyTrend[]>([]);
  const [exceptionTypes, setExceptionTypes] = useState<ExceptionByType[]>([]);
  const [recentJobsData, setRecentJobsData] = useState<JobSummary[]>([]);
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

    loadDashboardData();
  }, [isAuthenticated, router]);

  // Convert date range to start/end dates
  const getDateRange = (filterState: DashboardFilterState): { startDate: string; endDate: string } => {
    // If custom date range is selected, use the provided dates
    if (filterState.dateRange === 'custom' && filterState.startDate && filterState.endDate) {
      return {
        startDate: filterState.startDate,
        endDate: filterState.endDate,
      };
    }

    // Otherwise calculate based on preset range
    const endDate = new Date();
    const startDate = new Date();

    switch (filterState.dateRange) {
      case '7d':
        startDate.setDate(endDate.getDate() - 7);
        break;
      case '30d':
        startDate.setDate(endDate.getDate() - 30);
        break;
      case '90d':
        startDate.setDate(endDate.getDate() - 90);
        break;
      case '1y':
        startDate.setFullYear(endDate.getFullYear() - 1);
        break;
      default:
        startDate.setDate(endDate.getDate() - 30);
    }

    return {
      startDate: startDate.toISOString().split('T')[0],
      endDate: endDate.toISOString().split('T')[0],
    };
  };

  const loadDashboardData = async (currentFilters?: DashboardFilterState) => {
    try {
      setLoading(true);
      setError('');

      const filtersToUse = currentFilters || filters;
      const { startDate, endDate } = getDateRange(filtersToUse);

      console.log('Loading dashboard data with filters:', { startDate, endDate, filters: filtersToUse });

      // Load all data in parallel
      const [metricsData, trendsData, exceptionsData, jobsData] = await Promise.all([
        dashboardApi.getMetrics(startDate, endDate),
        dashboardApi.getTransactionTrends(startDate, endDate),
        dashboardApi.getExceptionsByType(startDate, endDate),
        dashboardApi.getRecentJobs(5),
      ]);

      console.log('Loaded metrics:', metricsData);
      console.log('Loaded trends:', trendsData);
      console.log('Loaded exceptions:', exceptionsData);
      console.log('Loaded jobs:', jobsData);

      setMetrics(metricsData);
      setTrends(trendsData);
      setExceptionTypes(exceptionsData);
      setRecentJobsData(jobsData);
    } catch (err: any) {
      setError('Failed to load dashboard data');
      console.error('Dashboard load error:', err);
    } finally {
      setLoading(false);
    }
  };

  const handleFilterChange = (newFilters: DashboardFilterState) => {
    console.log('Filter changed:', newFilters);
    setFilters(newFilters);
    // Trigger reload with new filters
    loadDashboardData(newFilters);
  };

  // Generate sparkline data from metrics
  const generateSparklineData = (value: number, trend: 'up' | 'down' | 'neutral') => {
    const baseData = [];
    for (let i = 0; i < 7; i++) {
      const val =
        trend === 'up'
          ? value * (0.85 + i * 0.025)
          : trend === 'down'
          ? value * (1.15 - i * 0.025)
          : value * (0.95 + Math.random() * 0.1);
      baseData.push({ value: Math.round(val) });
    }
    return baseData;
  };

  // Calculate trend based on exception rate
  const calculateTrend = (rate: number): 'up' | 'down' | 'neutral' => {
    if (rate > 8) return 'up'; // High exceptions = bad trend
    if (rate < 3) return 'down'; // Low exceptions = good trend
    return 'neutral';
  };

  // Convert trends data for chart (real backend data)
  const transactionTrendData = trends.map((trend) => ({
    date: new Date(trend.date).toLocaleDateString('en-US', { month: 'short', day: 'numeric' }),
    matched: trend.matched,
    unmatched: trend.unmatched,
    total: trend.total,
  }));

  // Match distribution from real metrics
  const matchDistributionData = [
    { name: 'Matched', value: metrics?.matchedTransactions || 0, color: '#22C55E' },
    { name: 'Unmatched', value: metrics?.unmatchedTransactions || 0, color: '#EF4444' },
  ];

  // Exception types from real backend data
  const exceptionTypesData = exceptionTypes.map((ex) => ({
    type: ex.type,
    count: ex.count,
    severity: ex.severity.toLowerCase(),
  }));

  // Volume trend from real trends data
  const volumeTrendData = trends.map((trend) => ({
    date: new Date(trend.date).toLocaleDateString('en-US', { month: 'short', day: 'numeric' }),
    volume: (trend.matched + trend.unmatched) * 1000, // Approximate volume
    currency: metrics?.currency || 'USD',
  }));

  // Mock activities (TODO: Create backend endpoint)
  const activities: ActivityItem[] = recentJobsData.slice(0, 3).map((job) => ({
    id: job.jobId,
    type: job.status === 'COMPLETED' ? 'job_completed' : 'job_failed',
    message: `Reconciliation Job ${job.fileName} ${job.status.toLowerCase()}`,
    details: `Processed ${job.totalRecords.toLocaleString()} transactions`,
    timestamp: job.completedAt || job.startedAt,
  }));

  // Generate alerts based on real metrics
  const alerts: Alert[] = [];
  if (metrics) {
    if (metrics.exceptionRate > 10) {
      alerts.push({
        id: 'high-exception-rate',
        type: 'critical',
        title: 'High Exception Rate',
        message: `Exception rate is ${metrics.exceptionRate.toFixed(1)}% (threshold: 10%)`,
        timestamp: new Date().toISOString(),
      });
    }
    if (metrics.matchRate < 85) {
      alerts.push({
        id: 'low-match-rate',
        type: 'warning',
        title: 'Low Match Rate',
        message: `Match rate is ${metrics.matchRate.toFixed(1)}% (target: 85%+)`,
        timestamp: new Date().toISOString(),
      });
    }
    if (metrics.criticalExceptions > 0) {
      alerts.push({
        id: 'critical-exceptions',
        type: 'critical',
        title: 'Critical Exceptions Found',
        message: `${metrics.criticalExceptions} critical exceptions require immediate attention`,
        timestamp: new Date().toISOString(),
      });
    }
  }

  // Convert JobSummary to RecentJob format
  const recentJobs: RecentJob[] = recentJobsData.map((job) => ({
    id: job.jobId,
    fileName: job.fileName,
    status: job.status as any,
    progress: job.status === 'COMPLETED' ? 100 : job.status === 'PROCESSING' ? 50 : 0,
    totalRecords: job.totalRecords,
    matchedRecords: job.matchedRecords,
    startedAt: job.startedAt,
    completedAt: job.completedAt || undefined,
  }));

  if (loading) {
    return (
      <DashboardLayout>
        <div className="p-8">
          <div className="flex items-center justify-center h-96">
            <div className="text-center">
              <div className="animate-spin rounded-full h-16 w-16 border-b-4 border-blue-600 mx-auto mb-4"></div>
              <p className="text-lg text-gray-600 dark:text-gray-400">Loading dashboard...</p>
            </div>
          </div>
        </div>
      </DashboardLayout>
    );
  }

  if (error || !metrics) {
    return (
      <DashboardLayout>
        <div className="p-8">
          <div className="bg-red-50 dark:bg-red-900/20 border border-red-200 dark:border-red-800 rounded-lg p-6 text-center">
            <AlertTriangle className="w-12 h-12 text-red-600 dark:text-red-500 mx-auto mb-4" />
            <h3 className="text-lg font-semibold text-red-900 dark:text-red-400 mb-2">Failed to Load Dashboard</h3>
            <p className="text-red-700 dark:text-red-500 mb-4">{error}</p>
            <button
              onClick={() => loadDashboardData()}
              className="px-4 py-2 bg-red-600 text-white rounded-lg hover:bg-red-700 dark:bg-red-500 dark:hover:bg-red-600"
            >
              Retry
            </button>
          </div>
        </div>
      </DashboardLayout>
    );
  }

  return (
    <DashboardLayout>
      <div className="p-8">
        {/* Header */}
        <div className="mb-8">
          <h1 className="text-3xl font-bold text-gray-900 dark:text-gray-100 mb-2">Dashboard</h1>
          <p className="text-gray-600 dark:text-gray-400">
            Welcome back, {user?.firstName}! Here's your reconciliation overview.
          </p>
        </div>

        {/* Filters */}
        <div className="mb-8">
          <DashboardFilters onFilterChange={handleFilterChange} />
        </div>

        {/* KPICards */}
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6 mb-8">
          <KPICard
            title="Total Transactions"
            value={formatNumber(metrics.totalTransactions)}
            icon={<Activity className="w-6 h-6" />}
            trend="up"
            change={12}
            sparklineData={generateSparklineData(metrics.totalTransactions, 'up')}
            valueColor="text-blue-600"
          />
          <KPICard
            title="Match Rate"
            value={formatPercentage(metrics.matchRate)}
            icon={<CheckCircle className="w-6 h-6" />}
            trend={metrics.matchRate >= 85 ? 'up' : 'down'}
            change={Number((metrics.matchRate - 80).toFixed(1))}
            sparklineData={generateSparklineData(metrics.matchRate, metrics.matchRate >= 85 ? 'up' : 'down')}
            valueColor="text-green-600"
          />
          <KPICard
            title="Total Volume"
            value={formatCurrency(parseFloat(metrics.totalVolume), metrics.currency)}
            icon={<DollarSign className="w-6 h-6" />}
            trend="up"
            change={8}
            sparklineData={generateSparklineData(parseFloat(metrics.totalVolume), 'up')}
            valueColor="text-purple-600"
          />
          <KPICard
            title="Exceptions"
            value={formatNumber(metrics.exceptionsCount)}
            icon={<AlertTriangle className="w-6 h-6" />}
            trend={calculateTrend(metrics.exceptionRate)}
            change={Number(metrics.exceptionRate.toFixed(1))}
            sparklineData={generateSparklineData(metrics.exceptionsCount, calculateTrend(metrics.exceptionRate))}
            valueColor="text-red-600"
          />
        </div>

        {/* Additional KPI Cards */}
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6 mb-8">
          <KPICard
            title="Matched Transactions"
            value={formatNumber(metrics.matchedTransactions)}
            icon={<CheckCircle className="w-6 h-6" />}
            trend="up"
            change={15}
            sparklineData={generateSparklineData(metrics.matchedTransactions, 'up')}
            valueColor="text-green-600"
          />
          <KPICard
            title="Unmatched Transactions"
            value={formatNumber(metrics.unmatchedTransactions)}
            icon={<XCircle className="w-6 h-6" />}
            trend="down"
            change={-5}
            sparklineData={generateSparklineData(metrics.unmatchedTransactions, 'down')}
            valueColor="text-orange-600"
          />
          <KPICard
            title="Critical Exceptions"
            value={formatNumber(metrics.criticalExceptions)}
            icon={<AlertTriangle className="w-6 h-6" />}
            trend={metrics.criticalExceptions > 0 ? 'up' : 'down'}
            change={metrics.criticalExceptions}
            sparklineData={generateSparklineData(metrics.criticalExceptions, metrics.criticalExceptions > 0 ? 'up' : 'down')}
            valueColor="text-red-600"
          />
          <KPICard
            title="Exception Rate"
            value={formatPercentage(metrics.exceptionRate)}
            icon={<BarChart3 className="w-6 h-6" />}
            trend={calculateTrend(metrics.exceptionRate)}
            change={Number(metrics.exceptionRate.toFixed(1))}
            sparklineData={generateSparklineData(metrics.exceptionRate, calculateTrend(metrics.exceptionRate))}
            valueColor="text-yellow-600"
          />
        </div>

        {/* Alerts */}
        {alerts.length > 0 && (
          <div className="mb-8">
            <AlertsPanel alerts={alerts} />
          </div>
        )}

        {/* Charts */}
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
        <RecentJobsTable jobs={recentJobs} onViewJob={(jobId) => router.push(`/jobs/${jobId}`)} />

        {/* Matched Transactions Section */}
        <div className="mt-8">
          <MatchedTransactionsViewer />
        </div>
      </div>
    </DashboardLayout>
  );
}


