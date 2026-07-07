import { Component, OnInit, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, Router } from '@angular/router';
import { IncidentApiService } from '../../../core/api/incident-api.service';
import { IncidentEventResponse, IncidentResponse } from '../../../core/models/incident.model';
import { SeverityChipComponent } from '../../../shared/components/severity-chip/severity-chip.component';
import { StatusBadgeComponent } from '../../../shared/components/status-badge/status-badge.component';
import { ConfidenceGaugeComponent } from '../../../shared/components/confidence-gauge/confidence-gauge.component';

@Component({
  selector: 'app-incident-detail',
  standalone: true,
  imports: [CommonModule, SeverityChipComponent, StatusBadgeComponent, ConfidenceGaugeComponent],
  templateUrl: './incident-detail.component.html',
  styleUrl: './incident-detail.component.scss'
})
export class IncidentDetailComponent implements OnInit {
  readonly incident = signal<IncidentResponse | null>(null);
  readonly timeline = signal<IncidentEventResponse[]>([]);
  readonly loading = signal(true);
  readonly actionInProgress = signal(false);

  private id!: string;

  constructor(
    private readonly route: ActivatedRoute,
    private readonly router: Router,
    private readonly incidentApi: IncidentApiService
  ) {
  }

  ngOnInit(): void {
    this.id = this.route.snapshot.paramMap.get('id')!;
    this.load();
  }

  load(): void {
    this.loading.set(true);
    this.incidentApi.getById(this.id).subscribe((incident) => {
      this.incident.set(incident);
      this.loading.set(false);
    });
    this.incidentApi.getTimeline(this.id).subscribe((events) => this.timeline.set(events));
  }

  acknowledge(): void {
    this.actionInProgress.set(true);
    this.incidentApi.acknowledge(this.id).subscribe({
      next: () => {
        this.actionInProgress.set(false);
        this.load();
      },
      error: () => this.actionInProgress.set(false)
    });
  }

  resolve(): void {
    this.actionInProgress.set(true);
    this.incidentApi.resolve(this.id).subscribe({
      next: () => {
        this.actionInProgress.set(false);
        this.load();
      },
      error: () => this.actionInProgress.set(false)
    });
  }

  back(): void {
    this.router.navigate(['/incidents']);
  }

  formatEventType(type: string): string {
    return type.replace('_', ' ');
  }
}
