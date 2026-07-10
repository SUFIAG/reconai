'use client';

import React, { useState, useEffect } from 'react';

interface ChartContainerProps {
  children: React.ReactNode;
  height?: string | number;
  className?: string;
}

/**
 * Wrapper for Recharts components to prevent SSR dimension warnings
 * Only renders chart after client-side mount when dimensions are available
 */
export function ChartContainer({ children, height = 320, className = '' }: ChartContainerProps) {
  const [mounted, setMounted] = useState(false);

  useEffect(() => {
    setMounted(true);
  }, []);

  if (!mounted) {
    return (
      <div 
        className={className}
        style={{ height: typeof height === 'number' ? `${height}px` : height }}
      >
        <div className="flex items-center justify-center h-full text-gray-400">
          <div className="animate-pulse">Loading chart...</div>
        </div>
      </div>
    );
  }

  return (
    <div 
      className={className}
      style={{ 
        height: typeof height === 'number' ? `${height}px` : height,
        width: '100%',
        minHeight: typeof height === 'number' ? `${height}px` : height
      }}
    >
      {children}
    </div>
  );
}

