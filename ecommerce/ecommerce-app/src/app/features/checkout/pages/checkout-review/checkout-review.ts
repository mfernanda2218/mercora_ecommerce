import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, RouterModule } from '@angular/router';
import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatDividerModule } from '@angular/material/divider';

import { CheckoutService } from '../../services/checkout';
import { CheckoutSummaryResponse } from '../../../../core/models/checkout.models';
import { CheckoutStepper } from '../../components/checkout-stepper/checkout-stepper';

@Component({
  selector: 'app-checkout-review',
  standalone: true,
  imports: [
    CommonModule,
    RouterModule,
    MatCardModule,
    MatButtonModule,
    MatDividerModule,
    CheckoutStepper
  ],
  templateUrl: './checkout-review.html',
  styleUrl: './checkout-review.scss',
})
export class CheckoutReview implements OnInit {
  summary: CheckoutSummaryResponse | null = null;
  loading = true;
  errorMessage = '';

  constructor(
    private checkoutService: CheckoutService,
    private router: Router
  ) {}

  ngOnInit(): void {
    const state = this.checkoutService.getSnapshot();
    if (!state.selectedAddress) {
      this.router.navigate(['/checkout/address']);
      return;
    }
    if (!state.selectedShipping) {
      this.router.navigate(['/checkout/shipping']);
      return;
    }

    this.loadSummary(state.selectedAddress.id, state.selectedShipping.code);
  }

  loadSummary(addressId: string, shippingMethod: string): void {
    this.loading = true;
    this.errorMessage = '';

    this.checkoutService.getSummary({ addressId, shippingMethod }).subscribe({
      next: (res) => {
        this.summary = res;
        this.loading = false;
      },
      error: (err) => {
        this.errorMessage = err?.error?.message || 'Não foi possível validar o resumo do pedido.';
        this.loading = false;
      }
    });
  }

  proceedToPayment(): void {
    if (!this.summary) return;
    this.router.navigate(['/checkout/payment']);
  }
}
