'use client';

import React, { useState } from 'react';
import { Card, CardContent } from '@/components/ui/Card';
import { Button } from '@/components/ui/Button';
import { Calendar, ChevronDown } from 'lucide-react';

interface FilterOption {
  label: string;
  value: string;
}

interface DashboardFiltersProps {
  onFilterChange?: (filters: DashboardFilterState) => void;
}

export interface DashboardFilterState {
  dateRange: string;
  sourceSystem: string;
  jobStatus: string;
  startDate?: string;
  endDate?: string;
}

export function DashboardFilters({ onFilterChange }: DashboardFiltersProps) {
  const [filters, setFilters] = useState<DashboardFilterState>({
    dateRange: '30d',
    sourceSystem: 'all',
    jobStatus: 'all',
  });

  const [showCustomDate, setShowCustomDate] = useState(false);

  const dateRanges: FilterOption[] = [
    { label: 'Last 7 Days', value: '7d' },
    { label: 'Last 30 Days', value: '30d' },
    { label: 'Last 90 Days', value: '90d' },
    { label: 'This Year', value: '1y' },
    { label: 'Custom', value: 'custom' },
  ];

  const sourceSystems: FilterOption[] = [
    { label: 'All Systems', value: 'all' },
    { label: 'Bank A', value: 'bank_a' },
    { label: 'Bank B', value: 'bank_b' },
    { label: 'ERP System', value: 'erp' },
    { label: 'Payment Gateway', value: 'gateway' },
  ];

  const jobStatuses: FilterOption[] = [
    { label: 'All Status', value: 'all' },
    { label: 'Completed', value: 'COMPLETED' },
    { label: 'Processing', value: 'PROCESSING' },
    { label: 'Failed', value: 'FAILED' },
    { label: 'Pending', value: 'PENDING' },
  ];

  const handleFilterChange = (key: keyof DashboardFilterState, value: string) => {
    const newFilters = { ...filters, [key]: value };
    setFilters(newFilters);

    // Show custom date inputs when custom is selected
    if (key === 'dateRange' && value === 'custom') {
      setShowCustomDate(true);
    } else if (key === 'dateRange' && value !== 'custom') {
      setShowCustomDate(false);
      // Clear custom dates
      newFilters.startDate = undefined;
      newFilters.endDate = undefined;
    }
  };

  const handleApplyFilters = () => {
    // Validate custom date range
    if (filters.dateRange === 'custom') {
      if (!filters.startDate || !filters.endDate) {
        alert('Please select both start and end dates for custom range');
        return;
      }

      // Validate start date is before end date
      if (new Date(filters.startDate) > new Date(filters.endDate)) {
        alert('Start date must be before end date');
        return;
      }
    }

    console.log('Applying filters:', filters);
    onFilterChange?.(filters);
  };

  const handleCustomDateChange = (type: 'startDate' | 'endDate', value: string) => {
    setFilters({
      ...filters,
      [type]: value,
    });
  };

  return (
    <Card className="mb-6">
      <CardContent className="p-4">
        <div className="grid grid-cols-1 md:grid-cols-4 gap-4">
          {/* Date Range */}
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">
              Date Range
            </label>
            <div className="relative">
              <select
                value={filters.dateRange}
                onChange={(e) => handleFilterChange('dateRange', e.target.value)}
                className="w-full pl-10 pr-10 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent appearance-none bg-white"
              >
                {dateRanges.map((option) => (
                  <option key={option.value} value={option.value}>
                    {option.label}
                  </option>
                ))}
              </select>
              <Calendar className="absolute left-3 top-1/2 transform -translate-y-1/2 w-4 h-4 text-gray-400" />
              <ChevronDown className="absolute right-3 top-1/2 transform -translate-y-1/2 w-4 h-4 text-gray-400" />
            </div>
          </div>

          {/* Source System */}
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">
              Source System
            </label>
            <div className="relative">
              <select
                value={filters.sourceSystem}
                onChange={(e) => handleFilterChange('sourceSystem', e.target.value)}
                className="w-full pr-10 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent appearance-none bg-white px-3"
              >
                {sourceSystems.map((option) => (
                  <option key={option.value} value={option.value}>
                    {option.label}
                  </option>
                ))}
              </select>
              <ChevronDown className="absolute right-3 top-1/2 transform -translate-y-1/2 w-4 h-4 text-gray-400" />
            </div>
          </div>

          {/* Job Status */}
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">
              Job Status
            </label>
            <div className="relative">
              <select
                value={filters.jobStatus}
                onChange={(e) => handleFilterChange('jobStatus', e.target.value)}
                className="w-full pr-10 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent appearance-none bg-white text-gray-900 px-3"
              >
                {jobStatuses.map((option) => (
                  <option key={option.value} value={option.value}>
                    {option.label}
                  </option>
                ))}
              </select>
              <ChevronDown className="absolute right-3 top-1/2 transform -translate-y-1/2 w-4 h-4 text-gray-400" />
            </div>
          </div>

          {/* Apply Button */}
          <div className="flex items-end">
            <Button
              onClick={handleApplyFilters}
              className="w-full"
            >
              Apply Filters
            </Button>
          </div>
        </div>

        {/* Custom Date Range Inputs */}
        {showCustomDate && (
          <div className="grid grid-cols-1 md:grid-cols-2 gap-4 mt-4 pt-4 border-t border-gray-200">
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">
                Start Date
              </label>
              <input
                type="date"
                value={filters.startDate || ''}
                onChange={(e) => handleCustomDateChange('startDate', e.target.value)}
                className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                max={filters.endDate || new Date().toISOString().split('T')[0]}
              />
            </div>
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">
                End Date
              </label>
              <input
                type="date"
                value={filters.endDate || ''}
                onChange={(e) => handleCustomDateChange('endDate', e.target.value)}
                className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                min={filters.startDate}
                max={new Date().toISOString().split('T')[0]}
              />
            </div>
          </div>
        )}
      </CardContent>
    </Card>
  );
}

