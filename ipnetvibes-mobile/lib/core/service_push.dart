import 'dart:async';
import 'dart:io';

import 'package:firebase_core/firebase_core.dart';
import 'package:firebase_messaging/firebase_messaging.dart';
import 'package:flutter/foundation.dart';
import 'package:flutter_local_notifications/flutter_local_notifications.dart';

import 'api_client.dart';
import 'routage_push.dart';

/// Gestion FCM : permission, jeton, enregistrement API, ouverture d'onglet.
///
/// Sans `google-services.json` / Firebase configuré, [demarrer] reste silencieux
/// (CI, émulateur nu) et le temps réel SSE continue de couvrir les notifs in-app.
class ServicePush {
  ServicePush({FirebaseMessaging? messagerie, FlutterLocalNotificationsPlugin? locales})
      : _messagerie = messagerie,
        _locales = locales ?? FlutterLocalNotificationsPlugin();

  FirebaseMessaging? _messagerie;
  final FlutterLocalNotificationsPlugin _locales;
  final _ouvertures = StreamController<int>.broadcast();
  String? _jeton;
  bool _pret = false;

  /// Flux des index d'onglet à ouvrir après un tap sur une notification.
  Stream<int> get ouvertures => _ouvertures.stream;

  String? get jeton => _jeton;

  Future<void> demarrer(ApiClient api) async {
    if (_pret) {
      await _enregistrerSiPossible(api);
      return;
    }
    try {
      if (Firebase.apps.isEmpty) {
        await Firebase.initializeApp();
      }
      _messagerie ??= FirebaseMessaging.instance;
      await _preparerCanauxLocaux();
      await _messagerie!.requestPermission(alert: true, badge: true, sound: true);
      FirebaseMessaging.onMessage.listen(_afficherPremierPlan);
      FirebaseMessaging.onMessageOpenedApp.listen(_surOuverture);
      final initiale = await _messagerie!.getInitialMessage();
      if (initiale != null) {
        _surOuverture(initiale);
      }
      _jeton = await _messagerie!.getToken();
      _messagerie!.onTokenRefresh.listen((jeton) async {
        _jeton = jeton;
        await _enregistrerSiPossible(api);
      });
      _pret = true;
      await _enregistrerSiPossible(api);
    } catch (erreur, pile) {
      debugPrint('Push FCM indisponible : $erreur\n$pile');
    }
  }

  Future<void> arreter(ApiClient api) async {
    final jeton = _jeton;
    if (jeton == null || jeton.isEmpty) return;
    try {
      await api.delete('appareils', {
        'jeton': jeton,
        'plateforme': _plateforme,
      });
    } catch (_) {
      // Déconnexion locale prioritaire ; le jeton expirera côté FCM.
    }
  }

  Future<void> _enregistrerSiPossible(ApiClient api) async {
    final jeton = _jeton;
    if (jeton == null || jeton.isEmpty || !api.estConnecte) return;
    try {
      await api.post('appareils', {
        'jeton': jeton,
        'plateforme': _plateforme,
      });
    } catch (erreur) {
      debugPrint('Enregistrement appareil push refusé : $erreur');
    }
  }

  Future<void> _preparerCanauxLocaux() async {
    const android = AndroidInitializationSettings('@mipmap/ic_launcher');
    const ios = DarwinInitializationSettings();
    await _locales.initialize(
      const InitializationSettings(android: android, iOS: ios),
      onDidReceiveNotificationResponse: (reponse) {
        final type = reponse.payload;
        _ouvertures.add(ongletPourTypeNotification(type));
      },
    );
    const canal = AndroidNotificationChannel(
      'ipnet_push',
      'IPNETVIBES',
      description: 'Notifications campus (notes, devoirs, messages, annonces)',
      importance: Importance.high,
    );
    await _locales
        .resolvePlatformSpecificImplementation<AndroidFlutterLocalNotificationsPlugin>()
        ?.createNotificationChannel(canal);
  }

  void _afficherPremierPlan(RemoteMessage message) {
    final notif = message.notification;
    final type = message.data['type'] as String? ?? '';
    final titre = notif?.title ?? message.data['titre'] as String? ?? 'IPNETVIBES';
    final corps = notif?.body ?? message.data['corps'] as String? ?? '';
    _locales.show(
      message.hashCode,
      titre,
      corps,
      const NotificationDetails(
        android: AndroidNotificationDetails(
          'ipnet_push',
          'IPNETVIBES',
          channelDescription: 'Notifications campus (notes, devoirs, messages, annonces)',
          importance: Importance.high,
          priority: Priority.high,
        ),
        iOS: DarwinNotificationDetails(),
      ),
      payload: type,
    );
  }

  void _surOuverture(RemoteMessage message) {
    final type = message.data['type'] as String?;
    _ouvertures.add(ongletPourTypeNotification(type));
  }

  String get _plateforme {
    if (kIsWeb) return 'ANDROID';
    return Platform.isIOS ? 'IOS' : 'ANDROID';
  }

  void dispose() {
    _ouvertures.close();
  }
}

/// Handler d'arrière-plan FCM — doit rester une fonction top-level.
@pragma('vm:entry-point')
Future<void> gestionnairePushArrierePlan(RemoteMessage message) async {
  // Le système affiche déjà la notification système ; rien à faire ici.
}
