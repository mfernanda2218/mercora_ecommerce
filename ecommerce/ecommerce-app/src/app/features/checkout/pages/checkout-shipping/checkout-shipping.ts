import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterModule } from '@angular/router';
import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatRadioModule } from '@angular/material/radio';

import { CheckoutService } from '../../services/checkout';
import { Address, ShippingOption } from '../../../../core/models/checkout.models';
import { CheckoutStepper } from '../../components/checkout-stepper/checkout-stepper';

@Component({
  selector: 'app-checkout-shipping',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    RouterModule,
    MatCardModule,
    MatButtonModule,
    MatRadioModule,
    CheckoutStepper
  ],
  templateUrl: './checkout-shipping.html',
  styleUrl: './checkout-shipping.scss',
})
export class CheckoutShipping implements OnInit {
  address: Address | null = null;
  shippingOptions: ShippingOption[] = [];
  selectedCode: string | null = null;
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

    this.address = state.selectedAddress;
    this.loadShippingOptions(state.selectedAddress.id, state.selectedShipping?.code ?? null);
  }

  loadShippingOptions(addressId: string, preferredCode: string | null): void {
    this.loading = true;
    this.errorMessage = '';

    this.checkoutService.getShippingOptions(addressId).subscribe({
      next: (options) => {
        this.shippingOptions = options;
        if (preferredCode && options.some(o => o.code === preferredCode)) {
          this.selectedCode = preferredCode;
        } else if (options.length > 0) {
          this.selectedCode = options[0].code;
        }
        this.loading = false;
      },
      error: (err) => {
        this.errorMessage = err?.error?.message || 'Não foi possível calcular as opções de frete.';
        this.loading = false;
      }
    });
  }

  continueToReview(): void {
    const selected = this.shippingOptions.find(o => o.code === this.selectedCode);
    if (!selected) {
      this.errorMessage = 'Selecione uma modalidade de entrega para continuar.';
      return;
    }

    this.checkoutService.setSelectedShipping(selected);
    this.router.navigate(['/checkout/review']);
  }
}
