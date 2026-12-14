import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, RouterModule } from '@angular/router';
import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatDividerModule } from '@angular/material/divider';
import { MatChipsModule } from '@angular/material/chips';

import { OrderService } from '../../services/order.service';
import { Order, PaymentMethod, PaymentStatus } from '../../../../core/models/order.models';
import { OrderStatusPipe } from '../../../../shared/pipes/order-status.pipe';

@Component({
  selector: 'app-order-detail',
  standalone: true,
  imports: [
    CommonModule,
    RouterModule,
    MatCardModule,
    MatButtonModule,
    MatDividerModule,
    MatChipsModule,
    OrderStatusPipe
  ],
  templateUrl: './order-detail.html',
  styleUrl: './order-detail.scss',
})
export class OrderDetail implements OnInit {
  order: Order | null = null;
  loading = true;
  errorMessage = '';

  constructor(
    private route: ActivatedRoute,
    private orderService: OrderService
  ) {}

  ngOnInit(): void {
    const id = this.route.snapshot.paramMap.get('id');
    if (!id) {
      this.errorMessage = 'Pedido não encontrado.';
      this.loading = false;
      return;
    }

    this.orderService.getOrderById(id).subscribe({
      next: (order) => {
        this.order = order;
        this.loading = false;
      },
      error: (err) => {
        this.errorMessage = err?.error?.message || 'Não foi possível carregar o pedido.';
        this.loading = false;
      }
    });
  }

  statusClass(status: string): string {
    switch (status) {
      case 'PAID':
      case 'PROCESSING':
      case 'SHIPPED':
      case 'DELIVERED':
        return 'status-ok';
      case 'PAYMENT_FAILED':
      case 'CANCELLED':
      case 'REFUNDED':
        return 'status-error';
      default:
        return 'status-pending';
    }
  }

  paymentMethodLabel(method?: PaymentMethod): string {
    switch (method) {
      case 'CREDIT_CARD': return 'Cartão de Crédito';
      case 'PIX': return 'PIX';
      case 'BOLETO': return 'Boleto Bancário';
      default: return method ?? '';
    }
  }

  paymentStatusLabel(status?: PaymentStatus): string {
    switch (status) {
      case 'APPROVED': return 'Aprovado';
      case 'DECLINED': return 'Recusado';
      case 'PENDING': return 'Pendente';
      case 'REFUNDED': return 'Reembolsado';
      default: return status ?? '';
    }
  }
}
