import 'dart:async';

import 'package:material_ui/material_ui.dart';

import '../core/api_client.dart';
import '../core/flux_temps_reel.dart';
import '../core/modeles.dart';
import '../core/service_push.dart';
import 'accueil_onglet.dart';
import 'academique_onglet.dart';
import 'messagerie_onglet.dart';
import 'notifications_onglet.dart';

/// Coquille de l'application : navigation basse à cinq onglets,
/// conformément au plan de la phase P4 (Accueil, Académique,
/// Messagerie, Notifications, Profil).
class NavigationEcran extends StatefulWidget {
  const NavigationEcran({super.key, required this.api, required this.aDeconnecte, this.push});

  final ApiClient api;
  final VoidCallback aDeconnecte;
  final ServicePush? push;

  @override
  State<NavigationEcran> createState() => _NavigationEcranState();
}

class _NavigationEcranState extends State<NavigationEcran> {
  int _onglet = 0;
  String? _moiId;
  Profil? _profil;
  FluxTempsReel? _flux;
  StreamSubscription<SignalNotification>? _abonnementNotifications;
  StreamSubscription<int>? _abonnementPush;
  int _nonLues = 0;

  @override
  void initState() {
    super.initState();
    _chargerProfil();
    _demarrerFlux();
    _abonnementPush = widget.push?.ouvertures.listen((index) {
      if (!mounted) return;
      setState(() => _onglet = index);
      if (index == 3) _consulterNotifications();
    });
  }

  /// Ouvre les flux temps réel (messagerie + notifications, COM-004/005) et
  /// tient le badge de l'onglet Notifications à jour.
  void _demarrerFlux() {
    final flux = FluxTempsReel(api: widget.api);
    _flux = flux;
    flux.demarrer();
    _abonnementNotifications = flux.notifications.listen((signal) {
      if (mounted) setState(() => _nonLues += 1);
    });
  }

  @override
  void dispose() {
    _abonnementPush?.cancel();
    _abonnementNotifications?.cancel();
    _flux?.fermer();
    super.dispose();
  }

  /// L'onglet Notifications est consulté : le badge repart de zéro.
  void _consulterNotifications() {
    if (_nonLues > 0) setState(() => _nonLues = 0);
  }

  Future<void> _chargerProfil() async {
    final id = await widget.api.chargerProfil();
    try {
      final brut = await widget.api.get('moi') as Map<String, dynamic>;
      final profil = Profil.depuis(brut);
      if (!mounted) return;
      setState(() {
        _moiId = id;
        _profil = profil;
      });
    } catch (_) {
      if (!mounted) return;
      // Hors ligne (R07) : les onglets restent consultables, le profil
      // affichera seulement le rôle de la session.
      setState(() => _moiId = id);
    }
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        title: const Text('IPNETVIBES'),
        actions: [
          IconButton(
            tooltip: 'Déconnexion',
            icon: const Icon(Icons.logout),
            onPressed: () async {
              await widget.push?.arreter(widget.api);
              await widget.api.deconnecter();
              widget.aDeconnecte();
            },
          ),
        ],
      ),
      body: IndexedStack(
        index: _onglet,
        children: [
          AccueilOnglet(api: widget.api, moiId: _moiId),
          AcademiqueOnglet(api: widget.api),
          MessagerieOnglet(api: widget.api, flux: _flux),
          NotificationsOnglet(api: widget.api, flux: _flux, surNonLuesChange: _consulterNotifications),
          _ProfilOnglet(
            api: widget.api,
            profil: _profil,
            push: widget.push,
            aDeconnecte: widget.aDeconnecte,
          ),
        ],
      ),
      bottomNavigationBar: NavigationBar(
        selectedIndex: _onglet,
        onDestinationSelected: (index) {
          setState(() => _onglet = index);
          if (index == 3) _consulterNotifications();
        },
        destinations: [
          const NavigationDestination(icon: Icon(Icons.home_outlined), selectedIcon: Icon(Icons.home), label: 'Accueil'),
          const NavigationDestination(icon: Icon(Icons.school_outlined), selectedIcon: Icon(Icons.school), label: 'Académique'),
          const NavigationDestination(icon: Icon(Icons.chat_outlined), selectedIcon: Icon(Icons.chat), label: 'Messagerie'),
          NavigationDestination(
            icon: Badge(
              isLabelVisible: _nonLues > 0,
              label: Text('$_nonLues'),
              child: const Icon(Icons.notifications_outlined),
            ),
            selectedIcon: const Icon(Icons.notifications),
            label: 'Notifications',
          ),
          const NavigationDestination(icon: Icon(Icons.person_outline), selectedIcon: Icon(Icons.person), label: 'Profil'),
        ],
      ),
    );
  }
}

/// Onglet Profil : identité de la session (`GET /moi`) et déconnexion.
class _ProfilOnglet extends StatelessWidget {
  const _ProfilOnglet({required this.api, required this.profil, required this.aDeconnecte, this.push});

  final ApiClient api;
  final Profil? profil;
  final VoidCallback aDeconnecte;
  final ServicePush? push;

  static const _libellesRole = {
    'ETUDIANT': 'Étudiant·e',
    'ENSEIGNANT': 'Enseignant·e',
    'ADMINISTRATEUR': 'Administrateur·rice',
    'ADMINISTRATIF': 'Administratif·ve',
    'PARENT': 'Parent',
  };

  @override
  Widget build(BuildContext context) {
    final p = profil;
    return ListView(
      padding: const EdgeInsets.all(16),
      children: [
        CircleAvatar(
          radius: 36,
          backgroundColor: Theme.of(context).colorScheme.primary,
          child: Text(
            p == null ? '?' : (p.prenom.isNotEmpty ? p.prenom[0] : '?'),
            style: const TextStyle(fontSize: 28, color: Colors.white),
          ),
        ),
        const SizedBox(height: 12),
        Text(
          p?.nomComplet ?? 'Profil',
          textAlign: TextAlign.center,
          style: Theme.of(context).textTheme.headlineSmall,
        ),
        const SizedBox(height: 4),
        Text(
          p == null
              ? 'Profil indisponible hors ligne (R07).'
              : '${_libellesRole[p.role] ?? p.role} · ${p.email}',
          textAlign: TextAlign.center,
          style: Theme.of(context).textTheme.bodyMedium,
        ),
        const SizedBox(height: 24),
        const Text(
          'Les notifications push sont enregistrées sur cet appareil après connexion. '
          'Le détail du profil se gère aussi depuis l\'application web.',
          textAlign: TextAlign.center,
        ),
        const SizedBox(height: 24),
        OutlinedButton.icon(
          icon: const Icon(Icons.logout),
          label: const Text('Se déconnecter'),
          onPressed: () async {
            await push?.arreter(api);
            await api.deconnecter();
            aDeconnecte();
          },
        ),
      ],
    );
  }
}
