import { HttpErrorResponse, HttpInterceptorFn, HttpResponse } from '@angular/common/http';
import { inject } from '@angular/core';
import { tap } from 'rxjs';
import { SuiviService } from './suivi.service';

export const ENTETE_SUIVI = 'X-Correlation-Id';

export const suiviInterceptor: HttpInterceptorFn = (req, next) => {
  const suivi = inject(SuiviService);
  const connu = suivi.lire();
  const requete = connu ? req.clone({ setHeaders: { [ENTETE_SUIVI]: connu } }) : req;
  return next(requete).pipe(
    tap({
      next: reponse => {
        if (reponse instanceof HttpResponse) {
          suivi.retenir(reponse.headers.get(ENTETE_SUIVI));
        }
      },
      error: (erreur: HttpErrorResponse) => suivi.retenir(erreur.headers?.get(ENTETE_SUIVI) ?? null)
    })
  );
};
