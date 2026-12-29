import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { Auth } from './auth';
import { ProfileProvisioning } from './profile-provisioning';

describe('ProfileProvisioning', () => {
  const auth = { authenticated: vi.fn(), profileId: null as number | null, hasRole: vi.fn(), refreshProfileId: vi.fn() };
  let service: ProfileProvisioning;
  let http: HttpTestingController;

  beforeEach(() => {
    auth.authenticated.mockReset().mockReturnValue(true);
    auth.hasRole.mockReset().mockReturnValue(true);
    auth.refreshProfileId.mockReset().mockResolvedValue(true);
    auth.profileId = null;
    TestBed.configureTestingModule({ providers: [provideHttpClient(), provideHttpClientTesting(), { provide: Auth, useValue: auth }] });
    service = TestBed.inject(ProfileProvisioning);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('shares one request and refreshes the access token', async () => {
    const first = service.ensure();
    const second = service.ensure();
    expect(first).toBe(second);
    const request = http.expectOne('/api/profiles/me/provision');
    expect(request.request.method).toBe('POST');
    expect(request.request.body).toEqual({});
    request.flush(null);
    await first;
    expect(auth.refreshProfileId).toHaveBeenCalledOnce();
    expect(service.error()).toBe('');
  });

  it('never provisions an already-associated account', async () => {
    auth.profileId = 12;
    await service.ensure();
    http.expectNone('/api/profiles/me/provision');
  });

  it('reports an existing-profile conflict without refreshing', async () => {
    const result = service.ensure();
    http.expectOne('/api/profiles/me/provision').flush({}, { status: 409, statusText: 'Conflict' });
    await result;
    expect(service.error()).toContain('administrateur');
    expect(auth.refreshProfileId).not.toHaveBeenCalled();
  });
});
