/**
 * File Upload API
 * Endpoints: /api/v1/files/*
 */

import apiClient from './client';

export interface FileUploadResult {
  jobId: string;
  fileName: string;
  totalRows: number;
  validRows: number;
  invalidRows: number;
  uploadedBy: string;
  status: string;
  message: string;
}

export interface ValidationResult {
  valid: boolean;
  fileName: string;
  totalRows: number;
  validRows: number;
  invalidRows: number;
  errors: string[];
  warnings: string[];
}

export const uploadApi = {
  /**
   * Upload CSV file
   * POST /api/v1/files/upload
   */
  uploadFile: async (
    file: File,
    uploadedBy: string,
    idempotencyKey?: string
  ): Promise<FileUploadResult> => {
    const formData = new FormData();
    formData.append('file', file);
    formData.append('uploadedBy', uploadedBy);

    const headers: Record<string, string> = {
      'Content-Type': 'multipart/form-data',
    };
    if (idempotencyKey) {
      headers['X-Idempotency-Key'] = idempotencyKey;
    }

    const response = await apiClient.post<FileUploadResult>(
      '/v1/files/upload',
      formData,
      { headers }
    );
    return response.data;
  },

  /**
   * Validate CSV file
   * POST /api/v1/files/validate
   */
  validateFile: async (file: File): Promise<ValidationResult> => {
    const formData = new FormData();
    formData.append('file', file);

    const response = await apiClient.post<ValidationResult>(
      '/v1/files/validate',
      formData,
      {
        headers: {
          'Content-Type': 'multipart/form-data',
        },
      }
    );
    return response.data;
  },
};

