import { Component, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { Annonce, AnnonceData } from '../../core/services/annonce';
import { Auth } from '../../core/services/auth';

@Component({
  selector: 'app-annonces',
  imports: [FormsModule],
  template: `
    <section class="page-head"><div class="container"><span class="eyebrow">VOTRE PROCHAIN CHEZ-VOUS</span><h1>Découvrez les <em>logements.</em></h1><p>Explorez les annonces publiées sur Sakani.</p></div></section>
    <section class="container listings"><label for="search">Rechercher par titre ou description</label><input id="search" type="search" placeholder="Que recherchez-vous ?" [ngModel]="query()" (ngModelChange)="query.set($event)">
    @if (loading()) { <div class="state" role="status">Chargement des annonces…</div> }
    @else if (error()) { <div class="state error" role="alert">{{ error() }} <button class="text-button" (click)="load()">Réessayer</button></div> }
    @else if (!filtered().length) { <div class="state">Aucune annonce ne correspond à votre recherche pour le moment.</div> }
    @else { <p class="muted">{{ filtered().length }} annonce(s)</p><div class="listing-grid">@for (item of filtered(); track item.id) { <article class="listing-card"><div class="listing-placeholder"><span>⌂</span><small>Illustration · pas de photo disponible</small></div><div class="listing-content"><span class="badge">Publiée</span><h2>{{ item.titre }}</h2><p>{{ item.description || 'Aucune description renseignée.' }}</p><small>Logement n° {{ item.logementId }}</small></div></article> }</div> }
    </section>
  `,
  styleUrl: './annonces.scss',
})
export class Annonces {
  private readonly service = inject(Annonce);
  private readonly auth = inject(Auth);
  readonly items = signal<AnnonceData[]>([]);
  readonly query = signal('');
  readonly loading = signal(true);
  readonly error = signal('');
  readonly filtered = computed(() => { const q = this.query().trim().toLocaleLowerCase('fr'); return this.items().filter(item => `${item.titre} ${item.description ?? ''}`.toLocaleLowerCase('fr').includes(q)); });
  constructor() { this.load(); }
  load(): void {
    this.loading.set(true); this.error.set('');
    this.service.published().subscribe({
      next: items => { this.items.set(items); this.loading.set(false); },
      error: (e: HttpErrorResponse) => {
        if (e.status === 401) {
          this.error.set('Votre session a expiré ou votre jeton a été refusé. Veuillez vous reconnecter.');
        } else if (e.status === 403 && !this.auth.hasRole('ETUDIANT', 'PROPRIETAIRE', 'ADMIN')) {
          this.error.set('Accès refusé : votre compte ne possède aucun rôle Sakani autorisé (ETUDIANT, PROPRIETAIRE ou ADMIN). Contactez l’administrateur, puis déconnectez-vous et reconnectez-vous après attribution.');
        } else if (e.status === 403) {
          this.error.set('Accès refusé par le service d’annonces. Contactez l’administrateur pour vérifier les autorisations du compte.');
        } else {
          this.error.set('Impossible de charger les annonces. Vérifiez la disponibilité du service.');
        }
        this.loading.set(false);
      },
    });
  }
}
