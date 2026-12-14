import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, FormsModule, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterModule } from '@angular/router';
import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatRadioModule } from '@angular/material/radio';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatDividerModule } from '@angular/material/divider';

import { CheckoutService } from '../../services/checkout';
import { CheckoutSummaryResponse } from '../../../../core/models/checkout.models';
import { PlaceOrderRequest } from '../../../../core/models/order.models';
import { OrderService } from '../../../orders/services/order.service';
import { CheckoutStepper } from '../../components/checkout-stepper/checkout-stepper';

@Component({
  selector: 'app-checkout-payment',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    ReactiveFormsModule,
    RouterModule,
    MatCardModule,
    MatButtonModule,
    MatRadioModule,
    MatFormFieldModule,
    MatInputModule,
    MatDividerModule,
    CheckoutStepper
  ],
  templateUrl: './checkout-payment.html',
  styleUrl: './checkout-payment.scss',
})
export class CheckoutPayment implements OnInit {
  summary: CheckoutSummaryResponse | null = null;
  paymentMethod: 'CREDIT_CARD' | 'PIX' | 'BOLETO' = 'CREDIT_CARD';
  cardForm: FormGroup;
  loading = true;
  submitting = false;
  errorMessage = '';
  infoMessage = '';

  constructor(
    private fb: FormBuilder,
    private checkoutService: CheckoutService,
    private orderService: OrderService,
    private router: Router
  ) {
    this.cardForm = this.fb.group({
      cardNumber: ['', [Validators.required, Validators.pattern(/^\d{16}$/)]],
      cardHolder: ['', [Validators.required, Validators.minLength(3)]],
      expiry: ['', [Validators.required, Validators.pattern(/^(0[1-9]|1[0-2])\/\d{2}$/)]],
      cvv: ['', [Validators.required, Validators.pattern(/^\d{3,4}$/)]]
    });
  }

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

    this.checkoutService.getSummary({
      addressId: state.selectedAddress.id,
      shippingMethod: state.selectedShipping.code
    }).subscribe({
      next: (res) => {
        this.summary = res;
        this.loading = false;
      },
      error: (err) => {
        this.errorMessage = err?.error?.message || 'Erro ao validar resumo para pagamento.';
        this.loading = false;
      }
    });
  }

  confirmCheckout(): void {
    this.errorMessage = '';
    this.infoMessage = '';

    if (this.paymentMethod === 'CREDIT_CARD' && this.cardForm.invalid) {
      this.cardForm.markAllAsTouched();
      this.errorMessage = 'Preencha corretamente os dados do cartão.';
      return;
    }

    const state = this.checkoutService.getSnapshot();
    if (!this.summary || !state.selectedAddress) {
      this.errorMessage = 'Resumo do pedido indisponível.';
      return;
    }

    const request: PlaceOrderRequest = {
      addressId: state.selectedAddress.id,
      shippingMethod: state.selectedShipping?.code,
      paymentMethod: this.paymentMethod
    };

    if (this.paymentMethod === 'CREDIT_CARD') {
      const card = this.cardForm.value;
      request.cardNumber = card.cardNumber;
      request.cardHolder = card.cardHolder;
      request.cardExpiry = card.expiry;
      request.cardCvv = card.cvv;
    }

    this.submitting = true;
    this.errorMessage = '';

    this.orderService.placeOrder(request).subscribe({
      next: (order) => {
        this.submitting = false;
        this.checkoutService.clearState();
        this.router.navigate(['/account/orders', order.id]);
      },
      error: (err) => {
        this.submitting = false;
        this.errorMessage = err?.error?.message || 'Não foi possível concluir o pedido. Tente novamente.';
      }
    });
  }
}
