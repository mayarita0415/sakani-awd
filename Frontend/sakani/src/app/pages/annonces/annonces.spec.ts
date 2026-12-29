import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpErrorResponse } from '@angular/common/http';
import { of, throwError } from 'rxjs';

import { Annonces } from './annonces';
import { Annonce } from '../../core/services/annonce';
import { Auth } from '../../core/services/auth';

describe('Annonces', () => {
  let component: Annonces;
  let fixture: ComponentFixture<Annonces>;
  const service = { published: vi.fn() };
  const auth = { hasRole: vi.fn() };

  beforeEach(async () => {
    service.published.mockReset().mockReturnValue(of([]));
    auth.hasRole.mockReset().mockReturnValue(false);
    await TestBed.configureTestingModule({
      imports: [Annonces],
      providers: [{ provide: Annonce, useValue: service }, { provide: Auth, useValue: auth }],
    }).compileComponents();

    fixture = TestBed.createComponent(Annonces);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('explains which roles can access announcements after a 403', () => {
    service.published.mockReturnValue(throwError(() => new HttpErrorResponse({ status: 403 })));
    component.load();
    expect(auth.hasRole).toHaveBeenCalledWith('ETUDIANT', 'PROPRIETAIRE', 'ADMIN');
    expect(component.error()).toContain('aucun rôle Sakani autorisé');
  });

  it('does not claim a role is missing when one is present', () => {
    auth.hasRole.mockReturnValue(true);
    service.published.mockReturnValue(throwError(() => new HttpErrorResponse({ status: 403 })));
    component.load();
    expect(component.error()).toContain('Accès refusé par le service');
    expect(component.error()).not.toContain('aucun rôle');
  });
});
