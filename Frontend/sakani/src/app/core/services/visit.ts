import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';

export interface VisitSlot { id: number; housingId: number; ownerId: string; startTime: string; endTime: string; status: 'AVAILABLE' | 'BOOKED' | 'CANCELLED'; }
export interface VisitBooking { id: number; slotId: number; studentId: string; status: 'PENDING' | 'CONFIRMED' | 'REJECTED' | 'CANCELLED'; requestedAt: string; }

@Injectable({
  providedIn: 'root',
})
export class Visit {
  private readonly http = inject(HttpClient);
  slots() { return this.http.get<VisitSlot[]>('/visit-slots'); }
  mine() { return this.http.get<VisitBooking[]>('/visit-bookings/my-bookings'); }
  book(slotId: number) { return this.http.post<VisitBooking>('/visit-bookings', { slotId }); }
  cancel(id: number) { return this.http.delete<VisitBooking>(`/visit-bookings/${id}`); }
}
