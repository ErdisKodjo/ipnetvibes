import 'package:flutter_test/flutter_test.dart';

import 'package:ipnetvibes_mobile/core/modeles.dart';

void main() {
  group('PageApi', () {
    test('parse une page et détecte la suite', () {
      final json = {
        'contenu': [
          {'publicId': 'p1', 'auteurId': 'a1', 'texte': 'Bonjour le campus', 'visibilite': 'ETABLISSEMENT', 'creeLe': '2026-11-27T10:00:00Z'},
        ],
        'page': 0,
        'taille': 10,
        'total': 25,
      };
      final page = PageApi.depuis(json, Publication.depuis);
      expect(page.contenu, hasLength(1));
      expect(page.contenu.first.texte, 'Bonjour le campus');
      expect(page.aUneSuite, isTrue, reason: '25 éléments sur des pages de 10 → il reste des pages');
    });

    test('dernière page : plus de suite', () {
      final json = {
        'contenu': [],
        'page': 2,
        'taille': 10,
        'total': 25,
      };
      final page = PageApi.depuis(json, (_) => throw StateError('pas appelé'));
      expect(page.aUneSuite, isFalse);
    });
  });

  group('Publication', () {
    test('parse les champs ISO 8601', () {
      final p = Publication.depuis({
        'publicId': 'p1',
        'auteurId': 'a1',
        'texte': 'Sortie pédagogique vendredi',
        'visibilite': 'FILIERE',
        'creeLe': '2026-11-27T08:30:00Z',
      });
      expect(p.visibilite, 'FILIERE');
      expect(p.creeLe.isUtc, isTrue);
      expect(p.creeLe.year, 2026);
    });
  });

  group('Devoir', () {
    test('statut A_RENDRE détecté et champs null tolérés', () {
      final d = Devoir.depuis({
        'publicId': 'd1',
        'titre': 'TP Réseaux',
        'consigne': null,
        'dateLimite': '2026-12-01T23:59:00Z',
        'bareme': 20,
        'autoriseRetard': true,
        'statut': 'A_RENDRE',
        'horodatage': null,
      });
      expect(d.aRendre, isTrue);
      expect(d.consigne, '');
      expect(d.bareme, '20');
      expect(d.autoriseRetard, isTrue);
    });

    test('statut RENDU : plus à rendre', () {
      final d = Devoir.depuis({
        'publicId': 'd2',
        'titre': 'DM Maths',
        'consigne': 'Exercices 1 à 5',
        'statut': 'RENDU',
      });
      expect(d.aRendre, isFalse);
    });
  });

  group('Seance', () {
    test('heure LocalTime HH:MM:SS tronquée en HH:MM', () {
      final s = Seance.depuis({
        'publicId': 's1',
        'salle': 'B102',
        'jour': 'LUNDI',
        'heureDebut': '08:00:00',
        'heureFin': '10:00:00',
      });
      expect(s.heureDebut, '08:00');
      expect(s.heureFin, '10:00');
      expect(s.indexJour, 0);
    });
  });

  group('Message', () {
    test('pièce jointe détectée', () {
      final m = Message.depuis({
        'publicId': 'm1',
        'auteurId': 'a1',
        'texte': null,
        'nomFichier': 'rapport.pdf',
        'envoyeLe': '2026-11-27T09:00:00Z',
        'lu': true,
      });
      expect(m.avecFichier, isTrue);
    });

    test('sans pièce jointe', () {
      final m = Message.depuis({
        'publicId': 'm2',
        'auteurId': 'a1',
        'texte': 'Salut !',
        'nomFichier': null,
        'envoyeLe': '2026-11-27T09:05:00Z',
        'lu': false,
      });
      expect(m.avecFichier, isFalse);
    });
  });

  group('Profil', () {
    test('nom complet et filière optionnelle', () {
      final p = Profil.depuis({
        'publicId': 'u1',
        'email': 'aida@ipnet.local',
        'nom': 'Koffi',
        'prenom': 'Aïda',
        'role': 'ETUDIANT',
        'filiereId': null,
      });
      expect(p.nomComplet, 'Aïda Koffi');
      expect(p.filiereId, isNull);
    });
  });
}
