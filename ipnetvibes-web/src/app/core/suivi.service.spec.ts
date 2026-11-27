import { SuiviService } from './suivi.service';

describe('SuiviService', () => {
  const suivi = new SuiviService();
  const reference = '123e4567-e89b-12d3-a456-426614174000';

  afterEach(() => suivi.oublier());

  it('garde une référence UUID', () => {
    suivi.retenir(reference);
    expect(suivi.lire()).toBe(reference);
  });

  it('ignore une valeur qui n\'est pas une référence', () => {
    suivi.retenir('suivi-libre');
    expect(suivi.lire()).toBeNull();
  });

  it('efface la référence', () => {
    suivi.retenir(reference);
    suivi.oublier();
    expect(suivi.lire()).toBeNull();
  });
});
