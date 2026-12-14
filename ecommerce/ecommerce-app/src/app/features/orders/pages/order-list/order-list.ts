import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatChipsModule } from '@angular/material/chips';

import { OrderService } from '../../services/order.service';
import { Order } from '../../../../core/models/order.models';
import { OrderStatusPipe } from '../../../../shared/pipes/order-status.pipe';

@Component({
  selector: 'app-order-list',
  standalone: true,
  imports: [CommonModule, RouterModule, MatCardModule, MatButtonModule, MatChipsModule, OrderStatusPipe],
  templateUrl: './order-list.html',
  styleUrl: './order-list.scss',
})
export class OrderList implements OnInit {
  orders: Order[] = [];
  loading = true;
  errorMessage = '';

  constructor(private orderService: OrderService) {}

  ngOnInit(): void {
    this.orderService.getMyOrders().subscribe({
      next: (orders) => {
        this.orders = orders;
        this.loading = false;
      },
      error: () => {
        this.errorMessage = 'Não foi possível carregar seus pedidos.';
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
}
