import { Component, inject } from '@angular/core';
import { RouterLink, RouterOutlet } from '@angular/router';
import { Auth } from './core/services/auth';
import { ProfileProvisioning } from './core/services/profile-provisioning';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet, RouterLink],
  template: `
    <header class="topbar"><div class="container nav">
      <a routerLink="/" class="brand" aria-label="Sakani, accueil"><span class="brand-mark">⌂</span> sakani<span class="brand-dot">.</span></a>
      <nav aria-label="Navigation principale"><a routerLink="/annonces">Les logements</a><a href="/#comment">Comment ça marche</a></nav>
      <div class="nav-actions">@if (auth.authenticated()) { <a routerLink="/tableau-de-bord">Mon espace</a><button class="button button-small" (click)="auth.logout()">Déconnexion</button> } @else { <button class="text-button" (click)="auth.login()">Connexion</button><button class="button button-small" (click)="auth.register()">Nous rejoindre <span>↗</span></button> }</div>
    </div></header>
    @if (auth.authenticated()) { <nav class="workspace-nav" aria-label="Navigation de mon espace"><div class="container workspace-links"><a routerLink="/tableau-de-bord">Vue d’ensemble</a><a routerLink="/profil">Mon profil</a><a routerLink="/annonces">Logements</a>@if (auth.hasRole('ETUDIANT', 'STUDENT')) { <a routerLink="/candidatures">Candidatures</a> }<a routerLink="/visites">Visites</a>@if (auth.hasRole('ETUDIANT')) { <a routerLink="/matching">Matching</a> }</div></nav> }
    @if (auth.error()) { <div class="notice" role="alert">{{ auth.error() }} @if (auth.unavailable()) { <button class="text-button" type="button" (click)="reload()">Recharger</button> }</div> }
    @if (provisioning.error()) { <div class="notice" role="alert">{{ provisioning.error() }} <button class="text-button" type="button" [disabled]="provisioning.loading()" (click)="retryProfile()">Réessayer</button></div> }
    <main><router-outlet /></main>
    <footer><div class="container footer-inner"><div><a routerLink="/" class="brand">sakani<span class="brand-dot">.</span></a><p>Un chez-soi pour chaque nouvelle aventure.</p></div><div><strong>Explorer</strong><a routerLink="/annonces">Les logements</a><a href="/#comment">Comment ça marche</a></div><div><strong>Sakani</strong><p>Le logement étudiant, plus humain.</p><p>Imaginé en Tunisie.</p></div></div><div class="container footer-bottom">© Sakani · Ensemble, trouvons votre place.</div></footer>
  `,
  styleUrl: './app.scss'
})
export class App {
  protected readonly auth = inject(Auth);
  protected readonly provisioning = inject(ProfileProvisioning);
  protected reload(): void { window.location.reload(); }
  protected async retryProfile(): Promise<void> {
    await this.provisioning.ensure();
    if (this.auth.profileId && !this.provisioning.error()) window.location.reload();
  }
}
