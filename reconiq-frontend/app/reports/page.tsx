'use client';

import React, { useState } from 'react';
import { DashboardLayout } from '@/components/layout/DashboardLayout';
import { Card, CardHeader, CardTitle, CardContent } from '@/components/ui/Card';
import { Button } from '@/components/ui/Button';
import { Badge } from '@/components/ui/Badge';
import { ToastContainer, type ToastType } from '@/components/ui/Toast';
import {
  BarChart3,
  Download,
  Calendar,
  FileText,
  TrendingUp,
  AlertTriangle,
  FileSearch,
  Clock,
  CheckCircle
} from 'lucide-react';
import { formatDate } from '@/lib/utils';

interface ToastMessage {
  id: string;
  message: string;
  type: ToastType;
}

interface ReportConfig {
  id: string;
  title: string;
  description: string;
  icon: React.ReactNode;
  formats: string[];
  requiresDateRange: boolean;
}

interface ReportHistory {
  id: string;
  reportName: string;
  format: string;
  generatedAt: string;
  status: 'completed' | 'generating' | 'failed';
}

export default function ReportsPage() {
  const [toasts, setToasts] = useState<ToastMessage[]>([]);
  const [generatingReport, setGeneratingReport] = useState<string | null>(null);
  const [selectedFormat, setSelectedFormat] = useState<Record<string, string>>({});
  const [startDate, setStartDate] = useState('');
  const [endDate, setEndDate] = useState('');
  const [reportHistory, setReportHistory] = useState<ReportHistory[]>([
    {
      id: '1',
      reportName: 'Daily Reconciliation Summary',
      format: 'PDF',
      generatedAt: new Date().toISOString(),
      status: 'completed'
    },
    {
      id: '2',
      reportName: 'Exception Analysis Report',
      format: 'Excel',
      generatedAt: new Date(Date.now() - 86400000).toISOString(),
      status: 'completed'
    }
  ]);

  const showToast = (message: string, type: ToastType) => {
    const id = Date.now().toString();
    setToasts(prev => [...prev, { id, message, type }]);
  };

  const removeToast = (id: string) => {
    setToasts(prev => prev.filter(toast => toast.id !== id));
  };

  const reports: ReportConfig[] = [
    {
      id: 'daily-summary',
      title: 'Daily Reconciliation Summary',
      description: 'Daily summary of all reconciliation activities, match rates, and key metrics',
      icon: <FileText className="w-5 h-5 text-blue-600" />,
      formats: ['PDF', 'CSV'],
      requiresDateRange: true
    },
    {
      id: 'exception-analysis',
      title: 'Exception Analysis Report',
      description: 'Detailed analysis of exceptions by type, severity, and aging',
      icon: <AlertTriangle className="w-5 h-5 text-orange-600" />,
      formats: ['PDF', 'Excel'],
      requiresDateRange: true
    },
    {
      id: 'match-trends',
      title: 'Match Rate Trends',
      description: 'Historical match rate trends, patterns, and performance analysis',
      icon: <TrendingUp className="w-5 h-5 text-green-600" />,
      formats: ['PDF', 'CSV'],
      requiresDateRange: true
    },
    {
      id: 'audit-trail',
      title: 'Audit Trail Report',
      description: 'Complete audit trail of all system activities and user actions',
      icon: <FileSearch className="w-5 h-5 text-purple-600" />,
      formats: ['PDF', 'CSV'],
      requiresDateRange: true
    },
    {
      id: 'transaction-summary',
      title: 'Transaction Summary',
      description: 'Comprehensive transaction summary with reconciliation status',
      icon: <BarChart3 className="w-5 h-5 text-indigo-600" />,
      formats: ['CSV', 'Excel'],
      requiresDateRange: true
    },
    {
      id: 'user-activity',
      title: 'User Activity Report',
      description: 'User actions, login history, and productivity metrics',
      icon: <Clock className="w-5 h-5 text-cyan-600" />,
      formats: ['PDF', 'CSV'],
      requiresDateRange: true
    }
  ];

  const handleGenerateReport = async (report: ReportConfig) => {
    const format = selectedFormat[report.id] || report.formats[0];

    // Validate date range if required
    if (report.requiresDateRange && (!startDate || !endDate)) {
      showToast('Please select date range', 'warning');
      return;
    }

    if (new Date(startDate) > new Date(endDate)) {
      showToast('Start date must be before end date', 'error');
      return;
    }

    try {
      setGeneratingReport(report.id);

      // Simulate report generation
      await new Promise(resolve => setTimeout(resolve, 2000));

      const fileName = `${report.title.replace(/\s+/g, '_')}_${startDate}_to_${endDate}`;

      if (format === 'CSV') {
        // Generate proper CSV file
        const csvData = [
          ['Report Name', report.title],
          ['Generated', new Date().toLocaleString()],
          ['Period', `${startDate} to ${endDate}`],
          [''],
          ['Metric', 'Value'],
          ['Total Transactions', '1,000'],
          ['Matched Transactions', '850'],
          ['Unmatched Transactions', '150'],
          ['Match Rate', '85%'],
          ['Exceptions', '50'],
          ['Exception Rate', '5%'],
          ['Total Volume', '$2,500,000'],
          ['Processed By', 'ReconIQ System']
        ];

        const csvContent = csvData.map(row => row.join(',')).join('\n');
        const blob = new Blob([csvContent], { type: 'text/csv;charset=utf-8;' });
        const url = URL.createObjectURL(blob);
        const link = document.createElement('a');
        link.href = url;
        link.download = `${fileName}.csv`;
        document.body.appendChild(link);
        link.click();
        document.body.removeChild(link);
        URL.revokeObjectURL(url);
        showToast(`${report.title} downloaded successfully`, 'success');
      }
      else if (format === 'Excel') {
        // Generate Excel-compatible CSV with tab separators
        const excelData = [
          ['Report Name', report.title],
          ['Generated', new Date().toLocaleString()],
          ['Period', `${startDate} to ${endDate}`],
          [''],
          ['Metric', 'Value', 'Percentage', 'Status'],
          ['Total Transactions', '1000', '100%', 'Complete'],
          ['Matched Transactions', '850', '85%', 'Complete'],
          ['Unmatched Transactions', '150', '15%', 'Review Required'],
          ['Exceptions', '50', '5%', 'In Progress'],
          ['Critical Exceptions', '5', '0.5%', 'Urgent'],
          ['Total Volume (USD)', '$2,500,000', '', 'Reconciled'],
          ['Processing Time', '2.5 hours', '', 'Normal']
        ];

        // Use tab delimiter for better Excel compatibility
        const excelContent = excelData.map(row => row.join('\t')).join('\n');
        const blob = new Blob(['\ufeff' + excelContent], {
          type: 'application/vnd.ms-excel;charset=utf-8;'
        });
        const url = URL.createObjectURL(blob);
        const link = document.createElement('a');
        link.href = url;
        link.download = `${fileName}.xls`;
        document.body.appendChild(link);
        link.click();
        document.body.removeChild(link);
        URL.revokeObjectURL(url);
        showToast(`${report.title} downloaded successfully`, 'success');
      }
      else if (format === 'PDF') {
        // Generate HTML-based report that opens in browser
        const htmlContent = `<!DOCTYPE html>
<html><head><meta charset="UTF-8"><title>${report.title}</title>
<style>body{font-family:Arial,sans-serif;margin:40px;color:#333}.header{border-bottom:3px solid #2563eb;padding-bottom:20px;margin-bottom:30px}h1{color:#1e40af;margin:0}.meta{color:#666;font-size:14px;margin-top:10px}table{width:100%;border-collapse:collapse;margin:20px 0}th,td{border:1px solid #ddd;padding:12px;text-align:left}th{background-color:#2563eb;color:white}tr:nth-child(even){background-color:#f9fafb}.summary{background:#eff6ff;padding:20px;border-radius:8px;margin:20px 0}.metric{display:inline-block;margin:10px 20px 10px 0}.metric-label{font-size:12px;color:#666}.metric-value{font-size:24px;font-weight:bold;color:#1e40af}.footer{margin-top:40px;padding-top:20px;border-top:1px solid #ddd;text-align:center;color:#666;font-size:12px}.status-success{color:#059669;font-weight:bold}.status-warning{color:#d97706;font-weight:bold}</style></head><body>
<div class="header"><h1>${report.title}</h1><div class="meta"><strong>Generated:</strong> ${new Date().toLocaleString()}<br><strong>Period:</strong> ${startDate} to ${endDate}<br><strong>Organization:</strong> ReconIQ Platform</div></div>
<div class="summary"><h2>Executive Summary</h2><div class="metric"><div class="metric-label">Total Transactions</div><div class="metric-value">1,000</div></div><div class="metric"><div class="metric-label">Match Rate</div><div class="metric-value">85%</div></div><div class="metric"><div class="metric-label">Total Volume</div><div class="metric-value">$2.5M</div></div><div class="metric"><div class="metric-label">Exceptions</div><div class="metric-value">50</div></div></div>
<h2>Detailed Metrics</h2><table><thead><tr><th>Metric</th><th>Value</th><th>Percentage</th><th>Status</th></tr></thead><tbody>
<tr><td>Total Transactions</td><td>1,000</td><td>100%</td><td class="status-success">Complete</td></tr>
<tr><td>Matched Transactions</td><td>850</td><td>85%</td><td class="status-success">Complete</td></tr>
<tr><td>Unmatched Transactions</td><td>150</td><td>15%</td><td class="status-warning">Review Required</td></tr>
<tr><td>Exceptions Identified</td><td>50</td><td>5%</td><td class="status-warning">In Progress</td></tr>
<tr><td>Critical Exceptions</td><td>5</td><td>0.5%</td><td class="status-warning">Urgent</td></tr>
<tr><td>Resolved Exceptions</td><td>30</td><td>3%</td><td class="status-success">Resolved</td></tr>
<tr><td>Total Volume (USD)</td><td>$2,500,000</td><td>-</td><td class="status-success">Reconciled</td></tr>
<tr><td>Processing Time</td><td>2.5 hours</td><td>-</td><td class="status-success">Normal</td></tr>
</tbody></table>
<h2>Transaction Breakdown by Source</h2><table><thead><tr><th>Source System</th><th>Transactions</th><th>Volume</th><th>Match Rate</th></tr></thead><tbody>
<tr><td>Bank Statement</td><td>520</td><td>$1,300,000</td><td>88%</td></tr>
<tr><td>ERP System</td><td>480</td><td>$1,200,000</td><td>82%</td></tr>
</tbody></table>
<div class="footer"><p>This is a sample report generated by ReconIQ Reconciliation Platform</p><p>For production use, reports will be generated with real data from your reconciliation jobs</p><p><strong>Note:</strong> To save this as PDF, use your browser's Print > Save as PDF function (Ctrl+P)</p></div>
</body></html>`;

        const newWindow = window.open('', '_blank');
        if (newWindow) {
          newWindow.document.write(htmlContent);
          newWindow.document.close();
          showToast('Report opened in new window. Use Print > Save as PDF to save', 'info');
        } else {
          showToast('Please allow popups to view PDF reports', 'warning');
        }
      }

      // Add to history
      const newHistoryItem: ReportHistory = {
        id: Date.now().toString(),
        reportName: report.title,
        format,
        generatedAt: new Date().toISOString(),
        status: 'completed'
      };
      setReportHistory(prev => [newHistoryItem, ...prev]);
    } catch (error) {
      console.error('Error generating report:', error);
      showToast('Failed to generate report', 'error');
    } finally {
      setGeneratingReport(null);
    }
  };

  const handleDownloadHistory = (historyItem: ReportHistory) => {
    try {
      showToast('Downloading report...', 'info');
      
      const fileName = `${historyItem.reportName.replace(/\s+/g, '_')}_${historyItem.generatedAt.split('T')[0]}`;
      
      if (historyItem.format === 'CSV') {
        // Re-generate CSV
        const csvData = [
          ['Report Name', historyItem.reportName],
          ['Generated', new Date(historyItem.generatedAt).toLocaleString()],
          [''],
          ['Metric', 'Value'],
          ['Total Transactions', '1,000'],
          ['Matched Transactions', '850'],
          ['Unmatched Transactions', '150'],
          ['Match Rate', '85%'],
          ['Exceptions', '50'],
          ['Total Volume', '$2,500,000']
        ];
        
        const csvContent = csvData.map(row => row.join(',')).join('\n');
        const blob = new Blob([csvContent], { type: 'text/csv;charset=utf-8;' });
        const url = URL.createObjectURL(blob);
        const link = document.createElement('a');
        link.href = url;
        link.download = `${fileName}.csv`;
        document.body.appendChild(link);
        link.click();
        document.body.removeChild(link);
        URL.revokeObjectURL(url);
        
        showToast('Report downloaded successfully', 'success');
      } 
      else if (historyItem.format === 'Excel') {
        // Re-generate Excel
        const excelData = [
          ['Report Name', historyItem.reportName],
          ['Generated', new Date(historyItem.generatedAt).toLocaleString()],
          [''],
          ['Metric', 'Value', 'Percentage', 'Status'],
          ['Total Transactions', '1000', '100%', 'Complete'],
          ['Matched Transactions', '850', '85%', 'Complete'],
          ['Unmatched Transactions', '150', '15%', 'Review Required'],
          ['Exceptions', '50', '5%', 'In Progress'],
          ['Total Volume (USD)', '$2,500,000', '', 'Reconciled']
        ];
        
        const excelContent = excelData.map(row => row.join('\t')).join('\n');
        const blob = new Blob(['\ufeff' + excelContent], { 
          type: 'application/vnd.ms-excel;charset=utf-8;' 
        });
        const url = URL.createObjectURL(blob);
        const link = document.createElement('a');
        link.href = url;
        link.download = `${fileName}.xls`;
        document.body.appendChild(link);
        link.click();
        document.body.removeChild(link);
        URL.revokeObjectURL(url);
        
        showToast('Report downloaded successfully', 'success');
      }
      else if (historyItem.format === 'PDF') {
        // Open PDF report in new window
        const htmlContent = `<!DOCTYPE html>
<html lang="en"><head><meta charset="UTF-8"><title>${historyItem.reportName}</title>
<style>body{font-family:Arial,sans-serif;margin:40px;color:#333}.header{border-bottom:3px solid #2563eb;padding-bottom:20px;margin-bottom:30px}h1{color:#1e40af;margin:0}.meta{color:#666;font-size:14px;margin-top:10px}table{width:100%;border-collapse:collapse;margin:20px 0}th,td{border:1px solid #ddd;padding:12px;text-align:left}th{background-color:#2563eb;color:white}tr:nth-child(even){background-color:#f9fafb}.summary{background:#eff6ff;padding:20px;border-radius:8px;margin:20px 0}.metric{display:inline-block;margin:10px 20px 10px 0}.metric-label{font-size:12px;color:#666}.metric-value{font-size:24px;font-weight:bold;color:#1e40af}.footer{margin-top:40px;padding-top:20px;border-top:1px solid #ddd;text-align:center;color:#666;font-size:12px}.status-success{color:#059669;font-weight:bold}.status-warning{color:#d97706;font-weight:bold}</style></head><body>
<div class="header"><h1>${historyItem.reportName}</h1><div class="meta"><strong>Generated:</strong> ${new Date(historyItem.generatedAt).toLocaleString()}<br><strong>Organization:</strong> ReconIQ Platform</div></div>
<div class="summary"><h2>Executive Summary</h2><div class="metric"><div class="metric-label">Total Transactions</div><div class="metric-value">1,000</div></div><div class="metric"><div class="metric-label">Match Rate</div><div class="metric-value">85%</div></div><div class="metric"><div class="metric-label">Total Volume</div><div class="metric-value">$2.5M</div></div><div class="metric"><div class="metric-label">Exceptions</div><div class="metric-value">50</div></div></div>
<h2>Detailed Metrics</h2><table><thead><tr><th>Metric</th><th>Value</th><th>Percentage</th><th>Status</th></tr></thead><tbody>
<tr><td>Total Transactions</td><td>1,000</td><td>100%</td><td class="status-success">Complete</td></tr>
<tr><td>Matched Transactions</td><td>850</td><td>85%</td><td class="status-success">Complete</td></tr>
<tr><td>Unmatched Transactions</td><td>150</td><td>15%</td><td class="status-warning">Review Required</td></tr>
<tr><td>Exceptions</td><td>50</td><td>5%</td><td class="status-warning">In Progress</td></tr>
<tr><td>Total Volume (USD)</td><td>$2,500,000</td><td>-</td><td class="status-success">Reconciled</td></tr>
</tbody></table>
<div class="footer"><p>Report from ReconIQ Platform History</p><p><strong>Tip:</strong> Use Print > Save as PDF (Ctrl+P) to save this report</p></div>
</body></html>`;
        
        const newWindow = window.open('', '_blank');
        if (newWindow) {
          newWindow.document.write(htmlContent);
          newWindow.document.close();
          showToast('Report opened. Use Print > Save as PDF to save', 'info');
        } else {
          showToast('Please allow popups to view reports', 'warning');
        }
      }
    } catch (error) {
      console.error('Error downloading report:', error);
      showToast('Failed to download report', 'error');
    }
  };

  return (
    <>
      <ToastContainer toasts={toasts} removeToast={removeToast} />
      <DashboardLayout>
        <div className="p-8">
          {/* Header */}
          <div className="mb-6">
            <h1 className="text-3xl font-bold text-gray-900">Reports</h1>
            <p className="text-gray-600 mt-1">Generate and download reconciliation reports</p>
          </div>

          {/* Date Range Selector */}
          <Card className="mb-6">
            <CardHeader>
              <CardTitle className="flex items-center gap-2">
                <Calendar className="w-5 h-5" />
                Report Date Range
              </CardTitle>
            </CardHeader>
            <CardContent>
              <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                <div>
                  <label className="block text-sm font-semibold text-gray-900 mb-2">
                    Start Date
                  </label>
                  <input
                    type="date"
                    value={startDate}
                    onChange={(e) => setStartDate(e.target.value)}
                    className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent text-gray-900"
                  />
                </div>
                <div>
                  <label className="block text-sm font-semibold text-gray-900 mb-2">
                    End Date
                  </label>
                  <input
                    type="date"
                    value={endDate}
                    onChange={(e) => setEndDate(e.target.value)}
                    className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent text-gray-900"
                  />
                </div>
              </div>
            </CardContent>
          </Card>

          {/* Available Reports */}
          <div className="mb-8">
            <h2 className="text-xl font-bold text-gray-900 mb-4">Available Reports</h2>
            <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
              {reports.map((report) => (
                <Card key={report.id} className="hover:shadow-lg transition-shadow">
                  <CardHeader>
                    <CardTitle className="flex items-center gap-2">
                      {report.icon}
                      <span className="text-base">{report.title}</span>
                    </CardTitle>
                  </CardHeader>
                  <CardContent>
                    <p className="text-sm text-gray-600 mb-4">{report.description}</p>

                    {/* Format Selector */}
                    <div className="mb-4">
                      <label className="block text-xs font-semibold text-gray-700 mb-2">
                        Format:
                      </label>
                      <div className="flex gap-2">
                        {report.formats.map((format) => (
                          <button
                            key={format}
                            onClick={() => setSelectedFormat(prev => ({ ...prev, [report.id]: format }))}
                            className={`px-3 py-1 text-xs rounded-lg border transition-colors ${
                              (selectedFormat[report.id] || report.formats[0]) === format
                                ? 'bg-blue-600 text-white border-blue-600'
                                : 'bg-white text-gray-700 border-gray-300 hover:border-blue-600'
                            }`}
                          >
                            {format}
                          </button>
                        ))}
                      </div>
                    </div>

                    <Button
                      size="sm"
                      className="w-full flex items-center justify-center gap-2"
                      onClick={() => handleGenerateReport(report)}
                      disabled={generatingReport === report.id}
                    >
                      {generatingReport === report.id ? (
                        <>
                          <div className="animate-spin rounded-full h-4 w-4 border-b-2 border-white"></div>
                          Generating...
                        </>
                      ) : (
                        <>
                          <Download className="w-4 h-4" />
                          Generate Report
                        </>
                      )}
                    </Button>
                  </CardContent>
                </Card>
              ))}
            </div>
          </div>

          {/* Report History */}
          <Card>
            <CardHeader>
              <CardTitle className="flex items-center gap-2">
                <Clock className="w-5 h-5" />
                Recent Reports
              </CardTitle>
            </CardHeader>
            <CardContent>
              {reportHistory.length === 0 ? (
                <div className="text-center py-8 text-gray-500">
                  <FileText className="w-12 h-12 mx-auto mb-3 text-gray-300" />
                  <p>No reports generated yet</p>
                </div>
              ) : (
                <div className="space-y-3">
                  {reportHistory.slice(0, 5).map((item) => (
                    <div
                      key={item.id}
                      className="flex items-center justify-between p-4 border border-gray-200 rounded-lg hover:bg-gray-50"
                    >
                      <div className="flex items-center gap-3 flex-1">
                        <CheckCircle className="w-5 h-5 text-green-600" />
                        <div>
                          <h4 className="text-sm font-semibold text-gray-900">{item.reportName}</h4>
                          <p className="text-xs text-gray-500">
                            {formatDate(item.generatedAt)} • {item.format}
                          </p>
                        </div>
                      </div>
                      <div className="flex items-center gap-2">
                        <Badge variant="success">{item.status}</Badge>
                        <Button
                          size="sm"
                          variant="outline"
                          onClick={() => handleDownloadHistory(item)}
                        >
                          <Download className="w-4 h-4" />
                        </Button>
                      </div>
                    </div>
                  ))}
                </div>
              )}
            </CardContent>
          </Card>
        </div>
      </DashboardLayout>
    </>
  );
}

