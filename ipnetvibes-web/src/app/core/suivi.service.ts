import { Injectable } from '@angular/core';

const CLE = 'ipnet.suivi';

@Injectable({ providedIn: 'root' })
export class SuiviService {
  lire(): string | null {
    return sessionStorage.getItem(CLE);
  }

  retenir(valeur: string | null): void {
    if (valeur && /^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$/.test(valeur)) {
      sessionStorage.setItem(CLE, valeur);
    }
  }

  oublier(): void {
    sessionStorage.removeItem(CLE);
  }
}
