import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { QuizVueComponent } from './quiz-vue.component';

describe('QuizVueComponent', () => {
  it('affiche le temps restant et le bouton de rendu', () => {
    TestBed.configureTestingModule({
      imports: [QuizVueComponent],
      providers: [provideRouter([])]
    });
    const fixture = TestBed.createComponent(QuizVueComponent);
    fixture.componentRef.setInput('etudiant', true);
    fixture.componentRef.setInput('reste', 125);
    fixture.componentRef.setInput('quiz', {
      publicId: 'quiz-1',
      titre: 'Réseaux',
      tentativesMax: 2,
      dureeMin: 10,
      questions: []
    });
    fixture.detectChanges();
    const texte = (fixture.nativeElement as HTMLElement).textContent ?? '';
    expect(texte).toContain('Réseaux');
    expect(texte).toContain('2:05');
    expect(texte).toContain('Rendre');
  });
});
