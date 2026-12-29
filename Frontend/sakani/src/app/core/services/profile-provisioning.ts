import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Injectable, inject, signal } from '@angular/core';
import { firstValueFrom } from 'rxjs';
import { Auth } from './auth';

@Injectable({ providedIn: 'root' })
export class ProfileProvisioning {
  private readonly auth = inject(Auth);
  private readonly http = inject(HttpClient);
  private pending?: Promise<void>;
  readonly error = signal('');
  readonly loading = signal(false);

  ensure(): Promise<void> {
    if (!this.auth.authenticated() || this.auth.profileId || !this.auth.hasRole('ETUDIANT', 'PROPRIETAIRE')) return Promise.resolve();
    if (this.pending) return this.pending;
    this.error.set('');
    this.loading.set(true);
    this.pending = this.createAndRefresh().finally(() => { this.pending = undefined; this.loading.set(false); });
    return this.pending;
  }

  private async createAndRefresh(): Promise<void> {
    try {
      await firstValueFrom(this.http.post<void>('/api/profiles/me/provision', {}));
      if (!await this.auth.refreshProfileId()) {
        this.error.set('Le profil est créé, mais profile_id est absent du nouveau jeton. Vérifiez le mapper Keycloak, puis réessayez.');
      }
    } catch (error: unknown) {
      if (error instanceof HttpErrorResponse && error.status === 403) {
        this.error.set('Provisionnement refusé : vérifiez que votre email est vérifié et que votre compte possède exactement un rôle ETUDIANT ou PROPRIETAIRE.');
      } else if (error instanceof HttpErrorResponse && error.status === 409) {
        this.error.set('Un profil ou une association existe déjà. Un administrateur doit vérifier et associer ce compte.');
      } else if (error instanceof HttpErrorResponse && error.status === 422) {
        this.error.set('Renseignez votre prénom et votre nom dans Keycloak, puis reconnectez-vous.');
      } else {
        this.error.set('La création ou la synchronisation du profil est temporairement indisponible. Réessayez ou contactez l’administrateur.');
      }
    }
  }
}
