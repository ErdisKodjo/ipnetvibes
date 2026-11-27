import 'dart:async';
import 'dart:convert';

import 'package:http/http.dart' as http;

import 'api_client.dart';

/// Signal temps réel de messagerie (`SignauxMessagerie.TempsReel`).
/// Types émis par le backend : MESSAGE, LECTURE, SAISIE.
class SignalMessage {
  final String type;
  final String? conversationId;
  final String? auteurId;
  final String? texte;
  final DateTime horodatage;

  SignalMessage({required this.type, this.conversationId, this.auteurId, this.texte, required this.horodatage});

  static SignalMessage depuisJson(Map<String, dynamic> json) => SignalMessage(
        type: json['type'] as String,
        conversationId: json['conversationId'] as String?,
        auteurId: json['auteurId'] as String?,
        texte: json['texte'] as String?,
        horodatage: DateTime.parse(json['horodatage'] as String),
      );
}

/// Notification poussée en temps réel (`BusNotifications.Signal`).
class SignalNotification {
  final String id;
  final String type;
  final String titre;
  final String corps;
  final DateTime creeLe;

  SignalNotification({required this.id, required this.type, required this.titre, required this.corps, required this.creeLe});

  static SignalNotification depuisJson(Map<String, dynamic> json) => SignalNotification(
        id: json['publicId'] as String,
        type: json['type'] as String,
        titre: json['titre'] as String,
        corps: json['corps'] as String,
        creeLe: DateTime.parse(json['creeLe'] as String),
      );
}

/// Client des flux temps réel (SSE) avec repli par sondage court.
///
/// Le backend expose deux flux `text/event-stream` : `/conversations/flux`
/// (signaux MESSAGE / LECTURE / SAISIE) et `/notifications/flux`
/// (notifications in-app). Si le canal direct échoue ou se coupe, la classe
/// bascule sur les endpoints de repli `/temps-reel` (phase 4 du plan backend :
/// « repli possible vers un rafraîchissement court si le canal temps réel
/// échoue »), puis retente le flux direct périodiquement.
class FluxTempsReel {
  final ApiClient api;
  final Duration intervalleSondage;

  http.Client? _client;
  bool _ferme = false;
  // Curseurs distincts : les signaux messagerie et les notifications ont
  // des horodatages indépendants ; un curseur commun sauterait des signaux.
  DateTime _depuisMessages = DateTime.now().toUtc();
  DateTime _depuisNotifications = DateTime.now().toUtc();

  /// Flux de signaux de messagerie vers l'interface.
  final _signaux = StreamController<SignalMessage>.broadcast();
  Stream<SignalMessage> get signaux => _signaux.stream;

  /// Flux de notifications vers l'interface.
  final _notifications = StreamController<SignalNotification>.broadcast();
  Stream<SignalNotification> get notifications => _notifications.stream;

  /// Indique si le canal direct (SSE) est actif ; utile pour l'interface.
  final _direct = StreamController<bool>.broadcast();
  Stream<bool> get direct => _direct.stream;

  FluxTempsReel({required this.api, this.intervalleSondage = const Duration(seconds: 15)});

  /// Ouvre les deux flux (messagerie + notifications).
  void demarrer() {
    _brancherMessages();
    _brancherNotifications();
  }

  // ─── Messagerie ───────────────────────────────────────────────────

  Future<void> _brancherMessages() async {
    if (_ferme || _branchementMessagesEnCours) return;
    _branchementMessagesEnCours = true;
    try {
      final reponse = await _requeteStream('conversations/flux?depuis=${_depuisMessages.toIso8601String()}');
      if (reponse.statusCode != 200) {
        _basculerSondageMessages();
        return;
      }
      _direct.add(true);
      _arreterSondageMessages();
      await _consommer(reponse, (json) {
        final signal = SignalMessage.depuisJson(json);
        if (signal.horodatage.isAfter(_depuisMessages)) _depuisMessages = signal.horodatage;
        _signaux.add(signal);
      });
      // Connexion close par le serveur (timeout 30 min) : rebrancher.
    } catch (_) {
      // ignore : bascule ci-dessous
    } finally {
      _branchementMessagesEnCours = false;
    }
    if (_ferme) return;
    _basculerSondageMessages();
  }

  void _basculerSondageMessages() {
    _direct.add(false);
    _sondageMessages ??= Timer.periodic(intervalleSondage, (_) {
      _sonderMessages();
      // Retenter régulièrement le canal direct : le sondage n'est qu'un
      // repli, pas un état permanent (phase 4 du plan backend).
      if (!_ferme) _brancherMessages();
    });
    _sonderMessages(); // immédiat, puis périodique
  }

  Timer? _sondageMessages;
  bool _branchementMessagesEnCours = false;

