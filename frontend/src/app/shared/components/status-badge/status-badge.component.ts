import { Component, Input } from '@angular/core';
import { CommonModule } from '@angular/common';
import { IncidentStatus } from '../../../core/models/incident.model';

@Component({
  selector: 'app-status-badge',
  standalone: true,
  imports: [CommonModule],
  template: `<span class="badge" [class]="'badge--' + status.toLowerCase()">{{ label }}</span>`,
  styleUrl: './status-badge.component.scss'
})
export class StatusBadgeComponent {
  @Input({ required: true }) status!: IncidentStatus;

  get label(): string {
    return this.status.replace('_', ' ');
  }
}
