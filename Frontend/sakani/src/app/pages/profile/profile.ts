import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Auth } from '../../core/services/auth';
import { Profile as ProfileService, ProfileData } from '../../core/services/profile';
import { apiError } from '../../core/services/api-error';

@Component({
  selector: 'app-profile',
  imports: [ReactiveFormsModule],
  template: `
    <section class="page-head"><div class="container"><span class="eyebrow">MON ESPACE</span><h1>Mon <em>profil.</em></h1><p>Vos informations personnelles et vos préférences.</p></div></section>
    <section class="container dashboard-content">
      @if (loading()) { <p role="status">Chargement du profil…</p> }
      @else if (error()) { <p class="error" role="alert">{{ error() }} @if (auth.profileId) { <button class="text-button" (click)="load()">Réessayer</button> }</p> }
      @else if (profile()) {
        @if (success()) { <p class="notice" role="status">{{ success() }}</p> }
        @if (saveError()) { <p class="error" role="alert">{{ saveError() }}</p> }
        <form class="feature form-grid" [formGroup]="form" (ngSubmit)="save()">
          <div><label for="prenom">Prénom *</label><input id="prenom" formControlName="prenom">@if (form.controls.prenom.touched && form.controls.prenom.invalid) { <small class="error">Le prénom est obligatoire.</small> }</div>
          <div><label for="nom">Nom *</label><input id="nom" formControlName="nom">@if (form.controls.nom.touched && form.controls.nom.invalid) { <small class="error">Le nom est obligatoire.</small> }</div>
          <div><label>Adresse e-mail</label><p>{{ profile()?.email }}</p></div>
          <div><label for="telephone">Téléphone</label><input id="telephone" formControlName="telephone"></div>
          <div><label for="universite">Université</label><input id="universite" formControlName="universite"></div>
          <div><label for="ville">Ville</label><input id="ville" formControlName="ville"></div>
          <div><button class="button" type="submit" [disabled]="saving()">{{ saving() ? 'Enregistrement…' : 'Enregistrer' }}</button></div>
        </form>
        <div class="feature-grid section-gap"><article class="feature"><h2>Préférences de logement</h2>@if (profile()?.housingPreference; as pref) { <p>Ville : {{ pref.villePreferee || 'Non renseignée' }}</p><p>Budget : {{ pref.budgetMinimum ?? '—' }} – {{ pref.budgetMaximum ?? '—' }}</p><p>Type : {{ pref.typeLogement || 'Non renseigné' }}</p> } @else { <p>Aucune préférence renseignée.</p> }</article>
        <article class="feature"><h2>Mode de vie</h2>@if (profile()?.lifestylePreference; as pref) { <p>Ambiance : {{ pref.ambiance || 'Non renseignée' }}</p><p>Transport : {{ pref.transport || 'Non renseigné' }}</p><p>Habitudes : {{ pref.habitudes || 'Non renseignées' }}</p><p>Colocation : {{ pref.preferencesColocation || 'Non renseignée' }}</p> } @else { <p>Aucune préférence renseignée.</p> }</article></div>
      }
    </section>`,
  styleUrl: './profile.scss',
})
export class Profile {
  protected readonly auth = inject(Auth);
  private readonly service = inject(ProfileService);
  private readonly fb = inject(FormBuilder).nonNullable;
  readonly form = this.fb.group({ nom: ['', Validators.required], prenom: ['', Validators.required], telephone: [''], universite: [''], ville: [''] });
  readonly profile = signal<ProfileData | null>(null);
  readonly loading = signal(false); readonly saving = signal(false); readonly error = signal(''); readonly success = signal(''); readonly saveError = signal('');
  constructor() { this.load(); }
  load(): void {
    const id = this.auth.profileId;
    if (!id) { this.error.set('Votre compte ne possède pas de profile_id. Contactez l’administrateur pour associer votre profil.'); return; }
    this.error.set(''); this.loading.set(true);
    this.service.get(id).subscribe({ next: profile => { this.profile.set(profile); this.form.setValue({ nom: profile.nom ?? '', prenom: profile.prenom ?? '', telephone: profile.telephone ?? '', universite: profile.universite ?? '', ville: profile.ville ?? '' }); this.loading.set(false); }, error: e => { this.error.set(apiError(e)); this.loading.set(false); } });
  }
  save(): void {
    const id = this.auth.profileId; const profile = this.profile();
    if (!id || !profile || this.saving()) return;
    if (this.form.invalid) { this.form.markAllAsTouched(); return; }
    this.saving.set(true); this.success.set(''); this.saveError.set('');
    this.service.update(id, { ...profile, ...this.form.getRawValue() }).subscribe({ next: updated => { this.profile.set(updated); this.success.set('Profil enregistré.'); this.saving.set(false); }, error: e => { this.saveError.set(apiError(e)); this.saving.set(false); } });
  }
}
