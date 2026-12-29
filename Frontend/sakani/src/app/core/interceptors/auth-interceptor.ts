import { HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { from, switchMap } from 'rxjs';
import { Auth } from '../services/auth';

export const authInterceptor: HttpInterceptorFn = (req, next) => {
  const trusted = /^\/(?:api(?:\/|$)|visit-slots(?:\/|$)|visit-bookings(?:\/|$))/.test(req.url);
  if (!trusted) return next(req);
  const auth = inject(Auth);
  return from(auth.token()).pipe(switchMap(token => next(token ? req.clone({ setHeaders: { Authorization: `Bearer ${token}` } }) : req)));
};
