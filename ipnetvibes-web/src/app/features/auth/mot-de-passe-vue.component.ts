import { ChangeDetectionStrategy, Component, input, output } from '@angular/core';
import { FormGroup, ReactiveFormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { BoutonComponent } from '../../shared/ui/bouton.component';
import { CarteComponent } from '../../shared/ui/carte.component';

@Component({
  selector: 'app-mot-de-passe-vue',
  changeDetection: ChangeDetectionStrategy.OnPush,
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink, BoutonComponent, CarteComponent],
  templateUrl: './mot-de-passe-vue.component.html',
  styleUrl: './auth.css'
})
export class MotDePasseVueComponent {
  readonly demande = input.required<FormGroup>();
  readonly reset = input.required<FormGroup>();
  readonly message = input('');
  readonly erreur = input('');
  readonly enCours = input(false);
  readonly demander = output<void>();
  readonly reinitialiser = output<void>();
}
