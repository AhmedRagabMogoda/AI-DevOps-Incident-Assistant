import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable, map } from 'rxjs';
import { environment } from '../../../environments/environment';
import { ApiResponse, PageResponse } from '../models/api-response.model';
import { IncidentEventResponse, IncidentFilters, IncidentResponse } from '../models/incident.model';

@Injectable({ providedIn: 'root' })
export class IncidentApiService {
  private readonly baseUrl = `${environment.apiBaseUrl}/incidents`;

  constructor(private readonly http: HttpClient) {
  }

  list(filters: IncidentFilters): Observable<PageResponse<IncidentResponse>> {
    let params = new HttpParams()
      .set('page', String(filters.page ?? 0))
      .set('size', String(filters.size ?? 20));

    if (filters.severity) {
      params = params.set('severity', filters.severity);
    }
    if (filters.status) {
      params = params.set('status', filters.status);
    }
    if (filters.serviceId) {
      params = params.set('serviceId', filters.serviceId);
    }
    if (filters.from) {
      params = params.set('from', filters.from);
    }
    if (filters.to) {
      params = params.set('to', filters.to);
    }
    if (filters.q) {
      params = params.set('q', filters.q);
    }

    return this.http
      .get<ApiResponse<PageResponse<IncidentResponse>>>(this.baseUrl, { params })
      .pipe(map((res) => res.data as PageResponse<IncidentResponse>));
  }

  getById(id: string): Observable<IncidentResponse> {
    return this.http
      .get<ApiResponse<IncidentResponse>>(`${this.baseUrl}/${id}`)
      .pipe(map((res) => res.data as IncidentResponse));
  }

  getTimeline(id: string): Observable<IncidentEventResponse[]> {
    return this.http
      .get<ApiResponse<IncidentEventResponse[]>>(`${this.baseUrl}/${id}/timeline`)
      .pipe(map((res) => res.data ?? []));
  }

  acknowledge(id: string): Observable<IncidentResponse> {
    return this.http
      .patch<ApiResponse<IncidentResponse>>(`${this.baseUrl}/${id}/acknowledge`, {})
      .pipe(map((res) => res.data as IncidentResponse));
  }

  resolve(id: string): Observable<IncidentResponse> {
    return this.http
      .patch<ApiResponse<IncidentResponse>>(`${this.baseUrl}/${id}/resolve`, {})
      .pipe(map((res) => res.data as IncidentResponse));
  }
}
