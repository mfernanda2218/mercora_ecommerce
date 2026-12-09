import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { AddressService } from './address';

describe('AddressService', () => {
  let service: AddressService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient()]
    });
    service = TestBed.inject(AddressService);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
