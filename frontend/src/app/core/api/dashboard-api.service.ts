import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, map } from 'rxjs';
import { environment } from '../../../environments/environment';
import { ApiResponse } from '../models/api-response.model';
import { IncidentStatsResponse, SystemHealthResponse } from '../models/dashboard.model';

@Injectable({ providedIn: 'root' })
export class DashboardApiService {
  private readonly baseUrl = `${environment.apiBaseUrl}/dashboard`;

  constructor(private readonly http: HttpClient) {
  }

  getSummary(): Observable<IncidentStatsResponse> {
    return this.http
      .get<ApiResponse<IncidentStatsResponse>>(`${this.baseUrl}/summary`)
      .pipe(map((res) => res.data as IncidentStatsResponse));
  }

  getHealth(): Observable<SystemHealthResponse> {
    return this.http
      .get<ApiResponse<SystemHealthResponse>>(`${this.baseUrl}/health`)
      .pipe(map((res) => res.data as SystemHealthResponse));
  }
}
