import { ApplicationConfig, LOCALE_ID } from '@angular/core';
import { provideRouter } from '@angular/router';
import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { registerLocaleData } from '@angular/common';
import localeFr from '@angular/common/locales/fr';
import { routes } from './app.routes';
import { authInterceptor } from './core/auth.interceptor';
import { retourInterceptor } from './core/retour.interceptor';
import { suiviInterceptor } from './core/suivi.interceptor';

registerLocaleData(localeFr);

export const appConfig: ApplicationConfig = {
  providers: [
    provideRouter(routes),
    provideHttpClient(withInterceptors([suiviInterceptor, retourInterceptor, authInterceptor])),
    { provide: LOCALE_ID, useValue: 'fr' }
  ]
};
