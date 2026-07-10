'use client';

import React from 'react';
import { Card } from '@/components/ui/Card';
import { cn } from '@/lib/utils';
import { TrendingUp, TrendingDown, Minus } from 'lucide-react';
import { LineChart, Line, ResponsiveContainer } from 'recharts';
import { ChartContainer } from '@/components/charts/ChartContainer';

interface KPICardProps {
  title: string;
  value: string | number;
  change?: number; // percentage change
  trend?: 'up' | 'down' | 'neutral';
  icon?: React.ReactNode;
  sparklineData?: Array<{ value: number }>;
  className?: string;
  valueColor?: string;
}

export function KPICard({
  title,
  value,
  change,
  trend,
  icon,
  sparklineData,
  className,
  valueColor = 'text-gray-900',
}: KPICardProps) {
  const getTrendIcon = () => {
    if (!trend) return null;
    
    const iconClass = cn(
      'w-4 h-4',
      trend === 'up' && 'text-green-600',
      trend === 'down' && 'text-red-600',
      trend === 'neutral' && 'text-gray-600'
    );

    if (trend === 'up') return <TrendingUp className={iconClass} />;
    if (trend === 'down') return <TrendingDown className={iconClass} />;
    return <Minus className={iconClass} />;
  };

  const getTrendColor = () => {
    if (!change) return 'text-gray-600';
    if (trend === 'up') return 'text-green-600';
    if (trend === 'down') return 'text-red-600';
    return 'text-gray-600';
  };

  return (
    <Card className={cn('hover:shadow-md transition-shadow cursor-pointer', className)}>
      <div className="p-6">
        {/* Header */}
        <div className="flex items-center justify-between mb-4">
          <p className="text-sm font-medium text-gray-600">{title}</p>
          {icon && <div className="text-gray-400">{icon}</div>}
        </div>

        {/* Value */}
        <div className="mb-2">
          <p className={cn('text-3xl font-bold', valueColor)}>{value}</p>
        </div>

        {/* Trend and Change */}
        {(change !== undefined || sparklineData) && (
          <div className="flex items-center justify-between">
            {change !== undefined && (
              <div className="flex items-center gap-1">
                {getTrendIcon()}
                <span className={cn('text-sm font-medium', getTrendColor())}>
                  {change > 0 ? '+' : ''}{change}%
                </span>
                <span className="text-xs text-gray-500 ml-1">vs last period</span>
              </div>
            )}

            {/* Sparkline */}
            {sparklineData && sparklineData.length > 0 && (
              <ChartContainer height={32}>
                <ResponsiveContainer width="100%" height="100%">
                  <LineChart data={sparklineData}>
                    <Line
                      type="monotone"
                      dataKey="value"
                      stroke={trend === 'down' ? '#EF4444' : '#22C55E'}
                      strokeWidth={2}
                      dot={false}
                    />
                  </LineChart>
                </ResponsiveContainer>
              </ChartContainer>
            )}
          </div>
        )}
      </div>
    </Card>
  );
}

