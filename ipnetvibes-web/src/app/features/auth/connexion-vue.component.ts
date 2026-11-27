import { ChangeDetectionStrategy, Component, input, output } from '@angular/core';
import { FormGroup, ReactiveFormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { BoutonComponent } from '../../shared/ui/bouton.component';
import { CarteComponent } from '../../shared/ui/carte.component';

@Component({
  selector: 'app-connexion-vue',
  changeDetection: ChangeDetectionStrategy.OnPush,
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink, BoutonComponent, CarteComponent],
  templateUrl: './connexion-vue.component.html',
  styleUrl: './auth.css'
})
export class ConnexionVueComponent {
  readonly form = input.required<FormGroup>();
  readonly erreur = input('');
  readonly enCours = input(false);
  readonly envoyer = output<void>();
}
