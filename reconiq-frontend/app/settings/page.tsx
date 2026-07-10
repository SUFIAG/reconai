'use client';

import React, { useState, useEffect } from 'react';
import { DashboardLayout } from '@/components/layout/DashboardLayout';
import { Card, CardHeader, CardTitle, CardContent } from '@/components/ui/Card';
import { Button } from '@/components/ui/Button';
import { ToastContainer, type ToastType } from '@/components/ui/Toast';
import {
  Settings as SettingsIcon,
  Save,
  Globe,
  Bell,
  Shield,
  Database,
  Mail,
  Clock,
  DollarSign,
  FileText,
  AlertTriangle,
  Sun,
  Moon,
  Monitor
} from 'lucide-react';

interface ToastMessage {
  id: string;
  message: string;
  type: ToastType;
}

export default function SettingsPage() {
  const [toasts, setToasts] = useState<ToastMessage[]>([]);
  const [activeTab, setActiveTab] = useState('general');
  const [loading, setLoading] = useState(false);
  const [saving, setSaving] = useState(false);

  // Appearance Settings
  const [theme, setTheme] = useState<'light' | 'dark' | 'system'>('system');

  // General Settings
  const [currency, setCurrency] = useState('SAR');
  const [dateFormat, setDateFormat] = useState('DD/MM/YYYY');
  const [timezone, setTimezone] = useState('Asia/Riyadh');
  const [language, setLanguage] = useState('en');

  // Notification Settings
  const [emailNotifications, setEmailNotifications] = useState({
    jobCompletion: true,
    highExceptionRate: true,
    dailySummary: true,
    userInvites: false,
    systemUpdates: true
  });

  // Security Settings
  const [sessionTimeout, setSessionTimeout] = useState('30');
  const [twoFactorAuth, setTwoFactorAuth] = useState(false);
  const [passwordExpiry, setPasswordExpiry] = useState('90');

  // Reconciliation Settings
  const [autoMatchThreshold, setAutoMatchThreshold] = useState('95');
  const [exceptionThreshold, setExceptionThreshold] = useState('10');
  const [defaultTolerance, setDefaultTolerance] = useState('0.50');

  // Email Settings
  const [smtpHost, setSmtpHost] = useState('');
  const [smtpPort, setSmtpPort] = useState('587');
  const [smtpUser, setSmtpUser] = useState('');
  const [senderEmail, setSenderEmail] = useState('');
  const [senderName, setSenderName] = useState('ReconIQ');

  const showToast = (message: string, type: ToastType) => {
    const id = Date.now().toString();
    setToasts(prev => [...prev, { id, message, type }]);
  };

  const removeToast = (id: string) => {
    setToasts(prev => prev.filter(toast => toast.id !== id));
  };

  // Load settings on mount
  useEffect(() => {
    loadSettings();
  }, []);

  const loadSettings = () => {
    // Load from localStorage
    const savedTheme = (localStorage.getItem('theme') as 'light' | 'dark' | 'system') || 'system';
    const savedCurrency = localStorage.getItem('currency') || 'SAR';
    const savedDateFormat = localStorage.getItem('dateFormat') || 'DD/MM/YYYY';
    const savedTimezone = localStorage.getItem('timezone') || 'Asia/Riyadh';
    const savedLanguage = localStorage.getItem('language') || 'en';

    setTheme(savedTheme);
    setCurrency(savedCurrency);
    setDateFormat(savedDateFormat);
    setTimezone(savedTimezone);
    setLanguage(savedLanguage);

    // Ensure theme is applied correctly on load
    applyTheme(savedTheme);

    // Load notification settings
    const savedNotifications = localStorage.getItem('emailNotifications');
    if (savedNotifications) {
      setEmailNotifications(JSON.parse(savedNotifications));
    }

    // Load security settings
    setSessionTimeout(localStorage.getItem('sessionTimeout') || '30');
    setTwoFactorAuth(localStorage.getItem('twoFactorAuth') === 'true');
    setPasswordExpiry(localStorage.getItem('passwordExpiry') || '90');

    // Load reconciliation settings
    setAutoMatchThreshold(localStorage.getItem('autoMatchThreshold') || '95');
    setExceptionThreshold(localStorage.getItem('exceptionThreshold') || '10');
    setDefaultTolerance(localStorage.getItem('defaultTolerance') || '0.50');

    // Load email settings
    setSmtpHost(localStorage.getItem('smtpHost') || '');
    setSmtpPort(localStorage.getItem('smtpPort') || '587');
    setSmtpUser(localStorage.getItem('smtpUser') || '');
    setSenderEmail(localStorage.getItem('senderEmail') || '');
    setSenderName(localStorage.getItem('senderName') || 'ReconIQ');
  };

  const applyTheme = (selectedTheme: 'light' | 'dark' | 'system') => {
    const root = document.documentElement;
    
    // Remove existing theme classes with force
    root.classList.remove('light', 'dark');
    
    // Determine which theme to apply
    let themeToApply: 'light' | 'dark';
    if (selectedTheme === 'system') {
      themeToApply = window.matchMedia('(prefers-color-scheme: dark)').matches ? 'dark' : 'light';
    } else {
      themeToApply = selectedTheme;
    }
    
    // Apply the theme
    root.classList.add(themeToApply);
    root.style.colorScheme = themeToApply;
    
    // Save to localStorage
    localStorage.setItem('theme', selectedTheme);
  };

  const handleThemeChange = (newTheme: 'light' | 'dark' | 'system') => {
    setTheme(newTheme);
    applyTheme(newTheme);
  };

  const handleSaveSettings = async () => {
    try {
      setSaving(true);
      
      // Save to localStorage (in production, this would be an API call)
      localStorage.setItem('theme', theme);
      localStorage.setItem('currency', currency);
      localStorage.setItem('dateFormat', dateFormat);
      localStorage.setItem('timezone', timezone);
      localStorage.setItem('language', language);
      localStorage.setItem('emailNotifications', JSON.stringify(emailNotifications));
      localStorage.setItem('sessionTimeout', sessionTimeout);
      localStorage.setItem('twoFactorAuth', twoFactorAuth.toString());
      localStorage.setItem('passwordExpiry', passwordExpiry);
      localStorage.setItem('autoMatchThreshold', autoMatchThreshold);
      localStorage.setItem('exceptionThreshold', exceptionThreshold);
      localStorage.setItem('defaultTolerance', defaultTolerance);
      localStorage.setItem('smtpHost', smtpHost);
      localStorage.setItem('smtpPort', smtpPort);
      localStorage.setItem('smtpUser', smtpUser);
      localStorage.setItem('senderEmail', senderEmail);
      localStorage.setItem('senderName', senderName);

      // Simulate API delay
      await new Promise(resolve => setTimeout(resolve, 500));
      
      showToast('✅ Settings saved successfully', 'success');
    } catch (error) {
      showToast('❌ Failed to save settings', 'error');
    } finally {
      setSaving(false);
    }
  };

  const handleResetToDefaults = () => {
    setTheme('system');
    setCurrency('SAR');
    setDateFormat('DD/MM/YYYY');
    setTimezone('Asia/Riyadh');
    setLanguage('en');
    setEmailNotifications({
      jobCompletion: true,
      highExceptionRate: true,
      dailySummary: true,
      userInvites: false,
      systemUpdates: true
    });
    setSessionTimeout('30');
    setTwoFactorAuth(false);
    setPasswordExpiry('90');
    setAutoMatchThreshold('95');
    setExceptionThreshold('10');
    setDefaultTolerance('0.50');
    showToast('⚠️ Settings reset to defaults', 'warning');
  };

  const tabs = [
    { id: 'general', label: 'General', icon: <Globe className="w-4 h-4" /> },
    { id: 'appearance', label: 'Appearance', icon: <Sun className="w-4 h-4" /> },
    { id: 'notifications', label: 'Notifications', icon: <Bell className="w-4 h-4" /> },
    { id: 'security', label: 'Security', icon: <Shield className="w-4 h-4" /> },
    { id: 'reconciliation', label: 'Reconciliation', icon: <FileText className="w-4 h-4" /> },
    { id: 'email', label: 'Email', icon: <Mail className="w-4 h-4" /> },
    { id: 'data', label: 'Data & Backup', icon: <Database className="w-4 h-4" /> },
  ];

  return (
    <>
      <ToastContainer toasts={toasts} removeToast={removeToast} />
      <DashboardLayout>
        <div className="p-8">
          {/* Header */}
          <div className="mb-6">
            <h1 className="text-3xl font-bold text-gray-900 dark:text-gray-100">Settings</h1>
            <p className="text-gray-600 dark:text-gray-400 mt-1">Configure system preferences and options</p>
          </div>

          <div className="grid grid-cols-1 lg:grid-cols-4 gap-6">
            {/* Tabs Sidebar */}
            <Card className="lg:col-span-1 h-fit">
              <CardContent className="pt-6">
                  <nav className="space-y-1">
                  {tabs.map((tab) => (
                    <button
                      key={tab.id}
                      onClick={() => setActiveTab(tab.id)}
                      className={`w-full flex items-center gap-3 px-4 py-3 rounded-lg transition-colors ${
                        activeTab === tab.id
                          ? 'bg-blue-600 text-white'
                          : 'text-gray-700 dark:text-gray-300 hover:bg-gray-100 dark:hover:bg-gray-700'
                      }`}
                    >
                      {tab.icon}
                      <span className="font-medium">{tab.label}</span>
                    </button>
                  ))}
                </nav>
              </CardContent>
            </Card>

            {/* Settings Content */}
            <div className="lg:col-span-3 space-y-6">
              {/* General Settings */}
              {activeTab === 'general' && (
                <Card>
                  <CardHeader>
                    <CardTitle className="flex items-center gap-2">
                      <Globe className="w-5 h-5" />
                      General Settings
                    </CardTitle>
                  </CardHeader>
                  <CardContent>
                    <div className="space-y-6">
                      <div>
                        <label className="block text-sm font-semibold text-gray-900 dark:text-gray-100 mb-2">
                          Default Currency
                        </label>
                        <select
                          value={currency}
                          onChange={(e) => setCurrency(e.target.value)}
                          className="w-full px-4 py-2 border border-gray-300 dark:border-gray-600 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent text-gray-900 dark:text-gray-100 bg-white dark:bg-gray-700"
                        >
                          <option value="SAR">SAR - Saudi Riyal</option>
                          <option value="USD">USD - US Dollar</option>
                          <option value="EUR">EUR - Euro</option>
                          <option value="GBP">GBP - British Pound</option>
                          <option value="AED">AED - UAE Dirham</option>
                        </select>
                        <p className="text-xs text-gray-500 dark:text-gray-400 mt-1">Default currency for reports and transactions</p>
                      </div>

                      <div>
                        <label className="block text-sm font-semibold text-gray-900 dark:text-gray-100 mb-2">
                          Date Format
                        </label>
                        <select
                          value={dateFormat}
                          onChange={(e) => setDateFormat(e.target.value)}
                          className="w-full px-4 py-2 border border-gray-300 dark:border-gray-600 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent text-gray-900 dark:text-gray-100 bg-white dark:bg-gray-700"
                        >
                          <option value="DD/MM/YYYY">DD/MM/YYYY (15/07/2026)</option>
                          <option value="MM/DD/YYYY">MM/DD/YYYY (07/15/2026)</option>
                          <option value="YYYY-MM-DD">YYYY-MM-DD (2026-07-15)</option>
                          <option value="DD-MMM-YYYY">DD-MMM-YYYY (15-Jul-2026)</option>
                        </select>
                      </div>

                      <div>
                        <label className="block text-sm font-semibold text-gray-900 dark:text-gray-100 mb-2">
                          Timezone
                        </label>
                        <select
                          value={timezone}
                          onChange={(e) => setTimezone(e.target.value)}
                          className="w-full px-4 py-2 border border-gray-300 dark:border-gray-600 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent text-gray-900 dark:text-gray-100 bg-white dark:bg-gray-700"
                        >
                          <option value="Asia/Riyadh">Asia/Riyadh (GMT+3)</option>
                          <option value="UTC">UTC (GMT+0)</option>
                          <option value="America/New_York">America/New_York (GMT-5)</option>
                          <option value="Europe/London">Europe/London (GMT+0)</option>
                          <option value="Asia/Dubai">Asia/Dubai (GMT+4)</option>
                        </select>
                      </div>

                      <div>
                        <label className="block text-sm font-semibold text-gray-900 dark:text-gray-100 mb-2">
                          Language
                        </label>
                        <select
                          value={language}
                          onChange={(e) => setLanguage(e.target.value)}
                          className="w-full px-4 py-2 border border-gray-300 dark:border-gray-600 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent text-gray-900 dark:text-gray-100 bg-white dark:bg-gray-700"
                        >
                          <option value="en">English</option>
                          <option value="ar">العربية (Arabic)</option>
                          <option value="fr">Français (French)</option>
                        </select>
                      </div>
                    </div>
                  </CardContent>
                </Card>
              )}

              {/* Appearance Settings */}
              {activeTab === 'appearance' && (
                <Card>
                  <CardHeader>
                    <CardTitle className="flex items-center gap-2">
                      <Sun className="w-5 h-5" />
                      Appearance Settings
                    </CardTitle>
                  </CardHeader>
                  <CardContent>
                    <div className="space-y-6">
                      <div>
                        <label className="block text-sm font-semibold text-gray-900 dark:text-gray-100 mb-3">
                          Theme
                        </label>
                        <div className="grid grid-cols-3 gap-3">
                          <button
                            onClick={() => handleThemeChange('light')}
                            className={`flex flex-col items-center gap-3 p-4 border-2 rounded-lg transition-all ${
                              theme === 'light'
                                ? 'border-blue-600 bg-blue-600'
                                : 'border-gray-200 dark:border-gray-700 hover:border-gray-300 dark:hover:border-gray-600 bg-white dark:bg-gray-800'
                            }`}
                          >
                            <Sun className={`w-8 h-8 ${theme === 'light' ? 'text-yellow-300' : 'text-yellow-500'}`} />
                            <div className="text-center">
                              <div className={`font-semibold text-sm ${theme === 'light' ? 'text-white' : 'text-gray-900 dark:text-gray-100'}`}>Light</div>
                              <div className={`text-xs ${theme === 'light' ? 'text-blue-100' : 'text-gray-500 dark:text-gray-400'}`}>Bright and clear</div>
                            </div>
                          </button>

                          <button
                            onClick={() => handleThemeChange('dark')}
                            className={`flex flex-col items-center gap-3 p-4 border-2 rounded-lg transition-all ${
                              theme === 'dark'
                                ? 'border-indigo-600 bg-indigo-600'
                                : 'border-gray-200 dark:border-gray-700 hover:border-gray-300 dark:hover:border-gray-600 bg-white dark:bg-gray-800'
                            }`}
                          >
                            <Moon className={`w-8 h-8 ${theme === 'dark' ? 'text-indigo-200' : 'text-indigo-600 dark:text-indigo-400'}`} />
                            <div className="text-center">
                              <div className={`font-semibold text-sm ${theme === 'dark' ? 'text-white' : 'text-gray-900 dark:text-gray-100'}`}>Dark</div>
                              <div className={`text-xs ${theme === 'dark' ? 'text-indigo-100' : 'text-gray-500 dark:text-gray-400'}`}>Easy on the eyes</div>
                            </div>
                          </button>

                          <button
                            onClick={() => handleThemeChange('system')}
                            className={`flex flex-col items-center gap-3 p-4 border-2 rounded-lg transition-all ${
                              theme === 'system'
                                ? 'border-green-600 bg-green-600'
                                : 'border-gray-200 dark:border-gray-700 hover:border-gray-300 dark:hover:border-gray-600 bg-white dark:bg-gray-800'
                            }`}
                          >
                            <Monitor className={`w-8 h-8 ${theme === 'system' ? 'text-green-100' : 'text-gray-600 dark:text-gray-400'}`} />
                            <div className="text-center">
                              <div className={`font-semibold text-sm ${theme === 'system' ? 'text-white' : 'text-gray-900 dark:text-gray-100'}`}>System</div>
                              <div className={`text-xs ${theme === 'system' ? 'text-green-100' : 'text-gray-500 dark:text-gray-400'}`}>Auto-switch</div>
                            </div>
                          </button>
                        </div>
                        <p className="text-xs text-gray-500 dark:text-gray-400 mt-3">
                          {theme === 'system'
                            ? 'Theme will automatically switch based on your system preferences'
                            : `Using ${theme} theme`}
                        </p>
                      </div>

                      <div className="p-4 bg-blue-50 dark:bg-blue-900/20 border border-blue-200 dark:border-blue-800 rounded-lg">
                        <h4 className="text-sm font-semibold text-blue-900 dark:text-blue-100 mb-2">Theme Preview</h4>
                        <div className="space-y-2">
                          <div className="flex items-center gap-2">
                            <div className="w-4 h-4 rounded bg-blue-600"></div>
                            <span className="text-xs text-blue-800 dark:text-blue-200">Primary Color</span>
                          </div>
                          <div className="flex items-center gap-2">
                            <div className="w-4 h-4 rounded bg-gray-900 dark:bg-gray-100"></div>
                            <span className="text-xs text-blue-800 dark:text-blue-200">Text Color</span>
                          </div>
                          <div className="flex items-center gap-2">
                            <div className="w-4 h-4 rounded bg-gray-50 dark:bg-gray-800 border border-gray-300 dark:border-gray-600"></div>
                            <span className="text-xs text-blue-800 dark:text-blue-200">Background Color</span>
                          </div>
                        </div>
                      </div>
                    </div>
                  </CardContent>
                </Card>
              )}

              {/* Notification Settings */}
              {activeTab === 'notifications' && (
                <Card>
                  <CardHeader>
                    <CardTitle className="flex items-center gap-2">
                      <Bell className="w-5 h-5" />
                      Notification Preferences
                    </CardTitle>
                  </CardHeader>
                  <CardContent>
                    <div className="space-y-4">
                      <div className="flex items-center justify-between p-4 border border-gray-200 dark:border-gray-700 rounded-lg bg-white dark:bg-gray-800">
                        <div>
                          <h4 className="text-sm font-semibold text-gray-900 dark:text-gray-100">Job Completion Notifications</h4>
                          <p className="text-xs text-gray-500 dark:text-gray-400">Receive email when reconciliation jobs complete</p>
                        </div>
                        <label className="relative inline-flex items-center cursor-pointer">
                          <input
                            type="checkbox"
                            checked={emailNotifications.jobCompletion}
                            onChange={(e) => setEmailNotifications({ ...emailNotifications, jobCompletion: e.target.checked })}
                            className="sr-only peer"
                          />
                          <div className="w-11 h-6 bg-red-200 dark:bg-red-900/40 peer-focus:outline-none peer-focus:ring-4 peer-focus:ring-green-300 dark:peer-focus:ring-green-800 rounded-full peer peer-checked:after:translate-x-full peer-checked:after:border-white after:content-[''] after:absolute after:top-[2px] after:left-[2px] after:bg-white after:border-gray-300 after:border after:rounded-full after:h-5 after:w-5 after:transition-all peer-checked:bg-green-600 dark:peer-checked:bg-green-500"></div>
                        </label>
                      </div>

                      <div className="flex items-center justify-between p-4 border border-gray-200 dark:border-gray-700 rounded-lg bg-white dark:bg-gray-800">
                        <div>
                          <h4 className="text-sm font-semibold text-gray-900 dark:text-gray-100">High Exception Rate Alerts</h4>
                          <p className="text-xs text-gray-500 dark:text-gray-400">Alert when exception rate exceeds threshold</p>
                        </div>
                        <label className="relative inline-flex items-center cursor-pointer">
                          <input
                            type="checkbox"
                            checked={emailNotifications.highExceptionRate}
                            onChange={(e) => setEmailNotifications({ ...emailNotifications, highExceptionRate: e.target.checked })}
                            className="sr-only peer"
                          />
                          <div className="w-11 h-6 bg-red-200 dark:bg-red-900/40 peer-focus:outline-none peer-focus:ring-4 peer-focus:ring-green-300 dark:peer-focus:ring-green-800 rounded-full peer peer-checked:after:translate-x-full peer-checked:after:border-white after:content-[''] after:absolute after:top-[2px] after:left-[2px] after:bg-white after:border-gray-300 after:border after:rounded-full after:h-5 after:w-5 after:transition-all peer-checked:bg-green-600 dark:peer-checked:bg-green-500"></div>
                        </label>
                      </div>

                      <div className="flex items-center justify-between p-4 border border-gray-200 dark:border-gray-700 rounded-lg bg-white dark:bg-gray-800">
                        <div>
                          <h4 className="text-sm font-semibold text-gray-900 dark:text-gray-100">Daily Summary Report</h4>
                          <p className="text-xs text-gray-500 dark:text-gray-400">Receive daily reconciliation summary via email</p>
                        </div>
                        <label className="relative inline-flex items-center cursor-pointer">
                          <input
                            type="checkbox"
                            checked={emailNotifications.dailySummary}
                            onChange={(e) => setEmailNotifications({ ...emailNotifications, dailySummary: e.target.checked })}
                            className="sr-only peer"
                          />
                          <div className="w-11 h-6 bg-red-200 dark:bg-red-900/40 peer-focus:outline-none peer-focus:ring-4 peer-focus:ring-green-300 dark:peer-focus:ring-green-800 rounded-full peer peer-checked:after:translate-x-full peer-checked:after:border-white after:content-[''] after:absolute after:top-[2px] after:left-[2px] after:bg-white after:border-gray-300 after:border after:rounded-full after:h-5 after:w-5 after:transition-all peer-checked:bg-green-600 dark:peer-checked:bg-green-500"></div>
                        </label>
                      </div>

                      <div className="flex items-center justify-between p-4 border border-gray-200 dark:border-gray-700 rounded-lg bg-white dark:bg-gray-800">
                        <div>
                          <h4 className="text-sm font-semibold text-gray-900 dark:text-gray-100">User Invitation Notifications</h4>
                          <p className="text-xs text-gray-500 dark:text-gray-400">Notify when new users are invited</p>
                        </div>
                        <label className="relative inline-flex items-center cursor-pointer">
                          <input
                            type="checkbox"
                            checked={emailNotifications.userInvites}
                            onChange={(e) => setEmailNotifications({ ...emailNotifications, userInvites: e.target.checked })}
                            className="sr-only peer"
                          />
                          <div className="w-11 h-6 bg-red-200 dark:bg-red-900/40 peer-focus:outline-none peer-focus:ring-4 peer-focus:ring-green-300 dark:peer-focus:ring-green-800 rounded-full peer peer-checked:after:translate-x-full peer-checked:after:border-white after:content-[''] after:absolute after:top-[2px] after:left-[2px] after:bg-white after:border-gray-300 after:border after:rounded-full after:h-5 after:w-5 after:transition-all peer-checked:bg-green-600 dark:peer-checked:bg-green-500"></div>
                        </label>
                      </div>

                      <div className="flex items-center justify-between p-4 border border-gray-200 dark:border-gray-700 rounded-lg bg-white dark:bg-gray-800">
                        <div>
                          <h4 className="text-sm font-semibold text-gray-900 dark:text-gray-100">System Update Notifications</h4>
                          <p className="text-xs text-gray-500 dark:text-gray-400">Receive updates about system changes and features</p>
                        </div>
                        <label className="relative inline-flex items-center cursor-pointer">
                          <input
                            type="checkbox"
                            checked={emailNotifications.systemUpdates}
                            onChange={(e) => setEmailNotifications({ ...emailNotifications, systemUpdates: e.target.checked })}
                            className="sr-only peer"
                          />
                          <div className="w-11 h-6 bg-red-200 dark:bg-red-900/40 peer-focus:outline-none peer-focus:ring-4 peer-focus:ring-green-300 dark:peer-focus:ring-green-800 rounded-full peer peer-checked:after:translate-x-full peer-checked:after:border-white after:content-[''] after:absolute after:top-[2px] after:left-[2px] after:bg-white after:border-gray-300 after:border after:rounded-full after:h-5 after:w-5 after:transition-all peer-checked:bg-green-600 dark:peer-checked:bg-green-500"></div>
                        </label>
                      </div>
                    </div>
                  </CardContent>
                </Card>
              )}

              {/* Security Settings */}
              {activeTab === 'security' && (
                <Card>
                  <CardHeader>
                    <CardTitle className="flex items-center gap-2">
                      <Shield className="w-5 h-5" />
                      Security Settings
                    </CardTitle>
                  </CardHeader>
                  <CardContent>
                    <div className="space-y-6">
                      <div>
                        <label className="block text-sm font-semibold text-gray-900 dark:text-gray-100 mb-2">
                          Session Timeout (minutes)
                        </label>
                        <select
                          value={sessionTimeout}
                          onChange={(e) => setSessionTimeout(e.target.value)}
                          className="w-full px-4 py-2 border border-gray-300 dark:border-gray-600 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent text-gray-900 dark:text-gray-100 bg-white dark:bg-gray-700"
                        >
                          <option value="15">15 minutes</option>
                          <option value="30">30 minutes</option>
                          <option value="60">1 hour</option>
                          <option value="120">2 hours</option>
                          <option value="240">4 hours</option>
                        </select>
                        <p className="text-xs text-gray-500 dark:text-gray-400 mt-1">Auto-logout after inactivity</p>
                      </div>

                      <div>
                        <label className="block text-sm font-semibold text-gray-900 dark:text-gray-100 mb-2">
                          Password Expiry (days)
                        </label>
                        <select
                          value={passwordExpiry}
                          onChange={(e) => setPasswordExpiry(e.target.value)}
                          className="w-full px-4 py-2 border border-gray-300 dark:border-gray-600 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent text-gray-900 dark:text-gray-100 bg-white dark:bg-gray-700"
                        >
                          <option value="30">30 days</option>
                          <option value="60">60 days</option>
                          <option value="90">90 days</option>
                          <option value="180">180 days</option>
                          <option value="never">Never</option>
                        </select>
                        <p className="text-xs text-gray-500 dark:text-gray-400 mt-1">Force password change after this period</p>
                      </div>

                      <div className="flex items-center justify-between p-4 border border-gray-200 dark:border-gray-700 rounded-lg bg-white dark:bg-gray-800">
                        <div>
                          <h4 className="text-sm font-semibold text-gray-900 dark:text-gray-100">Two-Factor Authentication</h4>
                          <p className="text-xs text-gray-500 dark:text-gray-400">Require 2FA for all user logins</p>
                        </div>
                        <label className="relative inline-flex items-center cursor-pointer">
                          <input
                            type="checkbox"
                            checked={twoFactorAuth}
                            onChange={(e) => setTwoFactorAuth(e.target.checked)}
                            className="sr-only peer"
                          />
                          <div className="w-11 h-6 bg-red-200 dark:bg-red-900/40 peer-focus:outline-none peer-focus:ring-4 peer-focus:ring-green-300 dark:peer-focus:ring-green-800 rounded-full peer peer-checked:after:translate-x-full peer-checked:after:border-white after:content-[''] after:absolute after:top-[2px] after:left-[2px] after:bg-white after:border-gray-300 after:border after:rounded-full after:h-5 after:w-5 after:transition-all peer-checked:bg-green-600 dark:peer-checked:bg-green-500"></div>
                        </label>
                      </div>
                    </div>
                  </CardContent>
                </Card>
              )}

              {/* Reconciliation Settings */}
              {activeTab === 'reconciliation' && (
                <Card>
                  <CardHeader>
                    <CardTitle className="flex items-center gap-2">
                      <FileText className="w-5 h-5" />
                      Reconciliation Settings
                    </CardTitle>
                  </CardHeader>
                  <CardContent>
                    <div className="space-y-6">
                      <div>
                        <label className="block text-sm font-semibold text-gray-900 dark:text-gray-100 mb-2">
                          Auto-Match Threshold (%)
                        </label>
                        <input
                          type="number"
                          value={autoMatchThreshold}
                          onChange={(e) => setAutoMatchThreshold(e.target.value)}
                          min="80"
                          max="100"
                          className="w-full px-4 py-2 border border-gray-300 dark:border-gray-600 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent text-gray-900 dark:text-gray-100 bg-white dark:bg-gray-700"
                        />
                        <p className="text-xs text-gray-500 dark:text-gray-400 mt-1">Minimum similarity required for automatic matching</p>
                      </div>

                      <div>
                        <label className="block text-sm font-semibold text-gray-900 dark:text-gray-100 mb-2">
                          Exception Rate Threshold (%)
                        </label>
                        <input
                          type="number"
                          value={exceptionThreshold}
                          onChange={(e) => setExceptionThreshold(e.target.value)}
                          min="1"
                          max="50"
                          className="w-full px-4 py-2 border border-gray-300 dark:border-gray-600 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent text-gray-900 dark:text-gray-100 bg-white dark:bg-gray-700"
                        />
                        <p className="text-xs text-gray-500 dark:text-gray-400 mt-1">Alert when exception rate exceeds this value</p>
                      </div>

                      <div>
                        <label className="block text-sm font-semibold text-gray-900 dark:text-gray-100 mb-2">
                          Default Amount Tolerance
                        </label>
                        <input
                          type="number"
                          value={defaultTolerance}
                          onChange={(e) => setDefaultTolerance(e.target.value)}
                          step="0.01"
                          min="0"
                          className="w-full px-4 py-2 border border-gray-300 dark:border-gray-600 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent text-gray-900 dark:text-gray-100 bg-white dark:bg-gray-700"
                        />
                        <p className="text-xs text-gray-500 dark:text-gray-400 mt-1">Default amount difference tolerance for matching</p>
                      </div>
                    </div>
                  </CardContent>
                </Card>
              )}

              {/* Email Settings */}
              {activeTab === 'email' && (
                <Card>
                  <CardHeader>
                    <CardTitle className="flex items-center gap-2">
                      <Mail className="w-5 h-5" />
                      Email Configuration
                    </CardTitle>
                  </CardHeader>
                  <CardContent>
                    <div className="space-y-6">
                      <div>
                        <label className="block text-sm font-semibold text-gray-900 dark:text-gray-100 mb-2">
                          SMTP Host
                        </label>
                        <input
                          type="text"
                          value={smtpHost}
                          onChange={(e) => setSmtpHost(e.target.value)}
                          placeholder="smtp.gmail.com"
                          className="w-full px-4 py-2 border border-gray-300 dark:border-gray-600 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent text-gray-900 dark:text-gray-100 bg-white dark:bg-gray-700 placeholder-gray-400 dark:placeholder-gray-500"
                        />
                      </div>

                      <div>
                        <label className="block text-sm font-semibold text-gray-900 dark:text-gray-100 mb-2">
                          SMTP Port
                        </label>
                        <input
                          type="number"
                          value={smtpPort}
                          onChange={(e) => setSmtpPort(e.target.value)}
                          className="w-full px-4 py-2 border border-gray-300 dark:border-gray-600 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent text-gray-900 dark:text-gray-100 bg-white dark:bg-gray-700"
                        />
                      </div>

                      <div>
                        <label className="block text-sm font-semibold text-gray-900 dark:text-gray-100 mb-2">
                          SMTP Username
                        </label>
                        <input
                          type="text"
                          value={smtpUser}
                          onChange={(e) => setSmtpUser(e.target.value)}
                          placeholder="your-email@gmail.com"
                          className="w-full px-4 py-2 border border-gray-300 dark:border-gray-600 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent text-gray-900 dark:text-gray-100 bg-white dark:bg-gray-700 placeholder-gray-400 dark:placeholder-gray-500"
                        />
                      </div>

                      <div>
                        <label className="block text-sm font-semibold text-gray-900 dark:text-gray-100 mb-2">
                          Sender Email
                        </label>
                        <input
                          type="email"
                          value={senderEmail}
                          onChange={(e) => setSenderEmail(e.target.value)}
                          placeholder="noreply@reconiq.com"
                          className="w-full px-4 py-2 border border-gray-300 dark:border-gray-600 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent text-gray-900 dark:text-gray-100 bg-white dark:bg-gray-700 placeholder-gray-400 dark:placeholder-gray-500"
                        />
                      </div>

                      <div>
                        <label className="block text-sm font-semibold text-gray-900 dark:text-gray-100 mb-2">
                          Sender Name
                        </label>
                        <input
                          type="text"
                          value={senderName}
                          onChange={(e) => setSenderName(e.target.value)}
                          className="w-full px-4 py-2 border border-gray-300 dark:border-gray-600 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent text-gray-900 dark:text-gray-100 bg-white dark:bg-gray-700"
                        />
                      </div>

                      <div className="pt-4 border-t">
                        <Button variant="outline" className="w-full">
                          <Mail className="w-4 h-4 mr-2" />
                          Test Email Configuration
                        </Button>
                      </div>
                    </div>
                  </CardContent>
                </Card>
              )}

              {/* Data & Backup Settings */}
              {activeTab === 'data' && (
                <Card>
                  <CardHeader>
                    <CardTitle className="flex items-center gap-2">
                      <Database className="w-5 h-5" />
                      Data & Backup Settings
                    </CardTitle>
                  </CardHeader>
                  <CardContent>
                    <div className="space-y-6">
                      <div className="p-4 bg-blue-50 dark:bg-blue-900/20 border border-blue-200 dark:border-blue-800 rounded-lg">
                        <h4 className="text-sm font-semibold text-blue-900 dark:text-blue-100 mb-2">Automatic Backups</h4>
                        <p className="text-sm text-blue-800 dark:text-blue-200 mb-3">Daily backups are performed automatically at 2:00 AM</p>
                        <Button variant="outline" size="sm">
                          <Database className="w-4 h-4 mr-2" />
                          Download Latest Backup
                        </Button>
                      </div>

                      <div className="p-4 bg-yellow-50 dark:bg-yellow-900/20 border border-yellow-200 dark:border-yellow-800 rounded-lg">
                        <div className="flex items-start gap-3">
                          <AlertTriangle className="w-5 h-5 text-yellow-600 dark:text-yellow-500 flex-shrink-0 mt-0.5" />
                          <div>
                            <h4 className="text-sm font-semibold text-yellow-900 dark:text-yellow-100 mb-2">Data Retention Policy</h4>
                            <p className="text-sm text-yellow-800 dark:text-yellow-200 mb-3">
                              Transaction data is retained for 7 years in compliance with financial regulations
                            </p>
                          </div>
                        </div>
                      </div>

                      <div className="space-y-3">
                        <Button variant="outline" className="w-full justify-start">
                          <FileText className="w-4 h-4 mr-2" />
                          Export All Data
                        </Button>
                        <Button variant="outline" className="w-full justify-start text-red-600 hover:text-red-700 hover:bg-red-50">
                          <AlertTriangle className="w-4 h-4 mr-2" />
                          Delete All Historical Data
                        </Button>
                      </div>
                    </div>
                  </CardContent>
                </Card>
              )}

              {/* Save Button */}
              <div className="flex justify-end gap-3">
                <Button variant="outline" onClick={handleResetToDefaults} disabled={saving}>
                  Reset to Defaults
                </Button>
                <Button onClick={handleSaveSettings} disabled={saving} className="flex items-center gap-2">
                  {saving ? (
                    <>
                      <div className="animate-spin rounded-full h-4 w-4 border-b-2 border-white"></div>
                      Saving...
                    </>
                  ) : (
                    <>
                      <Save className="w-4 h-4" />
                      Save Changes
                    </>
                  )}
                </Button>
              </div>
            </div>
          </div>
        </div>
      </DashboardLayout>
    </>
  );
}

