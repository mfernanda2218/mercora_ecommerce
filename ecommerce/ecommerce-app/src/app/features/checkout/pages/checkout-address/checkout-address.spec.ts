import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { provideRouter } from '@angular/router';
import { CheckoutAddress } from './checkout-address';

describe('CheckoutAddress', () => {
  let component: CheckoutAddress;
  let fixture: ComponentFixture<CheckoutAddress>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [CheckoutAddress],
      providers: [provideHttpClient(), provideRouter([])]
    }).compileComponents();

    fixture = TestBed.createComponent(CheckoutAddress);
    component = fixture.componentInstance;
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
