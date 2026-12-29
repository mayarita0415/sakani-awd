import { TestBed } from '@angular/core/testing';

import { Auth } from './auth';

describe('Auth', () => {
  let service: Auth;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(Auth);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  it('returns to the requested local page after login', async () => {
    vi.spyOn(service['client'], 'init').mockResolvedValue(false);
    const login = vi.spyOn(service['client'], 'login').mockResolvedValue();
    await service.login('/annonces?recherche=studio');
    expect(login).toHaveBeenCalledWith({ redirectUri: window.location.origin + '/annonces?recherche=studio' });
  });

  it('does not redirect to an external site', async () => {
    vi.spyOn(service['client'], 'init').mockResolvedValue(false);
    const login = vi.spyOn(service['client'], 'login').mockResolvedValue();
    await service.login('//example.com/');
    expect(login).toHaveBeenCalledWith({ redirectUri: window.location.origin + '/' });
  });

  it('shows an error when Keycloak initialization fails', async () => {
    vi.spyOn(service['client'], 'init').mockRejectedValue(new Error('unavailable'));
    const login = vi.spyOn(service['client'], 'login').mockResolvedValue();
    await service.login();
    expect(service.unavailable()).toBe(true);
    expect(service.error()).toContain('Impossible d’initialiser');
    expect(login).not.toHaveBeenCalled();
  });

  it('explains a rejected public client without exposing the response', async () => {
    const response = {
      url: 'http://localhost:8099/realms/sakani/protocol/openid-connect/token',
      clone: () => ({ json: async () => ({ error: 'unauthorized_client', error_description: 'private detail' }) }),
    };
    vi.spyOn(service['client'], 'init').mockRejectedValue({ response });
    await service.init();
    expect(service.unavailable()).toBe(true);
    expect(service.error()).toContain('client est public');
    expect(service.error()).not.toContain('private detail');
  });

  it('shows an error when the login action fails', async () => {
    vi.spyOn(service['client'], 'init').mockResolvedValue(false);
    vi.spyOn(service['client'], 'login').mockRejectedValue(new Error('failed'));
    await service.login();
    expect(service.error()).toContain('connexion');
  });
});
