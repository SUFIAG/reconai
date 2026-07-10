'use client';
import React, { useState, useEffect, useCallback } from 'react';
import { DashboardLayout } from '@/components/layout/DashboardLayout';
import { Card, CardHeader, CardTitle, CardContent } from '@/components/ui/Card';
import { Badge } from '@/components/ui/Badge';
import { Button } from '@/components/ui/Button';
import { Search, Download, ChevronDown } from 'lucide-react';
import { transactionsApi, type Transaction } from '@/lib/api/transactions';
import { formatCurrency, formatDate } from '@/lib/utils';
export default function TransactionsPage() {
  const [searchTerm, setSearchTerm] = useState('');
 const [statusFilter, setStatusFilter] = useState('all');
  const [transactions, setTransactions] = useState<Transaction[]>([]);
  const [filteredTransactions, setFilteredTransactions] = useState<Transaction[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [totalElements, setTotalElements] = useState(0);
  useEffect(() => {
    loadTransactions();
  }, [statusFilter, page]);
  useEffect(() => {
    applySearch();
  }, [searchTerm, transactions]);
  const loadTransactions = async () => {
    try {
      setLoading(true);
      setError('');
      const response = await transactionsApi.getAllTransactions({
        status: statusFilter === 'all' ? undefined : statusFilter,
        page: page,
        size: 20
      });
      setTransactions(response.content || []);
      setFilteredTransactions(response.content || []);
      setTotalPages(response.totalPages || 0);
      setTotalElements(response.totalElements || 0);
    } catch (err: any) {
      console.error('Error loading transactions:', err);
      setError(err.message || 'Failed to load transactions');
      setTransactions([]);
      setFilteredTransactions([]);
    } finally {
      setLoading(false);
    }
  };
  const applySearch = useCallback(() => {
    if (!searchTerm.trim()) {
      setFilteredTransactions(transactions);
      return;
    }
    const term = searchTerm.toLowerCase();
    const filtered = transactions.filter(txn => 
      txn.externalId?.toLowerCase().includes(term) ||
      txn.referenceNumber?.toLowerCase().includes(term) ||
      txn.description?.toLowerCase().includes(term) ||
      txn.source?.toLowerCase().includes(term) ||
      txn.amount.toString().includes(term)
    );
    setFilteredTransactions(filtered);
  }, [searchTerm, transactions]);
  const handleExport = () => {
    try {
      const dataToExport = filteredTransactions.length > 0 ? filteredTransactions : transactions;
      if (dataToExport.length === 0) {
        alert('No transactions to export');
        return;
      }
      const headers = ['ID','External ID','Date','Reference','Description','Amount','Currency','Source','Status','Type','Match Confidence','Created At'];
      const rows = dataToExport.map(txn => [
        txn.id,
        txn.externalId,
        formatDate(txn.transactionDate),
        txn.referenceNumber || '',
        txn.description || '',
        txn.amount.toString(),
        txn.currency,
        txn.source,
        txn.status,
        txn.type,
        txn.matchConfidenceScore?.toString() || '',
        formatDate(txn.createdAt)
      ]);
      const csvContent = [
        headers.join(','),
        ...rows.map(row => row.map(cell => `"${cell}"`).join(','))
      ].join('\n');
      const blob = new Blob([csvContent], { type: 'text/csv;charset=utf-8;' });
      const link = document.createElement('a');
      const url = URL.createObjectURL(blob);
      link.setAttribute('href', url);
      link.setAttribute('download', `transactions_${new Date().toISOString().split('T')[0]}.csv`);
      link.style.visibility = 'hidden';
      document.body.appendChild(link);
      link.click();
      document.body.removeChild(link);
      console.log(`Exported ${dataToExport.length} transactions to CSV`);
    } catch (error) {
      console.error('Error exporting CSV:', error);
      alert('Failed to export CSV. Please try again.');
    }
  };
  const getStatusBadge = (status: Transaction['status']) => {
    switch (status) {
      case 'MATCHED':
        return <Badge variant="success">Matched</Badge>;
      case 'UNMATCHED':
        return <Badge variant="danger">Unmatched</Badge>;
      case 'PENDING':
        return <Badge variant="warning">Pending</Badge>;
      case 'EXCEPTION':
        return <Badge variant="danger">Exception</Badge>;
      default:
        return <Badge variant="default">{status}</Badge>;
    }
  };
  return (
    <DashboardLayout>
      <div className="p-8">
        <div className="mb-6">
          <h1 className="text-3xl font-bold text-gray-900">Transactions</h1>
          <p className="text-gray-600 mt-1">View and manage all transactions</p>
        </div>
        <Card>
          <CardHeader>
            <div className="flex items-center justify-between">
              <CardTitle>Transaction List</CardTitle>
              <Button variant="outline" size="sm" className="flex items-center gap-2" onClick={handleExport}>
                <Download className="w-4 h-4" />
                Export CSV
              </Button>
            </div>
          </CardHeader>
          <CardContent>
            <div className="flex gap-4 mb-6">
              <div className="flex-1 relative">
                <Search className="absolute left-3 top-1/2 transform -translate-y-1/2 w-4 h-4 text-gray-400" />
                <input
                  type="text"
                  placeholder="Search transactions..."
                  value={searchTerm}
                  onChange={(e) => setSearchTerm(e.target.value)}
                  className="w-full pl-10 pr-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                />
              </div>
              <div className="relative">
                <select
                  value={statusFilter}
                  onChange={(e) => {setStatusFilter(e.target.value); setPage(0);}}
                  className="pl-4 pr-10 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent appearance-none bg-white"
                >
                  <option value="all">All Status</option>
                  <option value="MATCHED">Matched</option>
                  <option value="UNMATCHED">Unmatched</option>
                  <option value="PENDING">Pending</option>
                  <option value="EXCEPTION">Exception</option>
                </select>
                <ChevronDown className="absolute right-3 top-1/2 transform -translate-y-1/2 w-4 h-4 text-gray-400" />
              </div>
            </div>
            <div className="overflow-x-auto">
              {loading ? (
                <div className="text-center py-12">
                  <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-blue-600 mx-auto mb-4"></div>
                  <p className="text-gray-600">Loading transactions...</p>
                </div>
              ) : error ? (
                <div className="text-center py-12">
                  <p className="text-red-600 mb-4">{error}</p>
                  <Button onClick={loadTransactions}>Retry</Button>
                </div>
              ) : filteredTransactions.length === 0 ? (
                <div className="text-center py-12 text-gray-500">
                  <p className="text-lg font-medium">No transactions found</p>
                  <p className="text-sm mt-1">
                    {searchTerm ? 'No results match your search. Try different keywords.' : 'Try adjusting your filters'}
                  </p>
                </div>
              ) : (
                <table className="w-full">
                  <thead>
                    <tr className="border-b border-gray-200">
                      <th className="text-left py-3 px-4 text-sm font-semibold text-gray-700">ID</th>
                      <th className="text-left py-3 px-4 text-sm font-semibold text-gray-700">Date</th>
                      <th className="text-left py-3 px-4 text-sm font-semibold text-gray-700">Reference</th>
                      <th className="text-left py-3 px-4 text-sm font-semibold text-gray-700">Description</th>
                      <th className="text-left py-3 px-4 text-sm font-semibold text-gray-700">Amount</th>
                      <th className="text-left py-3 px-4 text-sm font-semibold text-gray-700">Source</th>
                      <th className="text-left py-3 px-4 text-sm font-semibold text-gray-700">Status</th>
                    </tr>
                  </thead>
                  <tbody>
                    {filteredTransactions.map((txn) => (
                      <tr
                        key={txn.id}
                        className="border-b border-gray-100 hover:bg-gray-50 transition-colors cursor-pointer"
                        onClick={() => {}}
                      >
                        <td className="py-4 px-4">
                          <span className="text-sm font-mono text-gray-900">
                            {txn.externalId.length > 15 ? txn.externalId.substring(0, 15) + '...' : txn.externalId}
                          </span>
                        </td>
                        <td className="py-4 px-4">
                          <span className="text-sm text-gray-900">{formatDate(txn.transactionDate)}</span>
                        </td>
                        <td className="py-4 px-4">
                          <span className="text-sm text-gray-900">{txn.referenceNumber || '-'}</span>
                        </td>
                        <td className="py-4 px-4">
                          <span className="text-sm text-gray-900">{txn.description || '-'}</span>
                        </td>
                        <td className="py-4 px-4">
                          <span className="text-sm font-semibold text-gray-900">
                            {formatCurrency(txn.amount, txn.currency)}
                          </span>
                        </td>
                        <td className="py-4 px-4">
                          <span className="text-sm text-gray-600">{txn.source}</span>
                        </td>
                        <td className="py-4 px-4">{getStatusBadge(txn.status)}</td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              )}
            </div>
            {!loading && !error && transactions.length > 0 && (
              <div className="flex items-center justify-between mt-6">
                <p className="text-sm text-gray-600">
                  {searchTerm ? (
                    <>Showing {filteredTransactions.length} of {totalElements} transactions (filtered)</>
                  ) : (
                    <>Showing {page * 20 + 1}-{Math.min((page + 1) * 20, totalElements)} of {totalElements} transactions</>
                  )}
                </p>
                <div className="flex gap-2">
                  <Button
                    variant="outline"
                    size="sm"
                    disabled={page === 0 || loading}
                    onClick={() => setPage(p => Math.max(0, p - 1))}
                  >
                    Previous
                  </Button>
                  <span className="px-4 py-2 text-sm text-gray-600">
                    Page {page + 1} of {totalPages || 1}
                  </span>
                  <Button
                    variant="outline"
                    size="sm"
                    disabled={page >= totalPages - 1 || loading}
                    onClick={() => setPage(p => Math.min(totalPages - 1, p + 1))}
                  >
                    Next
                  </Button>
                </div>
              </div>
            )}
          </CardContent>
        </Card>
      </div>
    </DashboardLayout>
  );
}
