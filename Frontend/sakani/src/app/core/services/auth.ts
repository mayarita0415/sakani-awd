import { Injectable, signal } from '@angular/core';
import Keycloak from 'keycloak-js';

@Injectable({
  providedIn: 'root',
})
export class Auth {
  private readonly client = new Keycloak({ url: 'http://localhost:8099', realm: 'sakani', clientId: 'sakani-frontend' });
  readonly authenticated = signal(false);
  readonly unavailable = signal(false);
  readonly error = signal('');
  private initialization?: Promise<void>;

  init(): Promise<void> {
    return this.initialization ??= this.client.init({ onLoad: 'check-sso', pkceMethod: 'S256', checkLoginIframe: false })
      .then(authenticated => { this.authenticated.set(authenticated); })
      .catch(async (cause: unknown) => {
        this.unavailable.set(true);
        this.authenticated.set(false);
        this.error.set(await this.initializationError(cause));
      });
  }

  private async initializationError(cause: unknown): Promise<string> {
    const response = typeof cause === 'object' && cause !== null && 'response' in cause
      ? (cause as { response?: Response }).response : undefined;
    if (response?.url && new URL(response.url).pathname.endsWith('/protocol/openid-connect/token')) {
      try {
        const body: unknown = await response.clone().json();
        if (typeof body === 'object' && body !== null && 'error' in body &&
            (body.error === 'unauthorized_client' || body.error === 'invalid_client')) {
          return 'Keycloak refuse le client sakani-frontend. Vérifiez que le client est public et que le flux standard est activé.';
        }
      } catch {
        // A non-JSON response must not prevent the public application from loading.
      }
      return 'La connexion n’a pas pu être finalisée. Vérifiez la configuration Keycloak, puis réessayez.';
    }
    return 'Impossible d’initialiser la connexion. Vérifiez la disponibilité et la configuration de Keycloak, puis réessayez.';
  }

  get profileId(): number | null {
    const raw = this.client.tokenParsed?.['profile_id'];
    const value = typeof raw === 'string' || typeof raw === 'number' ? Number(raw) : NaN;
    return Number.isSafeInteger(value) && value > 0 ? value : null;
  }
  get username(): string { return this.client.tokenParsed?.['preferred_username'] ?? ''; }
  hasRole(...roles: string[]): boolean {
    const actual = this.client.realmAccess?.roles ?? [];
    return roles.some(role => actual.includes(role));
  }
  private redirectUri(path: string): string {
    // Only allow application-local paths, never a URL supplied by another origin.
    if (!path.startsWith('/') || path.startsWith('//') || path.startsWith('/\\')) return window.location.origin + '/';
    const url = new URL(path, window.location.origin);
    return url.origin === window.location.origin ? url.href : window.location.origin + '/';
  }

  async login(returnPath = '/tableau-de-bord'): Promise<void> {
    await this.init();
    if (this.unavailable()) return;
    this.error.set('');
    try { await this.client.login({ redirectUri: this.redirectUri(returnPath) }); }
    catch { this.error.set('Impossible d’ouvrir la page de connexion. Réessayez.'); }
  }
  async register(): Promise<void> {
    await this.init();
    if (this.unavailable()) return;
    this.error.set('');
    try { await this.client.register({ redirectUri: this.redirectUri('/tableau-de-bord') }); }
    catch { this.error.set('Impossible d’ouvrir la page d’inscription. Vérifiez que l’inscription est activée dans Keycloak.'); }
  }
  async logout(): Promise<void> {
    this.error.set('');
    try { await this.client.logout({ redirectUri: this.redirectUri('/') }); }
    catch { this.error.set('Impossible de se déconnecter. Réessayez.'); }
  }
  async token(): Promise<string | undefined> {
    await this.init();
    if (!this.client.authenticated) return undefined;
    try { await this.client.updateToken(30); return this.client.token; }
    catch { this.client.clearToken(); this.authenticated.set(false); return undefined; }
  }

  async refreshProfileId(): Promise<boolean> {
    if (!this.client.authenticated) return false;
    await this.client.updateToken(-1);
    return this.profileId !== null;
  }
}
