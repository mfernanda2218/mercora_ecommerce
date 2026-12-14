import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatTableModule } from '@angular/material/table';

import { AdminService } from '../../services/admin.service';
import { AdminDashboard } from '../../../../core/models/admin.models';
import { OrderStatusPipe } from '../../../../shared/pipes/order-status.pipe';

@Component({
  selector: 'app-admin-dashboard',
  standalone: true,
  imports: [CommonModule, RouterModule, MatCardModule, MatButtonModule, MatTableModule, OrderStatusPipe],
  templateUrl: './admin-dashboard.html',
  styleUrl: './admin-dashboard.scss',
})
export class AdminDashboardPage implements OnInit {
  dashboard: AdminDashboard | null = null;
  loading = true;
  errorMessage = '';

  statusColumns = ['status', 'count'];
  statusRows: { status: string; count: number }[] = [];

  constructor(private adminService: AdminService) {}

  ngOnInit(): void {
    this.adminService.getDashboard().subscribe({
      next: (data) => {
        this.dashboard = data;
        this.statusRows = Object.entries(data.ordersByStatus).map(([status, count]) => ({ status, count }));
        this.loading = false;
      },
      error: () => {
        this.errorMessage = 'Não foi possível carregar o dashboard.';
        this.loading = false;
      }
    });
  }
}
