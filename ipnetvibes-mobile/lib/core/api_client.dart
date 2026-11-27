import 'dart:async';
import 'dart:convert';

import 'package:http/http.dart' as http;
import 'package:shared_preferences/shared_preferences.dart';

/// URL de l'API — à adapter par environnement (staging / production).
const String kApiBaseUrl = String.fromEnvironment(
  'IPNET_API_URL',
  defaultValue: 'http://10.0.2.2:8080/api/v1', // émulateur Android → localhost hôte
);

/// Session JWT renvoyée par l'API d'authentification.
class Session {
  final String accessToken;
  final String refreshToken;
  final String role;

  Session({required this.accessToken, required this.refreshToken, required this.role});

  factory Session.fromJson(Map<String, dynamic> json) => Session(
        accessToken: json['accessToken'] as String,
        refreshToken: json['refreshToken'] as String,
        role: json['role'] as String,
      );
}

/// Client HTTP de l'API IPNETVIBES.
///
/// Porte le jeton d'accès, tente un unique rafraîchissement quand il
/// expire (401), et mémorise la session localement pour la reprise au
/// démarrage et la consultation hors ligne (risque R07).
class ApiClient {
  final http.Client _http = http.Client();
  Session? _session;
  Timer? _expiration;

  bool get estConnecte => _session != null;
  String? get role => _session?.role;

  Future<bool> aUneSession() async {
    await _restaurer();
    return _session != null;
  }

  Future<Session> connecter(String email, String motDePasse) async {
    final reponse = await _post('auth/connexion', {
      'email': email,
      'motDePasse': motDePasse,
    });
    return _memoriserSession(reponse);
  }

  Future<void> deconnecter() async {
    if (_session != null) {
      // Le refresh est révocable côté serveur ; ignorer une erreur réseau.
      try {
        await _post('auth/deconnexion', {'refreshToken': _session!.refreshToken});
      } catch (_) {}
    }
    _session = null;
    final prefs = await SharedPreferences.getInstance();
    await prefs.remove('ipnet.session');
  }

  Future<dynamic> get(String chemin, {Map<String, String>? parametres}) async {
    return _requete(() => _http.get(_uri(chemin, parametres), headers: _entetes()));
  }

  Future<dynamic> post(String chemin, Map<String, dynamic> corps) => _requete(() async {
        final reponse = await _post(chemin, corps);
        return reponse;
      });

  // --- Internes ---

  Uri _uri(String chemin, [Map<String, String>? parametres]) {
    return Uri.parse('$kApiBaseUrl/$chemin').replace(queryParameters: parametres ?? {});
  }

  Map<String, String> _entetes() => {
        if (_session != null) 'Authorization': 'Bearer ${_session!.accessToken}',
        'Content-Type': 'application/json',
      };

  Future<Map<String, dynamic>> _post(String chemin, Map<String, dynamic> corps) async {
    final reponse =
        await _http.post(_uri(chemin), headers: _entetes(), body: jsonEncode(corps));
    if (reponse.statusCode >= 400) {
      throw ApiException(reponse.statusCode, _message(reponse));
    }
    return jsonDecode(reponse.body) as Map<String, dynamic>;
  }

  /// Exécute [appel] ; sur 401, tente un unique rafraîchissement puis rejoue.
  Future<dynamic> _requete(Future<dynamic> Function() appel) async {
    try {
      return await appel();
    } on ApiException catch (erreur) {
      if (erreur.code != 401 || _session == null) rethrow;
      await _rafraichir();
      return await appel();
    }
  }

  Future<void> _rafraichir() async {
    final reponse = await _post('auth/refresh', {
      'refreshToken': _session!.refreshToken,
    });
    await _memoriserSession(reponse);
  }

  Session _memoriserSession(Map<String, dynamic> json) {
    _session = Session.fromJson(json);
    final prefs = SharedPreferences.getInstance();
    prefs.then((p) => p.setString('ipnet.session', jsonEncode(json)));
    return _session!;
  }

  Future<void> _restaurer() async {
    if (_session != null) return;
    final prefs = await SharedPreferences.getInstance();
    final brute = prefs.getString('ipnet.session');
    if (brute != null) {
      try {
        _session = Session.fromJson(jsonDecode(brute) as Map<String, dynamic>);
      } catch (_) {
        await prefs.remove('ipnet.session');
      }
    }
  }
}

/// Erreur HTTP remontée à l'interface.
class ApiException implements Exception {
  final int code;
  final String message;

  ApiException(this.code, this.message);

  @override
  String toString() => message;
}

String _message(http.Response reponse) {
  try {
    final corps = jsonDecode(reponse.body) as Map<String, dynamic>;
    return corps['message'] as String? ?? 'Erreur ${reponse.statusCode}';
  } catch (_) {
    return 'Erreur ${reponse.statusCode}';
  }
}
