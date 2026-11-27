import 'package:flutter_test/flutter_test.dart';
import 'package:ipnetvibes_mobile/core/routage_push.dart';

void main() {
  test('route les types métier vers les bons onglets', () {
    expect(ongletPourTypeNotification('MESSAGE'), 2);
    expect(ongletPourTypeNotification('NOTE_PUBLIEE'), 1);
    expect(ongletPourTypeNotification('RAPPEL_DEVOIR'), 1);
    expect(ongletPourTypeNotification('RAPPEL_SEANCE'), 1);
    expect(ongletPourTypeNotification('ANNONCE'), 3);
    expect(ongletPourTypeNotification('RAPPEL_EVENEMENT'), 3);
    expect(ongletPourTypeNotification(null), 3);
    expect(ongletPourTypeNotification('INCONNU'), 3);
  });
}
