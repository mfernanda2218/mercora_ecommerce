import { Component, Input } from '@angular/core';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-checkout-stepper',
  standalone: true,
  imports: [CommonModule],
  template: `
    <div class="checkout-stepper">
      <div
        *ngFor="let step of steps"
        class="step-item"
        [class.active]="step.number === activeStep"
        [class.completed]="step.number < activeStep">
        <span class="step-badge">{{ step.number < activeStep ? '✓' : step.number }}</span>
        <span class="step-label">{{ step.label }}</span>
      </div>
    </div>
  `,
  styles: [`
    .checkout-stepper {
      display: flex;
      justify-content: space-between;
      gap: 12px;
      margin-bottom: 32px;
      padding: 16px 20px;
      background: #ffffff;
      border-radius: 8px;
      box-shadow: 0 2px 6px rgba(0, 0, 0, 0.06);
      flex-wrap: wrap;
    }

    .step-item {
      display: flex;
      align-items: center;
      gap: 10px;
      color: #888;
      font-weight: 500;

      &.active {
        color: #3f51b5;
        font-weight: 700;

        .step-badge {
          background-color: #3f51b5;
          color: #fff;
        }
      }

      &.completed {
        color: #2e7d32;

        .step-badge {
          background-color: #2e7d32;
          color: #fff;
        }
      }
    }

    .step-badge {
      width: 28px;
      height: 28px;
      border-radius: 50%;
      background-color: #e0e0e0;
      color: #555;
      display: inline-flex;
      align-items: center;
      justify-content: center;
      font-size: 0.9rem;
    }
  `]
})
export class CheckoutStepper {
  @Input() activeStep: 1 | 2 | 3 | 4 = 1;

  readonly steps = [
    { number: 1, label: 'Endereço' },
    { number: 2, label: 'Frete' },
    { number: 3, label: 'Revisão' },
    { number: 4, label: 'Pagamento' }
  ];
}
