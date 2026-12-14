import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';

import { AddressService } from '../../services/address';
import { Address } from '../../../../core/models/checkout.models';

@Component({
  selector: 'app-account-addresses',
  standalone: true,
  imports: [
    CommonModule,
    ReactiveFormsModule,
    MatCardModule,
    MatButtonModule,
    MatIconModule,
    MatFormFieldModule,
    MatInputModule
  ],
  templateUrl: './account-addresses.html',
  styleUrl: './account-addresses.scss',
})
export class AccountAddresses implements OnInit {
  addresses: Address[] = [];
  showForm = false;
  loading = true;
  saving = false;
  errorMessage = '';
  successMessage = '';
  addressForm: FormGroup;

  constructor(
    private fb: FormBuilder,
    private addressService: AddressService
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
        this.loading = false;
      },
      error: () => {
        this.errorMessage = 'Não foi possível carregar seus endereços.';
        this.loading = false;
      }
    });
  }

  toggleForm(): void {
    this.showForm = !this.showForm;
    this.errorMessage = '';
    this.successMessage = '';
    if (!this.showForm) {
      this.addressForm.reset();
    }
  }

  saveAddress(): void {
    if (this.addressForm.invalid) {
      this.addressForm.markAllAsTouched();
      return;
    }

    this.saving = true;
    this.errorMessage = '';
    this.successMessage = '';

    this.addressService.createAddress(this.addressForm.value).subscribe({
      next: (created) => {
        this.addresses = [...this.addresses, created];
        this.addressForm.reset();
        this.showForm = false;
        this.saving = false;
        this.successMessage = 'Endereço cadastrado com sucesso.';
      },
      error: (err) => {
        this.errorMessage = err?.error?.message || 'Erro ao cadastrar endereço. Verifique os dados.';
        this.saving = false;
      }
    });
  }

  deleteAddress(id: string): void {
    this.errorMessage = '';
    this.addressService.deleteAddress(id).subscribe({
      next: () => {
        this.addresses = this.addresses.filter(a => a.id !== id);
      },
      error: () => {
        this.errorMessage = 'Não foi possível excluir o endereço.';
      }
    });
  }
}
