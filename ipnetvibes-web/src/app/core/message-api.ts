import { HttpErrorResponse } from '@angular/common/http';

export function messageApi(erreur: unknown): string {
  if (erreur instanceof HttpErrorResponse) {
    const corps = erreur.error;
    if (corps && typeof corps.message === 'string' && corps.message.length > 0) {
      return corps.message;
    }
    if (erreur.status === 0) {
      return 'Le serveur est injoignable.';
    }
  }
  return 'L\'opération a échoué.';
}
