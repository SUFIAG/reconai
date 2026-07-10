'use client';

import React, { useState, useEffect } from 'react';
import { Card, CardHeader, CardTitle, CardContent } from '@/components/ui/Card';
import { Badge } from '@/components/ui/Badge';
import { Button } from '@/components/ui/Button';
import { transactionsApi, type Transaction } from '@/lib/api/transactions';
import { CheckCircle2, Link2, TrendingUp, Filter } from 'lucide-react';

interface MatchedTransactionsProps {
  jobId?: string;
}

export function MatchedTransactionsViewer({ jobId }: MatchedTransactionsProps) {
  const [transactions, setTransactions] = useState<Transaction[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [confidenceFilter, setConfidenceFilter] = useState<'all' | 'high' | 'medium' | 'low'>('all');

  useEffect(() => {
    loadMatchedTransactions();
  }, []);

  const loadMatchedTransactions = async () => {
    try {
      setLoading(true);
      const response = await transactionsApi.getAllTransactions({
        status: 'MATCHED',
        page: 0,
        size: 100
      });
      setTransactions(response.content || []);
      setError('');
    } catch (err: any) {
      console.error('Error loading matched transactions:', err);
      setError('Failed to load matched transactions');
    } finally {
      setLoading(false);
    }
  };

  const filterByConfidence = (transaction: Transaction) => {
    if (confidenceFilter === 'all') return true;
    const confidence = transaction.matchConfidenceScore || 0;

    switch (confidenceFilter) {
      case 'high':
        return confidence >= 90;
      case 'medium':
        return confidence >= 70 && confidence < 90;
      case 'low':
        return confidence < 70;
      default:
        return true;
    }
  };

  const filteredTransactions = transactions.filter(filterByConfidence);

  const getConfidenceColor = (confidence: number | undefined) => {
    if (!confidence) return 'text-gray-500';
    if (confidence >= 90) return 'text-green-600';
    if (confidence >= 70) return 'text-yellow-600';
    return 'text-red-600';
  };

  const getMatchTypeBadge = (matchType?: string) => {
    if (!matchType) return null;

    const variants: Record<string, 'success' | 'info' | 'warning'> = {
      'EXACT': 'success',
      'FEE_TOLERANCE': 'info',
      'FUZZY': 'warning',
    };

    return (
      <Badge variant={variants[matchType] || 'default'}>
        {matchType.replace('_', ' ')}
      </Badge>
    );
  };

  const formatCurrency = (amount: number, currency: string) => {
    return new Intl.NumberFormat('en-US', {
      style: 'currency',
      currency: currency || 'USD',
    }).format(amount);
  };

  const formatDate = (dateString: string) => {
    return new Date(dateString).toLocaleDateString('en-US', {
      year: 'numeric',
      month: 'short',
      day: 'numeric',
    });
  };

  if (loading) {
    return (
      <Card>
        <CardContent className="text-center py-12">
          <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-blue-600 mx-auto mb-4" />
          <p className="text-gray-600">Loading matched transactions...</p>
        </CardContent>
      </Card>
    );
  }

  if (error) {
    return (
      <Card>
        <CardContent className="text-center py-12">
          <p className="text-red-600 mb-4">{error}</p>
          <Button onClick={loadMatchedTransactions}>Retry</Button>
        </CardContent>
      </Card>
    );
  }

  return (
    <Card>
      <CardHeader>
        <div className="flex items-center justify-between">
          <CardTitle className="flex items-center gap-2">
            <CheckCircle2 className="w-5 h-5 text-green-600" />
            Matched Transactions ({filteredTransactions.length})
          </CardTitle>
          <div className="flex items-center gap-3">
            <Filter className="w-4 h-4 text-gray-500" />
            <select
              value={confidenceFilter}
              onChange={(e) => setConfidenceFilter(e.target.value as any)}
              className="px-3 py-1.5 text-sm border border-gray-300 rounded-lg bg-white focus:ring-2 focus:ring-blue-500"
            >
              <option value="all">All Confidence</option>
              <option value="high">High (≥90%)</option>
              <option value="medium">Medium (70-89%)</option>
              <option value="low">Low (&lt;70%)</option>
            </select>
          </div>
        </div>
      </CardHeader>
      <CardContent>
        {filteredTransactions.length === 0 ? (
          <div className="text-center py-12 text-gray-500">
            <CheckCircle2 className="w-16 h-16 mx-auto mb-3 text-gray-400" />
            <p className="text-lg font-medium">No matched transactions found</p>
            <p className="text-sm mt-1">Adjust filters or run a matching job</p>
          </div>
        ) : (
          <div className="overflow-x-auto">
            <table className="w-full">
              <thead>
                <tr className="border-b border-gray-200 bg-gray-50">
                  <th className="px-4 py-3 text-left text-xs font-semibold text-gray-600 uppercase">
                    Transaction ID
                  </th>
                  <th className="px-4 py-3 text-left text-xs font-semibold text-gray-600 uppercase">
                    Amount
                  </th>
                  <th className="px-4 py-3 text-left text-xs font-semibold text-gray-600 uppercase">
                    Date
                  </th>
                  <th className="px-4 py-3 text-left text-xs font-semibold text-gray-600 uppercase">
                    Source
                  </th>
                  <th className="px-4 py-3 text-left text-xs font-semibold text-gray-600 uppercase">
                    Match Type
                  </th>
                  <th className="px-4 py-3 text-left text-xs font-semibold text-gray-600 uppercase">
                    Confidence
                  </th>
                  <th className="px-4 py-3 text-left text-xs font-semibold text-gray-600 uppercase">
                    Matched With
                  </th>
                </tr>
              </thead>
              <tbody className="divide-y divide-gray-200">
                {filteredTransactions.map((transaction) => (
                  <tr key={transaction.id} className="hover:bg-gray-50 transition-colors">
                    <td className="px-4 py-3">
                      <div className="flex items-center gap-2">
                        <Link2 className="w-4 h-4 text-green-600" />
                        <span className="font-mono text-sm text-gray-900">
                          {transaction.externalId}
                        </span>
                      </div>
                    </td>
                    <td className="px-4 py-3">
                      <span className="font-semibold text-gray-900">
                        {formatCurrency(transaction.amount, transaction.currency)}
                      </span>
                    </td>
                    <td className="px-4 py-3">
                      <span className="text-sm text-gray-600">
                        {formatDate(transaction.transactionDate)}
                      </span>
                    </td>
                    <td className="px-4 py-3">
                      <Badge variant="default">{transaction.source}</Badge>
                    </td>
                    <td className="px-4 py-3">
                      {getMatchTypeBadge(transaction.matchType)}
                    </td>
                    <td className="px-4 py-3">
                      <div className="flex items-center gap-2">
                        <TrendingUp className={`w-4 h-4 ${getConfidenceColor(transaction.matchConfidenceScore)}`} />
                        <span className={`font-semibold ${getConfidenceColor(transaction.matchConfidenceScore)}`}>
                          {transaction.matchConfidenceScore?.toFixed(1)}%
                        </span>
                      </div>
                    </td>
                    <td className="px-4 py-3">
                      {transaction.matchedTransactionId && (
                        <span className="font-mono text-xs text-gray-600">
                          {transaction.matchedTransactionId.substring(0, 8)}...
                        </span>
                      )}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </CardContent>
    </Card>
  );
}

