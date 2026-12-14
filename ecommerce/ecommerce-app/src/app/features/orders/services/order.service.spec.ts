import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { OrderService } from './order.service';
import { Order } from '../../../core/models/order.models';

describe('OrderService', () => {
  let service: OrderService;
  let httpMock: HttpTestingController;

  const mockOrder: Order = {
    id: 'order-1',
    status: 'PAID',
    items: [
      {
        productId: 'prod-1',
        productName: 'Teclado Mecânico',
        unitPrice: 200,
        quantity: 2,
        subtotal: 400
      }
    ],
    address: {
      id: 'addr-1',
      street: 'Av. Paulista',
      number: '1000',
      neighborhood: 'Bela Vista',
      city: 'São Paulo',
      state: 'SP',
      zipCode: '01310-100',
      country: 'Brasil'
    },
    shippingMethod: 'STANDARD',
    shippingName: 'Entrega Padrão (PAC)',
    subtotal: 400,
    shippingCost: 15,
    total: 415,
    payment: {
      id: 'pay-1',
      method: 'PIX',
      status: 'APPROVED',
      amount: 415,
      transactionId: 'TXN-ABC123'
    }
  };

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()]
    });
    service = TestBed.inject(OrderService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  it('should place an order', () => {
    service.placeOrder({
      addressId: 'addr-1',
      shippingMethod: 'STANDARD',
      paymentMethod: 'PIX'
    }).subscribe(order => {
      expect(order.id).toBe('order-1');
      expect(order.status).toBe('PAID');
    });

    const req = httpMock.expectOne('/api/orders');
    expect(req.request.method).toBe('POST');
    expect(req.request.body.paymentMethod).toBe('PIX');
    req.flush(mockOrder);
  });

  it('should fetch user orders', () => {
    service.getMyOrders().subscribe(orders => {
      expect(orders.length).toBe(1);
      expect(orders[0].total).toBe(415);
    });

    const req = httpMock.expectOne('/api/orders');
    expect(req.request.method).toBe('GET');
    req.flush([mockOrder]);
  });

  it('should fetch an order by id', () => {
    service.getOrderById('order-1').subscribe(order => {
      expect(order.id).toBe('order-1');
      expect(order.payment?.transactionId).toBe('TXN-ABC123');
    });

    const req = httpMock.expectOne('/api/orders/order-1');
    expect(req.request.method).toBe('GET');
    req.flush(mockOrder);
  });
});
