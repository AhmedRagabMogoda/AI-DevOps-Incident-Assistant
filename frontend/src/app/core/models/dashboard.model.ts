import { IncidentResponse, IncidentStatus, Severity } from './incident.model';

export interface DailyCount {
  date: string;
  count: number;
}

export interface IncidentStatsResponse {
  totalIncidents: number;
  criticalOpenCount: number;
  countBySeverity: Record<Severity, number>;
  countByStatus: Record<IncidentStatus, number>;
  trend: DailyCount[];
  recentIncidents: IncidentResponse[];
}

export interface SystemHealthResponse {
  cpuUsagePercent: number;
  memoryUsedMb: number;
  memoryMaxMb: number;
  uptimeSeconds: number;
  requestCount: number;
  errorCount: number;
  errorRatePercent: number;
  avgResponseTimeMs: number;
}
