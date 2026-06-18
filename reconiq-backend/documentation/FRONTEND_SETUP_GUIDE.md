# 🎨 ReconIQ Frontend - Complete Setup Guide

**Last Updated**: June 14, 2026  
**Frontend Framework**: Next.js 14 with TypeScript  
**Design System**: TailwindCSS + shadcn/ui  
**Theme**: Dark Fintech Professional

---

## 📋 TABLE OF CONTENTS

1. [Prerequisites Installation](#prerequisites-installation)
2. [Project Setup](#project-setup)
3. [Project Structure](#project-structure)
4. [Design System](#design-system)
5. [Implementation Plan](#implementation-plan)
6. [API Integration](#api-integration)
7. [Environment Setup](#environment-setup)

---

## 🔧 PREREQUISITES INSTALLATION

### Step 1: Install Node.js

1. **Download Node.js**:
   - Go to: https://nodejs.org/
   - Download: **LTS version** (v20.x or higher)
   - Choose: Windows Installer (.msi) 64-bit

2. **Install Node.js**:
   - Run the downloaded installer
   - Select defaults ("Next" through all screens)
   - **Important**: Check "Automatically install necessary tools"
   - Wait for installation to complete
   - Restart your terminal/PowerShell

3. **Verify Installation**:
   ```powershell
   node --version
   # Should show: v20.x.x or v22.x.x
   
   npm --version
   # Should show: 10.x.x or higher
   ```

### Step 2: Install Git (if not already installed)

```powershell
git --version
# If not found, download from: https://git-scm.com/download/win
```

---

## 🚀 PROJECT SETUP

### Step 1: Create Next.js Project

```powershell
# Navigate to MVP folder
cd C:\Users\sufyan.abdulghani\Downloads\MVP

# Create Next.js app
npx create-next-app@latest reconiq-frontend

# When prompted, answer:
# ✔ Would you like to use TypeScript? … Yes
# ✔ Would you like to use ESLint? … Yes
# ✔ Would you like to use Tailwind CSS? … Yes
# ✔ Would you like to use `src/` directory? … No
# ✔ Would you like to use App Router? … Yes
# ✔ Would you like to customize the default import alias? … No

# Navigate into project
cd reconiq-frontend
```

### Step 2: Install Core Dependencies

```powershell
# UI Components & Icons
npm install @radix-ui/react-dialog @radix-ui/react-dropdown-menu @radix-ui/react-label @radix-ui/react-select @radix-ui/react-separator @radix-ui/react-slot @radix-ui/react-tabs @radix-ui/react-toast lucide-react

# Form handling & validation
npm install react-hook-form zod @hookform/resolvers

# HTTP client & state management
npm install axios swr zustand

# Charts & visualizations
npm install recharts

# Date handling
npm install date-fns

# Utilities
npm install clsx tailwind-merge class-variance-authority

# Dev dependencies
npm install -D @types/node @types/react @types/react-dom
```

### Step 3: Install shadcn/ui CLI

```powershell
npx shadcn-ui@latest init

# When prompted:
# ✔ Would you like to use TypeScript? … yes
# ✔ Which style would you like to use? › Default
# ✔ Which color would you like to use as base color? › Slate
# ✔ Where is your global CSS file? … app/globals.css
# ✔ Would you like to use CSS variables for colors? … yes
# ✔ Are you using a custom tailwind prefix? … (leave blank)
# ✔ Where is your tailwind.config.js located? … tailwind.config.ts
# ✔ Configure the import alias for components? … @/components
# ✔ Configure the import alias for utils? … @/lib/utils
```

### Step 4: Install shadcn/ui Components

```powershell
# Core UI components
npx shadcn-ui@latest add button card input label select table badge avatar dropdown-menu dialog tabs toast separator

# Form components
npx shadcn-ui@latest add form textarea checkbox

# Layout components
npx shadcn-ui@latest add skeleton
```

---

## 📁 PROJECT STRUCTURE

```
reconiq-frontend/
├── app/
│   ├── (auth)/
│   │   ├── login/
│   │   │   └── page.tsx
│   │   └── register/
│   │       └── page.tsx
│   ├── (dashboard)/
│   │   ├── layout.tsx              # Dashboard layout with sidebar
│   │   ├── page.tsx                # Main dashboard (KPIs, charts)
│   │   ├── upload/
│   │   │   └── page.tsx            # File upload page
│   │   ├── jobs/
│   │   │   ├── page.tsx            # Jobs listing
│   │   │   └── [id]/
│   │   │       └── page.tsx        # Job detail
│   │   ├── exceptions/
│   │   │   ├── page.tsx            # Exceptions listing
│   │   │   └── [id]/
│   │   │       └── page.tsx        # Exception detail (AI explanation)
│   │   ├── reports/
│   │   │   └── page.tsx            # Reports & exports
│   │   └── settings/
│   │       └── page.tsx            # User settings
│   ├── api/
│   │   └── auth/
│   │       └── [...nextauth]/      # (Optional) NextAuth
│   ├── layout.tsx                  # Root layout
│   ├── globals.css                 # Global styles
│   └── providers.tsx               # Context providers
├── components/
│   ├── ui/                         # shadcn/ui components
│   ├── dashboard/
│   │   ├── KPICard.tsx
│   │   ├── MatchRateChart.tsx
│   │   ├── ExceptionsByTypeChart.tsx
│   │   └── RecentJobsTable.tsx
│   ├── upload/
│   │   ├── FileDropzone.tsx
│   │   ├── FileValidation.tsx
│   │   └── UploadProgress.tsx
│   ├── exceptions/
│   │   ├── ExceptionTable.tsx
│   │   ├── ExceptionFilter.tsx
│   │   ├── SideBySideComparison.tsx
│   │   └── AIExplanation.tsx
│   ├── layout/
│   │   ├── Sidebar.tsx
│   │   ├── Header.tsx
│   │   └── UserMenu.tsx
│   └── shared/
│       ├── DataTable.tsx
│       ├── StatusBadge.tsx
│       ├── LoadingSkeleton.tsx
│       └── ErrorBoundary.tsx
├── lib/
│   ├── api/
│   │   ├── client.ts               # Axios instance
│   │   ├── auth.ts                 # Auth API calls
│   │   ├── dashboard.ts            # Dashboard API calls
│   │   ├── jobs.ts                 # Jobs API calls
│   │   ├── exceptions.ts           # Exceptions API calls
│   │   └── reports.ts              # Reports API calls
│   ├── hooks/
│   │   ├── useAuth.ts
│   │   ├── useDashboard.ts
│   │   ├── useJobs.ts
│   │   └── useExceptions.ts
│   ├── store/
│   │   └── authStore.ts            # Zustand auth store
│   ├── utils/
│   │   ├── format.ts               # Formatting utilities
│   │   ├── validation.ts           # Zod schemas
│   │   └── constants.ts            # Constants
│   └── types/
│       ├── auth.ts
│       ├── dashboard.ts
│       ├── job.ts
│       └── exception.ts
├── public/
│   ├── images/
│   └── icons/
├── .env.local                      # Environment variables
├── tailwind.config.ts
├── next.config.js
├── package.json
└── tsconfig.json
```

---

## 🎨 DESIGN SYSTEM

### Color Palette (Dark Fintech Theme)

```typescript
// tailwind.config.ts
export default {
  theme: {
    extend: {
      colors: {
        // Brand Colors
        primary: {
          DEFAULT: '#2563EB', // Blue
          50: '#EFF6FF',
          100: '#DBEAFE',
          500: '#2563EB',
          600: '#1D4ED8',
          700: '#1E40AF',
        },
        secondary: {
          DEFAULT: '#10B981', // Green
          500: '#10B981',
          600: '#059669',
        },
        error: {
          DEFAULT: '#EF4444', // Red
          500: '#EF4444',
          600: '#DC2626',
        },
        warning: {
          DEFAULT: '#F59E0B', // Amber
          500: '#F59E0B',
        },
        
        // Dark Theme Background
        background: {
          DEFAULT: '#0B1220', // Dark navy
          card: '#111827',     // Slightly lighter
          hover: '#1F2937',
        },
        
        // Text
        text: {
          primary: '#F9FAFB',
          secondary: '#9CA3AF',
          muted: '#6B7280',
        },
        
        // Status Colors
        status: {
          success: '#10B981',
          warning: '#F59E0B',
          error: '#EF4444',
          info: '#3B82F6',
        },
      },
    },
  },
};
```

### Typography Scale

```css
/* globals.css */
:root {
  /* Font Sizes */
  --text-xs: 0.75rem;     /* 12px */
  --text-sm: 0.875rem;    /* 14px */
  --text-base: 1rem;      /* 16px */
  --text-lg: 1.125rem;    /* 18px */
  --text-xl: 1.25rem;     /* 20px */
  --text-2xl: 1.5rem;     /* 24px */
  --text-3xl: 1.875rem;   /* 30px */
  --text-4xl: 2.25rem;    /* 36px */
}
```

### Component Styles

#### KPI Cards
```tsx
<Card className="bg-background-card border-gray-800 hover:border-primary-500 transition-colors">
  <CardHeader>
    <CardTitle className="text-text-secondary text-sm">Total Reconciled</CardTitle>
  </CardHeader>
  <CardContent>
    <div className="text-3xl font-bold text-text-primary">$12,450,000</div>
    <p className="text-sm text-status-success mt-2">↑ +2.3% vs last month</p>
  </CardContent>
</Card>
```

#### Status Badges
```tsx
<Badge variant={
  status === 'matched' ? 'success' :
  status === 'pending' ? 'warning' :
  'error'
}>
  {status}
</Badge>
```

#### Tables
```tsx
<Table className="bg-background-card">
  <TableHeader>
    <TableRow className="border-gray-800 hover:bg-background-hover">
      <TableHead className="text-text-secondary">Column</TableHead>
    </TableRow>
  </TableHeader>
  <TableBody>
    <TableRow className="border-gray-800 hover:bg-background-hover cursor-pointer">
      <TableCell className="text-text-primary">Data</TableCell>
    </TableRow>
  </TableBody>
</Table>
```

---

## 📝 IMPLEMENTATION PLAN

### Phase 1: Core Setup (Day 1)

#### 1.1 Environment Configuration
Create `.env.local`:
```env
NEXT_PUBLIC_API_URL=http://localhost:8080/api
NEXT_PUBLIC_APP_NAME=ReconIQ
```

#### 1.2 API Client Setup
```typescript
// lib/api/client.ts
import axios from 'axios';

const apiClient = axios.create({
  baseURL: process.env.NEXT_PUBLIC_API_URL,
  headers: {
    'Content-Type': 'application/json',
  },
});

// Request interceptor - Add JWT token
apiClient.interceptors.request.use((config) => {
  const token = localStorage.getItem('accessToken');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

// Response interceptor - Handle errors
apiClient.interceptors.response.use(
  (response) => response,
  async (error) => {
    if (error.response?.status === 401) {
      // Redirect to login
      window.location.href = '/login';
    }
    return Promise.reject(error);
  }
);

export default apiClient;
```

#### 1.3 Auth Store (Zustand)
```typescript
// lib/store/authStore.ts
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
        localStorage.setItem('accessToken', accessToken);
        localStorage.setItem('refreshToken', refreshToken);
        set({ user, accessToken, refreshToken });
      },
      clearAuth: () => {
        localStorage.removeItem('accessToken');
        localStorage.removeItem('refreshToken');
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

### Phase 2: Authentication Pages (Day 1-2)

#### 2.1 Login Page
```tsx
// app/(auth)/login/page.tsx
'use client';

import { useState } from 'react';
import { useRouter } from 'next/navigation';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import * as z from 'zod';
import { Button } from '@/components/ui/button';
import { Input } from '@/components/ui/input';
import { Form, FormControl, FormField, FormItem, FormLabel, FormMessage } from '@/components/ui/form';
import { useAuthStore } from '@/lib/store/authStore';
import apiClient from '@/lib/api/client';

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
      setError(err.response?.data?.message || 'Login failed');
    }
  };

  return (
    <div className="min-h-screen bg-background flex items-center justify-center">
      <div className="w-full max-w-md p-8 bg-background-card rounded-lg border border-gray-800">
        <h1 className="text-3xl font-bold text-text-primary mb-2">Welcome to ReconIQ</h1>
        <p className="text-text-secondary mb-8">Sign in to your account</p>

        {error && (
          <div className="mb-4 p-3 bg-error/10 border border-error rounded text-error text-sm">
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
                  <FormLabel>Email</FormLabel>
                  <FormControl>
                    <Input placeholder="you@example.com" {...field} />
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
                  <FormLabel>Password</FormLabel>
                  <FormControl>
                    <Input type="password" placeholder="••••••••" {...field} />
                  </FormControl>
                  <FormMessage />
                </FormItem>
              )}
            />

            <Button type="submit" className="w-full" disabled={form.formState.isSubmitting}>
              {form.formState.isSubmitting ? 'Signing in...' : 'Sign In'}
            </Button>
          </form>
        </Form>

        <p className="mt-4 text-center text-text-secondary text-sm">
          Don't have an account?{' '}
          <a href="/register" className="text-primary hover:underline">
            Sign up
          </a>
        </p>
      </div>
    </div>
  );
}
```

### Phase 3: Dashboard Layout (Day 2)

#### 3.1 Sidebar Component
```tsx
// components/layout/Sidebar.tsx
'use client';

import Link from 'next/link';
import { usePathname } from 'next/navigation';
import { 
  LayoutDashboard, 
  Upload, 
  FileCheck, 
  AlertCircle, 
  FileText, 
  Settings 
} from 'lucide-react';
import { cn } from '@/lib/utils';

const navigation = [
  { name: 'Dashboard', href: '/', icon: LayoutDashboard },
  { name: 'Upload Files', href: '/upload', icon: Upload },
  { name: 'Reconciliation Jobs', href: '/jobs', icon: FileCheck },
  { name: 'Exceptions', href: '/exceptions', icon: AlertCircle },
  { name: 'Reports', href: '/reports', icon: FileText },
  { name: 'Settings', href: '/settings', icon: Settings },
];

export function Sidebar() {
  const pathname = usePathname();

  return (
    <div className="flex flex-col w-64 bg-background-card border-r border-gray-800 h-screen">
      <div className="p-6">
        <h1 className="text-2xl font-bold text-primary">ReconIQ</h1>
        <p className="text-xs text-text-secondary mt-1">Financial Reconciliation</p>
      </div>

      <nav className="flex-1 px-4 space-y-1">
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

      <div className="p-4 border-t border-gray-800">
        <div className="flex items-center">
          <div className="w-10 h-10 rounded-full bg-primary flex items-center justify-center text-white font-semibold">
            JD
          </div>
          <div className="ml-3">
            <p className="text-sm font-medium text-text-primary">John Doe</p>
            <p className="text-xs text-text-secondary">john@example.com</p>
          </div>
        </div>
      </div>
    </div>
  );
}
```

### Phase 4: Dashboard Page (Day 3)

#### 4.1 KPI Cards Component
```tsx
// components/dashboard/KPICard.tsx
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
    <Card className="bg-background-card border-gray-800 hover:border-primary-500 transition-colors">
      <CardHeader className="flex flex-row items-center justify-between pb-2">
        <CardTitle className="text-sm font-medium text-text-secondary">{title}</CardTitle>
        <Icon className="h-4 w-4 text-text-secondary" />
      </CardHeader>
      <CardContent>
        <div className="text-3xl font-bold text-text-primary">{value}</div>
        {trend && (
          <p className={cn(
            'text-sm mt-2 flex items-center',
            trend.isPositive ? 'text-status-success' : 'text-status-error'
          )}>
            {trend.isPositive ? '↑' : '↓'} {Math.abs(trend.value)}%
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

#### 4.2 Main Dashboard Page
```tsx
// app/(dashboard)/page.tsx
'use client';

import { DollarSign, TrendingUp, AlertCircle, CheckCircle } from 'lucide-react';
import { KPICard } from '@/components/dashboard/KPICard';
import { MatchRateChart } from '@/components/dashboard/MatchRateChart';
import { ExceptionsByTypeChart } from '@/components/dashboard/ExceptionsByTypeChart';
import { RecentJobsTable } from '@/components/dashboard/RecentJobsTable';
import useSWR from 'swr';
import apiClient from '@/lib/api/client';

export default function DashboardPage() {
  const { data: metrics, isLoading } = useSWR('/v1/dashboard/metrics', 
    (url) => apiClient.get(url).then(res => res.data)
  );

  if (isLoading) return <div>Loading...</div>;

  return (
    <div className="p-8 space-y-8">
      <div>
        <h1 className="text-3xl font-bold text-text-primary">Dashboard</h1>
        <p className="text-text-secondary mt-1">Welcome back! Here's your reconciliation overview.</p>
      </div>

      {/* KPI Cards */}
      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6">
        <KPICard
          title="Total Reconciled"
          value={`$${(metrics.totalReconciled / 1000000).toFixed(2)}M`}
          icon={DollarSign}
          trend={{ value: 2.3, isPositive: true }}
        />
        <KPICard
          title="Match Rate"
          value={`${metrics.matchRate.toFixed(1)}%`}
          icon={TrendingUp}
          trend={{ value: 1.5, isPositive: true }}
        />
        <KPICard
          title="Open Exceptions"
          value={metrics.totalExceptions}
          icon={AlertCircle}
          description={`${metrics.criticalExceptions} critical`}
        />
        <KPICard
          title="Transactions Processed"
          value={metrics.totalTransactions.toLocaleString()}
          icon={CheckCircle}
        />
      </div>

      {/* Charts */}
      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        <MatchRateChart />
        <ExceptionsByTypeChart />
      </div>

      {/* Recent Jobs Table */}
      <RecentJobsTable />
    </div>
  );
}
```

### Phase 5: Exception Detail (Day 4-5)

#### 5.1 Side-by-Side Comparison
```tsx
// components/exceptions/SideBySideComparison.tsx
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card';
import { Badge } from '@/components/ui/badge';

interface RecordData {
  source: string;
  reference: string;
  amount: number;
  currency: string;
  date: string;
  status: string;
  fee?: number;
}

interface ComparisonProps {
  leftRecord: RecordData;
  rightRecord: RecordData;
  differences: string[];
}

export function SideBySideComparison({ leftRecord, rightRecord, differences }: ComparisonProps) {
  const isDifferent = (field: string) => differences.includes(field);

  return (
    <div className="grid grid-cols-2 gap-6">
      {/* Left Record: Provider */}
      <Card className="bg-background-card border-gray-800">
        <CardHeader>
          <CardTitle className="text-lg flex items-center justify-between">
            Provider Record
            <Badge variant="secondary">{leftRecord.source}</Badge>
          </CardTitle>
        </CardHeader>
        <CardContent className="space-y-4">
          <RecordField 
            label="Reference" 
            value={leftRecord.reference} 
            highlight={isDifferent('reference')} 
          />
          <RecordField 
            label="Amount" 
            value={`${leftRecord.currency} ${leftRecord.amount.toFixed(2)}`} 
            highlight={isDifferent('amount')} 
          />
          <RecordField 
            label="Date" 
            value={leftRecord.date} 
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
              value={`${leftRecord.currency} ${leftRecord.fee.toFixed(2)}`} 
            />
          )}
        </CardContent>
      </Card>

      {/* Right Record: Bank */}
      <Card className="bg-background-card border-gray-800">
        <CardHeader>
          <CardTitle className="text-lg flex items-center justify-between">
            Bank Record
            <Badge variant="secondary">{rightRecord.source}</Badge>
          </CardTitle>
        </CardHeader>
        <CardContent className="space-y-4">
          <RecordField 
            label="Reference" 
            value={rightRecord.reference} 
            highlight={isDifferent('reference')} 
          />
          <RecordField 
            label="Amount" 
            value={`${rightRecord.currency} ${rightRecord.amount.toFixed(2)}`} 
            highlight={isDifferent('amount')} 
          />
          <RecordField 
            label="Date" 
            value={rightRecord.date} 
            highlight={isDifferent('date')} 
          />
          <RecordField 
            label="Status" 
            value={rightRecord.status} 
            highlight={isDifferent('status')} 
          />
        </CardContent>
      </Card>
    </div>
  );
}

function RecordField({ label, value, highlight }: { label: string; value: string; highlight?: boolean }) {
  return (
    <div className={highlight ? 'p-3 bg-warning/10 border border-warning rounded' : ''}>
      <p className="text-xs text-text-secondary">{label}</p>
      <p className="text-sm font-medium text-text-primary mt-1">{value}</p>
    </div>
  );
}
```

#### 5.2 AI Explanation Component
```tsx
// components/exceptions/AIExplanation.tsx
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card';
import { Badge } from '@/components/ui/badge';
import { Sparkles } from 'lucide-react';

interface AIExplanationProps {
  explanation: {
    rootCause: string;
    detailedExplanation: string;
    suggestedAction: string;
    confidence: number;
  };
}

export function AIExplanation({ explanation }: AIExplanationProps) {
  const getConfidenceBadge = (confidence: number) => {
    if (confidence >= 0.8) return <Badge variant="success">High Confidence</Badge>;
    if (confidence >= 0.5) return <Badge variant="warning">Medium Confidence</Badge>;
    return <Badge variant="error">Low Confidence</Badge>;
  };

  return (
    <Card className="bg-primary/5 border-primary">
      <CardHeader>
        <CardTitle className="flex items-center justify-between">
          <div className="flex items-center">
            <Sparkles className="h-5 w-5 text-primary mr-2" />
            AI-Generated Explanation
          </div>
          {getConfidenceBadge(explanation.confidence)}
        </CardTitle>
      </CardHeader>
      <CardContent className="space-y-4">
        <div>
          <h4 className="text-sm font-semibold text-text-primary mb-2">Root Cause</h4>
          <p className="text-sm text-text-secondary">{explanation.rootCause}</p>
        </div>
        
        <div>
          <h4 className="text-sm font-semibold text-text-primary mb-2">Detailed Explanation</h4>
          <p className="text-sm text-text-secondary">{explanation.detailedExplanation}</p>
        </div>
        
        <div>
          <h4 className="text-sm font-semibold text-text-primary mb-2">Suggested Action</h4>
          <p className="text-sm text-text-secondary">{explanation.suggestedAction}</p>
        </div>
      </CardContent>
    </Card>
  );
}
```

---

## 🔌 API INTEGRATION

### Backend Endpoints

```typescript
// lib/api/endpoints.ts

// Authentication
POST   /api/auth/login
POST   /api/auth/register
POST   /api/auth/refresh
POST   /api/auth/logout

// Dashboard
GET    /api/v1/dashboard/metrics?startDate=2026-01-01&endDate=2026-01-31
GET    /api/v1/dashboard/jobs/recent?limit=10
GET    /api/v1/dashboard/financial?startDate=2026-01-01&endDate=2026-01-31

// File Upload
POST   /api/v1/files/upload
GET    /api/v1/files
GET    /api/v1/files/{id}
DELETE /api/v1/files/{id}

// Reconciliation Jobs
GET    /api/v1/reconciliation/jobs
POST   /api/v1/reconciliation/jobs/{jobId}/start
GET    /api/v1/reconciliation/jobs/{id}
GET    /api/v1/reconciliation/jobs/{id}/results

// Exceptions
GET    /api/v1/reconciliation/exceptions?severity=CRITICAL&status=OPEN&page=0&size=20
GET    /api/v1/reconciliation/exceptions/{id}
POST   /api/v1/reconciliation/exceptions/{id}/resolve
POST   /api/v1/reconciliation/exceptions/{id}/assign

// Reports
GET    /api/v1/reports/reconciliation-summary?startDate=2026-01-01&endDate=2026-01-31
GET    /api/v1/reports/exceptions-by-type?startDate=2026-01-01&endDate=2026-01-31
GET    /api/v1/reports/export?type=csv&jobId=123
```

### API Client Wrapper

```typescript
// lib/api/auth.ts
import apiClient from './client';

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
  user: {
    id: string;
    email: string;
    fullName: string;
    roles: string[];
    organizationId: string;
  };
  accessToken: string;
  refreshToken: string;
}

export const authApi = {
  login: (data: LoginRequest) => 
    apiClient.post<AuthResponse>('/auth/login', data),
    
  register: (data: RegisterRequest) => 
    apiClient.post<AuthResponse>('/auth/register', data),
    
  refreshToken: (refreshToken: string) => 
    apiClient.post<AuthResponse>('/auth/refresh', null, {
      headers: { Authorization: `Bearer ${refreshToken}` }
    }),
    
  logout: () => 
    apiClient.post('/auth/logout'),
};
```

---

## 🌐 ENVIRONMENT SETUP

### .env.local

```env
# API Configuration
NEXT_PUBLIC_API_URL=http://localhost:8080/api
NEXT_PUBLIC_API_TIMEOUT=30000

# Application
NEXT_PUBLIC_APP_NAME=ReconIQ
NEXT_PUBLIC_APP_VERSION=1.0.0

# Feature Flags
NEXT_PUBLIC_ENABLE_AI_EXPLANATIONS=true
NEXT_PUBLIC_ENABLE_REAL_TIME=false

# Development
NODE_ENV=development
```

### next.config.js

```javascript
/** @type {import('next').NextConfig} */
const nextConfig = {
  reactStrictMode: true,
  swcMinify: true,
  images: {
    domains: ['localhost'],
  },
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

---

## 🚀 RUNNING THE PROJECT

### Development Mode

```powershell
# Terminal 1: Start Backend (if not running)
cd C:\Users\sufyan.abdulghani\Downloads\MVP\reconiq-backend
mvn spring-boot:run

# Terminal 2: Start Frontend
cd C:\Users\sufyan.abdulghani\Downloads\MVP\reconiq-frontend
npm run dev
```

Access:
- Frontend: http://localhost:3000
- Backend: http://localhost:8080
- Swagger: http://localhost:8080/swagger-ui/index.html

### Production Build

```powershell
npm run build
npm start
```

---

## ✅ IMPLEMENTATION CHECKLIST

### Day 1: Foundation
- [ ] Install Node.js
- [ ] Create Next.js project
- [ ] Install dependencies
- [ ] Setup Tailwind + shadcn/ui
- [ ] Configure API client
- [ ] Setup auth store
- [ ] Create layout structure

### Day 2: Authentication
- [ ] Login page
- [ ] Register page
- [ ] Auth middleware
- [ ] Protected routes

### Day 3: Dashboard
- [ ] Dashboard layout
- [ ] Sidebar navigation
- [ ] KPI cards
- [ ] Charts (Recharts)
- [ ] Recent jobs table

### Day 4: Upload & Jobs
- [ ] File upload page (drag & drop)
- [ ] Jobs listing page
- [ ] Job detail page
- [ ] Upload progress indicator

### Day 5: Exceptions
- [ ] Exceptions listing (table with filters)
- [ ] Exception detail page
- [ ] Side-by-side comparison
- [ ] AI explanation display
- [ ] Resolve/Assign actions

### Day 6: Reports & Polish
- [ ] Reports page
- [ ] Export functionality (CSV)
- [ ] Settings page
- [ ] Loading skeletons
- [ ] Error boundaries
- [ ] Toast notifications

### Day 7: Testing & Integration
- [ ] End-to-end testing
- [ ] API integration verification
- [ ] Responsive design testing
- [ ] Performance optimization
- [ ] Demo data seeding

---

## 📚 LEARNING RESOURCES

### Next.js
- Docs: https://nextjs.org/docs
- Learn: https://nextjs.org/learn

### shadcn/ui
- Docs: https://ui.shadcn.com/docs
- Components: https://ui.shadcn.com/docs/components

### Tailwind CSS
- Docs: https://tailwindcss.com/docs

### React Hook Form + Zod
- React Hook Form: https://react-hook-form.com/
- Zod: https://zod.dev/

---

## 🎯 SUCCESS CRITERIA

Your frontend is ready when:
✅ Login/Register works with backend JWT  
✅ Dashboard displays real metrics from API  
✅ File upload successfully sends to backend  
✅ Exceptions list loads with filters  
✅ Exception detail shows AI explanation  
✅ Charts visualize data correctly  
✅ All pages are responsive (desktop-first)  
✅ Dark theme looks professional  
✅ Loading states & error handling work  

---

**Next Step**: Install Node.js, then run the setup commands!

