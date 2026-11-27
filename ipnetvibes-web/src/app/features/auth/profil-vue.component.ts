import { ChangeDetectionStrategy, Component, input, output } from '@angular/core';
import { FormGroup, ReactiveFormsModule } from '@angular/forms';
import { Profil } from '../../core/session.service';
import { BoutonComponent } from '../../shared/ui/bouton.component';

@Component({
  selector: 'app-profil-vue',
  changeDetection: ChangeDetectionStrategy.OnPush,
  standalone: true,
  imports: [ReactiveFormsModule, BoutonComponent],
  templateUrl: './profil-vue.component.html',
  styleUrl: './auth.css'
})
export class ProfilVueComponent {
  readonly profil = input<Profil | null>(null);
  readonly message = input('');
  readonly erreur = input('');
  readonly form = input.required<FormGroup>();
  readonly retrait = input.required<FormGroup>();
  readonly enregistrer = output<void>();
  readonly exporter = output<void>();
  readonly retirer = output<void>();
}
