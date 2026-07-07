import {
  AfterViewInit,
  Component,
  ElementRef,
  Input,
  OnChanges,
  OnDestroy,
  SimpleChanges,
  ViewChild
} from '@angular/core';
import Chart, { ChartConfiguration, ChartType } from 'chart.js/auto';

/**
 * Thin wrapper around Chart.js (used directly, not via ng2-charts) so chart
 * behavior is fully predictable and not dependent on a wrapper library's
 * own Angular-version compatibility matrix.
 */
@Component({
  selector: 'app-simple-chart',
  standalone: true,
  template: `<canvas #canvasRef></canvas>`,
  styleUrl: './simple-chart.component.scss'
})
export class SimpleChartComponent implements AfterViewInit, OnChanges, OnDestroy {
  @ViewChild('canvasRef', { static: true }) canvasRef!: ElementRef<HTMLCanvasElement>;
  @Input({ required: true }) type: ChartType = 'line';
  @Input({ required: true }) config!: ChartConfiguration['data'];
  @Input() options: ChartConfiguration['options'] = {};

  private chart: Chart | null = null;

  ngAfterViewInit(): void {
    this.render();
  }

  ngOnChanges(changes: SimpleChanges): void {
    if (!changes['config'] || changes['config'].firstChange) {
      return;
    }
    this.render();
  }

  ngOnDestroy(): void {
    this.chart?.destroy();
  }

  private render(): void {
    this.chart?.destroy();

    const isCircular = this.type === 'pie' || this.type === 'doughnut';

    this.chart = new Chart(this.canvasRef.nativeElement, {
      type: this.type,
      data: this.config,
      options: {
        responsive: true,
        maintainAspectRatio: false,
        plugins: { legend: { labels: { color: '#9aa0ac' } } },
        scales: isCircular ? undefined : {
          x: { ticks: { color: '#9aa0ac' }, grid: { color: '#262b33' } },
          y: { ticks: { color: '#9aa0ac' }, grid: { color: '#262b33' } }
        },
        ...this.options
      }
    });
  }
}
