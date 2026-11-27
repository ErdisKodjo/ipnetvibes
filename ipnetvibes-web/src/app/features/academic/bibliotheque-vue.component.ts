import { ChangeDetectionStrategy, Component, input, output } from '@angular/core';
import { FormGroup, ReactiveFormsModule } from '@angular/forms';
import { BoutonComponent } from '../../shared/ui/bouton.component';
import { Filiere } from '../../core/admin.service';
import { DocumentBibliotheque, Enfant } from '../../core/academic.service';

@Component({
  selector: 'app-bibliotheque-vue',
  changeDetection: ChangeDetectionStrategy.OnPush,
  standalone: true,
  imports: [ReactiveFormsModule, BoutonComponent],
  templateUrl: './bibliotheque-vue.component.html',
  styleUrl: './academic.css'
})
export class BibliothequeVueComponent {
  readonly message = input('');
  readonly erreur = input('');
  readonly depot = input(false);
  readonly parent = input(false);
  readonly filieres = input<Filiere[]>([]);
  readonly enfants = input<Enfant[]>([]);
  readonly filiereId = input('');
  readonly documents = input<DocumentBibliotheque[]>([]);
  readonly form = input.required<FormGroup>();
  readonly choisirFiliere = output<string>();
  readonly choisirEnfant = output<string>();
  readonly choisirFichier = output<Event>();
  readonly deposer = output<void>();
  readonly telecharger = output<DocumentBibliotheque>();
}
