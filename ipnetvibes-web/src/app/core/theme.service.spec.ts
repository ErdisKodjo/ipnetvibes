import { TestBed } from '@angular/core/testing';
import { ThemeService } from './theme.service';

describe('ThemeService', () => {
  beforeEach(() => {
    localStorage.removeItem('ipnet.theme');
    document.documentElement.dataset['theme'] = '';
  });

  it('bascule entre clair et sombre et mémorise le choix', () => {
    const theme = TestBed.inject(ThemeService);
    const initial = theme.sombre();
    theme.basculer();
    expect(theme.sombre()).toBe(!initial);
    expect(document.documentElement.dataset['theme']).toBe(!initial ? 'sombre' : 'clair');
    expect(localStorage.getItem('ipnet.theme')).toBe(!initial ? 'sombre' : 'clair');

    theme.basculer();
    expect(theme.sombre()).toBe(initial);
    expect(localStorage.getItem('ipnet.theme')).toBe(initial ? 'sombre' : 'clair');
  });

  it('reprend le thème mémorisé « sombre »', () => {
    localStorage.setItem('ipnet.theme', 'sombre');
    const theme = TestBed.inject(ThemeService);
    expect(theme.sombre()).toBeTrue();
    expect(document.documentElement.dataset['theme']).toBe('sombre');
  });

  it('reprend le thème mémorisé « clair » même si le système préfère sombre', () => {
    localStorage.setItem('ipnet.theme', 'clair');
    const theme = TestBed.inject(ThemeService);
    expect(theme.sombre()).toBeFalse();
    expect(document.documentElement.dataset['theme']).toBe('clair');
  });
});
