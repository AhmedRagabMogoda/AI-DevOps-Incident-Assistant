import { Component, Input } from '@angular/core';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-confidence-gauge',
  standalone: true,
  imports: [CommonModule],
  template: `
    <div class="gauge">
      <div class="gauge__track">
        <div class="gauge__fill" [style.width.%]="percent"></div>
      </div>
      <span class="gauge__label">{{ percent }}%</span>
    </div>
  `,
  styleUrl: './confidence-gauge.component.scss'
})
export class ConfidenceGaugeComponent {
  @Input() confidence: number | null = null;

  get percent(): number {
    return this.confidence != null ? Math.round(this.confidence * 100) : 0;
  }
}
