import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';

import { Application } from './application';

describe('Application', () => {
  let service: Application;

  beforeEach(() => {
    TestBed.configureTestingModule({ providers: [provideHttpClient(), provideHttpClientTesting()] });
    service = TestBed.inject(Application);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  it('sends the student profile and housing identifiers to MS3', () => {
    service.submit(17, 42, 'Bonjour').subscribe();
    const request = TestBed.inject(HttpTestingController).expectOne('/api/applications');
    expect(request.request.method).toBe('POST');
    expect(request.request.body).toEqual({ studentId: 17, housingId: 42, message: 'Bonjour' });
    request.flush({});
    TestBed.inject(HttpTestingController).verify();
  });
});
