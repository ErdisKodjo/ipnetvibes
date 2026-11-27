import { Injectable, inject, signal } from '@angular/core';

const CLE = 'ipnet.theme';

/**
 * Thème de l'interface : clair par défaut, mode sombre optionnel.
 * Le choix est mémorisé localement (localStorage) et appliqué
 * via l'attribut data-theme sur <html>, avec repli sur la
 * préférence système prefers-color-scheme.
 */
@Injectable({ providedIn: 'root' })
export class ThemeService {
  readonly sombre = signal(this.lireInitial());

  constructor() {
    this.appliquer();
  }

  basculer(): void {
    this.sombre.update(valeur => !valeur);
    localStorage.setItem(CLE, this.sombre() ? 'sombre' : 'clair');
    this.appliquer();
  }

  private appliquer(): void {
    document.documentElement.dataset['theme'] = this.sombre() ? 'sombre' : 'clair';
  }

  private lireInitial(): boolean {
    const stocke = localStorage.getItem(CLE);
    if (stocke === 'sombre') {
      return true;
    }
    if (stocke === 'clair') {
      return false;
    }
    return window.matchMedia?.('(prefers-color-scheme: dark)').matches ?? false;
  }
}
