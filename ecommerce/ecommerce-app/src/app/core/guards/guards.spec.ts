import { TestBed } from '@angular/core/testing';
import { Router, UrlTree, provideRouter } from '@angular/router';
import { AuthService } from '../services/auth.service';
import { AuthResponse } from '../models/auth.models';
import { authGuard } from './auth.guard';
import { adminGuard } from './admin.guard';

describe('Guards', () => {
  let router: Router;
  let authenticated = false;
  let currentUser: AuthResponse | null = null;

  const authServiceMock = {
    isAuthenticated: () => authenticated,
    getCurrentUser: () => currentUser
  };

  const route = {} as never;
  const state = (url: string) => ({ url }) as never;

  const adminUser: AuthResponse = {
    token: 't', type: 'Bearer', id: '1', firstName: 'A', lastName: 'B',
    email: 'admin@test.com', roles: ['ROLE_ADMIN']
  };

  const customerUser: AuthResponse = {
    token: 't', type: 'Bearer', id: '2', firstName: 'C', lastName: 'D',
    email: 'user@test.com', roles: ['ROLE_CUSTOMER']
  };

  beforeEach(() => {
    authenticated = false;
    currentUser = null;

    TestBed.configureTestingModule({
      providers: [provideRouter([]), { provide: AuthService, useValue: authServiceMock }]
    });
    router = TestBed.inject(Router);
  });

  describe('authGuard', () => {
    it('should allow activation when authenticated', () => {
      authenticated = true;

      const result = TestBed.runInInjectionContext(() => authGuard(route, state('/account')));
      expect(result).toBe(true);
    });

    it('should redirect to login with returnUrl when not authenticated', () => {
      const result = TestBed.runInInjectionContext(() => authGuard(route, state('/account/orders')));
      expect(result).toBeInstanceOf(UrlTree);
      expect(router.serializeUrl(result as UrlTree)).toBe('/login?returnUrl=%2Faccount%2Forders');
    });
  });

  describe('adminGuard', () => {
    it('should allow activation for admin user', () => {
      authenticated = true;
      currentUser = adminUser;

      const result = TestBed.runInInjectionContext(() => adminGuard(route, state('/admin')));
      expect(result).toBe(true);
    });

    it('should redirect non-admin authenticated user to products', () => {
      authenticated = true;
      currentUser = customerUser;

      const result = TestBed.runInInjectionContext(() => adminGuard(route, state('/admin/orders')));
      expect(result).toBeInstanceOf(UrlTree);
      expect(router.serializeUrl(result as UrlTree)).toBe('/products?denied=%2Fadmin%2Forders');
    });

    it('should redirect unauthenticated user to products', () => {
      const result = TestBed.runInInjectionContext(() => adminGuard(route, state('/admin')));
      expect(result).toBeInstanceOf(UrlTree);
      expect(router.serializeUrl(result as UrlTree)).toBe('/products?denied=%2Fadmin');
    });
  });
});
