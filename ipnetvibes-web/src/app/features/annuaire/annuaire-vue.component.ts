import { ChangeDetectionStrategy, Component, input, output } from '@angular/core';
import { FormGroup, ReactiveFormsModule } from '@angular/forms';
import { Personne } from '../../core/messagerie.service';
import { BoutonComponent } from '../../shared/ui/bouton.component';

@Component({
  selector: 'app-annuaire-vue',
  changeDetection: ChangeDetectionStrategy.OnPush,
  standalone: true,
  imports: [ReactiveFormsModule, BoutonComponent],
  templateUrl: './annuaire-vue.component.html',
  styleUrl: './annuaire.css'
})
export class AnnuaireVueComponent {
  readonly form = input.required<FormGroup>();
  readonly personne = input<Personne | null>(null);
  readonly erreur = input('');
  readonly cherche = input(false);
  readonly chercher = output<void>();
}
