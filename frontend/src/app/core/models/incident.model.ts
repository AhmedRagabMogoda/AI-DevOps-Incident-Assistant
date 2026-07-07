export type Severity = 'LOW' | 'MEDIUM' | 'HIGH' | 'CRITICAL';
export type IncidentStatus = 'OPEN' | 'ACKNOWLEDGED' | 'IN_PROGRESS' | 'RESOLVED';
export type AiStatus = 'PENDING' | 'COMPLETED' | 'FAILED';
export type IncidentEventType = 'CREATED' | 'ACKNOWLEDGED' | 'STATUS_CHANGED' | 'RESOLVED' | 'NOTE';

export interface AiAnalysisResponse {
  rootCause: string | null;
  summary: string | null;
  suggestedSolution: string | null;
  confidenceScore: number | null;
  classification: string | null;
  aiStatus: AiStatus;
  analyzedAt: string | null;
}

export interface IncidentResponse {
  id: string;
  serviceId: string;
  serviceName: string;
  title: string;
  severity: Severity;
  status: IncidentStatus;
  rawLogExcerpt: string | null;
  errorType: string | null;
  occurrenceCount: number;
  acknowledgedByName: string | null;
  resolvedByName: string | null;
  detectedAt: string;
  acknowledgedAt: string | null;
  resolvedAt: string | null;
  createdAt: string;
  aiAnalysis: AiAnalysisResponse | null;
}

export interface IncidentEventResponse {
  id: string;
  eventType: IncidentEventType;
  description: string | null;
  actorName: string | null;
  createdAt: string;
}

export interface IncidentFilters {
  severity?: Severity;
  status?: IncidentStatus;
  serviceId?: string;
  from?: string;
  to?: string;
  q?: string;
  page?: number;
  size?: number;
}
