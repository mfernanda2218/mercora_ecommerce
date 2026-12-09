import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { provideRouter } from '@angular/router';
import { CheckoutShipping } from './checkout-shipping';

describe('CheckoutShipping', () => {
  let component: CheckoutShipping;
  let fixture: ComponentFixture<CheckoutShipping>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [CheckoutShipping],
      providers: [provideHttpClient(), provideRouter([])]
    }).compileComponents();

    fixture = TestBed.createComponent(CheckoutShipping);
    component = fixture.componentInstance;
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
