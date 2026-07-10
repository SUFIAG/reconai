'use client';

import React, { useState, useEffect, useCallback } from 'react';
import { DashboardLayout } from '@/components/layout/DashboardLayout';
import { Card, CardHeader, CardTitle, CardContent } from '@/components/ui/Card';
import { Badge } from '@/components/ui/Badge';
import { Button } from '@/components/ui/Button';
import { ToastContainer, type ToastType } from '@/components/ui/Toast';
import { Modal } from '@/components/ui/Modal';
import { AlertTriangle, Search, MessageSquare, CheckCircle, X, Download, Edit2, Trash2 } from 'lucide-react';
import { exceptionsApi, type ReconciliationException } from '@/lib/api/exceptions';
import { commentsApi, type Comment } from '@/lib/api/comments';
import { formatCurrency, formatDate } from '@/lib/utils';
import { useExceptionStore } from '@/lib/store/exceptionStore';

interface ToastMessage {
  id: string;
  message: string;
  type: ToastType;
}

export default function ExceptionsPage() {
  const [searchTerm, setSearchTerm] = useState('');
  const [severityFilter, setSeverityFilter] = useState('all');
  const [exceptions, setExceptions] = useState<ReconciliationException[]>([]);
  const [filteredExceptions, setFilteredExceptions] = useState<ReconciliationException[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [selectedIds, setSelectedIds] = useState<Set<string>>(new Set());
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [totalElements, setTotalElements] = useState(0);
  const [commentingId, setCommentingId] = useState<string | null>(null);
  const [comment, setComment] = useState('');
  const [toasts, setToasts] = useState<ToastMessage[]>([]);
  const [resolvingId, setResolvingId] = useState<string | null>(null);
  const [ignoringId, setIgnoringId] = useState<string | null>(null);
  const [showCommentModal, setShowCommentModal] = useState(false);
  const [selectedExceptionId, setSelectedExceptionId] = useState<string | null>(null);
  const [showBulkResolveModal, setShowBulkResolveModal] = useState(false);
  const [bulkResolveNotes, setBulkResolveNotes] = useState('');
  const [comments, setComments] = useState<Record<string, Comment[]>>({});
  const [editingCommentId, setEditingCommentId] = useState<string | null>(null);
  const [editCommentText, setEditCommentText] = useState('');
  const [deletingCommentId, setDeletingCommentId] = useState<string | null>(null);
  const [currentUser, setCurrentUser] = useState<string>('');
  const { fetchExceptionCount } = useExceptionStore();

  const showToast = (message: string, type: ToastType) => {
    const id = Date.now().toString();
    setToasts(prev => [...prev, { id, message, type }]);
  };

  const removeToast = (id: string) => {
    setToasts(prev => prev.filter(toast => toast.id !== id));
  };

  useEffect(() => {
    loadExceptions();
  }, [severityFilter, page]);

  useEffect(() => {
    applySearch();
  }, [searchTerm, exceptions]);

  useEffect(() => {
    // Get current user from token or localStorage
    if (typeof window !== 'undefined') {
      const token = localStorage.getItem('reconiq_auth_token');
      if (token) {
        try {
          const payload = JSON.parse(atob(token.split('.')[1]));
          setCurrentUser(payload.sub || payload.email || '');
        } catch (e) {
          console.error('Failed to parse token:', e);
        }
      }
    }
  }, []);

  useEffect(() => {
    // Load comments for all visible exceptions
    filteredExceptions.forEach(exception => {
      loadCommentsForException(exception.id);
    });
  }, [filteredExceptions]);

  const loadExceptions = async () => {
    try {
      setLoading(true);
      setError('');
      const response = await exceptionsApi.getAllExceptions({
        severity: severityFilter === 'all' ? undefined : severityFilter,
        page,
        size: 20
      });
      setExceptions(response.content || []);
      setFilteredExceptions(response.content || []);
      setTotalPages(response.totalPages || 0);
      setTotalElements(response.totalElements || 0);
    } catch (err: any) {
      console.error('Error loading exceptions:', err);
      setError(err.message || 'Failed to load exceptions');
      setExceptions([]);
      setFilteredExceptions([]);
    } finally {
      setLoading(false);
    }
  };

  const applySearch = useCallback(() => {
    if (!searchTerm.trim()) {
      setFilteredExceptions(exceptions);
      return;
    }

    const term = searchTerm.toLowerCase();
    const filtered = exceptions.filter(exc =>
      exc.externalId?.toLowerCase().includes(term) ||
      exc.description?.toLowerCase().includes(term) ||
      exc.referenceNumber?.toLowerCase().includes(term) ||
      exc.source?.toLowerCase().includes(term)
    );
    setFilteredExceptions(filtered);
  }, [searchTerm, exceptions]);

  const handleResolve = async (id: string) => {
    setResolvingId(id);
    try {
      await exceptionsApi.resolveException(id);
      showToast('✅ Exception resolved successfully', 'success');
      await loadExceptions();
      fetchExceptionCount(); // Refresh the exception count in the sidebar
    } catch (error) {
      console.error('Error resolving exception:', error);
      showToast('❌ Failed to resolve exception', 'error');
    } finally {
      setResolvingId(null);
    }
  };

  const handleIgnore = async (id: string) => {
    setIgnoringId(id);
    try {
      await exceptionsApi.ignoreException(id);
      showToast('✅ Exception ignored successfully', 'success');
      await loadExceptions();
      fetchExceptionCount(); // Refresh the exception count in the sidebar
    } catch (error) {
      console.error('Error ignoring exception:', error);
      showToast('❌ Failed to ignore exception', 'error');
    } finally {
      setIgnoringId(null);
    }
  };

  const loadCommentsForException = async (exceptionId: string) => {
    try {
      const exceptionComments = await commentsApi.getComments(exceptionId);
      setComments(prev => ({ ...prev, [exceptionId]: exceptionComments }));
    } catch (error) {
      console.error('Error loading comments:', error);
    }
  };

  const handleComment = async (id: string) => {
    if (!comment.trim()) {
      showToast('⚠️ Please enter a comment', 'warning');
      return;
    }

    try {
      await commentsApi.addComment(id, comment);
      showToast('✅ Comment added successfully', 'success');
      setComment('');
      setCommentingId(null);
      setShowCommentModal(false);
      setSelectedExceptionId(null);
      await loadCommentsForException(id);
    } catch (error) {
      console.error('Error adding comment:', error);
      showToast('❌ Failed to add comment', 'error');
    }
  };

  const handleEditComment = async (exceptionId: string, commentId: string) => {
    if (!editCommentText.trim()) {
      showToast('⚠️ Comment cannot be empty', 'warning');
      return;
    }

    try {
      await commentsApi.updateComment(exceptionId, commentId, editCommentText);
      showToast('✅ Comment updated successfully', 'success');
      setEditingCommentId(null);
      setEditCommentText('');
      await loadCommentsForException(exceptionId);
    } catch (error) {
      console.error('Error updating comment:', error);
      showToast('❌ Failed to update comment', 'error');
    }
  };

  const handleDeleteComment = async (exceptionId: string, commentId: string) => {
    try {
      await commentsApi.deleteComment(exceptionId, commentId);
      showToast('✅ Comment deleted successfully', 'success');
      setDeletingCommentId(null);
      await loadCommentsForException(exceptionId);
    } catch (error) {
      console.error('Error deleting comment:', error);
      showToast('❌ Failed to delete comment', 'error');
    }
  };

  const handleBulkResolve = async () => {
    if (selectedIds.size === 0) {
      showToast('⚠️ Please select exceptions to resolve', 'warning');
      return;
    }

    try {
      const ids = Array.from(selectedIds);
      const notes = bulkResolveNotes.trim() || 'Bulk resolved';

      const result = await exceptionsApi.bulkResolve(ids, notes);

      if (result && result.failed > 0) {
        showToast(`⚠️ Partially resolved: ${result.success} succeeded, ${result.failed} failed`, 'warning');
      } else {
        showToast(`✅ ${ids.length} exceptions resolved successfully`, 'success');
      }

      setSelectedIds(new Set());
      setBulkResolveNotes('');
      setShowBulkResolveModal(false);
      await loadExceptions();
      fetchExceptionCount(); // Refresh the exception count in the sidebar
    } catch (error: any) {
      console.error('Error bulk resolving:', error);
      const errorMsg = error.response?.data?.message || error.message || 'Failed to bulk resolve exceptions';
      showToast(`❌ ${errorMsg}`, 'error');
    }
  };

  const handleExport = () => {
    try {
      const dataToExport = filteredExceptions.length > 0 ? filteredExceptions : exceptions;

      if (dataToExport.length === 0) {
        showToast('No exceptions to export', 'warning');
        return;
      }

      const headers = ['ID', 'External ID', 'Date', 'Reference', 'Source', 'Amount', 'Currency', 'Status', 'Description'];
      const rows = dataToExport.map(exc => [
        exc.id || '',
        exc.externalId || '',
        exc.transactionDate ? formatDate(exc.transactionDate) : '',
        exc.referenceNumber || '',
        exc.source || '',
        exc.amount ? exc.amount.toString() : '0',
        exc.currency || '',
        exc.status || '',
        exc.description || ''
      ]);

      const csvContent = [
        headers.join(','),
        ...rows.map(row => row.map(cell => `"${cell}"`).join(','))
      ].join('\n');

      const blob = new Blob([csvContent], { type: 'text/csv;charset=utf-8;' });
      const link = document.createElement('a');
      const url = URL.createObjectURL(blob);

      link.setAttribute('href', url);
      link.setAttribute('download', `exceptions_${new Date().toISOString().split('T')[0]}.csv`);
      link.style.visibility = 'hidden';

      document.body.appendChild(link);
      link.click();
      document.body.removeChild(link);

      showToast(`Exported ${dataToExport.length} exceptions successfully`, 'success');
    } catch (error) {
      console.error('Error exporting:', error);
      showToast('Failed to export exceptions', 'error');
    }
  };

  const toggleSelection = (id: string) => {
    const newSelected = new Set(selectedIds);
    if (newSelected.has(id)) {
      newSelected.delete(id);
    } else {
      newSelected.add(id);
    }
    setSelectedIds(newSelected);
  };

  const toggleSelectAll = () => {
    if (selectedIds.size === filteredExceptions.length) {
      setSelectedIds(new Set());
    } else {
      setSelectedIds(new Set(filteredExceptions.map(e => e.id)));
    }
  };

  return (
    <>
      <ToastContainer toasts={toasts} removeToast={removeToast} />
      <DashboardLayout>
        <div className="p-8">
          <div className="mb-6">
            <h1 className="text-3xl font-bold text-gray-900">Exceptions</h1>
            <p className="text-gray-600 mt-1">Review and resolve reconciliation exceptions</p>
          </div>

          <Card>
            <CardHeader>
              <div className="flex items-center justify-between">
                <CardTitle className="flex items-center gap-2">
                  <AlertTriangle className="w-5 h-5 text-orange-600" />
                  Exception Management
                </CardTitle>
                <div className="flex gap-2">
                  <Button variant="outline" size="sm" onClick={() => {
                    if (selectedIds.size === 0) {
                      showToast('⚠️ Please select exceptions to resolve', 'warning');
                    } else {
                      setShowBulkResolveModal(true);
                    }
                  }} disabled={selectedIds.size === 0}>
                    Bulk Resolve ({selectedIds.size})
                  </Button>
                  <Button variant="outline" size="sm" onClick={handleExport}>
                    <Download className="w-4 h-4 mr-1" />
                    Export Data
                  </Button>
                </div>
              </div>
            </CardHeader>
            <CardContent>
              <div className="flex gap-4 mb-6">
                <div className="flex-1 relative">
                  <Search className="absolute left-3 top-1/2 transform -translate-y-1/2 w-4 h-4 text-gray-400" />
                  <input
                    type="text"
                    placeholder="Search exceptions..."
                    value={searchTerm}
                    onChange={(e) => setSearchTerm(e.target.value)}
                    className="w-full pl-10 pr-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                  />
                </div>
                <select
                  value={severityFilter}
                  onChange={(e) => {setSeverityFilter(e.target.value); setPage(0);}}
                  className="px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent bg-white"
                >
                  <option value="all">All Severity</option>
                  <option value="CRITICAL">Critical</option>
                  <option value="HIGH">High</option>
                  <option value="MEDIUM">Medium</option>
                  <option value="LOW">Low</option>
                </select>
              </div>

              {loading ? (
                <div className="text-center py-12">
                  <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-blue-600 mx-auto mb-4"></div>
                  <p className="text-gray-600">Loading exceptions...</p>
                </div>
              ) : error ? (
                <div className="text-center py-12">
                  <p className="text-red-600 mb-4">{error}</p>
                  <Button onClick={loadExceptions}>Retry</Button>
                </div>
              ) : filteredExceptions.length === 0 ? (
                <div className="text-center py-12 text-gray-500">
                  <AlertTriangle className="w-16 h-16 mx-auto mb-3 text-gray-400" />
                  <p className="text-lg font-medium">No exceptions found</p>
                  <p className="text-sm mt-1">
                    {searchTerm ? 'No results match your search' : 'All transactions are reconciled successfully'}
                  </p>
                </div>
              ) : (
                <>
                  <div className="mb-4">
                    <label className="flex items-center gap-2 cursor-pointer">
                      <input
                        type="checkbox"
                        checked={selectedIds.size === filteredExceptions.length && filteredExceptions.length > 0}
                        onChange={toggleSelectAll}
                        className="w-4 h-4"
                      />
                      <span className="text-sm text-gray-600">Select All</span>
                    </label>
                  </div>

                  <div className="space-y-4">
                    {filteredExceptions.map((exception) => (
                      <div key={exception.id} className="border border-gray-200 rounded-lg p-6">
                        <div className="flex items-start justify-between mb-4">
                          <div className="flex items-center gap-3">
                            <input
                              type="checkbox"
                              checked={selectedIds.has(exception.id)}
                              onChange={() => toggleSelection(exception.id)}
                              className="w-5 h-5 mt-1"
                            />
                            <AlertTriangle className="w-6 h-6 text-orange-600" />
                            <div>
                              <div className="flex items-center gap-2 mb-1">
                                <h3 className="text-lg font-semibold text-gray-900">{exception.externalId}</h3>
                                <Badge variant="danger">{exception.status}</Badge>
                              </div>
                              <p className="text-sm text-gray-500">
                                {exception.id} • {formatDate(exception.transactionDate)}
                              </p>
                            </div>
                          </div>
                          <div className="flex gap-2">
                            {commentingId === exception.id ? (
                              <div className="flex gap-2">
                                <input
                                  type="text"
                                  placeholder="Enter comment..."
                                  value={comment}
                                  onChange={(e) => setComment(e.target.value)}
                                  className="px-3 py-1 border border-gray-300 rounded text-sm text-gray-900 focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                                />
                                <Button size="sm" onClick={() => handleComment(exception.id)}>Save</Button>
                                <Button size="sm" variant="outline" onClick={() => {setCommentingId(null); setComment('');}}>Cancel</Button>
                              </div>
                            ) : (
                              <>
                                <Button
                                  size="sm"
                                  variant="outline"
                                  onClick={() => {
                                    setSelectedExceptionId(exception.id);
                                    setShowCommentModal(true);
                                  }}
                                  disabled={resolvingId === exception.id || ignoringId === exception.id}
                                >
                                  <MessageSquare className="w-4 h-4 mr-1.5" />
                                  Comment
                                </Button>
                                <Button
                                  size="sm"
                                  className="bg-green-600 hover:bg-green-700"
                                  onClick={() => handleResolve(exception.id)}
                                  disabled={resolvingId === exception.id || ignoringId === exception.id}
                                >
                                  {resolvingId === exception.id ? (
                                    <>
                                      <div className="animate-spin rounded-full h-4 w-4 border-b-2 border-white mr-1.5"></div>
                                      Resolving...
                                    </>
                                  ) : (
                                    <>
                                      <CheckCircle className="w-4 h-4 mr-1.5" />
                                      Resolve
                                    </>
                                  )}
                                </Button>
                                <Button
                                  size="sm"
                                  variant="outline"
                                  onClick={() => handleIgnore(exception.id)}
                                  disabled={resolvingId === exception.id || ignoringId === exception.id}
                                >
                                  {ignoringId === exception.id ? (
                                    <>
                                      <div className="animate-spin rounded-full h-4 w-4 border-b-2 border-gray-600 mr-1.5"></div>
                                      Ignoring...
                                    </>
                                  ) : (
                                    <>
                                      <X className="w-4 h-4 mr-1.5" />
                                      Ignore
                                    </>
                                  )}
                                </Button>
                              </>
                            )}
                          </div>
                        </div>

                        <p className="text-sm text-gray-700 mb-4">{exception.description || exception.matchReason || 'No description'}</p>

                        <div className="grid grid-cols-4 gap-4 bg-gray-50 p-4 rounded-lg">
                          <div>
                            <p className="text-xs text-gray-500 mb-1">Amount</p>
                            <p className="text-sm font-semibold text-gray-900">
                              {exception.amount ? formatCurrency(exception.amount, exception.currency) : 'N/A'}
                            </p>
                          </div>
                          <div>
                            <p className="text-xs text-gray-500 mb-1">Source</p>
                            <p className="text-sm font-semibold text-gray-900">{exception.source || 'N/A'}</p>
                          </div>
                          <div>
                            <p className="text-xs text-gray-500 mb-1">Reference</p>
                            <p className="text-sm font-semibold text-gray-900">{exception.referenceNumber || 'N/A'}</p>
                          </div>
                          <div>
                            <p className="text-xs text-gray-500 mb-1">Type</p>
                            <p className="text-sm font-semibold text-gray-900">{exception.type || 'Exception'}</p>
                          </div>
                        </div>

                        {/* Comments/Notes Section */}
                        {comments[exception.id] && comments[exception.id].length > 0 && (
                          <div className="mt-4 bg-blue-50 border border-blue-200 rounded-lg p-4">
                            <div className="flex items-start justify-between mb-3">
                              <div className="flex items-center gap-2">
                                <MessageSquare className="w-4 h-4 text-blue-600" />
                                <p className="text-xs font-semibold text-blue-900">Comments & Notes</p>
                              </div>
                              <span className="text-xs text-blue-700">
                                {comments[exception.id].length} comment(s)
                              </span>
                            </div>
                            <div className="space-y-2">
                              {comments[exception.id].map((commentItem) => (
                                <div key={commentItem.id} className="bg-white rounded-lg p-3 shadow-sm">
                                  <div className="flex items-start justify-between mb-2">
                                    <div className="flex-1">
                                      <div className="flex items-center gap-2 mb-1">
                                        <span className="text-xs font-semibold text-blue-900">
                                          {commentItem.commentedBy}
                                        </span>
                                        {commentItem.isEdited && (
                                          <span className="text-xs text-gray-500 italic">(edited)</span>
                                        )}
                                      </div>
                                      <span className="text-xs text-gray-500">
                                        {formatDate(commentItem.createdAt)}
                                      </span>
                                    </div>
                                    {currentUser === commentItem.commentedBy && (
                                      <div className="flex gap-1">
                                        <button
                                          onClick={() => {
                                            setEditingCommentId(commentItem.id);
                                            setEditCommentText(commentItem.text);
                                          }}
                                          className="p-1 hover:bg-blue-100 rounded transition-colors"
                                          title="Edit comment"
                                        >
                                          <Edit2 className="w-3.5 h-3.5 text-blue-600" />
                                        </button>
                                        <button
                                          onClick={() => setDeletingCommentId(commentItem.id)}
                                          className="p-1 hover:bg-red-100 rounded transition-colors"
                                          title="Delete comment"
                                        >
                                          <Trash2 className="w-3.5 h-3.5 text-red-600" />
                                        </button>
                                      </div>
                                    )}
                                  </div>
                                  
                                  {editingCommentId === commentItem.id ? (
                                    <div className="space-y-2">
                                      <textarea
                                        value={editCommentText}
                                        onChange={(e) => setEditCommentText(e.target.value)}
                                        className="w-full px-3 py-2 text-sm border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent text-gray-900"
                                        rows={3}
                                        autoFocus
                                      />
                                      <div className="flex gap-2">
                                        <Button
                                          size="sm"
                                          onClick={() => handleEditComment(exception.id, commentItem.id)}
                                        >
                                          Save
                                        </Button>
                                        <Button
                                          size="sm"
                                          variant="outline"
                                          onClick={() => {
                                            setEditingCommentId(null);
                                            setEditCommentText('');
                                          }}
                                        >
                                          Cancel
                                        </Button>
                                      </div>
                                    </div>
                                  ) : (
                                    <p className="text-sm text-gray-800">{commentItem.text}</p>
                                  )}

                                  {/* Delete Confirmation */}
                                  {deletingCommentId === commentItem.id && (
                                    <div className="mt-2 p-2 bg-red-50 border border-red-200 rounded">
                                      <p className="text-xs text-red-800 mb-2">Delete this comment?</p>
                                      <div className="flex gap-2">
                                        <Button
                                          size="sm"
                                          className="bg-red-600 hover:bg-red-700 text-xs"
                                          onClick={() => handleDeleteComment(exception.id, commentItem.id)}
                                        >
                                          Delete
                                        </Button>
                                        <Button
                                          size="sm"
                                          variant="outline"
                                          className="text-xs"
                                          onClick={() => setDeletingCommentId(null)}
                                        >
                                          Cancel
                                        </Button>
                                      </div>
                                    </div>
                                  )}
                                </div>
                              ))}
                            </div>
                          </div>
                        )}
                      </div>
                    ))}
                  </div>
                </>
              )}

              {!loading && !error && exceptions.length > 0 && (
                <div className="flex items-center justify-between mt-6">
                  <p className="text-sm text-gray-600">
                    {searchTerm ? (
                      <>Showing {filteredExceptions.length} of {totalElements} exceptions (filtered)</>
                    ) : (
                      <>Showing {page * 20 + 1}-{Math.min((page + 1) * 20, totalElements)} of {totalElements} exceptions</>
                    )}
                  </p>
                  <div className="flex gap-2">
                    <Button variant="outline" size="sm" disabled={page === 0 || loading} onClick={() => setPage(p => Math.max(0, p - 1))}>
                      Previous
                    </Button>
                    <span className="px-4 py-2 text-sm text-gray-600">Page {page + 1} of {totalPages || 1}</span>
                    <Button variant="outline" size="sm" disabled={page >= totalPages - 1 || loading} onClick={() => setPage(p => Math.min(totalPages - 1, p + 1))}>
                      Next
                    </Button>
                  </div>
                </div>
              )}
            </CardContent>
          </Card>
        </div>

        {/* Comment Modal */}
        <Modal
          isOpen={showCommentModal}
          onClose={() => {
            setShowCommentModal(false);
            setSelectedExceptionId(null);
            setComment('');
          }}
          title="Add Comment"
          subtitle="Add a new comment or note to this exception"
          icon={<MessageSquare className="w-6 h-6 text-blue-600" />}
          maxWidth="lg"
        >
          <div className="space-y-4">
            {/* Show existing comments */}
            {selectedExceptionId && comments[selectedExceptionId] && comments[selectedExceptionId].length > 0 && (
              <div className="bg-gray-50 rounded-lg p-3 max-h-48 overflow-y-auto">
                <p className="text-xs font-semibold text-gray-700 mb-2">
                  Previous Comments ({comments[selectedExceptionId].length})
                </p>
                <div className="space-y-2">
                  {comments[selectedExceptionId].map((commentItem) => (
                    <div key={commentItem.id} className="bg-white rounded p-2 text-xs">
                      <div className="flex justify-between mb-1">
                        <span className="font-semibold text-gray-800">{commentItem.commentedBy}</span>
                        <span className="text-gray-500">{formatDate(commentItem.createdAt)}</span>
                      </div>
                      <p className="text-gray-700">{commentItem.text}</p>
                    </div>
                  ))}
                </div>
              </div>
            )}

            <div>
              <label className="block text-sm font-semibold text-gray-900 mb-2">
                New Comment *
              </label>
              <textarea
                value={comment}
                onChange={(e) => setComment(e.target.value)}
                placeholder="Enter your comment or notes here..."
                rows={4}
                className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent text-gray-900"
                autoFocus
              />
            </div>

            <div className="flex gap-3">
              <Button
                onClick={() => selectedExceptionId && handleComment(selectedExceptionId)}
                className="flex-1"
                disabled={!comment.trim()}
              >
                💬 Add Comment
              </Button>
              <Button
                variant="outline"
                onClick={() => {
                  setShowCommentModal(false);
                  setSelectedExceptionId(null);
                  setComment('');
                }}
              >
                Cancel
              </Button>
            </div>
          </div>
        </Modal>

        {/* Bulk Resolve Modal */}
        <Modal
          isOpen={showBulkResolveModal}
          onClose={() => {
            setShowBulkResolveModal(false);
            setBulkResolveNotes('');
          }}
          title="Bulk Resolve Exceptions"
          subtitle={`Resolve ${selectedIds.size} selected exception(s)`}
          icon={<CheckCircle className="w-6 h-6 text-green-600" />}
          maxWidth="lg"
        >
          <div className="space-y-4">
            <div className="bg-blue-50 border border-blue-200 rounded-lg p-4">
              <p className="text-sm text-blue-900">
                You are about to resolve <strong>{selectedIds.size}</strong> exception(s).
                This action will mark them as resolved and they will no longer appear in the open exceptions list.
              </p>
            </div>

            <div>
              <label className="block text-sm font-semibold text-gray-900 mb-2">
                Resolution Notes (Optional)
              </label>
              <textarea
                value={bulkResolveNotes}
                onChange={(e) => setBulkResolveNotes(e.target.value)}
                placeholder="Enter resolution notes or reason for bulk resolution..."
                rows={3}
                className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-green-500 focus:border-transparent text-gray-900"
              />
            </div>

            <div className="flex gap-3">
              <Button
                onClick={handleBulkResolve}
                className="flex-1 bg-green-600 hover:bg-green-700"
              >
                <CheckCircle className="w-4 h-4 mr-2" />
                Resolve {selectedIds.size} Exception(s)
              </Button>
              <Button
                variant="outline"
                onClick={() => {
                  setShowBulkResolveModal(false);
                  setBulkResolveNotes('');
                }}
              >
                Cancel
              </Button>
            </div>
          </div>
        </Modal>
      </DashboardLayout>
    </>
  );
}

