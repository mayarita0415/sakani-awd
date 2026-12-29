import { DatePipe } from '@angular/common';
import { Component, computed, inject, signal } from '@angular/core';
import { Auth } from '../../core/services/auth';
import { Visit, VisitBooking, VisitSlot } from '../../core/services/visit';
import { apiError } from '../../core/services/api-error';

@Component({
  selector: 'app-visits',
  imports: [DatePipe],
  template: `
    <section class="page-head"><div class="container"><span class="eyebrow">SE RENCONTRER</span><h1>Mes <em>visites.</em></h1><p>Consultez les créneaux et suivez vos demandes.</p></div></section>
    <section class="container dashboard-content">
      @if (message()) { <p class="notice" role="status">{{ message() }}</p> }
      @if (error()) { <p class="error" role="alert">{{ error() }} <button class="text-button" (click)="load()">Réessayer</button></p> }
      @if (isStudent() && !auth.profileId) { <p class="notice">Votre compte ne possède pas de profile_id. Contactez l’administrateur.</p> }
      <h2>Créneaux de visite</h2>@if (loadingSlots()) { <p role="status">Chargement des créneaux…</p> } @else if (!slotsError() && !visibleSlots().length) { <p>Aucun créneau disponible.</p> } @else { <div class="listing-grid">@for (slot of visibleSlots(); track slot.id) { <article class="feature"><span class="badge">{{ slot.status === 'AVAILABLE' ? 'Disponible' : slot.status === 'BOOKED' ? 'Réservé' : 'Annulé' }}</span><h3>Logement n° {{ slot.housingId }}</h3><p>{{ slot.startTime | date:'dd/MM/yyyy HH:mm' }} – {{ slot.endTime | date:'HH:mm' }}</p>@if (isStudent() && auth.profileId && slot.status === 'AVAILABLE') { <button class="button" [disabled]="busy()" (click)="book(slot.id)">Demander une visite</button> }</article> }</div> }
      @if (isStudent() && auth.profileId) { <h2 class="section-gap">Mes réservations</h2>@if (loadingBookings()) { <p role="status">Chargement des réservations…</p> } @else if (!bookingsError() && !bookings().length) { <p>Aucune réservation pour le moment.</p> } @else { <div class="list-stack">@for (booking of bookings(); track booking.id) { <article class="feature"><span class="badge">{{ statusLabel(booking.status) }}</span><h3>Créneau n° {{ booking.slotId }}</h3><p>Demandée le {{ booking.requestedAt | date:'dd/MM/yyyy HH:mm' }}</p>@if (booking.status === 'PENDING' || booking.status === 'CONFIRMED') { <button class="text-button action-danger" [disabled]="busy()" (click)="cancel(booking.id)">Annuler la réservation</button> }</article> }</div> } }
    </section>`,
  styleUrl: './visits.scss',
})
export class Visits {
  protected readonly auth = inject(Auth); private readonly service = inject(Visit);
  readonly slots = signal<VisitSlot[]>([]); readonly bookings = signal<VisitBooking[]>([]);
  readonly loadingSlots = signal(false); readonly loadingBookings = signal(false); readonly slotsError = signal(false); readonly bookingsError = signal(false);
  readonly busy = signal(false); readonly error = signal(''); readonly message = signal('');
  readonly visibleSlots = computed(() => this.auth.hasRole('PROPRIETAIRE', 'OWNER') && !this.auth.hasRole('ADMIN') ? this.slots().filter(s => s.ownerId === String(this.auth.profileId)) : this.isStudent() ? this.slots().filter(s => s.status === 'AVAILABLE') : this.slots());
  constructor() { this.load(); }
  isStudent(): boolean { return this.auth.hasRole('ETUDIANT', 'STUDENT'); }
  load(): void {
    this.error.set(''); this.slotsError.set(false); this.bookingsError.set(false); this.loadingSlots.set(true);
    this.service.slots().subscribe({ next: items => { this.slots.set(items); this.loadingSlots.set(false); }, error: e => { this.slotsError.set(true); this.error.set(apiError(e)); this.loadingSlots.set(false); } });
    if (this.isStudent() && this.auth.profileId) { this.loadingBookings.set(true); this.service.mine().subscribe({ next: items => { this.bookings.set(items); this.loadingBookings.set(false); }, error: e => { this.bookingsError.set(true); this.error.set(apiError(e)); this.loadingBookings.set(false); } }); }
  }
  book(id: number): void { if (this.busy()) return; this.busy.set(true); this.error.set(''); this.message.set(''); this.service.book(id).subscribe({ next: () => { this.busy.set(false); this.message.set('Demande de visite envoyée.'); this.load(); }, error: e => { this.busy.set(false); this.error.set(apiError(e)); } }); }
  cancel(id: number): void { if (this.busy() || !window.confirm('Annuler cette réservation ?')) return; this.busy.set(true); this.error.set(''); this.service.cancel(id).subscribe({ next: () => { this.busy.set(false); this.message.set('Réservation annulée.'); this.load(); }, error: e => { this.busy.set(false); this.error.set(apiError(e)); } }); }
  statusLabel(status: string): string { return ({ PENDING: 'En attente', CONFIRMED: 'Confirmée', REJECTED: 'Refusée', CANCELLED: 'Annulée' } as Record<string, string>)[status] ?? status; }
}
