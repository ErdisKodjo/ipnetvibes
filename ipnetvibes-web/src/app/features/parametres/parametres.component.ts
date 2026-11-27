import { ChangeDetectionStrategy, Component, inject, signal } from '@angular/core';
import { FormBuilder } from '@angular/forms';
import { messageApi } from '../../core/message-api';
import { NotificationService } from '../../core/notification.service';
import { ParametresVueComponent } from './parametres-vue.component';

@Component({
  changeDetection: ChangeDetectionStrategy.OnPush,
  selector: 'app-parametres',
  standalone: true,
  imports: [ParametresVueComponent],
  templateUrl: './parametres.component.html'
})
export class ParametresComponent {
  private readonly notifications = inject(NotificationService);
  private readonly fb = inject(FormBuilder);

  readonly erreur = signal('');
  readonly message = signal('');
  readonly preferences = this.fb.nonNullable.group({
    email: [true],
    push: [false],
    digest: [false]
  });

  constructor() {
    this.notifications.preferences().subscribe({
      next: prefs => this.preferences.setValue(prefs),
      error: erreur => this.erreur.set(messageApi(erreur))
    });
  }

  enregistrer(): void {
    this.message.set('');
    this.erreur.set('');
    this.notifications.enregistrer(this.preferences.getRawValue()).subscribe({
      next: prefs => {
        this.preferences.setValue(prefs);
        this.message.set('Préférences enregistrées.');
      },
      error: erreur => this.erreur.set(messageApi(erreur))
    });
  }
}
