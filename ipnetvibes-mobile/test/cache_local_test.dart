import 'package:flutter_test/flutter_test.dart';
import 'package:shared_preferences/shared_preferences.dart';

import 'package:ipnetvibes_mobile/core/cache_local.dart';

void main() {
  // SharedPreferences nécessite l'initialisation Flutter et des valeurs
  // factices pour tourner hors plateforme réelle.
  TestWidgetsFlutterBinding.ensureInitialized();
  setUp(() => SharedPreferences.setMockInitialValues({}));

  group('CacheLocal (R07 — consultation hors ligne)', () {
    test('écrit puis relit une payload JSON', () async {
      final cache = CacheLocal();
      await cache.ecrire('fil', {
        'contenu': [
          {'publicId': 'p1', 'texte': 'Bonjour'}
        ],
        'page': 0,
        'taille': 10,
        'total': 1,
      });
      final lu = await cache.lire('fil');
      expect(lu, isA<Map<String, dynamic>>());
      expect((lu as Map<String, dynamic>)['total'], 1);
    });

    test('retourne null pour une clé absente', () async {
      final cache = CacheLocal();
      expect(await cache.lire('cle-inexistante'), isNull);
    });

    test('effacer ne laisse aucune entrée ipnet.cache', () async {
      final cache = CacheLocal();
      await cache.ecrire('cours', [{'publicId': 'c1'}]);
      await cache.ecrire('seances', []);
      await cache.effacer();
      expect(await cache.lire('cours'), isNull);
      expect(await cache.lire('seances'), isNull);
    });
  });
}
