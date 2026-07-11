// Two-Factor Authentication API client

const API_BASE_URL = 'http://localhost:8080/api/v1';

export interface TwoFactorSetup {
  userId: string;
  secret: string;
  qrCodeUrl: string;
  backupCodes: string[];
}

export interface TwoFactorEnableRequest {
  secret: string;
  code: string;
}

export interface TwoFactorVerifyRequest {
  code: string;
}

export const twoFactorApi = {
  // Generate 2FA setup (QR code, secret, backup codes)
  async setup(token: string): Promise<TwoFactorSetup> {
    const response = await fetch(`${API_BASE_URL}/auth/2fa/setup`, {
      method: 'POST',
      headers: {
        'Authorization': `Bearer ${token}`,
        'Content-Type': 'application/json',
      },
    });

    if (!response.ok) {
      throw new Error('Failed to generate 2FA setup');
    }

    return response.json();
  },

  // Enable 2FA with verification code
  async enable(token: string, request: TwoFactorEnableRequest): Promise<{ message: string }> {
    const response = await fetch(`${API_BASE_URL}/auth/2fa/enable`, {
      method: 'POST',
      headers: {
        'Authorization': `Bearer ${token}`,
        'Content-Type': 'application/json',
      },
      body: JSON.stringify(request),
    });

    if (!response.ok) {
      throw new Error('Failed to enable 2FA');
    }

    return response.json();
  },

  // Disable 2FA
  async disable(token: string): Promise<{ message: string }> {
    const response = await fetch(`${API_BASE_URL}/auth/2fa/disable`, {
      method: 'POST',
      headers: {
        'Authorization': `Bearer ${token}`,
        'Content-Type': 'application/json',
      },
    });

    if (!response.ok) {
      throw new Error('Failed to disable 2FA');
    }

    return response.json();
  },

  // Verify 2FA code
  async verify(token: string, request: TwoFactorVerifyRequest): Promise<{ valid: boolean }> {
    const response = await fetch(`${API_BASE_URL}/auth/2fa/verify`, {
      method: 'POST',
      headers: {
        'Authorization': `Bearer ${token}`,
        'Content-Type': 'application/json',
      },
      body: JSON.stringify(request),
    });

    if (!response.ok) {
      throw new Error('Failed to verify 2FA code');
    }

    return response.json();
  },
};

