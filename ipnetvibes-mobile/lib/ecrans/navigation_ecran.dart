import 'package:flutter/material.dart';

import '../core/api_client.dart';

/// Coquille de l'application : navigation basse à cinq onglets,
/// conformément au plan de la phase P4 (Accueil, Académique,
/// Messagerie, Notifications, Profil).
class NavigationEcran extends StatefulWidget {
  const NavigationEcran({super.key, required this.api, required this.aDeconnecte});

  final ApiClient api;
  final VoidCallback aDeconnecte;

  @override
  State<NavigationEcran> createState() => _NavigationEcranState();
}

class _NavigationEcranState extends State<NavigationEcran> {
  int _onglet = 0;

  static const _titres = [
    'Accueil',
    'Académique',
    'Messagerie',
    'Notifications',
    'Profil',
  ];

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
              await widget.api.deconnecter();
              widget.aDeconnecte();
            },
          ),
        ],
      ),
      body: IndexedStack(
        index: _onglet,
        children: [
          _EcranVide(titre: _titres[0], message: 'Votre fil d\'actualité et les annonces du campus.'),
          _EcranVide(titre: _titres[1], message: 'Cours, devoirs, notes et emploi du temps.'),
          _EcranVide(titre: _titres[2], message: 'Conversations privées et de groupe.'),
          _EcranVide(titre: _titres[3], message: 'Notifications de la vie académique et sociale.'),
          _ProfilOnglet(api: widget.api, aDeconnecte: widget.aDeconnecte),
        ],
      ),
      bottomNavigationBar: NavigationBar(
        selectedIndex: _onglet,
        onDestinationSelected: (index) => setState(() => _onglet = index),
        destinations: const [
          NavigationDestination(icon: Icon(Icons.home_outlined), selectedIcon: Icon(Icons.home), label: 'Accueil'),
          NavigationDestination(icon: Icon(Icons.school_outlined), selectedIcon: Icon(Icons.school), label: 'Académique'),
          NavigationDestination(icon: Icon(Icons.chat_outlined), selectedIcon: Icon(Icons.chat), label: 'Messagerie'),
          NavigationDestination(icon: Icon(Icons.notifications_outlined), selectedIcon: Icon(Icons.notifications), label: 'Notifications'),
          NavigationDestination(icon: Icon(Icons.person_outline), selectedIcon: Icon(Icons.person), label: 'Profil'),
        ],
      ),
    );
  }
}

/// Onglet Profil : identité de la session et déconnexion.
class _ProfilOnglet extends StatelessWidget {
  const _ProfilOnglet({required this.api, required this.aDeconnecte});

  final ApiClient api;
  final VoidCallback aDeconnecte;

  @override
  Widget build(BuildContext context) {
    return ListView(
      padding: const EdgeInsets.all(16),
      children: [
        Text('Profil', style: Theme.of(context).textTheme.headlineSmall),
        const SizedBox(height: 8),
        Text('Rôle : ${api.role ?? 'inconnu'}'),
        const SizedBox(height: 8),
        const Text(
          'La modification du profil détaillé se fait depuis l\'application web.',
        ),
        const SizedBox(height: 24),
        OutlinedButton.icon(
          icon: const Icon(Icons.logout),
          label: const Text('Se déconnecter'),
          onPressed: () async {
            await api.deconnecter();
            aDeconnecte();
          },
        ),
      ],
    );
  }
}

/// Écran d'accueil des onglets en attente d'implémentation (sprints 6–7).
class _EcranVide extends StatelessWidget {
  const _EcranVide({required this.titre, required this.message});

  final String titre;
  final String message;

  @override
  Widget build(BuildContext context) {
    return Center(
      child: Padding(
        padding: const EdgeInsets.all(24),
        child: Column(
          mainAxisSize: MainAxisSize.min,
          children: [
            Text(titre, style: Theme.of(context).textTheme.headlineSmall),
            const SizedBox(height: 8),
            Text(message, textAlign: TextAlign.center),
          ],
        ),
      ),
    );
  }
}
