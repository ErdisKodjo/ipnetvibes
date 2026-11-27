import { ChangeDetectionStrategy, Component, DestroyRef, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { Subscription, interval } from 'rxjs';
import { AdminService, Annonce } from '../../core/admin.service';
import { EtablissementService } from '../../core/etablissement.service';
import { NotificationService } from '../../core/notification.service';
import { SessionService } from '../../core/session.service';
import { CoqueVueComponent } from './coque-vue.component';

@Component({
  changeDetection: ChangeDetectionStrategy.OnPush,
  selector: 'app-coque',
  standalone: true,
  imports: [CoqueVueComponent],
  templateUrl: './coque.component.html'
})
export class CoqueComponent {
  private readonly session = inject(SessionService);
  private readonly notifications = inject(NotificationService);
  private readonly etablissement = inject(EtablissementService);
  private readonly admin = inject(AdminService);
  private readonly router = inject(Router);
  readonly nonLues = this.notifications.nonLues;
  readonly nom = this.etablissement.nom;
  readonly annee = this.etablissement.annee;
  readonly bannieres = signal<Annonce[]>([]);
  private masquees = new Set<string>();
  private readonly arret = new AbortController();
  private repli: Subscription | null = null;
  private depuis = new Date().toISOString();

  constructor() {
    inject(DestroyRef).onDestroy(() => {
      this.arret.abort();
      this.repli?.unsubscribe();
    });
    this.compter();
    this.etablissement.charger().subscribe({ error: () => undefined });
    this.chargerAnnonces();
    this.ecouter();
  }

  fermerAnnonce(id: string): void {
    this.masquees.add(id);
    this.bannieres.update(liste => liste.filter(annonce => annonce.publicId !== id));
  }

  sortir(): void {
    this.session.deconnecter().subscribe({
      next: () => this.router.navigateByUrl('/connexion'),
      error: () => {
        this.session.oublier();
        this.router.navigateByUrl('/connexion');
      }
    });
  }

  staff(): boolean {
    const role = this.session.lire()?.role;
    return role === 'ADMINISTRATEUR' || role === 'ADMINISTRATIF';
  }

  administrateur(): boolean {
    return this.session.lire()?.role === 'ADMINISTRATEUR';
  }

  parent(): boolean {
    return this.session.lire()?.role === 'PARENT';
  }

  private chargerAnnonces(): void {
    this.admin.annonces().subscribe({
      next: liste => this.bannieres.set(liste.filter(annonce => annonce.prioritaire && !this.masquees.has(annonce.publicId))),
      error: () => undefined
    });
  }

  private compter(): void {
    this.notifications.lister(0, 20).subscribe({ error: () => undefined });
  }

  private ecouter(): void {
    if (this.arret.signal.aborted) {
      return;
    }
    this.notifications.flux(() => this.depuis, this.arret.signal).subscribe({
      next: notification => {
        this.depuis = notification.creeLe;
        this.notifications.canal.set('direct');
        this.notifications.nonLues.update(nombre => nombre + 1);
        this.notifications.arrivee.update(nombre => nombre + 1);
        if (notification.type === 'ANNONCE') {
          this.chargerAnnonces();
        }
      },
      error: () => this.basculer(),
      complete: () => this.ecouter()
    });
  }

  private basculer(): void {
    if (this.arret.signal.aborted) {
      return;
    }
    this.notifications.canal.set('repli');
    this.repli?.unsubscribe();
    this.repli = interval(30000).subscribe(() => this.compter());
    setTimeout(() => {
      this.repli?.unsubscribe();
      this.ecouter();
    }, 8000);
  }
}
