import 'dart:convert';

import 'package:flutter_test/flutter_test.dart';

import 'package:ipnetvibes_mobile/core/flux_temps_reel.dart';

void main() {
  group('SignalMessage (SSE messagerie)', () {
    test('parse un signal MESSAGE du backend', () {
      final signal = SignalMessage.depuisJson({
        'type': 'MESSAGE',
        'destinataireId': 'u1',
        'conversationId': 'c1',
        'auteurId': 'u2',
        'texte': 'Salut, ça dit un groupe de travail ?',
        'horodatage': '2026-11-27T10:30:00Z',
      });
      expect(signal.type, 'MESSAGE');
      expect(signal.conversationId, 'c1');
      expect(signal.auteurId, 'u2');
      expect(signal.texte, contains('groupe'));
      expect(signal.horodatage.isUtc, isTrue);
    });

    test('parse un signal SAISIE sans texte', () {
      final signal = SignalMessage.depuisJson({
        'type': 'SAISIE',
        'destinataireId': 'u1',
        'conversationId': 'c1',
        'auteurId': 'u2',
        'texte': null,
        'horodatage': '2026-11-27T10:31:00Z',
      });
      expect(signal.type, 'SAISIE');
      expect(signal.texte, isNull);
    });
  });

  group('SignalNotification (SSE notifications)', () {
    test('parse une notification poussée', () {
      final signal = SignalNotification.depuisJson({
        'destinataireId': 'u1',
        'publicId': 'n1',
        'type': 'NOTE_PUBLIEE',
        'titre': 'Note publiée',
        'corps': 'Algorithmique : 16/20',
        'creeLe': '2026-11-27T09:00:00Z',
      });
      expect(signal.id, 'n1');
      expect(signal.type, 'NOTE_PUBLIEE');
      expect(signal.titre, 'Note publiée');
      expect(signal.corps, contains('16/20'));
    });
  });

  group('Format SSE du backend (SseEmitter)', () {
    // Le backend envoie : event: MESSAGE\ndata: {...json...}\n\n
    test('un bloc data: est du JSON décodable avec les champs attendus', () {
      final bloc = 'event: MESSAGE\ndata: ${jsonEncode({
        'type': 'MESSAGE',
        'destinataireId': 'u1',
        'conversationId': 'c1',
        'auteurId': 'u2',
        'texte': 'Bonjour',
        'horodatage': '2026-11-27T10:00:00Z',
      })}';
      final data = bloc
          .split('\n')
          .where((ligne) => ligne.startsWith('data:'))
          .map((ligne) => ligne.substring(5).trim())
          .join('');
      final signal = SignalMessage.depuisJson(jsonDecode(data) as Map<String, dynamic>);
      expect(signal.type, 'MESSAGE');
      expect(signal.conversationId, 'c1');
    });

    test('les blocs vides ou commentaires sont ignorés', () {
      const blocs = [': ping', 'data: {}', 'data:'];
      final utiles = blocs
          .map((bloc) => bloc
              .split('\n')
              .where((ligne) => ligne.startsWith('data:'))
              .map((ligne) => ligne.substring(5).trim())
              .join(''))
          .where((data) => data.isNotEmpty && data != '{}')
          .toList();
      expect(utiles, isEmpty);
    });
  });
}
