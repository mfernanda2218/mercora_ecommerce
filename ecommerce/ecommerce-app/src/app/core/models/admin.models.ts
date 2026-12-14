import { OrderItem, OrderStatus } from './order.models';

export interface TopProduct {
  productId: string;
  productName: string;
  quantitySold: number;
}

export interface LowStockProduct {
  id: string;
  name: string;
  stock: number;
  price: number;
}

export interface AdminDashboard {
  revenue: number;
  totalOrders: number;
  paidOrders: number;
  totalCustomers: number;
  averageTicket: number;
  topProducts: TopProduct[];
  lowStockProducts: LowStockProduct[];
  ordersByStatus: Record<string, number>;
}

export interface AdminOrder {
  id: string;
  status: OrderStatus;
  customerName: string;
  customerEmail: string;
  items: OrderItem[];
  shippingName?: string;
  subtotal: number;
  shippingCost: number;
  total: number;
  createdAt?: string;
}
