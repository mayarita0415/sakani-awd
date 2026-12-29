import { HttpErrorResponse } from '@angular/common/http';

export function apiError(error: unknown): string {
  if (!(error instanceof HttpErrorResponse)) return 'Une erreur inattendue est survenue.';
  switch (error.status) {
    case 0: return 'Le service est inaccessible. Vérifiez la connexion à la passerelle.';
    case 400: return 'Les informations envoyées sont invalides.';
    case 401: return 'Votre session ou votre jeton a été refusé. Reconnectez-vous.';
    case 403: return 'Accès refusé. Vérifiez les rôles et les autorisations de votre compte.';
    case 404: return 'La ressource demandée est introuvable.';
    case 409: return 'Cette opération est en conflit avec l’état actuel des données.';
    case 502: case 503: return 'Le service est temporairement indisponible.';
    default: return 'Une erreur est survenue côté serveur. Réessayez plus tard.';
  }
}
