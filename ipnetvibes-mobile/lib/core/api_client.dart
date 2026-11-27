import 'dart:async';
import 'dart:convert';

import 'package:http/http.dart' as http;
import 'package:http_parser/http_parser.dart';
import 'package:shared_preferences/shared_preferences.dart';

import 'cache_local.dart';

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
  String? _utilisateurId; // publicId du profil, chargé à la demande via GET /moi

  bool get estConnecte => _session != null;
  String? get role => _session?.role;

  /// URL de base de l'API, exposée pour les flux temps réel (SSE) qui
  /// gèrent leur propre requête HTTP en streaming.
  String get baseUrl => kApiBaseUrl;

  /// Jeton d'accès courant (null si non connecté) — utilisé par les flux.
  String? get jetonAcces => _session?.accessToken;

  /// Force un rafraîchissement du jeton (utilisé par les flux SSE sur 401).
  Future<void> rafraichir() async {
    if (_session == null) return;
    await _rafraichir();
  }

  /// Identifiant public de l'utilisateur connecté, pour distinguer ses
  /// propres publications et messages de ceux des autres membres.
  String? get utilisateurId => _utilisateurId;

  /// Charge (une seule fois) le profil de la session via `GET /moi`.
  Future<String?> chargerProfil() async {
    if (_utilisateurId != null) return _utilisateurId;
    try {
      final profil = await get('moi') as Map<String, dynamic>;
      _utilisateurId = profil['publicId'] as String?;
    } catch (_) {
      // Hors ligne ou jeton expiré : l'identifiant restera inconnu,
      // les écrans afficheront « Membre du campus ».
    }
    return _utilisateurId;
  }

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
    _utilisateurId = null;
    // Le cache contient des données de la session : ne pas les laisser
    // sur un appareil partagé (confidentialité, COM-006).
    await CacheLocal().effacer();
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

  Future<dynamic> delete(String chemin, Map<String, dynamic> corps) => _requete(() async {
        final reponse = await _http.delete(
          _uri(chemin),
          headers: _entetes(),
          body: jsonEncode(corps),
        );
        if (reponse.statusCode >= 400) {
          throw ApiException(reponse.statusCode, _message(reponse));
        }
        if (reponse.body.isEmpty) return null;
        return jsonDecode(reponse.body);
      });

  /// Envoi multipart (dépôt de devoir, pièce jointe de message, média de
  /// publication) : `POST` avec `Content-Type: multipart/form-data`.
  /// Le champ fichier s'appelle `fichier` côté API (voir contrôleurs).
  Future<dynamic> postFichier(String chemin, String nomFichier, List<int> octets,
      {String? typeMime, Map<String, String>? champs}) {
    return _requete(() async {
      final requete = http.MultipartRequest('POST', _uri(chemin))
        ..headers['Authorization'] = 'Bearer ${_session?.accessToken}'
        ..files.add(http.MultipartFile.fromBytes(
          'fichier',
          octets,
          filename: nomFichier,
          contentType: typeMime == null ? null : MediaType.parse(typeMime),
        ));
      champs?.forEach((cle, valeur) => requete.fields[cle] = valeur);
      final reponse = await _http.send(requete);
      final corps = await http.Response.fromStream(reponse);
      if (corps.statusCode >= 400) {
        throw ApiException(corps.statusCode, _message(corps));
      }
      if (corps.body.isEmpty) return null;
      return jsonDecode(corps.body);
    });
  }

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
