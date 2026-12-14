import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { AuthService } from './auth.service';
import { AuthResponse } from '../models/auth.models';

describe('AuthService', () => {
  let service: AuthService;
  let httpMock: HttpTestingController;

  const mockAuth: AuthResponse = {
    token: 'jwt-token-123',
    type: 'Bearer',
    id: 'user-1',
    firstName: 'Maria',
    lastName: 'Silva',
    email: 'maria@test.com',
    roles: ['ROLE_CUSTOMER']
  };

  beforeEach(() => {
    localStorage.clear();
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()]
    });
    service = TestBed.inject(AuthService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
    localStorage.clear();
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  it('should login and persist user in localStorage', () => {
    const emittedUsers: AuthResponse[] = [];
    service.currentUser$.subscribe(user => { if (user) emittedUsers.push(user); });

    service.login({ email: 'maria@test.com', password: 'senha123' }).subscribe(response => {
      expect(response.token).toBe('jwt-token-123');
    });

    const req = httpMock.expectOne('/api/auth/login');
    expect(req.request.method).toBe('POST');
    expect(req.request.body).toEqual({ email: 'maria@test.com', password: 'senha123' });
    req.flush(mockAuth);

    expect(service.isAuthenticated()).toBe(true);
    expect(service.getToken()).toBe('jwt-token-123');
    expect(service.getCurrentUser()?.email).toBe('maria@test.com');
    expect(emittedUsers[0]?.id).toBe('user-1');
    expect(localStorage.getItem('mercora_auth')).toContain('jwt-token-123');
  });

  it('should register a new user', () => {
    service.register({
      firstName: 'Maria',
      lastName: 'Silva',
      email: 'maria@test.com',
      password: 'senha123'
    }).subscribe(response => {
      expect(response.message).toContain('registered');
    });

    const req = httpMock.expectOne('/api/auth/register');
    expect(req.request.method).toBe('POST');
    req.flush({ message: 'User registered successfully!' });
  });

  it('should logout and clear stored user', () => {
    localStorage.setItem('mercora_auth', JSON.stringify(mockAuth));
    TestBed.resetTestingModule();
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()]
    });
    const svc = TestBed.inject(AuthService);
    expect(svc.isAuthenticated()).toBe(true);

    svc.logout();
    expect(svc.isAuthenticated()).toBe(false);
    expect(svc.getCurrentUser()).toBeNull();
    expect(localStorage.getItem('mercora_auth')).toBeNull();
  });

  it('should update current user and persist changes', () => {
    localStorage.setItem('mercora_auth', JSON.stringify(mockAuth));
    TestBed.resetTestingModule();
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()]
    });
    const svc = TestBed.inject(AuthService);

    svc.updateCurrentUser({ firstName: 'Maria Fernanda' });

    expect(svc.getCurrentUser()?.firstName).toBe('Maria Fernanda');
    const stored = JSON.parse(localStorage.getItem('mercora_auth')!);
    expect(stored.firstName).toBe('Maria Fernanda');
    expect(stored.token).toBe('jwt-token-123');
  });

  it('should restore user from localStorage on creation', () => {
    localStorage.setItem('mercora_auth', JSON.stringify(mockAuth));
    TestBed.resetTestingModule();
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()]
    });
    const svc = TestBed.inject(AuthService);

    expect(svc.isAuthenticated()).toBe(true);
    expect(svc.getCurrentUser()?.email).toBe('maria@test.com');
  });
});
