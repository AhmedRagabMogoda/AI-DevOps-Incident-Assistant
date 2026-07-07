import { Component, OnDestroy, OnInit, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { Subscription, interval, startWith, switchMap } from 'rxjs';
import { ChartConfiguration } from 'chart.js/auto';
import { DashboardApiService } from '../../core/api/dashboard-api.service';
import { IncidentStatsResponse, SystemHealthResponse } from '../../core/models/dashboard.model';
import { Severity } from '../../core/models/incident.model';
import { SeverityChipComponent } from '../../shared/components/severity-chip/severity-chip.component';
import { StatusBadgeComponent } from '../../shared/components/status-badge/status-badge.component';
import { SimpleChartComponent } from '../../shared/components/simple-chart/simple-chart.component';

const SEVERITY_ORDER: Severity[] = ['CRITICAL', 'HIGH', 'MEDIUM', 'LOW'];
const SEVERITY_COLORS = ['#ef4444', '#f97316', '#eab308', '#64748b'];
const HEALTH_POLL_INTERVAL_MS = 10000;

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule, RouterLink, SeverityChipComponent, StatusBadgeComponent, SimpleChartComponent],
  templateUrl: './dashboard.component.html',
  styleUrl: './dashboard.component.scss'
})
export class DashboardComponent implements OnInit, OnDestroy {
  readonly stats = signal<IncidentStatsResponse | null>(null);
  readonly health = signal<SystemHealthResponse | null>(null);
  readonly loading = signal(true);

  private summarySub?: Subscription;
  private healthSub?: Subscription;

  constructor(private readonly dashboardApi: DashboardApiService) {
  }

  ngOnInit(): void {
    this.summarySub = this.dashboardApi.getSummary().subscribe((data) => {
      this.stats.set(data);
      this.loading.set(false);
    });

    // Live health snapshot, refreshed on a short interval so the widget
    // feels "live" without hammering the backend.
    this.healthSub = interval(HEALTH_POLL_INTERVAL_MS)
      .pipe(
        startWith(0),
        switchMap(() => this.dashboardApi.getHealth())
      )
      .subscribe((data) => this.health.set(data));
  }

  ngOnDestroy(): void {
    this.summarySub?.unsubscribe();
    this.healthSub?.unsubscribe();
  }

  get trendChartData(): ChartConfiguration['data'] {
    const trend = this.stats()?.trend ?? [];
    return {
      labels: trend.map((d) => d.date.slice(5)),
      datasets: [
        {
          label: 'Incidents',
          data: trend.map((d) => d.count),
          borderColor: '#3b82f6',
          backgroundColor: 'rgba(59,130,246,0.15)',
          fill: true,
          tension: 0.35,
          pointRadius: 0
        }
      ]
    };
  }

  get severityChartData(): ChartConfiguration['data'] {
    const bySeverity = this.stats()?.countBySeverity;
    return {
      labels: SEVERITY_ORDER,
      datasets: [
        {
          data: SEVERITY_ORDER.map((k) => bySeverity?.[k] ?? 0),
          backgroundColor: SEVERITY_COLORS
        }
      ]
    };
  }
}
