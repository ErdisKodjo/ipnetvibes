import 'package:firebase_messaging/firebase_messaging.dart';
import 'package:material_ui/material_ui.dart';

import 'core/api_client.dart';
import 'core/service_push.dart';
import 'ecrans/connexion_ecran.dart';
import 'ecrans/navigation_ecran.dart';

/// Point d'entrée de l'application mobile IPNETVIBES.
///
/// Navigation basse à cinq onglets (Accueil, Académique, Messagerie,
/// Notifications, Profil) une fois connecté ; écran de connexion sinon.
Future<void> main() async {
  WidgetsFlutterBinding.ensureInitialized();
  FirebaseMessaging.onBackgroundMessage(gestionnairePushArrierePlan);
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

  /// Thème Material aux couleurs de la charte iPNet / JPOPE
  /// (bleu royal #1F4E9E, navy #1A2A5E, rouge bordeaux #8B1A1A, or #F5C518),
  /// aligné avec le web et les sites iPNet.
  ThemeData _themeIpnetvibes() {
    const bleu = Color(0xFF1F4E9E);
    const navy = Color(0xFF1A2A5E);
    const rouge = Color(0xFF8B1A1A);
    const or = Color(0xFFF5C518);
    return ThemeData(
      useMaterial3: true,
      colorScheme: ColorScheme.fromSeed(
        seedColor: navy,
        primary: bleu,
        secondary: or,
        error: rouge,
      ),
      scaffoldBackgroundColor: const Color(0xFFF2F5F9),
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
  final ServicePush _push = ServicePush();
  bool? _connecte;

  @override
  void initState() {
    super.initState();
    _verifierSession();
  }

  @override
  void dispose() {
    _push.dispose();
    super.dispose();
  }

  Future<void> _verifierSession() async {
    final connecte = await _api.aUneSession();
    if (connecte) {
      await _push.demarrer(_api);
    }
    if (mounted) {
      setState(() => _connecte = connecte);
    }
  }

  Future<void> _apresConnexion() async {
    await _push.demarrer(_api);
    if (mounted) setState(() => _connecte = true);
  }

  Future<void> _apresDeconnexion() async {
    await _push.arreter(_api);
    if (mounted) setState(() => _connecte = false);
  }

  @override
  Widget build(BuildContext context) {
    if (_connecte == null) {
      return const Scaffold(body: Center(child: CircularProgressIndicator()));
    }
    if (_connecte!) {
      return NavigationEcran(
        api: _api,
        push: _push,
        aDeconnecte: () {
          _apresDeconnexion();
        },
      );
    }
    return ConnexionEcran(
      api: _api,
      aConnecte: () {
        _apresConnexion();
      },
    );
  }
}
