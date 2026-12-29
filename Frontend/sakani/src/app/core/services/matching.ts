import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';

export interface MatchData { id: string; etudiantId: string; colocataireId: string; scoreCompatibilite: number | null; scoreGlobal: number | null; dateCalcul: string | null; criteres: { id: string; nom: string | null; poids: number | null; valeur: string | null }[]; }
export interface Recommendation { id: string; etudiantId: string; logementId: number | string | null; score: number | null; dateCreation: string | null; type: 'LOGEMENT' | 'COLOCATAIRE'; }

@Injectable({
  providedIn: 'root',
})
export class Matching {
  private readonly http = inject(HttpClient);
  matches(id: number) { return this.http.get<MatchData[]>(`/api/matchings/etudiant/${id}`); }
  recommendations(id: number) { return this.http.get<Recommendation[]>(`/api/recommendations/etudiant/${id}`); }
}
