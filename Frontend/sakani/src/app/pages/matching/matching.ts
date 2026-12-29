import { DatePipe } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { forkJoin } from 'rxjs';
import { Auth } from '../../core/services/auth';
import { MatchData, Matching as MatchingService, Recommendation } from '../../core/services/matching';
import { apiError } from '../../core/services/api-error';

@Component({
  selector: 'app-matching',
  imports: [DatePipe],
  template: `
    <section class="page-head"><div class="container"><span class="eyebrow">VIVRE ENSEMBLE</span><h1>Mes <em>affinités.</em></h1><p>Vos résultats et recommandations calculés par Sakani.</p></div></section>
    <section class="container dashboard-content">@if (loading()) { <p role="status">Chargement des recommandations…</p> } @else if (error()) { <p class="error" role="alert">{{ error() }} @if (auth.profileId && auth.hasRole('ETUDIANT')) { <button class="text-button" (click)="load()">Réessayer</button> }</p> } @else {
      <h2>Colocataires compatibles</h2>@if (!matches().length) { <p>Aucun matching disponible pour le moment.</p> } @else { <div class="listing-grid">@for (item of matches(); track item.id) { <article class="feature"><span class="badge">Score global : {{ item.scoreGlobal ?? '—' }}</span><h3>Profil n° {{ item.colocataireId }}</h3><p>Compatibilité : {{ item.scoreCompatibilite ?? '—' }} · Calculée le {{ item.dateCalcul | date:'dd/MM/yyyy' }}</p>@if (item.criteres.length) { <ul>@for (criterion of item.criteres; track criterion.id) { <li>{{ criterion.nom }} : {{ criterion.valeur }}</li> }</ul> }</article> }</div> }
      <h2 class="section-gap">Recommandations</h2>@if (!recommendations().length) { <p>Aucune recommandation disponible pour le moment.</p> } @else { <div class="listing-grid">@for (item of recommendations(); track item.id) { <article class="feature"><span class="badge">Score : {{ item.score ?? '—' }}</span><h3>{{ item.type === 'LOGEMENT' ? 'Logement' : 'Colocation' }} @if (item.logementId !== null) { n° {{ item.logementId }} }</h3><p>Ajoutée le {{ item.dateCreation | date:'dd/MM/yyyy' }}</p></article> }</div> }
    }</section>`,
  styleUrl: './matching.scss',
})
export class Matching {
  protected readonly auth = inject(Auth); private readonly service = inject(MatchingService);
  readonly matches = signal<MatchData[]>([]); readonly recommendations = signal<Recommendation[]>([]); readonly loading = signal(false); readonly error = signal('');
  constructor() { this.load(); }
  load(): void {
    const id = this.auth.profileId;
    if (!id) { this.error.set('Votre compte ne possède pas de profile_id. Contactez l’administrateur.'); return; }
    if (!this.auth.hasRole('ETUDIANT', 'ADMIN')) { this.error.set('Les recommandations personnelles sont réservées aux étudiants.'); return; }
    this.error.set(''); this.loading.set(true);
    forkJoin({ matches: this.service.matches(id), recommendations: this.service.recommendations(id) }).subscribe({ next: data => { this.matches.set(data.matches); this.recommendations.set(data.recommendations); this.loading.set(false); }, error: e => { this.error.set(apiError(e)); this.loading.set(false); } });
  }
}
