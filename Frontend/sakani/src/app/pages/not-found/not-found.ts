import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';

@Component({
  selector: 'app-not-found',
  imports: [RouterLink],
  template: `<section class="container state not-found"><span class="eyebrow">ERREUR 404</span><h1>Cette page a déménagé.</h1><p>Retrouvons ensemble le chemin de l'accueil.</p><a class="button" routerLink="/">Retour à l'accueil ↗</a></section>`,
  styleUrl: './not-found.scss',
})
export class NotFound {}
