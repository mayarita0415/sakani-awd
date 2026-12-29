import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { Auth } from '../services/auth';

export const authGuard: CanActivateFn = async (route, state) => {
  const auth = inject(Auth);
  const router = inject(Router);
  await auth.init();
  if (!auth.authenticated()) {
    if (!auth.unavailable()) await auth.login(state.url);
    return router.parseUrl('/');
  }
  const roles = route.data['roles'] as string[] | undefined;
  return !roles || auth.hasRole(...roles) ? true : router.parseUrl('/tableau-de-bord');
};
