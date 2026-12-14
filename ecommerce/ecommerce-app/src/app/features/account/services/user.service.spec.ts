import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { UserService } from './user.service';
import { UserProfile } from '../../../core/models/account.models';

describe('UserService', () => {
  let service: UserService;
  let httpMock: HttpTestingController;

  const mockProfile: UserProfile = {
    id: 'user-1',
    firstName: 'Maria',
    lastName: 'Silva',
    email: 'maria@mercora.com',
    roles: ['ROLE_CUSTOMER']
  };

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()]
    });
    service = TestBed.inject(UserService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  it('should fetch current user profile', () => {
    service.getProfile().subscribe(profile => {
      expect(profile.firstName).toBe('Maria');
      expect(profile.email).toBe('maria@mercora.com');
    });

    const req = httpMock.expectOne('/api/users/me');
    expect(req.request.method).toBe('GET');
    req.flush(mockProfile);
  });

  it('should update profile', () => {
    service.updateProfile({ firstName: 'Maria', lastName: 'Souza' }).subscribe(profile => {
      expect(profile.lastName).toBe('Souza');
    });

    const req = httpMock.expectOne('/api/users/me');
    expect(req.request.method).toBe('PUT');
    expect(req.request.body).toEqual({ firstName: 'Maria', lastName: 'Souza' });
    req.flush({ ...mockProfile, lastName: 'Souza' });
  });
});
