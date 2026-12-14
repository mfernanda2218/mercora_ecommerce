import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';

import { AuthService } from '../../../../core/services/auth.service';
import { OrderService } from '../../../orders/services/order.service';
import { Order, OrderStats } from '../../../../core/models/order.models';
import { OrderStatusPipe } from '../../../../shared/pipes/order-status.pipe';

@Component({
  selector: 'app-account-dashboard',
  standalone: true,
  imports: [CommonModule, RouterModule, MatCardModule, MatButtonModule, OrderStatusPipe],
  templateUrl: './account-dashboard.html',
  styleUrl: './account-dashboard.scss',
})
export class AccountDashboard implements OnInit {
  firstName = '';
  stats: OrderStats | null = null;
  recentOrders: Order[] = [];
  loading = true;

  constructor(
    private authService: AuthService,
    private orderService: OrderService
  ) {}

  ngOnInit(): void {
    this.firstName = this.authService.getCurrentUser()?.firstName ?? '';

    this.orderService.getOrderStats().subscribe({
      next: (stats) => this.stats = stats,
      error: () => {}
    });

    this.orderService.getMyOrders().subscribe({
      next: (orders) => {
        this.recentOrders = orders.slice(0, 3);
        this.loading = false;
      },
      error: () => {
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
