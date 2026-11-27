import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { CoqueVueComponent } from './coque-vue.component';

describe('CoqueVueComponent', () => {
  it('affiche la navigation campus et masque l administration', () => {
    TestBed.configureTestingModule({
      imports: [CoqueVueComponent],
      providers: [provideRouter([])]
    });
    const fixture = TestBed.createComponent(CoqueVueComponent);
    fixture.componentRef.setInput('nom', 'IPNET');
    fixture.componentRef.setInput('annee', '2026-2027');
    fixture.componentRef.setInput('nonLues', 2);
    fixture.detectChanges();
    const texte = (fixture.nativeElement as HTMLElement).textContent ?? '';
    expect(texte).toContain('IPNETVIBES');
    expect(texte).toContain('Cours');
    expect(texte).toContain('2');
    expect(texte).not.toContain('Administration');
  });
});
