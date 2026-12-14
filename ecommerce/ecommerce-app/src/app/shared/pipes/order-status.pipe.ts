import { Pipe, PipeTransform } from '@angular/core';
import { OrderStatus } from '../../core/models/order.models';

const STATUS_LABELS: Record<OrderStatus, string> = {
  PENDING: 'Pendente',
  PAID: 'Pago',
  PROCESSING: 'Em separação',
  SHIPPED: 'Enviado',
  DELIVERED: 'Entregue',
  CANCELLED: 'Cancelado',
  REFUNDED: 'Reembolsado',
  PAYMENT_FAILED: 'Pagamento recusado'
};

@Pipe({
  name: 'orderStatus',
  standalone: true
})
export class OrderStatusPipe implements PipeTransform {
  transform(status: OrderStatus | string | null | undefined): string {
    if (!status) return '';
    return STATUS_LABELS[status as OrderStatus] ?? status;
  }
}
