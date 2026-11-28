import { SegmentsTextePipe } from './segments-texte.pipe';

describe('SegmentsTextePipe (A6)', () => {
  const pipe = new SegmentsTextePipe();

  it('découpe un texte avec mention et hashtag', () => {
    const segments = pipe.transform('Bravo @Awa.Diallo pour le tournoi #sport de fin d\'année');
    expect(segments).toEqual([
      { genre: 'texte', valeur: 'Bravo ' },
      { genre: 'mention', valeur: '@Awa.Diallo' },
      { genre: 'texte', valeur: ' pour le tournoi ' },
      { genre: 'hashtag', valeur: '#sport' },
      { genre: 'texte', valeur: ' de fin d\'année' }
    ]);
  });

  it('rend un texte plein sans segments spéciaux', () => {
    expect(pipe.transform('Une publication simple')).toEqual([
      { genre: 'texte', valeur: 'Une publication simple' }
    ]);
  });

  it('rend rien pour un texte absent', () => {
    expect(pipe.transform(null)).toEqual([]);
    expect(pipe.transform(undefined)).toEqual([]);
    expect(pipe.transform('')).toEqual([]);
  });

  it('traite plusieurs hashtags dans le même texte', () => {
    const segments = pipe.transform('#robotique et #sport ce week-end');
    expect(segments.filter(s => s.genre === 'hashtag').map(s => s.valeur))
      .toEqual(['#robotique', '#sport']);
  });

  it('ignore une arobase seule et un dièse seul', () => {
    const segments = pipe.transform('écris @ ou # tout court');
    expect(segments.every(s => s.genre === 'texte')).toBeTrue();
  });
});
