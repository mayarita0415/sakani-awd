import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';

import { Visit } from './visit';

describe('Visit', () => {
  let service: Visit;

  beforeEach(() => {
    TestBed.configureTestingModule({ providers: [provideHttpClient(), provideHttpClientTesting()] });
    service = TestBed.inject(Visit);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  it('books a slot without inventing a student identifier', () => {
    service.book(7).subscribe();
    const request = TestBed.inject(HttpTestingController).expectOne('/visit-bookings');
    expect(request.request.method).toBe('POST');
    expect(request.request.body).toEqual({ slotId: 7 });
    request.flush({});
    TestBed.inject(HttpTestingController).verify();
  });
});
