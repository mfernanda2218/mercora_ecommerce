import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, FormsModule, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterModule } from '@angular/router';
import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatRadioModule } from '@angular/material/radio';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatIconModule } from '@angular/material/icon';

import { AddressService } from '../../../account/services/address';
import { CheckoutService } from '../../services/checkout';
import { Address } from '../../../../core/models/checkout.models';
import { CheckoutStepper } from '../../components/checkout-stepper/checkout-stepper';

@Component({
  selector: 'app-checkout-address',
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
    MatIconModule,
    CheckoutStepper
  ],
  templateUrl: './checkout-address.html',
  styleUrl: './checkout-address.scss',
})
export class CheckoutAddress implements OnInit {
  addresses: Address[] = [];
  selectedAddressId: string | null = null;
  showNewForm = false;
  loading = true;
  saving = false;
  errorMessage = '';
  addressForm: FormGroup;

  constructor(
    private fb: FormBuilder,
    private addressService: AddressService,
    private checkoutService: CheckoutService,
    private router: Router
  ) {
    this.addressForm = this.fb.group({
      zipCode: ['', [Validators.required, Validators.minLength(8)]],
      street: ['', Validators.required],
      number: ['', Validators.required],
      complement: [''],
      neighborhood: ['', Validators.required],
      city: ['', Validators.required],
      state: ['', [Validators.required, Validators.minLength(2), Validators.maxLength(2)]]
    });
  }

  ngOnInit(): void {
    this.loadAddresses();
  }

  loadAddresses(): void {
    this.loading = true;
    this.addressService.getAddresses().subscribe({
      next: (list) => {
        this.addresses = list;
        const stored = this.checkoutService.getSnapshot().selectedAddress;
        if (stored && list.some(a => a.id === stored.id)) {
          this.selectedAddressId = stored.id;
        } else if (list.length > 0) {
          this.selectedAddressId = list[0].id;
        } else {
          this.showNewForm = true;
        }
        this.loading = false;
      },
      error: () => {
        this.errorMessage = 'Não foi possível carregar seus endereços.';
        this.loading = false;
      }
    });
  }

  toggleNewForm(): void {
    this.showNewForm = !this.showNewForm;
    this.errorMessage = '';
  }

  saveNewAddress(): void {
    if (this.addressForm.invalid) {
      this.addressForm.markAllAsTouched();
      return;
    }

    this.saving = true;
    this.errorMessage = '';

    this.addressService.createAddress(this.addressForm.value).subscribe({
      next: (created) => {
        this.addresses = [...this.addresses, created];
        this.selectedAddressId = created.id;
        this.addressForm.reset();
        this.showNewForm = false;
        this.saving = false;
      },
      error: (err) => {
        this.errorMessage = err?.error?.message || 'Erro ao cadastrar endereço. Verifique os dados.';
        this.saving = false;
      }
    });
  }

  continueToShipping(): void {
    const selected = this.addresses.find(a => a.id === this.selectedAddressId);
    if (!selected) {
      this.errorMessage = 'Selecione ou cadastre um endereço de entrega para continuar.';
      return;
    }
    this.checkoutService.setSelectedAddress(selected);
    this.router.navigate(['/checkout/shipping']);
  }
}
