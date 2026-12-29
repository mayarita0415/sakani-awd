import { Routes } from '@angular/router';
import { authGuard } from './core/guards/auth-guard';

export const routes: Routes = [
  { path: '', loadComponent: () => import('./pages/home/home').then(m => m.Home) },
  { path: 'annonces', canActivate: [authGuard], loadComponent: () => import('./pages/annonces/annonces').then(m => m.Annonces) },
  { path: 'tableau-de-bord', canActivate: [authGuard], loadComponent: () => import('./pages/dashboard/dashboard').then(m => m.Dashboard) },
  { path: 'profil', canActivate: [authGuard], loadComponent: () => import('./pages/profile/profile').then(m => m.Profile) },
  { path: 'candidatures', canActivate: [authGuard], loadComponent: () => import('./pages/applications/applications').then(m => m.Applications) },
  { path: 'visites', canActivate: [authGuard], loadComponent: () => import('./pages/visits/visits').then(m => m.Visits) },
  { path: 'matching', canActivate: [authGuard], loadComponent: () => import('./pages/matching/matching').then(m => m.Matching) },
  { path: '**', loadComponent: () => import('./pages/not-found/not-found').then(m => m.NotFound) },
];
