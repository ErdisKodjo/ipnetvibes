import 'dart:async';

import 'package:material_ui/material_ui.dart' hide Notification;

import '../core/api_client.dart';
import '../core/flux_temps_reel.dart';
import '../core/modeles.dart';

/// Onglet Notifications : liste paginée des notifications in-app (COM-005),
/// marquage « lu » à l'appui, rafraîchissement temps réel via le flux SSE.
class NotificationsOnglet extends StatefulWidget {
  const NotificationsOnglet({super.key, required this.api, this.flux, this.surNonLuesChange});

  final ApiClient api;
  final FluxTempsReel? flux;
  final VoidCallback? surNonLuesChange;

  @override
  State<NotificationsOnglet> createState() => _NotificationsOngletState();
}

class _NotificationsOngletState extends State<NotificationsOnglet> {
  final List<Notification> _notifications = [];
  final ScrollController _defilement = ScrollController();
  StreamSubscription<SignalNotification>? _abonnement;
  bool _chargement = false;
  String _erreur = '';
  int _page = 0;
  bool _aUneSuite = true;

  @override
  void initState() {
    super.initState();
    _charger();
    _defilement.addListener(_defileListener);
    // Temps réel (COM-005) : chaque notification poussée rafraîchit la liste.
    final flux = widget.flux;
    if (flux != null) {
      _abonnement = flux.notifications.listen((_) => rafraichir());
    }
  }

  @override
  void dispose() {
    _abonnement?.cancel();
    _defilement.removeListener(_defileListener);
    _defilement.dispose();
    super.dispose();
  }

  void _defileListener() {
    if (_defilement.position.pixels >= _defilement.position.maxScrollExtent - 300 && !_chargement && _aUneSuite) {
      _charger();
    }
  }

  Future<void> _charger() async {
    if (_chargement) return;
    setState(() {
      _chargement = true;
      _erreur = '';
    });
    try {
      final brut = await widget.api.get('notifications', parametres: {'page': '$_page', 'size': '20'});
      final page = PageApi.depuis(brut as Map<String, dynamic>, Notification.depuis);
      if (!mounted) return;
      setState(() {
        _notifications.addAll(page.contenu);
        _page += 1;
        _aUneSuite = page.aUneSuite;
      });
    } on ApiException catch (erreur) {
      if (!mounted) return;
      setState(() => _erreur = erreur.message);
    } finally {
      if (mounted) setState(() => _chargement = false);
    }
  }

  Future<void> rafraichir() async {
    _page = 0;
    _aUneSuite = true;
    setState(() => _notifications.clear());
    await _charger();
  }

  Future<void> _marquerLue(Notification notification) async {
    if (notification.lue) return;
    try {
      await widget.api.post('notifications/${notification.id}/lecture', {});
      setState(() {
        final index = _notifications.indexOf(notification);
        if (index >= 0) _notifications[index] = Notification(
              id: notification.id,
              type: notification.type,
              titre: notification.titre,
              corps: notification.corps,
              lue: true,
              creeLe: notification.creeLe,
            );
      });
      widget.surNonLuesChange?.call();
    } catch (erreur) {
      if (mounted) {
        ScaffoldMessenger.of(context).showSnackBar(SnackBar(content: Text(messageErreur(erreur))));
      }
    }
  }

  static const _icones = {
    'NOTE_PUBLIEE': Icons.grade_outlined,
    'DEVOIR_A_RENDRE': Icons.assignment_outlined,
    'RAPPEL_SEANCE': Icons.schedule,
    'ANNONCE': Icons.campaign_outlined,
    'MESSAGE': Icons.chat_bubble_outline,
    'PUBLICATION': Icons.feed_outlined,
  };

  @override
  Widget build(BuildContext context) {
    return RefreshIndicator(
      onRefresh: rafraichir,
      child: _notifications.isEmpty && _chargement
          ? const Center(child: CircularProgressIndicator())
          : _notifications.isEmpty && _erreur.isNotEmpty
              ? ListView(
                  physics: const AlwaysScrollableScrollPhysics(),
                  children: [
                    Padding(
                      padding: const EdgeInsets.all(24),
                      child: Column(
                        children: [
                          const Icon(Icons.cloud_off, size: 48),
                          const SizedBox(height: 8),
                          Text(_erreur),
                          TextButton(onPressed: _charger, child: const Text('Réessayer')),
                        ],
                      ),
                    ),
                  ],
                )
              : _notifications.isEmpty
                  ? ListView(
                      physics: const AlwaysScrollableScrollPhysics(),
                      children: const [
                        SizedBox(height: 80),
                        Icon(Icons.notifications_none, size: 48),
                        SizedBox(height: 8),
                        Center(child: Text('Aucune notification.')),
                      ],
                    )
                  : ListView.builder(
                      controller: _defilement,
                      physics: const AlwaysScrollableScrollPhysics(),
                      itemCount: _notifications.length + (_aUneSuite || _chargement ? 1 : 0),
                      itemBuilder: (context, index) {
                        if (index >= _notifications.length) {
                          return const Padding(
                            padding: EdgeInsets.all(16),
                            child: Center(child: CircularProgressIndicator()),
                          );
                        }
                        final notification = _notifications[index];
                        final nonLue = !notification.lue;
                        return ListTile(
                          leading: CircleAvatar(
                            backgroundColor: nonLue
                                ? Theme.of(context).colorScheme.secondary
                                : Theme.of(context).colorScheme.surfaceContainerHighest,
                            child: Icon(_icones[notification.type] ?? Icons.notifications_outlined),
                          ),
                          title: Text(
                            notification.titre,
                            style: TextStyle(fontWeight: nonLue ? FontWeight.bold : FontWeight.normal),
                          ),
                          subtitle: Column(
                            crossAxisAlignment: CrossAxisAlignment.start,
                            children: [
                              Text(notification.corps),
                              const SizedBox(height: 2),
                              Text(_date(notification.creeLe), style: Theme.of(context).textTheme.bodySmall),
                            ],
                          ),
                          onTap: () => _marquerLue(notification),
                          trailing: nonLue
                              ? const Icon(Icons.circle, size: 10, color: Colors.orange)
                              : null,
                        );
                      },
                    ),
    );
  }

  String _date(DateTime instant) {
    final locale = instant.toLocal();
    return '${locale.day.toString().padLeft(2, '0')}/${locale.month.toString().padLeft(2, '0')}/${locale.year} ${locale.hour.toString().padLeft(2, '0')}:${locale.minute.toString().padLeft(2, '0')}';
  }
}
