import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable, map } from 'rxjs';
import { environment } from '../../../environments/environment';
import { ApiResponse, PageResponse } from '../models/api-response.model';
import { NotificationResponse } from '../models/notification.model';

@Injectable({ providedIn: 'root' })
export class NotificationApiService {
  private readonly baseUrl = `${environment.apiBaseUrl}/notifications`;

  constructor(private readonly http: HttpClient) {
  }

  list(page = 0, size = 20): Observable<PageResponse<NotificationResponse>> {
    const params = new HttpParams().set('page', String(page)).set('size', String(size));
    return this.http
      .get<ApiResponse<PageResponse<NotificationResponse>>>(this.baseUrl, { params })
      .pipe(map((res) => res.data as PageResponse<NotificationResponse>));
  }
}
