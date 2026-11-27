import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { catchError, switchMap, throwError } from 'rxjs';
import { SessionService } from './session.service';

export const authInterceptor: HttpInterceptorFn = (req, next) => {
  const session = inject(SessionService);
  const jeton = session.lire()?.accessToken;
  const authed = jeton ? req.clone({ setHeaders: { Authorization: `Bearer ${jeton}` } }) : req;
  if (req.url.includes('/auth/')) {
    return next(authed);
  }
  return next(authed).pipe(
    catchError((erreur: HttpErrorResponse) => {
      if (erreur.status !== 401 || !session.lire()) {
        return throwError(() => erreur);
      }
      return session.rafraichir().pipe(
        switchMap(nouvelle => next(req.clone({ setHeaders: { Authorization: `Bearer ${nouvelle.accessToken}` } }))),
        catchError(echec => {
          session.oublier();
          return throwError(() => echec);
        })
      );
    })
  );
};
