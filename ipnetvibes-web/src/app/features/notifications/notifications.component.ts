import { ChangeDetectionStrategy, Component, effect, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { Notification, NotificationService } from '../../core/notification.service';
import { Profil, SessionService } from '../../core/session.service';
import { messageApi } from '../../core/message-api';
import { NotificationsVueComponent } from './notifications-vue.component';

@Component({
  changeDetection: ChangeDetectionStrategy.OnPush,
  selector: 'app-notifications',
  standalone: true,
  imports: [NotificationsVueComponent],
  templateUrl: './notifications.component.html'
})
export class NotificationsComponent {
  private readonly notificationsApi = inject(NotificationService);
  private readonly session = inject(SessionService);
  private readonly router = inject(Router);

  readonly profil = signal<Profil | null>(null);
  readonly liste = signal<Notification[]>([]);
  readonly page = signal(0);
  readonly total = signal(0);
  readonly erreur = signal('');
  readonly message = signal('');
  readonly canal = this.notificationsApi.canal;
  private deja = 0;

  constructor() {
    this.session.profil().subscribe({
      next: profil => this.profil.set(profil)
    });
    this.charger(0);
    effect(() => {
      const arrivee = this.notificationsApi.arrivee();
      if (arrivee !== this.deja) {
        this.deja = arrivee;
        if (arrivee > 0) {
          this.charger(0);
        }
      }
    });
  }

  ouvrir(notification: Notification): void {
    const suite = () => {
      const cible = this.cible(notification.type);
      if (cible) {
        this.router.navigateByUrl(cible);
      }
    };
    if (notification.lue) {
      suite();
      return;
    }
    this.notificationsApi.lire(notification.publicId).subscribe({
      next: lue => {
        this.liste.update(actuel => actuel.map(item => item.publicId === lue.publicId ? lue : item));
        suite();
      },
      error: erreur => this.erreur.set(messageApi(erreur))
    });
  }

  suite(): void {
    this.charger(this.page() + 1);
  }

  private charger(page: number): void {
    this.notificationsApi.lister(page).subscribe({
      next: resultat => {
        this.page.set(resultat.page);
        this.total.set(resultat.total);
        this.liste.update(actuel => page === 0 ? resultat.contenu : [...actuel, ...resultat.contenu]);
      },
      error: erreur => this.erreur.set(messageApi(erreur))
    });
  }

  private cible(type: string): string | null {
    switch (type) {
      case 'DEVOIR_RENDU':
      case 'NOTE_PUBLIEE':
      case 'RAPPEL_DEVOIR':
        return '/cours';
      case 'RAPPEL_SEANCE':
        return '/emploi';
      case 'RAPPEL_EVENEMENT':
      case 'INSCRIPTION_EVENEMENT':
        return '/evenements';
      case 'MESSAGE':
        return '/messages';
      case 'ANNONCE':
        return '/accueil';
      case 'COMMENTAIRE':
      case 'REACTION':
        return '/fil';
      default:
        return null;
    }
  }
}
