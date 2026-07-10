import apiClient from './client';

export interface Comment {
  id: string;
  exceptionId: string;
  text: string;
  commentedBy: string;
  createdAt: string;
  updatedAt?: string;
  isEdited: boolean;
}

export const commentsApi = {
  /** Get all comments for an exception */
  getComments: async (exceptionId: string): Promise<Comment[]> => {
    const response = await apiClient.get<Comment[]>(`/v1/exceptions/${exceptionId}/comments`);
    return response.data;
  },

  /** Add a new comment */
  addComment: async (exceptionId: string, text: string): Promise<Comment> => {
    const response = await apiClient.post<Comment>(`/v1/exceptions/${exceptionId}/comments`, { text });
    return response.data;
  },

  /** Update an existing comment */
  updateComment: async (exceptionId: string, commentId: string, text: string): Promise<Comment> => {
    const response = await apiClient.put<Comment>(`/v1/exceptions/${exceptionId}/comments/${commentId}`, { text });
    return response.data;
  },

  /** Delete a comment */
  deleteComment: async (exceptionId: string, commentId: string): Promise<void> => {
    await apiClient.delete(`/v1/exceptions/${exceptionId}/comments/${commentId}`);
  },
};

