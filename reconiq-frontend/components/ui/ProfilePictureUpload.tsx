'use client';

import React, { useState, useRef } from 'react';
import { Camera, Upload, X } from 'lucide-react';
import { useAuthStore } from '@/lib/store/authStore';

export function ProfilePictureUpload() {
  const { user, updateProfilePicture } = useAuthStore();
  const [uploading, setUploading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const fileInputRef = useRef<HTMLInputElement>(null);

  const handleFileSelect = async (event: React.ChangeEvent<HTMLInputElement>) => {
    const file = event.target.files?.[0];
    if (!file) return;

    // Validate file type
    if (!file.type.startsWith('image/')) {
      setError('Please select an image file');
      return;
    }

    // Validate file size (max 5MB)
    if (file.size > 5 * 1024 * 1024) {
      setError('File size must not exceed 5MB');
      return;
    }

    setError(null);
    setUploading(true);

    try {
      // Upload to backend
      const formData = new FormData();
      formData.append('file', file);

      const token = localStorage.getItem('reconiq_auth_token');
      const uploadResponse = await fetch('http://localhost:8080/api/v1/files/profile-picture', {
        method: 'POST',
        headers: {
          Authorization: `Bearer ${token}`,
        },
        body: formData,
      });

      if (!uploadResponse.ok) {
        const errorData = await uploadResponse.json();
        throw new Error(errorData.error || 'Upload failed');
      }

      const { url } = await uploadResponse.json();

      // Convert relative URL to absolute backend URL
      const fullImageUrl = `http://localhost:8080${url}`;

      // Update user profile with new picture URL
      const updateResponse = await fetch(`http://localhost:8080/api/users/${user?.id}/profile-picture`, {
        method: 'PUT',
        headers: {
          'Content-Type': 'application/json',
          Authorization: `Bearer ${token}`,
        },
        body: JSON.stringify({ profilePictureUrl: fullImageUrl }),
      });

      if (!updateResponse.ok) {
        throw new Error('Failed to update profile');
      }

      const updatedUser = await updateResponse.json();

      // Update local state
      updateProfilePicture(updatedUser.profilePictureUrl);

    } catch (err) {
      console.error('Upload error:', err);
      setError(err instanceof Error ? err.message : 'Failed to upload image');
    } finally {
      setUploading(false);
    }
  };

  const handleRemovePicture = async () => {
    if (!user?.profilePictureUrl) return;

    setUploading(true);
    setError(null);

    try {
      const token = localStorage.getItem('reconiq_auth_token');

      // Update user profile to remove picture
      const response = await fetch(`http://localhost:8080/api/users/${user.id}/profile-picture`, {
        method: 'PUT',
        headers: {
          'Content-Type': 'application/json',
          Authorization: `Bearer ${token}`,
        },
        body: JSON.stringify({ profilePictureUrl: null }),
      });

      if (!response.ok) {
        throw new Error('Failed to remove profile picture');
      }

      // Update local state
      updateProfilePicture('');

    } catch (err) {
      console.error('Remove picture error:', err);
      setError(err instanceof Error ? err.message : 'Failed to remove picture');
    } finally {
      setUploading(false);
    }
  };

  return (
    <div className="space-y-4">
      <div className="flex items-center gap-6">
        {/* Profile Picture Display */}
        <div className="relative">
          {user?.profilePictureUrl ? (
            <img
              src={user.profilePictureUrl}
              alt="Profile"
              className="w-24 h-24 rounded-full object-cover border-4 border-gray-200 dark:border-gray-700"
            />
          ) : (
            <div className="w-24 h-24 rounded-full bg-gradient-to-br from-blue-500 to-purple-600 flex items-center justify-center text-3xl font-bold text-white border-4 border-gray-200 dark:border-gray-700">
              {user?.firstName?.[0]}{user?.lastName?.[0]}
            </div>
          )}
          <button
            onClick={() => fileInputRef.current?.click()}
            disabled={uploading}
            className="absolute bottom-0 right-0 p-2 bg-blue-600 hover:bg-blue-700 disabled:bg-gray-400 text-white rounded-full shadow-lg transition-colors"
            title="Change picture"
          >
            <Camera className="w-4 h-4" />
          </button>
        </div>

        {/* Upload Controls */}
        <div className="flex-1">
          <h3 className="text-lg font-semibold text-gray-900 dark:text-gray-100 mb-2">
            Profile Picture
          </h3>
          <p className="text-sm text-gray-600 dark:text-gray-400 mb-4">
            Upload a profile picture (max 5MB, JPG, PNG, or GIF)
          </p>
          <div className="flex gap-3">
            <button
              onClick={() => fileInputRef.current?.click()}
              disabled={uploading}
              className="flex items-center gap-2 px-4 py-2 bg-blue-600 hover:bg-blue-700 disabled:bg-gray-400 text-white rounded-lg transition-colors"
            >
              {uploading ? (
                <>
                  <div className="w-4 h-4 border-2 border-white border-t-transparent rounded-full animate-spin" />
                  Uploading...
                </>
              ) : (
                <>
                  <Upload className="w-4 h-4" />
                  Upload New
                </>
              )}
            </button>
            {user?.profilePictureUrl && (
              <button
                onClick={handleRemovePicture}
                disabled={uploading}
                className="flex items-center gap-2 px-4 py-2 bg-red-600 hover:bg-red-700 disabled:bg-gray-400 text-white rounded-lg transition-colors"
              >
                <X className="w-4 h-4" />
                Remove
              </button>
            )}
          </div>
        </div>
      </div>

      {/* Hidden File Input */}
      <input
        ref={fileInputRef}
        type="file"
        accept="image/*"
        onChange={handleFileSelect}
        className="hidden"
      />

      {/* Error Message */}
      {error && (
        <div className="p-4 bg-red-50 dark:bg-red-900/20 border border-red-200 dark:border-red-800 rounded-lg">
          <p className="text-sm text-red-600 dark:text-red-400">{error}</p>
        </div>
      )}
    </div>
  );
}

