'use client';

import React, { useState, useEffect } from 'react';
import { useRouter } from 'next/navigation';
import { DashboardLayout } from '@/components/layout/DashboardLayout';
import { Card, CardHeader, CardTitle, CardContent } from '@/components/ui/Card';
import { Button } from '@/components/ui/Button';
import { Badge } from '@/components/ui/Badge';
import { PlayCircle, FileText, Calendar, AlertCircle } from 'lucide-react';
import { jobsApi } from '@/lib/api/jobs';

interface UploadedFile {
  id: string;
  fileName: string;
  uploadedAt: string;
  recordCount: number;
  source: string;
}

export default function NewJobPage() {
  const router = useRouter();
  const [loading, setLoading] = useState(false);
  const [filesLoading, setFilesLoading] = useState(true);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');
  const [availableFiles, setAvailableFiles] = useState<UploadedFile[]>([]);
  const [selectedFiles, setSelectedFiles] = useState<string[]>([]);
  const [jobName, setJobName] = useState('');
  const [description, setDescription] = useState('');

  useEffect(() => {
    loadAvailableFiles();
  }, []);

  const loadAvailableFiles = async () => {
    try {
      setFilesLoading(true);
      // In a real implementation, we'd fetch uploaded files that haven't been processed
      // For now, we'll show mock data
      setAvailableFiles([
        {
          id: '1',
          fileName: 'bank_statement_july_2026.csv',
          uploadedAt: new Date().toISOString(),
          recordCount: 1520,
          source: 'Bank Statement',
        },
        {
          id: '2',
          fileName: 'erp_transactions_july_2026.csv',
          uploadedAt: new Date().toISOString(),
          recordCount: 1485,
          source: 'ERP System',
        },
      ]);
    } catch (err) {
      console.error('Error loading files:', err);
      setError('Failed to load available files');
    } finally {
      setFilesLoading(false);
    }
  };

  const handleFileToggle = (fileId: string) => {
    setSelectedFiles((prev) =>
      prev.includes(fileId) ? prev.filter((id) => id !== fileId) : [...prev, fileId]
    );
  };

  const handleCreateJob = async () => {
    if (!jobName.trim()) {
      setError('Please enter a job name');
      return;
    }

    if (selectedFiles.length === 0) {
      setError('Please select at least one file');
      return;
    }

    try {
      setLoading(true);
      setError('');
      setSuccess('');

      // Create the job
      const job = await jobsApi.createJob({
        name: jobName,
        description: description || undefined,
        fileIds: selectedFiles,
        autoStart: true,
      });

      setSuccess('Job created successfully!');

      // Navigate to the job details page after a brief delay
      setTimeout(() => {
        router.push(`/jobs/${job.id}`);
      }, 1000);
    } catch (err: any) {
      console.error('Error creating job:', err);
      setError(err.message || 'Failed to create job');
    } finally {
      setLoading(false);
    }
  };

  return (
    <DashboardLayout>
      <div className="p-8">
        <div className="mb-6">
          <h1 className="text-3xl font-bold text-gray-900">Create New Reconciliation Job</h1>
          <p className="text-gray-600 mt-1">Set up and start a new reconciliation job</p>
        </div>

        {error && (
          <div className="mb-6 bg-red-50 border border-red-200 rounded-lg p-4 flex items-start gap-3">
            <AlertCircle className="w-5 h-5 text-red-600 flex-shrink-0 mt-0.5" />
            <div>
              <h3 className="text-sm font-semibold text-red-900">Error</h3>
              <p className="text-sm text-red-700">{error}</p>
            </div>
          </div>
        )}

        {success && (
          <div className="mb-6 bg-green-50 border border-green-200 rounded-lg p-4 flex items-start gap-3">
            <PlayCircle className="w-5 h-5 text-green-600 flex-shrink-0 mt-0.5" />
            <div>
              <h3 className="text-sm font-semibold text-green-900">Success</h3>
              <p className="text-sm text-green-700">{success}</p>
            </div>
          </div>
        )}

        <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
          {/* Job Configuration */}
          <div className="lg:col-span-2">
            <Card>
              <CardHeader>
                <CardTitle>Job Configuration</CardTitle>
              </CardHeader>
              <CardContent>
                <div className="space-y-6">
                  <div>
                    <label className="block text-sm font-semibold text-gray-900 mb-2">
                      Job Name *
                    </label>
                    <input
                      type="text"
                      value={jobName}
                      onChange={(e) => setJobName(e.target.value)}
                      placeholder="e.g., July 2026 Reconciliation"
                      className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                    />
                  </div>

                  <div>
                    <label className="block text-sm font-semibold text-gray-900 mb-2">
                      Description (Optional)
                    </label>
                    <textarea
                      value={description}
                      onChange={(e) => setDescription(e.target.value)}
                      placeholder="Enter job description..."
                      rows={3}
                      className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                    />
                  </div>

                  <div>
                    <label className="block text-sm font-semibold text-gray-900 mb-3">
                      Select Files to Reconcile *
                    </label>

                    {filesLoading ? (
                      <div className="text-center py-8">
                        <div className="animate-spin rounded-full h-8 w-8 border-b-2 border-blue-600 mx-auto mb-3"></div>
                        <p className="text-sm text-gray-600">Loading available files...</p>
                      </div>
                    ) : availableFiles.length === 0 ? (
                      <div className="text-center py-8 bg-gray-50 rounded-lg">
                        <FileText className="w-12 h-12 text-gray-400 mx-auto mb-3" />
                        <p className="text-sm text-gray-600 mb-3">No files available</p>
                        <Button
                          variant="outline"
                          size="sm"
                          onClick={() => router.push('/upload')}
                        >
                          Upload Files
                        </Button>
                      </div>
                    ) : (
                      <div className="space-y-3">
                        {availableFiles.map((file) => (
                          <div
                            key={file.id}
                            onClick={() => handleFileToggle(file.id)}
                            className={`border-2 rounded-lg p-4 cursor-pointer transition-all ${
                              selectedFiles.includes(file.id)
                                ? 'border-blue-600 bg-blue-50'
                                : 'border-gray-200 hover:border-gray-300'
                            }`}
                          >
                            <div className="flex items-start justify-between">
                              <div className="flex items-start gap-3 flex-1">
                                <input
                                  type="checkbox"
                                  checked={selectedFiles.includes(file.id)}
                                  onChange={() => handleFileToggle(file.id)}
                                  className="w-5 h-5 mt-1"
                                />
                                <div>
                                  <h4 className="text-sm font-semibold text-gray-900">
                                    {file.fileName}
                                  </h4>
                                  <div className="flex items-center gap-3 mt-1">
                                    <Badge variant="default">{file.source}</Badge>
                                    <span className="text-xs text-gray-500">
                                      {file.recordCount.toLocaleString()} records
                                    </span>
                                    <span className="text-xs text-gray-500">
                                      {new Date(file.uploadedAt).toLocaleDateString()}
                                    </span>
                                  </div>
                                </div>
                              </div>
                            </div>
                          </div>
                        ))}
                      </div>
                    )}
                  </div>

                  <div className="flex gap-3 pt-4">
                    <Button
                      onClick={handleCreateJob}
                      disabled={loading || selectedFiles.length === 0 || !jobName.trim()}
                      className="flex-1 flex items-center justify-center gap-2"
                    >
                      {loading ? (
                        <>
                          <div className="animate-spin rounded-full h-4 w-4 border-b-2 border-white"></div>
                          Creating Job...
                        </>
                      ) : (
                        <>
                          <PlayCircle className="w-4 h-4" />
                          Create & Start Job
                        </>
                      )}
                    </Button>
                    <Button variant="outline" onClick={() => router.push('/jobs')}>
                      Cancel
                    </Button>
                  </div>
                </div>
              </CardContent>
            </Card>
          </div>

          {/* Information Panel */}
          <div>
            <Card>
              <CardHeader>
                <CardTitle>Information</CardTitle>
              </CardHeader>
              <CardContent>
                <div className="space-y-4">
                  <div className="flex items-start gap-3">
                    <PlayCircle className="w-5 h-5 text-blue-600 flex-shrink-0 mt-0.5" />
                    <div>
                      <h4 className="text-sm font-semibold text-gray-900">Auto-Start</h4>
                      <p className="text-xs text-gray-600 mt-1">
                        Job will start automatically after creation
                      </p>
                    </div>
                  </div>

                  <div className="flex items-start gap-3">
                    <FileText className="w-5 h-5 text-green-600 flex-shrink-0 mt-0.5" />
                    <div>
                      <h4 className="text-sm font-semibold text-gray-900">File Matching</h4>
                      <p className="text-xs text-gray-600 mt-1">
                        System will automatically match transactions across selected files
                      </p>
                    </div>
                  </div>

                  <div className="flex items-start gap-3">
                    <Calendar className="w-5 h-5 text-purple-600 flex-shrink-0 mt-0.5" />
                    <div>
                      <h4 className="text-sm font-semibold text-gray-900">Processing Time</h4>
                      <p className="text-xs text-gray-600 mt-1">
                        Typical jobs complete in 2-5 minutes
                      </p>
                    </div>
                  </div>

                  <div className="flex items-start gap-3">
                    <AlertCircle className="w-5 h-5 text-orange-600 flex-shrink-0 mt-0.5" />
                    <div>
                      <h4 className="text-sm font-semibold text-gray-900">Exception Handling</h4>
                      <p className="text-xs text-gray-600 mt-1">
                        Unmatched items will be flagged as exceptions for review
                      </p>
                    </div>
                  </div>
                </div>
              </CardContent>
            </Card>
          </div>
        </div>
      </div>
    </DashboardLayout>
  );
}

