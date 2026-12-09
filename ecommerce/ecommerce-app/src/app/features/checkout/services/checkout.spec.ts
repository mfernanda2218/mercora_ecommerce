import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { CheckoutService } from './checkout';
import { Address, ShippingOption } from '../../../core/models/checkout.models';

describe('CheckoutService', () => {
  let service: CheckoutService;
  let httpMock: HttpTestingController;

  const mockAddress: Address = {
    id: 'addr-1',
    street: 'Av. Paulista',
    number: '1000',
    neighborhood: 'Bela Vista',
    city: 'São Paulo',
    state: 'SP',
    zipCode: '01310-100',
    country: 'Brasil'
  };

  const mockShipping: ShippingOption = {
    code: 'STANDARD',
    name: 'Entrega Padrão (PAC)',
    description: 'Entrega econômica',
    estimatedDays: 5,
    price: 15
  };

  beforeEach(() => {
    sessionStorage.clear();
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()]
    });
    service = TestBed.inject(CheckoutService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
    sessionStorage.clear();
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  it('should reset shipping when selected address changes', () => {
    service.setSelectedAddress(mockAddress);
    service.setSelectedShipping(mockShipping);
    expect(service.getSnapshot().selectedShipping?.code).toBe('STANDARD');

    service.setSelectedAddress({ ...mockAddress, id: 'addr-2' });
    expect(service.getSnapshot().selectedAddress?.id).toBe('addr-2');
    expect(service.getSnapshot().selectedShipping).toBeNull();
  });

  it('should fetch shipping options for an address', () => {
    service.getShippingOptions('addr-1').subscribe(options => {
      expect(options.length).toBe(1);
      expect(options[0].code).toBe('STANDARD');
    });

    const req = httpMock.expectOne('/api/checkout/shipping-options?addressId=addr-1');
    expect(req.request.method).toBe('GET');
    req.flush([mockShipping]);
  });

  it('should request summary and store backend-recalculated values', () => {
    service.getSummary({ addressId: 'addr-1', shippingMethod: 'STANDARD' }).subscribe(summary => {
      expect(summary.total).toBe(215);
      expect(service.getSnapshot().summary?.total).toBe(215);
    });

    const req = httpMock.expectOne('/api/checkout/summary');
    expect(req.request.method).toBe('POST');
    req.flush({
      cartId: 'cart-1',
      items: [],
      address: mockAddress,
      selectedShipping: mockShipping,
      subtotal: 200,
      shippingCost: 15,
      total: 215
    });
  });
});
