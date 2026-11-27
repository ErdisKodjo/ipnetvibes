import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { catchError, finalize, throwError } from 'rxjs';
import { messageApi } from './message-api';
import { RetourService } from './retour.service';
import { ENTETE_SUIVI } from './suivi.interceptor';

const ECRITURES = new Set(['POST', 'PUT', 'PATCH', 'DELETE']);
const ANNONCES = new Set([400, 403, 409, 422]);

export const retourInterceptor: HttpInterceptorFn = (req, next) => {
  const retour = inject(RetourService);
  const ecriture = ECRITURES.has(req.method);
  if (ecriture) {
    retour.commencer();
  }
  return next(req).pipe(
    finalize(() => {
      if (ecriture) {
        retour.terminer();
      }
    }),
    catchError((erreur: HttpErrorResponse) => {
      if (ANNONCES.has(erreur.status)) {
        const reference = erreur.headers?.get(ENTETE_SUIVI);
        const texte = messageApi(erreur);
        retour.annoncer(reference ? `${texte} Référence ${reference}.` : texte);
      }
      return throwError(() => erreur);
    })
  );
};
