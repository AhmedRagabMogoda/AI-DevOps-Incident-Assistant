import { ComponentFixture, TestBed } from '@angular/core/testing';
import { SeverityChipComponent } from './severity-chip.component';

describe('SeverityChipComponent', () => {
  let fixture: ComponentFixture<SeverityChipComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [SeverityChipComponent]
    }).compileComponents();

    fixture = TestBed.createComponent(SeverityChipComponent);
  });

  it('renders the severity label', () => {
    fixture.componentRef.setInput('severity', 'CRITICAL');
    fixture.detectChanges();

    const chip: HTMLElement = fixture.nativeElement.querySelector('.chip');
    expect(chip.textContent?.trim()).toBe('CRITICAL');
  });

  it('applies the matching severity CSS class', () => {
    fixture.componentRef.setInput('severity', 'HIGH');
    fixture.detectChanges();

    const chip: HTMLElement = fixture.nativeElement.querySelector('.chip');
    expect(chip.classList).toContain('chip--high');
  });
});
