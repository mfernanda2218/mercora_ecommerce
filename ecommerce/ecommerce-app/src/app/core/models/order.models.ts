import { Address } from './checkout.models';

export type OrderStatus =
  | 'PENDING'
  | 'PAID'
  | 'PROCESSING'
  | 'SHIPPED'
  | 'DELIVERED'
  | 'CANCELLED'
  | 'REFUNDED'
  | 'PAYMENT_FAILED';

export type PaymentMethod = 'CREDIT_CARD' | 'PIX' | 'BOLETO';

export type PaymentStatus = 'PENDING' | 'APPROVED' | 'DECLINED' | 'REFUNDED';

export interface OrderItem {
  productId: string;
  productName: string;
  unitPrice: number;
  quantity: number;
  subtotal: number;
}

export interface PaymentInfo {
  id: string;
  method: PaymentMethod;
  status: PaymentStatus;
  amount: number;
  transactionId?: string;
  createdAt?: string;
}

export interface Order {
  id: string;
  status: OrderStatus;
  items: OrderItem[];
  address: Address;
  shippingMethod?: string;
  shippingName?: string;
  subtotal: number;
  shippingCost: number;
  total: number;
  payment?: PaymentInfo;
  createdAt?: string;
}

export interface OrderStats {
  totalOrders: number;
  inProgressOrders: number;
  deliveredOrders: number;
}

export interface PlaceOrderRequest {
  addressId: string;
  shippingMethod?: string;
  paymentMethod: PaymentMethod;
  cardNumber?: string;
  cardHolder?: string;
  cardExpiry?: string;
  cardCvv?: string;
}
