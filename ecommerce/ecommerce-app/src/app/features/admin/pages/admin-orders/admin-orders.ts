import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatSelectModule } from '@angular/material/select';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatTableModule } from '@angular/material/table';
import { MatChipsModule } from '@angular/material/chips';

import { AdminService } from '../../services/admin.service';
import { AdminOrder } from '../../../../core/models/admin.models';
import { OrderStatus } from '../../../../core/models/order.models';
import { OrderStatusPipe } from '../../../../shared/pipes/order-status.pipe';

@Component({
  selector: 'app-admin-orders',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    MatCardModule,
    MatButtonModule,
    MatIconModule,
    MatSelectModule,
    MatFormFieldModule,
    MatTableModule,
    MatChipsModule,
    OrderStatusPipe
  ],
  templateUrl: './admin-orders.html',
  styleUrl: './admin-orders.scss',
})
export class AdminOrders implements OnInit {
  orders: AdminOrder[] = [];
  loading = true;
  errorMessage = '';
  expandedOrderId: string | null = null;

  statuses: OrderStatus[] = [
    'PENDING', 'PAID', 'PROCESSING', 'SHIPPED', 'DELIVERED', 'CANCELLED', 'REFUNDED', 'PAYMENT_FAILED'
  ];

  displayedColumns = ['id', 'customer', 'date', 'items', 'total', 'status', 'actions'];

  constructor(private adminService: AdminService) {}

  ngOnInit(): void {
    this.loadOrders();
  }

  loadOrders(): void {
    this.loading = true;
    this.adminService.getOrders().subscribe({
      next: (orders) => {
        this.orders = orders;
        this.loading = false;
      },
      error: () => {
        this.errorMessage = 'Não foi possível carregar os pedidos.';
        this.loading = false;
      }
    });
  }

  toggleDetails(id: string): void {
    this.expandedOrderId = this.expandedOrderId === id ? null : id;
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

  updateStatus(order: AdminOrder, status: OrderStatus): void {
    this.adminService.updateOrderStatus(order.id, status).subscribe({
      next: (updated) => {
        order.status = updated.status;
      },
      error: () => {
        this.errorMessage = 'Não foi possível atualizar o status do pedido.';
      }
    });
  }
}
