import { ChangeDetectionStrategy, Component } from '@angular/core';

@Component({
  selector: 'app-carte',
  changeDetection: ChangeDetectionStrategy.OnPush,
  standalone: true,
  templateUrl: './carte.component.html',
  styleUrl: './carte.component.css'
})
export class CarteComponent {}
