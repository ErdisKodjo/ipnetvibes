import { DateCampusPipe } from '../../core/date-campus.pipe';
import { ChangeDetectionStrategy, Component, input, output } from '@angular/core';
import { FormGroup, ReactiveFormsModule } from '@angular/forms';
import { Annonce } from '../../core/admin.service';
import { Badge } from '../../core/badge.service';
import { Profil } from '../../core/session.service';
import { BoutonComponent } from '../../shared/ui/bouton.component';

@Component({
  selector: 'app-accueil-vue',
  changeDetection: ChangeDetectionStrategy.OnPush,
  standalone: true,
  imports: [DateCampusPipe, ReactiveFormsModule, BoutonComponent],
  templateUrl: './accueil-vue.component.html',
  styleUrl: './accueil.component.css'
})
export class AccueilVueComponent {
  readonly profil = input<Profil | null>(null);
  readonly annonces = input<Annonce[]>([]);
  readonly miens = input<Badge[]>([]);
  readonly catalogue = input<Badge[]>([]);
  readonly erreur = input('');
  readonly message = input('');
  readonly attribution = input(false);
  readonly creation = input.required<FormGroup>();
  readonly remise = input.required<FormGroup>();
  readonly creer = output<void>();
  readonly attribuer = output<void>();
}
