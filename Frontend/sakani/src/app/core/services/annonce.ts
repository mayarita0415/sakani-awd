import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';

export interface AnnonceData {
  id: number; logementId: number; proprietaireId: string; titre: string;
  description: string | null; statut: 'BROUILLON' | 'PUBLIEE' | 'ARCHIVEE';
  dateCreation: string; datePublication: string | null;
}

@Injectable({
  providedIn: 'root',
})
export class Annonce {
  private readonly http = inject(HttpClient);
  published() { return this.http.get<AnnonceData[]>('/api/annonces/statut/PUBLIEE'); }
  byId(id: number) { return this.http.get<AnnonceData>(`/api/annonces/${id}`); }
}
