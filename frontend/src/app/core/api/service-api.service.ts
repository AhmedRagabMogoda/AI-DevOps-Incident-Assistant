import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, map } from 'rxjs';
import { environment } from '../../../environments/environment';
import { ApiResponse } from '../models/api-response.model';
import { MonitoredServiceResponse } from '../models/service.model';

@Injectable({ providedIn: 'root' })
export class ServiceApiService {
  private readonly baseUrl = `${environment.apiBaseUrl}/services`;

  constructor(private readonly http: HttpClient) {
  }

  listAll(): Observable<MonitoredServiceResponse[]> {
    return this.http
      .get<ApiResponse<MonitoredServiceResponse[]>>(this.baseUrl)
      .pipe(map((res) => res.data ?? []));
  }
}
