'use client';

import React from 'react';
import { Card, CardHeader, CardTitle, CardContent } from '@/components/ui/Card';
import { ChartContainer } from '@/components/charts/ChartContainer';
import {
  LineChart,
  Line,
  AreaChart,
  Area,
  BarChart,
  Bar,
  PieChart,
  Pie,
  Cell,
  XAxis,
  YAxis,
  CartesianGrid,
  Tooltip,
  Legend,
  ResponsiveContainer,
} from 'recharts';

// Transaction Trend Chart
interface TransactionTrendChartProps {
  data: Array<{ date: string; matched: number; unmatched: number; total: number }>;
}

export function TransactionTrendChart({ data }: TransactionTrendChartProps) {
  return (
    <Card>
      <CardHeader>
        <CardTitle>Transaction Trends</CardTitle>
      </CardHeader>
      <CardContent>
        <ChartContainer height={320}>
          <ResponsiveContainer width="100%" height="100%">
            <AreaChart data={data}>
              <defs>
                <linearGradient id="colorMatched" x1="0" y1="0" x2="0" y2="1">
                  <stop offset="5%" stopColor="#22C55E" stopOpacity={0.8} />
                  <stop offset="95%" stopColor="#22C55E" stopOpacity={0} />
                </linearGradient>
                <linearGradient id="colorUnmatched" x1="0" y1="0" x2="0" y2="1">
                  <stop offset="5%" stopColor="#EF4444" stopOpacity={0.8} />
                  <stop offset="95%" stopColor="#EF4444" stopOpacity={0} />
                </linearGradient>
              </defs>
              <CartesianGrid strokeDasharray="3 3" stroke="#E5E7EB" />
              <XAxis dataKey="date" stroke="#6B7280" fontSize={12} />
              <YAxis stroke="#6B7280" fontSize={12} />
              <Tooltip
                contentStyle={{
                  backgroundColor: '#fff',
                  border: '1px solid #E5E7EB',
                  borderRadius: '8px',
                }}
              />
              <Legend />
              <Area
                type="monotone"
                dataKey="matched"
                stroke="#22C55E"
                fillOpacity={1}
                fill="url(#colorMatched)"
                name="Matched"
              />
              <Area
                type="monotone"
                dataKey="unmatched"
                stroke="#EF4444"
                fillOpacity={1}
                fill="url(#colorUnmatched)"
                name="Unmatched"
              />
            </AreaChart>
          </ResponsiveContainer>
        </ChartContainer>
      </CardContent>
    </Card>
  );
}

// Match Distribution Chart
interface MatchDistributionChartProps {
  data: Array<{ name: string; value: number; color: string }>;
}

export function MatchDistributionChart({ data }: MatchDistributionChartProps) {
  return (
    <Card>
      <CardHeader>
        <CardTitle>Match Distribution</CardTitle>
      </CardHeader>
      <CardContent>
        <ChartContainer height={320}>
          <ResponsiveContainer width="100%" height="100%">
            <PieChart>
              <Pie
                data={data}
                cx="50%"
                cy="50%"
                labelLine={false}
                label={({ name, percent }) => `${name}: ${((percent ?? 0) * 100).toFixed(0)}%`}
                outerRadius={100}
                fill="#8884d8"
                dataKey="value"
              >
                {data.map((entry, index) => (
                  <Cell key={`cell-${index}`} fill={entry.color} />
                ))}
              </Pie>
              <Tooltip />
              <Legend />
            </PieChart>
          </ResponsiveContainer>
        </ChartContainer>
      </CardContent>
    </Card>
  );
}

// Exception Types Chart
interface ExceptionTypesChartProps {
  data: Array<{ type: string; count: number; severity: string }>;
}

export function ExceptionTypesChart({ data }: ExceptionTypesChartProps) {
  return (
    <Card>
      <CardHeader>
        <CardTitle>Exception Types</CardTitle>
      </CardHeader>
      <CardContent>
        <ChartContainer height={320}>
          <ResponsiveContainer width="100%" height="100%">
            <BarChart data={data}>
              <CartesianGrid strokeDasharray="3 3" stroke="#E5E7EB" />
              <XAxis dataKey="type" stroke="#6B7280" fontSize={12} />
              <YAxis stroke="#6B7280" fontSize={12} />
              <Tooltip
                contentStyle={{
                  backgroundColor: '#fff',
                  border: '1px solid #E5E7EB',
                  borderRadius: '8px',
                }}
              />
              <Legend />
              <Bar dataKey="count" fill="#F59E0B" name="Count" radius={[8, 8, 0, 0]} />
            </BarChart>
          </ResponsiveContainer>
        </ChartContainer>
      </CardContent>
    </Card>
  );
}

// Volume Trend Chart
interface VolumeTrendChartProps {
  data: Array<{ date: string; volume: number; currency: string }>;
}

export function VolumeTrendChart({ data }: VolumeTrendChartProps) {
  return (
    <Card>
      <CardHeader>
        <CardTitle>Volume Trend</CardTitle>
      </CardHeader>
      <CardContent>
        <ChartContainer height={320}>
          <ResponsiveContainer width="100%" height="100%">
            <LineChart data={data}>
              <CartesianGrid strokeDasharray="3 3" stroke="#E5E7EB" />
              <XAxis dataKey="date" stroke="#6B7280" fontSize={12} />
              <YAxis stroke="#6B7280" fontSize={12} />
              <Tooltip
                contentStyle={{
                  backgroundColor: '#fff',
                  border: '1px solid #E5E7EB',
                  borderRadius: '8px',
                }}
                formatter={(value: any) => `SAR ${Number(value).toLocaleString()}`}
              />
              <Legend />
              <Line
                type="monotone"
                dataKey="volume"
                stroke="#2563EB"
                strokeWidth={3}
                dot={{ fill: '#2563EB', r: 4 }}
                name="Volume"
              />
            </LineChart>
          </ResponsiveContainer>
        </ChartContainer>
      </CardContent>
    </Card>
  );
}

