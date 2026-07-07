import { Component, OnInit, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { IncidentApiService } from '../../../core/api/incident-api.service';
import { ServiceApiService } from '../../../core/api/service-api.service';
import { IncidentResponse, IncidentStatus, Severity } from '../../../core/models/incident.model';
import { PageResponse } from '../../../core/models/api-response.model';
import { MonitoredServiceResponse } from '../../../core/models/service.model';
import { SeverityChipComponent } from '../../../shared/components/severity-chip/severity-chip.component';
import { StatusBadgeComponent } from '../../../shared/components/status-badge/status-badge.component';

/**
 * Audit fix: this component previously only exposed severity/status filters
 * even though the backend (and IncidentFilters model) supports serviceId,
 * from, and to as well — ServiceApiService existed but was never injected
 * anywhere. Now wired in properly.
 */
@Component({
  selector: 'app-incident-list',
  standalone: true,
  imports: [CommonModule, FormsModule, SeverityChipComponent, StatusBadgeComponent],
  templateUrl: './incident-list.component.html',
  styleUrl: './incident-list.component.scss'
})
export class IncidentListComponent implements OnInit {
  readonly page = signal<PageResponse<IncidentResponse> | null>(null);
  readonly services = signal<MonitoredServiceResponse[]>([]);
  readonly loading = signal(true);

  severity: Severity | '' = '';
  status: IncidentStatus | '' = '';
  serviceId = '';
  from = '';
  to = '';
  search = '';
  currentPage = 0;

  readonly severities: Severity[] = ['CRITICAL', 'HIGH', 'MEDIUM', 'LOW'];
  readonly statuses: IncidentStatus[] = ['OPEN', 'ACKNOWLEDGED', 'IN_PROGRESS', 'RESOLVED'];

  constructor(
    private readonly incidentApi: IncidentApiService,
    private readonly serviceApi: ServiceApiService,
    private readonly router: Router
  ) {
  }

  ngOnInit(): void {
    this.serviceApi.listAll().subscribe((services) => this.services.set(services));
    this.load();
  }

  load(): void {
    this.loading.set(true);
    this.incidentApi
      .list({
        severity: this.severity || undefined,
        status: this.status || undefined,
        serviceId: this.serviceId || undefined,
        from: this.from ? new Date(this.from).toISOString() : undefined,
        to: this.to ? new Date(this.to).toISOString() : undefined,
        q: this.search || undefined,
        page: this.currentPage,
        size: 20
      })
      .subscribe((data) => {
        this.page.set(data);
        this.loading.set(false);
      });
  }

  applyFilters(): void {
    this.currentPage = 0;
    this.load();
  }

  clearFilters(): void {
    this.severity = '';
    this.status = '';
    this.serviceId = '';
    this.from = '';
    this.to = '';
    this.search = '';
    this.applyFilters();
  }

  goToPage(p: number): void {
    this.currentPage = p;
    this.load();
  }

  openIncident(id: string): void {
    this.router.navigate(['/incidents', id]);
  }

  formatStatus(status: string): string {
    return status.replace('_', ' ');
  }
}
