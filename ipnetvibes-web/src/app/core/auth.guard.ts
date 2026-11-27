import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { RetourService } from './retour.service';
import { SessionService } from './session.service';

export const authGuard: CanActivateFn = () => {
  const session = inject(SessionService);
  const router = inject(Router);
  return session.lire() ? true : router.createUrlTree(['/connexion']);
};

export const horsParent: CanActivateFn = () => {
  const session = inject(SessionService);
  const router = inject(Router);
  const retour = inject(RetourService);
  if (session.lire()?.role === 'PARENT') {
    retour.annoncer('Cette page est réservée au campus.');
    return router.createUrlTree(['/accueil']);
  }
  return true;
};

export const administration: CanActivateFn = () =>
  autoriser(['ADMINISTRATIF', 'ADMINISTRATEUR'], 'Cette page est réservée à l\'administration.');

export const statistiques: CanActivateFn = () =>
  autoriser(['ADMINISTRATEUR'], 'Cette page est réservée à l\'administrateur.');

function autoriser(roles: string[], message: string) {
  const session = inject(SessionService);
  const router = inject(Router);
  const retour = inject(RetourService);
  const role = session.lire()?.role;
  if (role && roles.includes(role)) {
    return true;
  }
  retour.annoncer(message);
  return router.createUrlTree(['/accueil']);
}
