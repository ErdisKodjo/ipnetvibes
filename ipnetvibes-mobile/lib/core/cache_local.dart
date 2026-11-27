import 'dart:convert';

import 'package:shared_preferences/shared_preferences.dart';

/// Cache local minimal pour la consultation hors ligne (risque R07).
///
/// Stocke les réponses JSON des écrans clés (fil, cours, emploi du temps,
/// conversations, notifications) sous forme brute dans SharedPreferences.
/// La reconnexion remplace l'entrée ; l'écran sert le cache si l'API
/// est injoignable et affiche une bannière « données hors ligne ».
class CacheLocal {
  static const _prefixe = 'ipnet.cache.';

  Future<void> ecrire(String cle, dynamic donnees) async {
    try {
      final prefs = await SharedPreferences.getInstance();
      await prefs.setString('$_prefixe$cle', jsonEncode(donnees));
    } catch (_) {
      // Le cache est un confort, jamais un point de blocage.
    }
  }

  Future<dynamic> lire(String cle) async {
    try {
      final prefs = await SharedPreferences.getInstance();
      final brute = prefs.getString('$_prefixe$cle');
      if (brute == null) return null;
      return jsonDecode(brute);
    } catch (_) {
      return null;
    }
  }

  Future<void> effacer() async {
    try {
      final prefs = await SharedPreferences.getInstance();
      final cles = prefs.getKeys().where((c) => c.startsWith(_prefixe));
      for (final cle in cles) {
        await prefs.remove(cle);
      }
    } catch (_) {}
  }
}
