import { TestBed } from '@angular/core/testing';
import { ActivatedRouteSnapshot, CanActivateFn, RouterStateSnapshot, provideRouter } from '@angular/router';

import { authGuard } from './auth-guard';
import { Auth } from '../services/auth';

describe('authGuard', () => {
  const executeGuard: CanActivateFn = (...guardParameters) =>
    TestBed.runInInjectionContext(() => authGuard(...guardParameters));

  beforeEach(() => {
    TestBed.configureTestingModule({});
  });

  it('should be created', () => {
    expect(executeGuard).toBeTruthy();
  });

  it('requests login with the protected destination', async () => {
    const auth = { init: vi.fn().mockResolvedValue(undefined), authenticated: () => false, unavailable: () => false, login: vi.fn().mockResolvedValue(undefined) };
    TestBed.configureTestingModule({ providers: [provideRouter([]), { provide: Auth, useValue: auth }] });
    const route = { data: {} } as ActivatedRouteSnapshot;
    const state = { url: '/annonces?recherche=studio' } as RouterStateSnapshot;
    await executeGuard(route, state);
    expect(auth.login).toHaveBeenCalledWith(state.url);
  });
});
