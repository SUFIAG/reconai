'use client';

import { useEffect } from 'react';

export function ThemeProvider({ children }: { children: React.ReactNode }) {
  useEffect(() => {
    // Initialize theme on mount
    const initializeTheme = () => {
      const savedTheme = localStorage.getItem('theme') as 'light' | 'dark' | 'system' | null;
      const theme = savedTheme || 'system';

      applyTheme(theme);

      // Listen for system theme changes
      const mediaQuery = window.matchMedia('(prefers-color-scheme: dark)');
      const handleSystemThemeChange = () => {
        const currentTheme = localStorage.getItem('theme') as 'light' | 'dark' | 'system' | null;
        if (currentTheme === 'system' || !currentTheme) {
          applyTheme('system');
        }
      };

      // Listen for storage changes (theme changes from settings page)
      const handleStorageChange = (e: StorageEvent) => {
        if (e.key === 'theme' && e.newValue) {
          applyTheme(e.newValue as 'light' | 'dark' | 'system');
        }
      };

      mediaQuery.addEventListener('change', handleSystemThemeChange);
      window.addEventListener('storage', handleStorageChange);

      return () => {
        mediaQuery.removeEventListener('change', handleSystemThemeChange);
        window.removeEventListener('storage', handleStorageChange);
      };
    };

    return initializeTheme();
  }, []);

  return <>{children}</>;
}

function applyTheme(theme: 'light' | 'dark' | 'system') {
  const root = document.documentElement;

  // Remove existing theme classes
  root.classList.remove('light', 'dark');

  // Determine which theme to apply
  let themeToApply: 'light' | 'dark';
  if (theme === 'system') {
    themeToApply = window.matchMedia('(prefers-color-scheme: dark)').matches ? 'dark' : 'light';
  } else {
    themeToApply = theme;
  }
  
  // Apply the theme
  root.classList.add(themeToApply);
  root.style.colorScheme = themeToApply;
}

