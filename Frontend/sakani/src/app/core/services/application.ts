import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';

export interface ApplicationData { id: number; studentId: number; housingId: number; applicationDate: string; status: 'PENDING' | 'ACCEPTED' | 'REJECTED' | 'CANCELLED'; message: string | null; }
export interface ApplicationHistory { id: number; oldStatus: string | null; newStatus: string; changedAt: string; }

@Injectable({
  providedIn: 'root',
})
export class Application {
  private readonly http = inject(HttpClient);
  mine(id: number) { return this.http.get<ApplicationData[]>(`/api/applications/student/${id}`); }
  history(id: number) { return this.http.get<ApplicationHistory[]>(`/api/applications/${id}/history`); }
  cancel(id: number) { return this.http.delete<void>(`/api/applications/${id}`); }
  submit(studentId: number, housingId: number, message: string) { return this.http.post<ApplicationData>('/api/applications', { studentId, housingId, message }); }
}
