import { CanActivateFn, Router } from '@angular/router';
import { inject } from '@angular/core';
import { AuthService } from '../services/auth.service';

export const adminGuard: CanActivateFn = (_route, state) => {
  const authService = inject(AuthService);
  const router = inject(Router);

  const user = authService.getCurrentUser();
  const isAdmin = user?.roles?.includes('ROLE_ADMIN') ?? false;

  if (authService.isAuthenticated() && isAdmin) {
    return true;
  }

  return router.createUrlTree(['/products'], {
    queryParams: { denied: state.url }
  });
};
