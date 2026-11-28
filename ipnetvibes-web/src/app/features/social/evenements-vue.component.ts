import { DateCampusPipe } from '../../core/date-campus.pipe';
import { ChangeDetectionStrategy, Component, input, output } from '@angular/core';
import { FormGroup, ReactiveFormsModule } from '@angular/forms';
import { Evenement } from '../../core/social.service';
import { BoutonComponent } from '../../shared/ui/bouton.component';

@Component({
  selector: 'app-evenements-vue',
  changeDetection: ChangeDetectionStrategy.OnPush,
  standalone: true,
  imports: [ReactiveFormsModule, DateCampusPipe, BoutonComponent],
  templateUrl: './evenements-vue.component.html',
  styleUrl: './social.css'
})
export class EvenementsVueComponent {
  readonly erreur = input('');
  readonly liste = input<Evenement[]>([]);
  readonly form = input.required<FormGroup>();
  readonly creer = output<void>();
  readonly publier = output<Evenement>();
  readonly inscrire = output<Evenement>();
  readonly cloturer = output<Evenement>();
  /** A14 — export iCal des événements publiés à venir. */
  readonly telecharger = output<void>();
}
