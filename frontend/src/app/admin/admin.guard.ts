import { inject } from '@angular/core';
import { CanMatchFn, Router } from '@angular/router';
import { AuthService } from '../auth/auth.service';

// propusta samo administratora, ostale vodi na pocetnu
export const adminGuard: CanMatchFn = () => {
  const authService = inject(AuthService);
  const router = inject(Router);

  return authService.session()?.role === 'ADMIN'
    ? true
    : router.createUrlTree(['/']);
};