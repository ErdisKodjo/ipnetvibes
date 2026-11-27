import 'package:material_ui/material_ui.dart';

import 'core/api_client.dart';
import 'ecrans/connexion_ecran.dart';
import 'ecrans/navigation_ecran.dart';

/// Point d'entrée de l'application mobile IPNETVIBES.
///
/// Navigation basse à cinq onglets (Accueil, Académique, Messagerie,
/// Notifications, Profil) une fois connecté ; écran de connexion sinon.
void main() {
  runApp(const IpnetvibesApp());
}

class IpnetvibesApp extends StatelessWidget {
  const IpnetvibesApp({super.key});

  @override
  Widget build(BuildContext context) {
    return MaterialApp(
      title: 'IPNETVIBES',
      debugShowCheckedModeBanner: false,
      theme: _themeIpnetvibes(),
      home: const _Portail(),
    );
  }

  /// Thème Material aux couleurs de la charte IPNETVIBES
  /// (marine #1F3A5F, orange #F5A623), aligné avec le web.
  ThemeData _themeIpnetvibes() {
    const marine = Color(0xFF1F3A5F);
    const orange = Color(0xFFF5A623);
    return ThemeData(
      useMaterial3: true,
      colorScheme: ColorScheme.fromSeed(
        seedColor: marine,
        primary: marine,
        secondary: orange,
      ),
      scaffoldBackgroundColor: const Color(0xFFF4F6F8),
    );
  }
}

/// Affiche la connexion tant qu'aucune session n'est mémorisée,
/// puis la navigation à cinq onglets.
class _Portail extends StatefulWidget {
  const _Portail();

  @override
  State<_Portail> createState() => _PortailState();
}

class _PortailState extends State<_Portail> {
  final ApiClient _api = ApiClient();
  bool? _connecte;

  @override
  void initState() {
    super.initState();
    _verifierSession();
  }

  Future<void> _verifierSession() async {
    final connecte = await _api.aUneSession();
    if (mounted) {
      setState(() => _connecte = connecte);
    }
  }

  @override
  Widget build(BuildContext context) {
    if (_connecte == null) {
      return const Scaffold(body: Center(child: CircularProgressIndicator()));
    }
    if (_connecte!) {
      return NavigationEcran(api: _api, aDeconnecte: () => setState(() => _connecte = false));
    }
    return ConnexionEcran(
      api: _api,
      aConnecte: () => setState(() => _connecte = true),
    );
  }
}
