import { TestBed } from '@angular/core/testing';
import { BoutonComponent } from './bouton.component';
import { CarteComponent } from './carte.component';

describe('BoutonComponent', () => {
  it('désactive le bouton', () => {
    TestBed.configureTestingModule({ imports: [BoutonComponent] });
    const fixture = TestBed.createComponent(BoutonComponent);
    fixture.componentRef.setInput('desactive', true);
    fixture.detectChanges();
    const bouton = fixture.nativeElement.querySelector('button') as HTMLButtonElement;
    expect(bouton.disabled).toBeTrue();
    expect(bouton.type).toBe('submit');
    expect(bouton.classList.contains('marine')).toBeFalse();
  });

  it('rend une action marine', () => {
    TestBed.configureTestingModule({ imports: [BoutonComponent] });
    const fixture = TestBed.createComponent(BoutonComponent);
    fixture.componentRef.setInput('type', 'button');
    fixture.detectChanges();
    const bouton = fixture.nativeElement.querySelector('button') as HTMLButtonElement;
    expect(bouton.type).toBe('button');
    expect(bouton.classList.contains('marine')).toBeTrue();
  });
});

describe('CarteComponent', () => {
  it('expose un repère principal', () => {
    TestBed.configureTestingModule({ imports: [CarteComponent] });
    const fixture = TestBed.createComponent(CarteComponent);
    fixture.detectChanges();
    expect(fixture.nativeElement.querySelector('main.carte')).not.toBeNull();
  });
});
