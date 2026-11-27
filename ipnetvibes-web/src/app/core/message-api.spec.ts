import { HttpErrorResponse } from '@angular/common/http';
import { messageApi } from './message-api';

describe('messageApi', () => {
  it('reprend le message renvoyé par l\'API', () => {
    const erreur = new HttpErrorResponse({ error: { message: 'Compte suspendu' }, status: 403 });
    expect(messageApi(erreur)).toBe('Compte suspendu');
  });

  it('signale un serveur injoignable', () => {
    const erreur = new HttpErrorResponse({ status: 0, error: null });
    expect(messageApi(erreur)).toBe('Le serveur est injoignable.');
  });

  it('donne une phrase de repli', () => {
    expect(messageApi(new Error('autre'))).toBe('L\'opération a échoué.');
  });
});
