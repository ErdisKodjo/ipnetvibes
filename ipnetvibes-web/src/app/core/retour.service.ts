import { Injectable, signal } from '@angular/core';

@Injectable({ providedIn: 'root' })
export class RetourService {
  readonly message = signal('');
  readonly ecritures = signal(0);
  private minuteur: ReturnType<typeof setTimeout> | null = null;

  annoncer(texte: string): void {
    this.message.set(texte);
    if (this.minuteur) {
      clearTimeout(this.minuteur);
    }
    this.minuteur = setTimeout(() => this.message.set(''), 6000);
  }

  commencer(): void {
    this.ecritures.update(nombre => nombre + 1);
  }

  terminer(): void {
    this.ecritures.update(nombre => Math.max(0, nombre - 1));
  }
}
