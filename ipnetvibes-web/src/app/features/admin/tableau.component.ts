import { ChangeDetectionStrategy, Component, inject, signal } from '@angular/core';
import { AdminService, Tableau } from '../../core/admin.service';
import { messageApi } from '../../core/message-api';
import { SessionService } from '../../core/session.service';
import { TableauVueComponent } from './tableau-vue.component';

@Component({
  changeDetection: ChangeDetectionStrategy.OnPush,
  selector: 'app-tableau',
  standalone: true,
  imports: [TableauVueComponent],
  templateUrl: './tableau.component.html'
})
export class TableauComponent {
  private readonly admin = inject(AdminService);
  private readonly session = inject(SessionService);

  readonly administrateur = this.session.lire()?.role === 'ADMINISTRATEUR';
  readonly chiffres = signal<Tableau | null>(null);
  readonly erreur = signal('');

  constructor() {
    if (!this.administrateur) {
      return;
    }
    this.admin.tableau().subscribe({
      next: chiffres => this.chiffres.set(chiffres),
      error: erreur => this.erreur.set(messageApi(erreur))
    });
  }
}
