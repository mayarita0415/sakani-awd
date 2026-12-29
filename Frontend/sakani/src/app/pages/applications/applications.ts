import { DatePipe } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Auth } from '../../core/services/auth';
import { Application, ApplicationData, ApplicationHistory } from '../../core/services/application';
import { apiError } from '../../core/services/api-error';

@Component({
  selector: 'app-applications',
  imports: [DatePipe, ReactiveFormsModule],
  template: `
    <section class="page-head"><div class="container"><span class="eyebrow">MON PARCOURS</span><h1>Mes <em>candidatures.</em></h1><p>Retrouvez et suivez vos demandes de logement.</p></div></section>
    <section class="container dashboard-content">
      @if (message()) { <p class="notice" role="status">{{ message() }}</p> }
      @if (error()) { <p class="error" role="alert">{{ error() }} @if (canLoad()) { <button class="text-button" (click)="load()">Réessayer</button> }</p> }
      @if (canLoad()) {
        <form class="feature form-grid" [formGroup]="form" (ngSubmit)="submit()"><div><label for="housingId">Numéro du logement *</label><input id="housingId" type="number" min="1" formControlName="housingId">@if (form.controls.housingId.touched && form.controls.housingId.invalid) { <small class="error">Indiquez un numéro de logement positif.</small> }</div><div><label for="message">Message (facultatif, 2000 caractères maximum)</label><textarea id="message" formControlName="message" maxlength="2000"></textarea>@if (form.controls.message.invalid) { <small class="error">Le message est trop long.</small> }</div><div><button class="button" type="submit" [disabled]="busy()">{{ busy() ? 'Envoi…' : 'Envoyer ma candidature' }}</button></div></form>
        @if (loading()) { <p role="status">Chargement des candidatures…</p> }
        @else if (!error() && !items().length) { <p class="state">Aucune candidature pour le moment.</p> }
        @else { <div class="list-stack section-gap">@for (item of items(); track item.id) { <article class="feature"><span class="badge">{{ statusLabel(item.status) }}</span><h2>Logement n° {{ item.housingId }}</h2><p>Envoyée le {{ item.applicationDate | date:'dd/MM/yyyy' }}</p>@if (item.message) { <p>{{ item.message }}</p> }<button class="text-button" (click)="showHistory(item.id)">Voir l’historique</button> @if (item.status === 'PENDING') { <button class="text-button action-danger" [disabled]="busy()" (click)="cancel(item.id)">Annuler la candidature</button> } @if (historyId() === item.id) { @if (historyLoading()) { <p>Chargement de l’historique…</p> } @else if (!history().length) { <p>Aucun historique disponible.</p> } @else { <ul>@for (entry of history(); track entry.id) { <li>{{ statusLabel(entry.newStatus) }} · {{ entry.changedAt | date:'dd/MM/yyyy HH:mm' }}</li> }</ul> } }</article> }</div> }
      }
    </section>`,
  styleUrl: './applications.scss',
})
export class Applications {
  private readonly auth = inject(Auth); private readonly service = inject(Application); private readonly fb = inject(FormBuilder).nonNullable;
  readonly form = this.fb.group({ housingId: [0, [Validators.required, Validators.min(1), Validators.pattern(/^[1-9]\d*$/)]], message: ['', Validators.maxLength(2000)] });
  readonly items = signal<ApplicationData[]>([]); readonly loading = signal(false); readonly busy = signal(false); readonly error = signal(''); readonly message = signal('');
  readonly history = signal<ApplicationHistory[]>([]); readonly historyId = signal<number | null>(null); readonly historyLoading = signal(false);
  constructor() { this.load(); }
  canLoad(): boolean { return !!this.auth.profileId && this.auth.hasRole('ETUDIANT', 'STUDENT'); }
  load(): void {
    const id = this.auth.profileId;
    if (!id) { this.error.set('Votre compte ne possède pas de profile_id. Contactez l’administrateur.'); return; }
    if (!this.canLoad()) { this.error.set('Les candidatures personnelles sont accessibles aux étudiants.'); return; }
    this.error.set(''); this.loading.set(true);
    this.service.mine(id).subscribe({ next: items => { this.items.set(items); this.loading.set(false); }, error: e => { this.error.set(apiError(e)); this.loading.set(false); } });
  }
  submit(): void {
    const id = this.auth.profileId; if (!id || !this.canLoad() || this.busy()) return;
    if (this.form.invalid) { this.form.markAllAsTouched(); return; }
    const { housingId, message } = this.form.getRawValue(); this.busy.set(true); this.message.set(''); this.error.set('');
    this.service.submit(id, housingId, message).subscribe({ next: () => { this.busy.set(false); this.message.set('Candidature envoyée.'); this.form.reset(); this.load(); }, error: e => { this.busy.set(false); this.error.set(apiError(e)); } });
  }
  cancel(id: number): void {
    if (this.busy() || !window.confirm('Annuler cette candidature ?')) return;
    this.busy.set(true); this.error.set(''); this.service.cancel(id).subscribe({ next: () => { this.busy.set(false); this.message.set('Candidature annulée.'); this.load(); }, error: e => { this.busy.set(false); this.error.set(apiError(e)); } });
  }
  showHistory(id: number): void {
    this.historyId.set(id); this.history.set([]); this.historyLoading.set(true); this.error.set('');
    this.service.history(id).subscribe({ next: data => { this.history.set(data); this.historyLoading.set(false); }, error: e => { this.error.set(apiError(e)); this.historyLoading.set(false); } });
  }
  statusLabel(status: string): string { return ({ PENDING: 'En attente', ACCEPTED: 'Acceptée', REJECTED: 'Refusée', CANCELLED: 'Annulée' } as Record<string, string>)[status] ?? status; }
}
