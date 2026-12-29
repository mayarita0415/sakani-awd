import { Component, inject } from '@angular/core';
import { RouterLink } from '@angular/router';
import { Auth } from '../../core/services/auth';

@Component({
  selector: 'app-dashboard',
  imports: [RouterLink],
  template: `<section class="page-head"><div class="container"><span class="eyebrow">VOTRE ESPACE SAKANI</span><h1>Bonjour{{ auth.username ? ', ' + auth.username : '' }}<em>.</em></h1><p>@if (auth.hasRole('ADMIN')) { Espace administrateur } @else if (auth.hasRole('PROPRIETAIRE', 'OWNER')) { Espace propriétaire } @else { Bienvenue dans votre espace étudiant. }</p></div></section><section class="container dashboard-content">@if (!auth.profileId) { <div class="notice">Votre compte ne possède pas de profil associé (claim profile_id manquant). Contactez l’administrateur.</div> }<div class="feature-grid section-gap"><article class="feature"><span class="feature-icon">⌂</span><h2>Logements</h2><p>Explorez les annonces publiées.</p><a class="subtle-link" routerLink="/annonces">Voir les annonces ↗</a></article><article class="feature"><span class="feature-icon">✳</span><h2>Mon profil</h2><p>Consultez vos informations et préférences.</p><a class="subtle-link" routerLink="/profil">Voir mon profil ↗</a></article><article class="feature"><span class="feature-icon">◷</span><h2>Visites</h2><p>Consultez les créneaux de visite.</p><a class="subtle-link" routerLink="/visites">Voir les visites ↗</a></article>@if (auth.hasRole('ETUDIANT', 'STUDENT')) { <article class="feature"><span class="feature-icon">↗</span><h2>Candidatures</h2><p>Suivez vos demandes de logement.</p><a class="subtle-link" routerLink="/candidatures">Mes candidatures ↗</a></article> } @if (auth.hasRole('ETUDIANT')) { <article class="feature"><span class="feature-icon">✧</span><h2>Matching</h2><p>Découvrez vos recommandations.</p><a class="subtle-link" routerLink="/matching">Mes affinités ↗</a></article> }</div></section>`,
  styleUrl: './dashboard.scss',
})
export class Dashboard { protected readonly auth = inject(Auth); }
