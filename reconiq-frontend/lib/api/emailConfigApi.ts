// Email Configuration API client

const API_BASE_URL = 'http://localhost:8080/api/v1';

export interface EmailConfiguration {
  id?: string;
  organizationId?: string;
  smtpHost: string;
  smtpPort: number;
  smtpUsername: string;
  smtpPassword?: string;
  senderEmail: string;
  senderName: string;
  useTls: boolean;
  useSsl: boolean;
  isActive?: boolean;
}

export interface EmailConfigTestResult {
  success: boolean;
  message: string;
}

export const emailConfigApi = {
  // Save or update email configuration
  async saveConfiguration(token: string, config: EmailConfiguration): Promise<EmailConfiguration> {
    const response = await fetch(`${API_BASE_URL}/email-config`, {
      method: 'POST',
      headers: {
        'Authorization': `Bearer ${token}`,
        'Content-Type': 'application/json',
      },
      body: JSON.stringify(config),
    });

    if (!response.ok) {
      throw new Error('Failed to save email configuration');
    }

    return response.json();
  },

  // Get email configuration
  async getConfiguration(token: string): Promise<EmailConfiguration> {
    const response = await fetch(`${API_BASE_URL}/email-config`, {
      method: 'GET',
      headers: {
        'Authorization': `Bearer ${token}`,
        'Content-Type': 'application/json',
      },
    });

    if (!response.ok) {
      if (response.status === 404) {
        // Return empty config if not found
        return {
          smtpHost: '',
          smtpPort: 587,
          smtpUsername: '',
          senderEmail: '',
          senderName: 'ReconIQ',
          useTls: true,
          useSsl: false,
        };
      }
      throw new Error('Failed to get email configuration');
    }

    return response.json();
  },

  // Test email configuration
  async testConfiguration(token: string): Promise<EmailConfigTestResult> {
    const response = await fetch(`${API_BASE_URL}/email-config/test`, {
      method: 'POST',
      headers: {
        'Authorization': `Bearer ${token}`,
        'Content-Type': 'application/json',
      },
    });

    if (!response.ok) {
      throw new Error('Failed to test email configuration');
    }

    return response.json();
  },

  // Delete email configuration
  async deleteConfiguration(token: string): Promise<{ message: string }> {
    const response = await fetch(`${API_BASE_URL}/email-config`, {
      method: 'DELETE',
      headers: {
        'Authorization': `Bearer ${token}`,
        'Content-Type': 'application/json',
      },
    });

    if (!response.ok) {
      throw new Error('Failed to delete email configuration');
    }

    return response.json();
  },
};

