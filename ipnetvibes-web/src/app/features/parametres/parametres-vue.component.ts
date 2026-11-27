import { ChangeDetectionStrategy, Component, input, output } from '@angular/core';
import { FormGroup, ReactiveFormsModule } from '@angular/forms';
import { BoutonComponent } from '../../shared/ui/bouton.component';

@Component({
  selector: 'app-parametres-vue',
  changeDetection: ChangeDetectionStrategy.OnPush,
  standalone: true,
  imports: [ReactiveFormsModule, BoutonComponent],
  templateUrl: './parametres-vue.component.html',
  styleUrl: './parametres.css'
})
export class ParametresVueComponent {
  readonly preferences = input.required<FormGroup>();
  readonly message = input('');
  readonly erreur = input('');
  readonly enregistrer = output<void>();
}
