import { ChangeDetectionStrategy, Component, input, output } from '@angular/core';
import { FormGroup, ReactiveFormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { BoutonComponent } from '../../shared/ui/bouton.component';
import { Filiere } from '../../core/admin.service';
import { Cours } from '../../core/academic.service';

@Component({
  selector: 'app-cours-vue',
  changeDetection: ChangeDetectionStrategy.OnPush,
  standalone: true,
  imports: [RouterLink, ReactiveFormsModule, BoutonComponent],
  templateUrl: './cours-vue.component.html',
  styleUrl: './academic.css'
})
export class CoursVueComponent {
  readonly message = input('');
  readonly erreur = input('');
  readonly enseignant = input(false);
  readonly form = input.required<FormGroup>();
  readonly filieres = input<Filiere[]>([]);
  readonly liste = input<Cours[]>([]);
  readonly creer = output<void>();
}
