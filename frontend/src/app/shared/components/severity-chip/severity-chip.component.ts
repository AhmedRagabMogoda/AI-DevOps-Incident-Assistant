import { Component, Input } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Severity } from '../../../core/models/incident.model';

@Component({
  selector: 'app-severity-chip',
  standalone: true,
  imports: [CommonModule],
  template: `<span class="chip" [class]="'chip--' + severity.toLowerCase()">{{ severity }}</span>`,
  styleUrl: './severity-chip.component.scss'
})
export class SeverityChipComponent {
  @Input({ required: true }) severity!: Severity;
}
