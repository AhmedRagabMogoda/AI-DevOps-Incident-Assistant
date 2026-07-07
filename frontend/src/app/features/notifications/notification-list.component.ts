import { Component, OnInit, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { NotificationApiService } from '../../core/api/notification-api.service';
import { NotificationResponse } from '../../core/models/notification.model';
import { PageResponse } from '../../core/models/api-response.model';

@Component({
  selector: 'app-notification-list',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './notification-list.component.html',
  styleUrl: './notification-list.component.scss'
})
export class NotificationListComponent implements OnInit {
  readonly page = signal<PageResponse<NotificationResponse> | null>(null);
  readonly loading = signal(true);
  currentPage = 0;

  constructor(private readonly notificationApi: NotificationApiService) {
  }

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    this.loading.set(true);
    this.notificationApi.list(this.currentPage, 20).subscribe((data) => {
      this.page.set(data);
      this.loading.set(false);
    });
  }

  goToPage(p: number): void {
    this.currentPage = p;
    this.load();
  }
}
