export interface NotificationResponse {
  id: string;
  incidentId: string;
  incidentTitle: string;
  channel: string;
  status: 'SENT' | 'FAILED';
  errorMessage: string | null;
  sentAt: string;
}