  void _arreterSondageMessages() {
    _sondageMessages?.cancel();
    _sondageMessages = null; // permettre à ??= de recréer le timer plus tard
  }

  Future<void> _sonderMessages() async {
    if (_ferme) return;
    try {
      final brut = await api.get('conversations/temps-reel', parametres: {'depuis': _depuisMessages.toIso8601String()});
      for (final element in brut as List) {
        final signal = SignalMessage.depuisJson(element as Map<String, dynamic>);
        if (signal.horodatage.isAfter(_depuisMessages)) _depuisMessages = signal.horodatage;
        _signaux.add(signal);
      }
    } catch (_) {
      // Hors ligne : le prochain cycle réessaye.
    }
  }

  // ─── Notifications ────────────────────────────────────────────────

  Future<void> _brancherNotifications() async {
    if (_ferme || _branchementNotificationsEnCours) return;
    _branchementNotificationsEnCours = true;
    try {
      final reponse = await _requeteStream('notifications/flux?depuis=${_depuisNotifications.toIso8601String()}');
      if (reponse.statusCode != 200) {
        _basculerSondageNotifications();
        return;
      }
      _arretSondageNotifications();
      await _consommer(reponse, (json) {
        final signal = SignalNotification.depuisJson(json);
        if (signal.creeLe.isAfter(_depuisNotifications)) _depuisNotifications = signal.creeLe;
        _notifications.add(signal);
      });
    } catch (_) {
      // ignore : bascule ci-dessous
    } finally {
      _branchementNotificationsEnCours = false;
    }
    if (_ferme) return;
    _basculerSondageNotifications();
  }

  Timer? _sondageNotifications;
  bool _branchementNotificationsEnCours = false;

  void _basculerSondageNotifications() {
    _direct.add(false);
    _sondageNotifications ??= Timer.periodic(intervalleSondage, (_) {
      _sonderNotifications();
      if (!_ferme) _brancherNotifications();
    });
    _sonderNotifications();
  }

  void _arretSondageNotifications() {
    _sondageNotifications?.cancel();
    _sondageNotifications = null; // permettre à ??= de recréer le timer plus tard
  }

  Future<void> _sonderNotifications() async {
    if (_ferme) return;
    try {
      final brut = await api.get('notifications/temps-reel', parametres: {'depuis': _depuisNotifications.toIso8601String()});
      for (final element in brut as List) {
        final signal = SignalNotification.depuisJson(element as Map<String, dynamic>);
        if (signal.creeLe.isAfter(_depuisNotifications)) _depuisNotifications = signal.creeLe;
        _notifications.add(signal);
      }
    } catch (_) {}
  }

  // ─── Cœur SSE ─────────────────────────────────────────────────────

  /// Requête GET en streaming : conserve le jeton à jour et rejoue une
  /// fois sur 401 (le flux ne passe pas par `_requete` du client API).
  Future<http.StreamedResponse> _requeteStream(String chemin) async {
    _client ??= http.Client();
    final requete = http.Request('GET', Uri.parse('${api.baseUrl}/$chemin'))
      ..headers['Accept'] = 'text/event-stream'
      ..headers['Authorization'] = 'Bearer ${api.jetonAcces}';
    var reponse = await _client!.send(requete);
    if (reponse.statusCode == 401) {
      await api.rafraichir();
      requete.headers['Authorization'] = 'Bearer ${api.jetonAcces}';
      reponse = await _client!.send(requete);
    }
    return reponse;
  }

  /// Consomme un flux SSE : découpe les blocs sur ligne vide, extrait les
  /// champs `data:`, décode le JSON et le pousse dans [emetteur].
  Future<void> _consommer(http.StreamedResponse reponse, void Function(Map<String, dynamic>) emetteur) async {
    var tampon = '';
    await for (final morceau in reponse.stream.transform(utf8.decoder)) {
      if (_ferme) return;
      tampon += morceau;
      while (true) {
        final coupe = tampon.indexOf('\n\n');
        if (coupe < 0) break;
        final bloc = tampon.substring(0, coupe);
        tampon = tampon.substring(coupe + 2);
        final data = bloc
            .split('\n')
            .where((ligne) => ligne.startsWith('data:'))
            .map((ligne) => ligne.substring(5).trim())
            .join('');
        if (data.isEmpty || data == '{}') continue;
        try {
          emetteur(jsonDecode(data) as Map<String, dynamic>);
        } catch (_) {
          // Bloc non JSON (commentaire SSE) : ignorer.
        }
      }
    }
  }

  /// Ferme les flux et libère les ressources.
  void fermer() {
    _ferme = true;
    _arreterSondageMessages();
    _arretSondageNotifications();
    _client?.close();
    _signaux.close();
    _notifications.close();
    _direct.close();
  }
}
