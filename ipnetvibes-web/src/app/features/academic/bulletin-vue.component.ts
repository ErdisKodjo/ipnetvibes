import { ChangeDetectionStrategy, Component, input, output } from '@angular/core';
import { Enfant, Note } from '../../core/academic.service';
import { BoutonComponent } from '../../shared/ui/bouton.component';

export interface LigneBulletin {
  cours: string;
  code: string;
  moyenne: number | null;
  notes: Note[];
}

@Component({
  selector: 'app-bulletin-vue',
  changeDetection: ChangeDetectionStrategy.OnPush,
  standalone: true,
  imports: [BoutonComponent],
  templateUrl: './bulletin-vue.component.html',
  styleUrl: './academic.css'
})
export class BulletinVueComponent {
  readonly parent = input(false);
  readonly etudiant = input(false);
  readonly enfants = input<Enfant[]>([]);
  readonly enfantId = input('');
  readonly lignes = input<LigneBulletin[]>([]);
  readonly erreur = input('');
  readonly choisir = output<string>();
  readonly imprimer = output<void>();
}
