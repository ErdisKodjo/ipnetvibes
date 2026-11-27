import 'package:flutter_test/flutter_test.dart';
import 'package:ipnetvibes_mobile/core/routage_push.dart';

void main() {
  test('smoke routage push', () {
    expect(ongletPourTypeNotification('MESSAGE'), 2);
  });
}
