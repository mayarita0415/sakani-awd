import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';

export interface ProfileData {
  id: number; nom: string; prenom: string; email: string; telephone: string | null;
  universite: string | null; ville: string | null; role: string;
  housingPreference: { budgetMinimum: number | null; budgetMaximum: number | null; villePreferee: string | null; typeLogement: string | null } | null;
  lifestylePreference: { ambiance: string | null; transport: string | null; habitudes: string | null; preferencesColocation: string | null } | null;
}

@Injectable({
  providedIn: 'root',
})
export class Profile {
  private readonly http = inject(HttpClient);
  get(id: number) { return this.http.get<ProfileData>(`/api/profiles/${id}`); }
  update(id: number, profile: ProfileData) { return this.http.put<ProfileData>(`/api/profiles/${id}`, profile); }
}
