import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { provideRouter } from '@angular/router';
import { CheckoutReview } from './checkout-review';

describe('CheckoutReview', () => {
  let component: CheckoutReview;
  let fixture: ComponentFixture<CheckoutReview>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [CheckoutReview],
      providers: [provideHttpClient(), provideRouter([])]
    }).compileComponents();

    fixture = TestBed.createComponent(CheckoutReview);
    component = fixture.componentInstance;
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
