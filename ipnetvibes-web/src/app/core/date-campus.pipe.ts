import { DatePipe } from '@angular/common';
import { Pipe, PipeTransform, inject } from '@angular/core';
import { EtablissementService } from './etablissement.service';

@Pipe({ name: 'dateCampus', standalone: true })
export class DateCampusPipe implements PipeTransform {
  private readonly dates = new DatePipe('fr');
  private readonly etablissement = inject(EtablissementService);

  transform(valeur: string | null | undefined, format: string): string {
    return this.dates.transform(valeur, format, this.etablissement.fuseau()) ?? '';
  }
}
