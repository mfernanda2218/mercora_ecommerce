import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { provideRouter } from '@angular/router';
import { AdminProductList } from './admin-product-list';

describe('AdminProductList', () => {
  let component: AdminProductList;
  let fixture: ComponentFixture<AdminProductList>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [AdminProductList],
      providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter([])]
    }).compileComponents();

    fixture = TestBed.createComponent(AdminProductList);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
