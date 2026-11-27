import { ChangeDetectionStrategy, Component, input, output } from '@angular/core';
import { DateCampusPipe } from '../../core/date-campus.pipe';
import { Notification } from '../../core/notification.service';
import { Profil } from '../../core/session.service';
import { BoutonComponent } from '../../shared/ui/bouton.component';

@Component({
  selector: 'app-notifications-vue',
  changeDetection: ChangeDetectionStrategy.OnPush,
  standalone: true,
  imports: [DateCampusPipe, BoutonComponent],
  templateUrl: './notifications-vue.component.html',
  styleUrl: './notifications.css'
})
export class NotificationsVueComponent {
  readonly canal = input<'direct' | 'repli'>('direct');
  readonly profil = input<Profil | null>(null);
  readonly message = input('');
  readonly erreur = input('');
  readonly liste = input<Notification[]>([]);
  readonly page = input(0);
  readonly total = input(0);
  readonly ouvrir = output<Notification>();
  readonly suite = output<void>();
}
