import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { provideRouter } from '@angular/router';
import { CheckoutPayment } from './checkout-payment';

describe('CheckoutPayment', () => {
  let component: CheckoutPayment;
  let fixture: ComponentFixture<CheckoutPayment>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [CheckoutPayment],
      providers: [provideHttpClient(), provideRouter([])]
    }).compileComponents();

    fixture = TestBed.createComponent(CheckoutPayment);
    component = fixture.componentInstance;
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
