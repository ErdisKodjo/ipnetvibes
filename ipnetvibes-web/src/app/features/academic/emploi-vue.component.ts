import { ChangeDetectionStrategy, Component, input, output } from '@angular/core';
import { FormGroup, ReactiveFormsModule } from '@angular/forms';
import { BoutonComponent } from '../../shared/ui/bouton.component';
import { Cours, Enfant, LigneAppel, Seance } from '../../core/academic.service';

@Component({
  selector: 'app-emploi-vue',
  changeDetection: ChangeDetectionStrategy.OnPush,
  standalone: true,
  imports: [ReactiveFormsModule, BoutonComponent],
  templateUrl: './emploi-vue.component.html',
  styleUrl: './academic.css'
})
export class EmploiVueComponent {
  readonly parent = input(false);
  readonly enseignant = input(false);
  readonly enfants = input<Enfant[]>([]);
  readonly enfantId = input('');
  readonly message = input('');
  readonly erreur = input('');
  readonly form = input.required<FormGroup>();
  readonly cours = input<Cours[]>([]);
  readonly filiereId = input('');
  readonly seances = input<Seance[]>([]);
  readonly appel = input<string | null>(null);
  readonly lignes = input<LigneAppel[]>([]);
  readonly jourAppel = input('');
  readonly choisirEnfant = output<string>();
  readonly planifier = output<void>();
  readonly changerCours = output<void>();
  readonly telecharger = output<void>();
  readonly ouvrirAppel = output<Seance>();
  readonly choisirJour = output<Event>();
  readonly cocher = output<{ ligne: LigneAppel; evenement: Event }>();
  readonly enregistrerAppel = output<void>();
}
