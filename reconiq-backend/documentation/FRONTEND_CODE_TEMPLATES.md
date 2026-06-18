# 🎯 ReconIQ Frontend - Ready-to-Use Code Templates

**Copy-paste ready code for all major components**

---

## 📋 TABLE OF CONTENTS

1. [Configuration Files](#configuration-files)
2. [API Client & Utilities](#api-client--utilities)
3. [Authentication](#authentication)
4. [Dashboard Components](#dashboard-components)
5. [Exception Components](#exception-components)
6. [Shared Components](#shared-components)

---

## 🔧 CONFIGURATION FILES

### 1. tailwind.config.ts

```typescript
import type { Config } from "tailwindcss";

const config: Config = {
  darkMode: ["class"],
  content: [
    "./pages/**/*.{js,ts,jsx,tsx,mdx}",
    "./components/**/*.{js,ts,jsx,tsx,mdx}",
    "./app/**/*.{js,ts,jsx,tsx,mdx}",
  ],
  theme: {
    extend: {
      colors: {
        // Brand Colors
        primary: {
          DEFAULT: '#2563EB',
          50: '#EFF6FF',
          100: '#DBEAFE',
          500: '#2563EB',
          600: '#1D4ED8',
          700: '#1E40AF',
        },
        secondary: {
          DEFAULT: '#10B981',
          500: '#10B981',
          600: '#059669',
        },
        error: {
          DEFAULT: '#EF4444',
          500: '#EF4444',
          600: '#DC2626',
        },
        warning: {
          DEFAULT: '#F59E0B',
          500: '#F59E0B',
        },
        
        // Dark Theme
        background: {
          DEFAULT: '#0B1220',
          card: '#111827',
          hover: '#1F2937',
        },
        
        text: {
          primary: '#F9FAFB',
          secondary: '#9CA3AF',
          muted: '#6B7280',
        },
        
        status: {
          success: '#10B981',
          warning: '#F59E0B',
          error: '#EF4444',
          info: '#3B82F6',
        },
      },
      borderRadius: {
        lg: "var(--radius)",
        md: "calc(var(--radius) - 2px)",
        sm: "calc(var(--radius) - 4px)",
      },
    },
  },
  plugins: [require("tailwindcss-animate")],
};

export default config;
```

### 2. app/globals.css

```css
@tailwind base;
@tailwind components;
@tailwind utilities;

@layer base {
  :root {
    --background: 11 18 32;
    --foreground: 249 250 251;
    --card: 17 24 39;
    --card-foreground: 249 250 251;
    --primary: 37 99 235;
    --primary-foreground: 249 250 251;
    --radius: 0.5rem;
  }

  * {
    @apply border-gray-800;
  }

  body {
    @apply bg-background text-text-primary;
  }
}

@layer utilities {
  .text-balance {
    text-wrap: balance;
  }
}
```

### 3. .env.local

```env
NEXT_PUBLIC_API_URL=http://localhost:8080/api
NEXT_PUBLIC_APP_NAME=ReconIQ
NEXT_PUBLIC_APP_VERSION=1.0.0
NEXT_PUBLIC_ENABLE_AI_EXPLANATIONS=true
NODE_ENV=development
```

### 4. next.config.js

```javascript
/** @type {import('next').NextConfig} */
const nextConfig = {
  reactStrictMode: true,
  swcMinify: true,
  async rewrites() {
    return [
      {
        source: '/api/:path*',
        destination: 'http://localhost:8080/api/:path*',
      },
    ];
  },
};

module.exports = nextConfig;
```

### 5. middleware.ts

```typescript
import { NextResponse } from 'next/server';
import type { NextRequest } from 'next/server';

export function middleware(request: NextRequest) {
  const token = request.cookies.get('accessToken')?.value;
  const isAuthPage = request.nextUrl.pathname.startsWith('/login') || 
                     request.nextUrl.pathname.startsWith('/register');
  const isProtectedPage = !isAuthPage;

  if (isProtectedPage && !token) {
    return NextResponse.redirect(new URL('/login', request.url));
  }

  if (isAuthPage && token) {
    return NextResponse.redirect(new URL('/', request.url));
  }

  return NextResponse.next();
}

export const config = {
  matcher: ['/((?!api|_next/static|_next/image|favicon.ico).*)'],
};
```

---

## 🔌 API CLIENT & UTILITIES

### 6. lib/api/client.ts

```typescript
import axios from 'axios';

const apiClient = axios.create({
  baseURL: process.env.NEXT_PUBLIC_API_URL,
  headers: {
    'Content-Type': 'application/json',
  },
  timeout: 30000,
});

// Request interceptor
apiClient.interceptors.request.use(
  (config) => {
    if (typeof window !== 'undefined') {
      const token = localStorage.getItem('accessToken');
      if (token) {
        config.headers.Authorization = `Bearer ${token}`;
      }
    }
    return config;
  },
  (error) => Promise.reject(error)
);

// Response interceptor
apiClient.interceptors.response.use(
  (response) => response,
  async (error) => {
    if (error.response?.status === 401) {
      if (typeof window !== 'undefined') {
        localStorage.removeItem('accessToken');
        localStorage.removeItem('refreshToken');
        window.location.href = '/login';
      }
    }
    return Promise.reject(error);
  }
);

export default apiClient;
```

### 7. lib/store/authStore.ts

```typescript
import { create } from 'zustand';
import { persist } from 'zustand/middleware';

interface User {
  id: string;
  email: string;
  fullName: string;
  roles: string[];
  organizationId: string;
}

interface AuthState {
  user: User | null;
  accessToken: string | null;
  refreshToken: string | null;
  setAuth: (user: User, accessToken: string, refreshToken: string) => void;
  clearAuth: () => void;
  isAuthenticated: () => boolean;
}

export const useAuthStore = create<AuthState>()(
  persist(
    (set, get) => ({
      user: null,
      accessToken: null,
      refreshToken: null,
      
      setAuth: (user, accessToken, refreshToken) => {
        if (typeof window !== 'undefined') {
          localStorage.setItem('accessToken', accessToken);
          localStorage.setItem('refreshToken', refreshToken);
        }
        set({ user, accessToken, refreshToken });
      },
      
      clearAuth: () => {
        if (typeof window !== 'undefined') {
          localStorage.removeItem('accessToken');
          localStorage.removeItem('refreshToken');
        }
        set({ user: null, accessToken: null, refreshToken: null });
      },
      
      isAuthenticated: () => !!get().accessToken,
    }),
    {
      name: 'auth-storage',
    }
  )
);
```

### 8. lib/types/index.ts

```typescript
// Auth Types
export interface User {
  id: string;
  email: string;
  fullName: string;
  roles: string[];
  organizationId: string;
}

export interface LoginRequest {
  email: string;
  password: string;
}

export interface RegisterRequest {
  email: string;
  password: string;
  fullName: string;
  organizationName: string;
}

export interface AuthResponse {
  user: User;
  accessToken: string;
  refreshToken: string;
}

// Dashboard Types
export interface DashboardMetrics {
  totalReconciled: number;
  matchRate: number;
  totalExceptions: number;
  criticalExceptions: number;
  totalTransactions: number;
  unreconciledBalance: number;
}

// Job Types
export interface Job {
  id: string;
  status: 'PENDING' | 'IN_PROGRESS' | 'COMPLETED' | 'FAILED';
  createdAt: string;
  completedAt?: string;
  totalRecords: number;
  matchedRecords: number;
  unmatchedRecords: number;
  exceptionsCount: number;
  matchRate: number;
}

// Exception Types
export type ExceptionSeverity = 'CRITICAL' | 'HIGH' | 'MEDIUM' | 'LOW';
export type ExceptionType = 
  | 'MISSING_SETTLEMENT'
  | 'DUPLICATE_TRANSACTION'
  | 'AMOUNT_MISMATCH'
  | 'DATE_MISMATCH'
  | 'CURRENCY_MISMATCH';

export interface Exception {
  id: string;
  type: ExceptionType;
  severity: ExceptionSeverity;
  status: string;
  referenceId: string;
  amount: number;
  currency: string;
  createdAt: string;
  assignedTo?: string;
  providerRecord: TransactionRecord;
  bankRecord?: TransactionRecord;
  aiExplanation?: AIExplanation;
}

export interface TransactionRecord {
  source: string;
  externalId: string;
  amount: number;
  currency: string;
  transactionDate: string;
  status: string;
  fee?: number;
}

export interface AIExplanation {
  rootCause: string;
  detailedExplanation: string;
  suggestedAction: string;
  confidence: number;
}
```

### 9. lib/utils/format.ts

```typescript
export const formatCurrency = (amount: number, currency: string = 'USD'): string => {
  return new Intl.NumberFormat('en-US', {
    style: 'currency',
    currency,
  }).format(amount);
};

export const formatDate = (date: string): string => {
  return new Date(date).toLocaleDateString('en-US', {
    year: 'numeric',
    month: 'short',
    day: 'numeric',
  });
};

export const formatDateTime = (date: string): string => {
  return new Date(date).toLocaleString('en-US', {
    year: 'numeric',
    month: 'short',
    day: 'numeric',
    hour: '2-digit',
    minute: '2-digit',
  });
};

export const formatPercentage = (value: number): string => {
  return `${value.toFixed(1)}%`;
};

export const formatNumber = (value: number): string => {
  return new Intl.NumberFormat('en-US').format(value);
};
```

---

## 🔐 AUTHENTICATION

### 10. app/(auth)/login/page.tsx

```typescript
'use client';

import { useState } from 'react';
import { useRouter } from 'next/navigation';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import * as z from 'zod';
import { Button } from '@/components/ui/button';
import { Input } from '@/components/ui/input';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Form, FormControl, FormField, FormItem, FormLabel, FormMessage } from '@/components/ui/form';
import { useAuthStore } from '@/lib/store/authStore';
import apiClient from '@/lib/api/client';
import Link from 'next/link';

const loginSchema = z.object({
  email: z.string().email('Invalid email address'),
  password: z.string().min(8, 'Password must be at least 8 characters'),
});

type LoginFormData = z.infer<typeof loginSchema>;

export default function LoginPage() {
  const router = useRouter();
  const setAuth = useAuthStore((state) => state.setAuth);
  const [error, setError] = useState('');

  const form = useForm<LoginFormData>({
    resolver: zodResolver(loginSchema),
    defaultValues: {
      email: '',
      password: '',
    },
  });

  const onSubmit = async (data: LoginFormData) => {
    try {
      setError('');
      const response = await apiClient.post('/auth/login', data);
      const { user, accessToken, refreshToken } = response.data;
      
      setAuth(user, accessToken, refreshToken);
      router.push('/');
    } catch (err: any) {
      setError(err.response?.data?.message || 'Login failed. Please check your credentials.');
    }
  };

  return (
    <div className="min-h-screen bg-background flex items-center justify-center p-4">
      <Card className="w-full max-w-md bg-background-card border-gray-800">
        <CardHeader className="space-y-1">
          <CardTitle className="text-3xl font-bold text-primary">ReconIQ</CardTitle>
          <CardDescription className="text-text-secondary">
            Sign in to your account to continue
          </CardDescription>
        </CardHeader>
        <CardContent>
          {error && (
            <div className="mb-4 p-3 bg-error/10 border border-error rounded-md text-error text-sm">
              {error}
            </div>
          )}

          <Form {...form}>
            <form onSubmit={form.handleSubmit(onSubmit)} className="space-y-4">
              <FormField
                control={form.control}
                name="email"
                render={({ field }) => (
                  <FormItem>
                    <FormLabel className="text-text-primary">Email</FormLabel>
                    <FormControl>
                      <Input 
                        placeholder="you@example.com" 
                        className="bg-background border-gray-700 text-text-primary"
                        {...field} 
                      />
                    </FormControl>
                    <FormMessage />
                  </FormItem>
                )}
              />

              <FormField
                control={form.control}
                name="password"
                render={({ field }) => (
                  <FormItem>
                    <FormLabel className="text-text-primary">Password</FormLabel>
                    <FormControl>
                      <Input 
                        type="password" 
                        placeholder="••••••••" 
                        className="bg-background border-gray-700 text-text-primary"
                        {...field} 
                      />
                    </FormControl>
                    <FormMessage />
                  </FormItem>
                )}
              />

              <Button 
                type="submit" 
                className="w-full bg-primary hover:bg-primary-600" 
                disabled={form.formState.isSubmitting}
              >
                {form.formState.isSubmitting ? 'Signing in...' : 'Sign In'}
              </Button>
            </form>
          </Form>

          <div className="mt-6 text-center">
            <p className="text-sm text-text-secondary">
              Don't have an account?{' '}
              <Link href="/register" className="text-primary hover:underline font-medium">
                Sign up
              </Link>
            </p>
          </div>
        </CardContent>
      </Card>
    </div>
  );
}
```

### 11. components/layout/Sidebar.tsx

```typescript
'use client';

import Link from 'next/link';
import { usePathname } from 'next/navigation';
import { 
  LayoutDashboard, 
  Upload, 
  FileCheck, 
  AlertCircle, 
  FileText, 
  Settings,
  LogOut 
} from 'lucide-react';
import { cn } from '@/lib/utils';
import { useAuthStore } from '@/lib/store/authStore';
import { useRouter } from 'next/navigation';

const navigation = [
  { name: 'Dashboard', href: '/', icon: LayoutDashboard },
  { name: 'Upload Files', href: '/upload', icon: Upload },
  { name: 'Jobs', href: '/jobs', icon: FileCheck },
  { name: 'Exceptions', href: '/exceptions', icon: AlertCircle },
  { name: 'Reports', href: '/reports', icon: FileText },
  { name: 'Settings', href: '/settings', icon: Settings },
];

export function Sidebar() {
  const pathname = usePathname();
  const router = useRouter();
  const { user, clearAuth } = useAuthStore();

  const handleLogout = () => {
    clearAuth();
    router.push('/login');
  };

  return (
    <div className="flex flex-col w-64 bg-background-card border-r border-gray-800 h-screen">
      {/* Logo */}
      <div className="p-6 border-b border-gray-800">
        <h1 className="text-2xl font-bold text-primary">ReconIQ</h1>
        <p className="text-xs text-text-secondary mt-1">Financial Reconciliation</p>
      </div>

      {/* Navigation */}
      <nav className="flex-1 p-4 space-y-1 overflow-y-auto">
        {navigation.map((item) => {
          const isActive = pathname === item.href;
          return (
            <Link
              key={item.name}
              href={item.href}
              className={cn(
                'flex items-center px-4 py-3 text-sm font-medium rounded-lg transition-colors',
                isActive
                  ? 'bg-primary text-white'
                  : 'text-text-secondary hover:bg-background-hover hover:text-text-primary'
              )}
            >
              <item.icon className="mr-3 h-5 w-5" />
              {item.name}
            </Link>
          );
        })}
      </nav>

      {/* User Profile */}
      <div className="p-4 border-t border-gray-800">
        <div className="flex items-center mb-3">
          <div className="w-10 h-10 rounded-full bg-primary flex items-center justify-center text-white font-semibold text-sm">
            {user?.fullName?.substring(0, 2).toUpperCase() || 'U'}
          </div>
          <div className="ml-3 flex-1">
            <p className="text-sm font-medium text-text-primary truncate">
              {user?.fullName || 'User'}
            </p>
            <p className="text-xs text-text-secondary truncate">
              {user?.email || ''}
            </p>
          </div>
        </div>
        <button
          onClick={handleLogout}
          className="flex items-center w-full px-4 py-2 text-sm text-text-secondary hover:text-error hover:bg-background-hover rounded-lg transition-colors"
        >
          <LogOut className="mr-3 h-4 w-4" />
          Logout
        </button>
      </div>
    </div>
  );
}
```

---

## 📊 DASHBOARD COMPONENTS

### 12. components/dashboard/KPICard.tsx

```typescript
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card';
import { LucideIcon } from 'lucide-react';
import { cn } from '@/lib/utils';

interface KPICardProps {
  title: string;
  value: string | number;
  icon: LucideIcon;
  trend?: {
    value: number;
    isPositive: boolean;
  };
  description?: string;
}

export function KPICard({ title, value, icon: Icon, trend, description }: KPICardProps) {
  return (
    <Card className="bg-background-card border-gray-800 hover:border-primary-500 transition-all duration-200">
      <CardHeader className="flex flex-row items-center justify-between pb-2">
        <CardTitle className="text-sm font-medium text-text-secondary">
          {title}
        </CardTitle>
        <Icon className="h-4 w-4 text-text-secondary" />
      </CardHeader>
      <CardContent>
        <div className="text-3xl font-bold text-text-primary">{value}</div>
        {trend && (
          <p className={cn(
            'text-sm mt-2 flex items-center',
            trend.isPositive ? 'text-status-success' : 'text-status-error'
          )}>
            <span className="font-semibold">
              {trend.isPositive ? '↑' : '↓'} {Math.abs(trend.value)}%
            </span>
            <span className="text-text-secondary ml-1">vs last month</span>
          </p>
        )}
        {description && (
          <p className="text-sm text-text-secondary mt-2">{description}</p>
        )}
      </CardContent>
    </Card>
  );
}
```

### 13. app/(dashboard)/page.tsx

```typescript
'use client';

import { DollarSign, TrendingUp, AlertCircle, CheckCircle } from 'lucide-react';
import { KPICard } from '@/components/dashboard/KPICard';
import useSWR from 'swr';
import apiClient from '@/lib/api/client';
import type { DashboardMetrics } from '@/lib/types';
import { formatCurrency, formatNumber, formatPercentage } from '@/lib/utils/format';

const fetcher = (url: string) => apiClient.get(url).then(res => res.data);

export default function DashboardPage() {
  const { data: metrics, isLoading, error } = useSWR<DashboardMetrics>(
    '/v1/dashboard/metrics',
    fetcher,
    { refreshInterval: 30000 }
  );

  if (isLoading) {
    return (
      <div className="p-8">
        <div className="animate-pulse space-y-8">
          <div className="h-8 bg-background-card rounded w-64"></div>
          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6">
            {[1, 2, 3, 4].map((i) => (
              <div key={i} className="h-32 bg-background-card rounded"></div>
            ))}
          </div>
        </div>
      </div>
    );
  }

  if (error) {
    return (
      <div className="p-8">
        <div className="bg-error/10 border border-error rounded-lg p-4 text-error">
          Failed to load dashboard metrics. Please try again.
        </div>
      </div>
    );
  }

  return (
    <div className="p-8 space-y-8">
      {/* Header */}
      <div>
        <h1 className="text-3xl font-bold text-text-primary">Dashboard</h1>
        <p className="text-text-secondary mt-1">
          Welcome back! Here's your reconciliation overview.
        </p>
      </div>

      {/* KPI Cards */}
      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6">
        <KPICard
          title="Total Reconciled"
          value={formatCurrency(metrics?.totalReconciled || 0)}
          icon={DollarSign}
          trend={{ value: 2.3, isPositive: true }}
        />
        <KPICard
          title="Match Rate"
          value={formatPercentage(metrics?.matchRate || 0)}
          icon={TrendingUp}
          trend={{ value: 1.5, isPositive: true }}
        />
        <KPICard
          title="Open Exceptions"
          value={metrics?.totalExceptions || 0}
          icon={AlertCircle}
          description={`${metrics?.criticalExceptions || 0} critical`}
        />
        <KPICard
          title="Transactions Processed"
          value={formatNumber(metrics?.totalTransactions || 0)}
          icon={CheckCircle}
        />
      </div>

      {/* Charts Section - Add later */}
      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        <div className="bg-background-card border border-gray-800 rounded-lg p-6 h-80 flex items-center justify-center text-text-secondary">
          Match Rate Chart (Coming Soon)
        </div>
        <div className="bg-background-card border border-gray-800 rounded-lg p-6 h-80 flex items-center justify-center text-text-secondary">
          Exceptions by Type Chart (Coming Soon)
        </div>
      </div>
    </div>
  );
}
```

---

## 🚨 EXCEPTION COMPONENTS

### 14. components/exceptions/SideBySideComparison.tsx

```typescript
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card';
import { Badge } from '@/components/ui/badge';
import type { TransactionRecord } from '@/lib/types';
import { formatCurrency, formatDate } from '@/lib/utils/format';

interface ComparisonProps {
  leftRecord: TransactionRecord;
  rightRecord?: TransactionRecord;
  differences: string[];
}

export function SideBySideComparison({ leftRecord, rightRecord, differences }: ComparisonProps) {
  const isDifferent = (field: string) => differences.includes(field);

  return (
    <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
      {/* Provider Record */}
      <Card className="bg-background-card border-gray-800">
        <CardHeader>
          <CardTitle className="text-lg flex items-center justify-between">
            Provider Record
            <Badge variant="secondary">{leftRecord.source}</Badge>
          </CardTitle>
        </CardHeader>
        <CardContent className="space-y-4">
          <RecordField 
            label="Reference ID" 
            value={leftRecord.externalId} 
            highlight={isDifferent('reference')} 
          />
          <RecordField 
            label="Amount" 
            value={formatCurrency(leftRecord.amount, leftRecord.currency)} 
            highlight={isDifferent('amount')} 
          />
          <RecordField 
            label="Transaction Date" 
            value={formatDate(leftRecord.transactionDate)} 
            highlight={isDifferent('date')} 
          />
          <RecordField 
            label="Status" 
            value={leftRecord.status} 
            highlight={isDifferent('status')} 
          />
          {leftRecord.fee && (
            <RecordField 
              label="Fee" 
              value={formatCurrency(leftRecord.fee, leftRecord.currency)} 
            />
          )}
        </CardContent>
      </Card>

      {/* Bank Record */}
      {rightRecord ? (
        <Card className="bg-background-card border-gray-800">
          <CardHeader>
            <CardTitle className="text-lg flex items-center justify-between">
              Bank Record
              <Badge variant="secondary">{rightRecord.source}</Badge>
            </CardTitle>
          </CardHeader>
          <CardContent className="space-y-4">
            <RecordField 
              label="Reference ID" 
              value={rightRecord.externalId} 
              highlight={isDifferent('reference')} 
            />
            <RecordField 
              label="Amount" 
              value={formatCurrency(rightRecord.amount, rightRecord.currency)} 
              highlight={isDifferent('amount')} 
            />
            <RecordField 
              label="Transaction Date" 
              value={formatDate(rightRecord.transactionDate)} 
              highlight={isDifferent('date')} 
            />
            <RecordField 
              label="Status" 
              value={rightRecord.status} 
              highlight={isDifferent('status')} 
            />
          </CardContent>
        </Card>
      ) : (
        <Card className="bg-background-card border-gray-800">
          <CardContent className="flex items-center justify-center h-full">
            <div className="text-center text-text-secondary">
              <p className="font-medium">No Matching Bank Record Found</p>
              <p className="text-sm mt-2">This is a missing settlement exception</p>
            </div>
          </CardContent>
        </Card>
      )}
    </div>
  );
}

interface RecordFieldProps {
  label: string;
  value: string;
  highlight?: boolean;
}

function RecordField({ label, value, highlight }: RecordFieldProps) {
  return (
    <div className={highlight ? 'p-3 bg-warning/10 border border-warning rounded-md' : ''}>
      <p className="text-xs font-medium text-text-secondary uppercase tracking-wide">{label}</p>
      <p className="text-sm font-medium text-text-primary mt-1">{value}</p>
    </div>
  );
}
```

### 15. components/exceptions/AIExplanation.tsx

```typescript
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card';
import { Badge } from '@/components/ui/badge';
import { Sparkles } from 'lucide-react';
import type { AIExplanation } from '@/lib/types';

interface AIExplanationProps {
  explanation: AIExplanation;
}

export function AIExplanation({ explanation }: AIExplanationProps) {
  const getConfidenceBadge = (confidence: number) => {
    if (confidence >= 0.8) {
      return <Badge className="bg-status-success">High Confidence ({(confidence * 100).toFixed(0)}%)</Badge>;
    }
    if (confidence >= 0.5) {
      return <Badge className="bg-status-warning">Medium Confidence ({(confidence * 100).toFixed(0)}%)</Badge>;
    }
    return <Badge className="bg-status-error">Low Confidence ({(confidence * 100).toFixed(0)}%)</Badge>;
  };

  return (
    <Card className="bg-primary/5 border-primary shadow-lg">
      <CardHeader>
        <CardTitle className="flex items-center justify-between">
          <div className="flex items-center">
            <Sparkles className="h-5 w-5 text-primary mr-2" />
            <span className="text-lg">AI-Generated Explanation</span>
          </div>
          {getConfidenceBadge(explanation.confidence)}
        </CardTitle>
      </CardHeader>
      <CardContent className="space-y-4">
        <div>
          <h4 className="text-sm font-semibold text-text-primary mb-2 flex items-center">
            <span className="w-2 h-2 bg-primary rounded-full mr-2"></span>
            Root Cause
          </h4>
          <p className="text-sm text-text-secondary leading-relaxed pl-4">
            {explanation.rootCause}
          </p>
        </div>
        
        <div>
          <h4 className="text-sm font-semibold text-text-primary mb-2 flex items-center">
            <span className="w-2 h-2 bg-primary rounded-full mr-2"></span>
            Detailed Explanation
          </h4>
          <p className="text-sm text-text-secondary leading-relaxed pl-4">
            {explanation.detailedExplanation}
          </p>
        </div>
        
        <div>
          <h4 className="text-sm font-semibold text-text-primary mb-2 flex items-center">
            <span className="w-2 h-2 bg-primary rounded-full mr-2"></span>
            Suggested Action
          </h4>
          <p className="text-sm text-text-secondary leading-relaxed pl-4">
            {explanation.suggestedAction}
          </p>
        </div>

        <div className="pt-4 border-t border-gray-700 text-xs text-text-muted">
          <p>⚠️ This explanation is AI-generated and should be reviewed by a financial analyst before taking action.</p>
        </div>
      </CardContent>
    </Card>
  );
}
```

---

## 🔄 SHARED COMPONENTS

### 16. components/shared/StatusBadge.tsx

```typescript
import { Badge } from '@/components/ui/badge';
import { cn } from '@/lib/utils';

interface StatusBadgeProps {
  status: string;
  severity?: 'CRITICAL' | 'HIGH' | 'MEDIUM' | 'LOW';
}

export function StatusBadge({ status, severity }: StatusBadgeProps) {
  const getStatusColor = () => {
    const s = status.toLowerCase();
    
    if (s.includes('matched') || s.includes('completed') || s.includes('resolved')) {
      return 'bg-status-success text-white';
    }
    if (s.includes('pending') || s.includes('assigned') || s.includes('in_progress')) {
      return 'bg-status-warning text-white';
    }
    if (s.includes('failed') || s.includes('error') || s.includes('unmatched')) {
      return 'bg-status-error text-white';
    }
    return 'bg-gray-600 text-white';
  };

  const getSeverityColor = () => {
    switch (severity) {
      case 'CRITICAL':
        return 'bg-error text-white';
      case 'HIGH':
        return 'bg-warning text-white';
      case 'MEDIUM':
        return 'bg-status-info text-white';
      case 'LOW':
        return 'bg-gray-600 text-white';
      default:
        return '';
    }
  };

  return (
    <Badge className={cn(
      'px-2 py-1 text-xs font-medium',
      severity ? getSeverityColor() : getStatusColor()
    )}>
      {severity || status}
    </Badge>
  );
}
```

### 17. app/(dashboard)/layout.tsx

```typescript
import { Sidebar } from '@/components/layout/Sidebar';

export default function DashboardLayout({
  children,
}: {
  children: React.ReactNode;
}) {
  return (
    <div className="flex h-screen bg-background">
      <Sidebar />
      <main className="flex-1 overflow-y-auto">
        {children}
      </main>
    </div>
  );
}
```

---

## 🎯 USAGE INSTRUCTIONS

1. **Copy each file** to the appropriate location in your project
2. **Install dependencies** first (see FRONTEND_SETUP_GUIDE.md)
3. **Test incrementally** - don't copy all at once
4. **Customize** colors/styles as needed
5. **Connect to backend** by updating API_URL in .env.local

## ✅ VERIFICATION CHECKLIST

After copying:
- [ ] `npm run dev` works without errors
- [ ] Login page renders correctly
- [ ] API client can connect to backend
- [ ] Dashboard loads metrics
- [ ] Sidebar navigation works
- [ ] Dark theme applied correctly

---

**Next**: Continue with remaining pages (exceptions list, upload, reports)

