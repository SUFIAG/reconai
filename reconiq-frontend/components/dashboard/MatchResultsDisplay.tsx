'use client';

import React from 'react';
import { Card, CardHeader, CardTitle, CardContent } from '@/components/ui/Card';
import { Badge } from '@/components/ui/Badge';
import {  CheckCircle, XCircle, TrendingUp, Calendar, DollarSign, FileText } from 'lucide-react';

interface MatchResult {
  id: string;
  sourceTransaction: {
    id: string;
    externalId: string;
    amount: number;
    currency: string;
    transactionDate: string;
    description?: string;
    referenceNumber?: string;
  };
  targetTransaction: {
    id: string;
    externalId: string;
    amount: number;
    currency: string;
    transactionDate: string;
    description?: string;
    referenceNumber?: string;
  };
  matchConfidence: number;
  matchType: string;
  matchReason?: string;
  matchedAt: string;
}

interface MatchResultsDisplayProps {
  results: MatchResult[];
  loading?: boolean;
}

export function MatchResultsDisplay({ results, loading }: MatchResultsDisplayProps) {
  if (loading) {
    return (
      <Card>
        <CardContent className="text-center py-12">
          <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-blue-600 mx-auto mb-4" />
          <p className="text-gray-600">Loading match results...</p>
        </CardContent>
      </Card>
    );
  }

  if (results.length === 0) {
    return (
      <Card>
        <CardContent className="text-center py-12">
          <XCircle className="w-16 h-16 mx-auto mb-3 text-gray-400" />
          <p className="text-lg font-medium text-gray-600">No matches found</p>
          <p className="text-sm text-gray-500 mt-1">
            The matching engine did not find any matching transactions
          </p>
        </CardContent>
      </Card>
    );
  }

  const getConfidenceBadge = (confidence: number) => {
    if (confidence >= 95) {
      return <Badge variant="success">Excellent ({confidence.toFixed(1)}%)</Badge>;
    } else if (confidence >= 85) {
      return <Badge variant="info">High ({confidence.toFixed(1)}%)</Badge>;
    } else if (confidence >= 70) {
      return <Badge variant="warning">Medium ({confidence.toFixed(1)}%)</Badge>;
    } else {
      return <Badge variant="danger">Low ({confidence.toFixed(1)}%)</Badge>;
    }
  };

  const getMatchTypeBadge = (type: string) => {
    switch (type) {
      case 'EXACT_MATCH':
        return <Badge variant="success">Exact Match</Badge>;
      case 'AMOUNT_DATE_MATCH':
        return <Badge variant="info">Amount + Date</Badge>;
      case 'FUZZY_MATCH':
        return <Badge variant="warning">Fuzzy Match</Badge>;
      default:
        return <Badge variant="default">{type}</Badge>;
    }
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

  return (
    <div className="space-y-4">
      <Card>
        <CardHeader>
          <div className="flex items-center justify-between">
            <CardTitle className="flex items-center gap-2">
              <CheckCircle className="w-5 h-5 text-green-600" />
              Match Results ({results.length})
            </CardTitle>
            <div className="flex items-center gap-2 text-sm text-gray-600">
              <TrendingUp className="w-4 h-4" />
              <span>
                Avg Confidence:{' '}
                {(
                  results.reduce((sum, r) => sum + r.matchConfidence, 0) / results.length
                ).toFixed(1)}
                %
              </span>
            </div>
          </div>
        </CardHeader>
        <CardContent>
          <div className="space-y-6">
            {results.map((result) => (
              <div
                key={result.id}
                className="border border-gray-200 rounded-lg p-6 hover:shadow-lg transition-shadow bg-gradient-to-r from-white to-gray-50"
              >
                {/* Match Header */}
                <div className="flex items-center justify-between mb-4 pb-4 border-b border-gray-200">
                  <div className="flex items-center gap-3">
                    <CheckCircle className="w-6 h-6 text-green-600" />
                    <div>
                      <div className="flex items-center gap-2 mb-1">
                        {getConfidenceBadge(result.matchConfidence)}
                        {getMatchTypeBadge(result.matchType)}
                      </div>
                      <p className="text-xs text-gray-500">
                        Matched on {formatDate(result.matchedAt)}
                      </p>
                    </div>
                  </div>
                  {result.matchReason && (
                    <div className="text-right">
                      <p className="text-xs text-gray-500">Match Reason</p>
                      <p className="text-sm font-medium text-gray-700">{result.matchReason}</p>
                    </div>
                  )}
                </div>

                {/* Transaction Comparison */}
                <div className="grid grid-cols-2 gap-8">
                  {/* Source Transaction */}
                  <div className="space-y-3">
                    <div className="flex items-center gap-2 mb-2">
                      <div className="w-2 h-2 bg-blue-600 rounded-full" />
                      <span className="text-sm font-semibold text-gray-700 uppercase">
                        Source Transaction
                      </span>
                    </div>
                    <div className="space-y-2 pl-4">
                      <div className="flex items-center gap-2 text-sm">
                        <FileText className="w-4 h-4 text-gray-400" />
                        <span className="text-gray-600">ID:</span>
                        <span className="font-mono text-gray-900">
                          {result.sourceTransaction.externalId}
                        </span>
                      </div>
                      <div className="flex items-center gap-2 text-sm">
                        <DollarSign className="w-4 h-4 text-gray-400" />
                        <span className="text-gray-600">Amount:</span>
                        <span className="font-semibold text-gray-900">
                          {formatCurrency(
                            result.sourceTransaction.amount,
                            result.sourceTransaction.currency
                          )}
                        </span>
                      </div>
                      <div className="flex items-center gap-2 text-sm">
                        <Calendar className="w-4 h-4 text-gray-400" />
                        <span className="text-gray-600">Date:</span>
                        <span className="text-gray-900">
                          {formatDate(result.sourceTransaction.transactionDate)}
                        </span>
                      </div>
                      {result.sourceTransaction.referenceNumber && (
                        <div className="flex items-start gap-2 text-sm">
                          <FileText className="w-4 h-4 text-gray-400 mt-0.5" />
                          <span className="text-gray-600">Ref:</span>
                          <span className="text-gray-900 break-all">
                            {result.sourceTransaction.referenceNumber}
                          </span>
                        </div>
                      )}
                      {result.sourceTransaction.description && (
                        <div className="text-sm text-gray-600 italic border-t pt-2 mt-2">
                          {result.sourceTransaction.description}
                        </div>
                      )}
                    </div>
                  </div>

                  {/* Target Transaction */}
                  <div className="space-y-3">
                    <div className="flex items-center gap-2 mb-2">
                      <div className="w-2 h-2 bg-green-600 rounded-full" />
                      <span className="text-sm font-semibold text-gray-700 uppercase">
                        Target Transaction
                      </span>
                    </div>
                    <div className="space-y-2 pl-4">
                      <div className="flex items-center gap-2 text-sm">
                        <FileText className="w-4 h-4 text-gray-400" />
                        <span className="text-gray-600">ID:</span>
                        <span className="font-mono text-gray-900">
                          {result.targetTransaction.externalId}
                        </span>
                      </div>
                      <div className="flex items-center gap-2 text-sm">
                        <DollarSign className="w-4 h-4 text-gray-400" />
                        <span className="text-gray-600">Amount:</span>
                        <span className="font-semibold text-gray-900">
                          {formatCurrency(
                            result.targetTransaction.amount,
                            result.targetTransaction.currency
                          )}
                        </span>
                      </div>
                      <div className="flex items-center gap-2 text-sm">
                        <Calendar className="w-4 h-4 text-gray-400" />
                        <span className="text-gray-600">Date:</span>
                        <span className="text-gray-900">
                          {formatDate(result.targetTransaction.transactionDate)}
                        </span>
                      </div>
                      {result.targetTransaction.referenceNumber && (
                        <div className="flex items-start gap-2 text-sm">
                          <FileText className="w-4 h-4 text-gray-400 mt-0.5" />
                          <span className="text-gray-600">Ref:</span>
                          <span className="text-gray-900 break-all">
                            {result.targetTransaction.referenceNumber}
                          </span>
                        </div>
                      )}
                      {result.targetTransaction.description && (
                        <div className="text-sm text-gray-600 italic border-t pt-2 mt-2">
                          {result.targetTransaction.description}
                        </div>
                      )}
                    </div>
                  </div>
                </div>
              </div>
            ))}
          </div>
        </CardContent>
      </Card>
    </div>
  );
}

