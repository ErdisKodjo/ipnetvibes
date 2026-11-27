import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { provideRouter } from '@angular/router';
import { ConnexionComponent } from './connexion.component';

describe('ConnexionComponent', () => {
  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ConnexionComponent],
      providers: [provideRouter([]), provideHttpClient()]
    }).compileComponents();
  });

  it('affiche le formulaire de connexion', () => {
    const fixture = TestBed.createComponent(ConnexionComponent);
    fixture.detectChanges();
    const element = fixture.nativeElement as HTMLElement;
    expect(element.querySelector('h1')?.textContent).toContain('Connexion');
    expect(element.querySelector('button')?.textContent).toContain('Entrer');
  });

  it('reste sur place tant que le formulaire est vide', () => {
    const fixture = TestBed.createComponent(ConnexionComponent);
    fixture.detectChanges();
    const formulaire = fixture.nativeElement.querySelector('form') as HTMLFormElement;
    formulaire.dispatchEvent(new Event('submit'));
    fixture.detectChanges();
    expect(fixture.componentInstance.enCours()).toBeFalse();
    expect((fixture.nativeElement.querySelector('button') as HTMLButtonElement).textContent).toContain('Entrer');
  });
});
