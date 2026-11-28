import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { AdminService } from './admin.service';

describe('AdminService', () => {
  let admin: AdminService;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()]
    });
    admin = TestBed.inject(AdminService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('envoie une invitation', () => {
    admin.inviter('ada@ipnet.local', 'ETUDIANT', null).subscribe(reponse => {
      expect(reponse.token).toBe('jeton-1');
    });
    const requete = http.expectOne('http://localhost:8081/api/v1/auth/invitations');
    expect(requete.request.body).toEqual({
      email: 'ada@ipnet.local',
      role: 'ETUDIANT',
      filiereId: null,
      groupeId: null
    });
    requete.flush({ token: 'jeton-1', message: 'Invitation valable 7 jours' });
  });

  it('envoie une invitation avec filière', () => {
    admin.inviter('esi@ipnet.local', 'ETUDIANT', 'filiere-1').subscribe();
    const requete = http.expectOne('http://localhost:8081/api/v1/auth/invitations');
    expect(requete.request.body).toEqual({
      email: 'esi@ipnet.local',
      role: 'ETUDIANT',
      filiereId: 'filiere-1',
      groupeId: null
    });
    requete.flush({ token: 'jeton-2', message: 'Invitation valable 7 jours' });
  });

  it('importe un fichier CSV', () => {
    admin.importer(new File(['email'], 'comptes.csv', { type: 'text/csv' })).subscribe(rapport => {
      expect(rapport.reussites).toBe(1);
    });
    const requete = http.expectOne('http://localhost:8081/api/v1/imports/comptes');
    expect(requete.request.body instanceof FormData).toBeTrue();
    requete.flush({ lignes: [], reussites: 1, erreurs: 0 });
  });

  it('gère l\'établissement : annonces, filières, groupes', () => {
    admin.annonces().subscribe();
    http.expectOne('http://localhost:8081/api/v1/annonces').flush([]);

    admin.publierAnnonce({ titre: 'Fermeture', message: 'Vendredi', prioritaire: true, role: null, filiereId: null, groupeId: null }).subscribe();
    const annonce = http.expectOne('http://localhost:8081/api/v1/annonces');
    expect(annonce.request.method).toBe('POST');
    annonce.flush({});

    admin.filieres().subscribe();
    http.expectOne('http://localhost:8081/api/v1/filieres').flush([]);

    admin.creerFiliere('Réseaux', 'Licence 2').subscribe();
    const filiere = http.expectOne('http://localhost:8081/api/v1/filieres');
    expect(filiere.request.body).toEqual({ nom: 'Réseaux', niveau: 'Licence 2' });
    filiere.flush({});

    admin.creerGroupe('GL-A', 'filiere-1').subscribe();
    const groupe = http.expectOne('http://localhost:8081/api/v1/groupes');
    expect(groupe.request.body).toEqual({ nom: 'GL-A', filiereId: 'filiere-1' });
    groupe.flush({});
  });

  it('suspend et réactive un compte', () => {
    admin.suspendre('compte-1').subscribe();
    http.expectOne('http://localhost:8081/api/v1/comptes/compte-1/suspension').flush(null);

    admin.activer('compte-1').subscribe();
    http.expectOne('http://localhost:8081/api/v1/comptes/compte-1/activation').flush(null);
  });

  it('modère : signalements, prise en charge, sanction', () => {
    admin.signalements().subscribe();
    http.expectOne('http://localhost:8081/api/v1/signalements').flush([]);

    admin.prendre('signalement-1').subscribe();
    http.expectOne('http://localhost:8081/api/v1/signalements/signalement-1/prise-en-charge').flush({});

    admin.sanctionner('signalement-1', 'AVERTISSEMENT', null).subscribe();
    const sanction = http.expectOne('http://localhost:8081/api/v1/signalements/signalement-1/sanctions');
    expect(sanction.request.body).toEqual({ type: 'AVERTISSEMENT', dureeHeures: null });
    sanction.flush({});

    admin.sanctionner('signalement-1', 'SUSPENSION', 48).subscribe();
    const suspension = http.expectOne('http://localhost:8081/api/v1/signalements/signalement-1/sanctions');
    expect(suspension.request.body).toEqual({ type: 'SUSPENSION', dureeHeures: 48 });
    suspension.flush({});
  });

  it('consulte l\'audit paginé et lie un parent à un étudiant', () => {
    admin.audit(2, 20).subscribe();
    http.expectOne((requete) =>
      requete.url === 'http://localhost:8081/api/v1/audit'
      && requete.params.get('page') === '2' && requete.params.get('size') === '20')
      .flush({ contenu: [], page: 2, taille: 20, total: 0 });

    admin.lierParent('parent-1', 'etudiant-1').subscribe();
    const lien = http.expectOne('http://localhost:8081/api/v1/liens-parent');
    expect(lien.request.body).toEqual({ parentId: 'parent-1', etudiantId: 'etudiant-1' });
    lien.flush(null);
  });
});
