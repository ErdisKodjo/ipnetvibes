import 'package:material_ui/material_ui.dart';

import '../core/api_client.dart';
import '../core/modeles.dart';

/// Onglet Messagerie : liste des conversations (COM-004), ouverture d'une
/// conversation, historique paginé des messages et envoi de texte.
class MessagerieOnglet extends StatefulWidget {
  const MessagerieOnglet({super.key, required this.api});

  final ApiClient api;

  @override
  State<MessagerieOnglet> createState() => _MessagerieOngletState();
}

class _MessagerieOngletState extends State<MessagerieOnglet> {
  List<Conversation> _conversations = [];
  bool _chargement = false;
  String _erreur = '';

  @override
  void initState() {
    super.initState();
    _charger();
  }

  Future<void> _charger() async {
    setState(() {
      _chargement = true;
      _erreur = '';
    });
    try {
      final brut = await widget.api.get('conversations', parametres: {'page': '0', 'size': '50'});
      final page = PageApi.depuis(brut as Map<String, dynamic>, Conversation.depuis);
      if (!mounted) return;
      setState(() => _conversations = page.contenu);
    } on ApiException catch (erreur) {
      if (!mounted) return;
      setState(() => _erreur = erreur.message);
    } finally {
      if (mounted) setState(() => _chargement = false);
    }
  }

  Future<void> _nouvelleConversation() async {
    final saisie = TextEditingController();
    final envoye = await showDialog<bool>(
      context: context,
      builder: (context) => AlertDialog(
        title: const Text('Nouvelle conversation'),
        content: TextField(
          controller: saisie,
          autofocus: true,
          decoration: const InputDecoration(
            hintText: 'Identifiant du destinataire (UUID) — l\'annuaire arrive au sprint 7',
          ),
        ),
        actions: [
          TextButton(onPressed: () => Navigator.pop(context, false), child: const Text('Annuler')),
          FilledButton(onPressed: () => Navigator.pop(context, true), child: const Text('Ouvrir')),
        ],
      ),
    );
    if (envoye != true) return;
    final cible = saisie.text.trim();
    if (cible.isEmpty) return;
    try {
      await widget.api.post('conversations', {
        'type': 'PRIVEE',
        if (cible.toLowerCase() == 'groupe') 'titre': 'Groupe',
        'participantIds': cible.toLowerCase() == 'groupe' ? [] : [cible],
      });
      await _charger();
    } catch (erreur) {
      if (mounted) {
        ScaffoldMessenger.of(context).showSnackBar(SnackBar(content: Text(messageErreur(erreur))));
      }
    }
  }

  @override
  Widget build(BuildContext context) {
    if (_chargement && _conversations.isEmpty) return const Center(child: CircularProgressIndicator());
    if (_erreur.isNotEmpty && _conversations.isEmpty) {
      return Center(
        child: Column(
          mainAxisSize: MainAxisSize.min,
          children: [
            const Icon(Icons.cloud_off, size: 48),
            const SizedBox(height: 8),
            Text(_erreur),
            TextButton(onPressed: _charger, child: const Text('Réessayer')),
          ],
        ),
      );
    }
    return Scaffold(
      body: _conversations.isEmpty
          ? const Center(child: Text('Aucune conversation. Touchez + pour en ouvrir une.'))
          : RefreshIndicator(
              onRefresh: _charger,
              child: ListView.builder(
                itemCount: _conversations.length,
                itemBuilder: (context, index) {
                  final conversation = _conversations[index];
                  return ListTile(
                    leading: Icon(
                      conversation.type == 'GROUPE' ? Icons.groups_outlined : Icons.person_outline,
                      color: Theme.of(context).colorScheme.primary,
                    ),
                    title: Text(conversation.titre ?? 'Conversation privée'),
                    subtitle: _dateMaj(conversation),
                    onTap: () => Navigator.push(
                      context,
                      MaterialPageRoute(
                        builder: (context) => EcranConversation(api: widget.api, conversation: conversation),
                      ),
                    ),
                  );
                },
              ),
            ),
      floatingActionButton: FloatingActionButton(
        onPressed: _nouvelleConversation,
        child: const Icon(Icons.add),
      ),
    );
  }

  Widget? _dateMaj(Conversation conversation) {
    if (conversation.majLe == null) return null;
    final locale = conversation.majLe!.toLocal();
    return Text(
      'Modifiée le ${locale.day.toString().padLeft(2, '0')}/${locale.month.toString().padLeft(2, '0')}/${locale.year}',
    );
  }
}

/// Écran d'une conversation : historique paginé + envoi de texte (COM-004).
class EcranConversation extends StatefulWidget {
  const EcranConversation({super.key, required this.api, required this.conversation});

  final ApiClient api;
  final Conversation conversation;

  @override
  State<EcranConversation> createState() => _EcranConversationState();
}

class _EcranConversationState extends State<EcranConversation> {
  final List<Message> _messages = [];
  final TextEditingController _saisie = TextEditingController();
  final ScrollController _defilement = ScrollController();
  bool _envoiEnCours = false;
  String _erreur = '';

  @override
  void initState() {
    super.initState();
    _charger();
  }

  @override
  void dispose() {
    _saisie.dispose();
    _defilement.dispose();
    super.dispose();
  }

  Future<void> _charger() async {
    try {
      final brut = await widget.api.get(
        'conversations/${widget.conversation.id}/messages',
        parametres: {'page': '0', 'size': '50'},
      );
      final page = PageApi.depuis(brut as Map<String, dynamic>, Message.depuis);
      if (!mounted) return;
      setState(() {
        _messages
          ..clear()
          ..addAll(page.contenu);
      });
    } on ApiException catch (erreur) {
      if (!mounted) return;
      setState(() => _erreur = erreur.message);
    }
  }

  Future<void> _envoyer() async {
    final texte = _saisie.text.trim();
    if (texte.isEmpty || _envoiEnCours) return;
    setState(() => _envoiEnCours = true);
    try {
      await widget.api.post('conversations/${widget.conversation.id}/messages', {'texte': texte});
      _saisie.clear();
      await _charger();
      if (_defilement.hasClients) {
        _defilement.animateTo(
          _defilement.position.maxScrollExtent,
          duration: const Duration(milliseconds: 300),
          curve: Curves.easeOut,
        );
      }
    } catch (erreur) {
      if (mounted) {
        ScaffoldMessenger.of(context).showSnackBar(SnackBar(content: Text(messageErreur(erreur))));
      }
    } finally {
      if (mounted) setState(() => _envoiEnCours = false);
    }
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: Text(widget.conversation.titre ?? 'Conversation privée')),
      body: Column(
        children: [
          if (_erreur.isNotEmpty)
            MaterialBanner(
              content: Text(_erreur),
              actions: [TextButton(onPressed: _charger, child: const Text('Réessayer'))],
            ),
          Expanded(
            child: _messages.isEmpty
                ? const Center(child: Text('Aucun message. Lancez la discussion !'))
                : ListView.builder(
                    controller: _defilement,
                    padding: const EdgeInsets.all(12),
                    itemCount: _messages.length,
                    itemBuilder: (context, index) {
                      final message = _messages[index];
                      final moiAuteur = message.auteurId == widget.api.utilisateurId;
                      return Align(
                        alignment: moiAuteur ? Alignment.centerRight : Alignment.centerLeft,
                        child: Container(
                          margin: const EdgeInsets.symmetric(vertical: 4),
                          padding: const EdgeInsets.all(12),
                          decoration: BoxDecoration(
                            color: moiAuteur
                                ? Theme.of(context).colorScheme.primary
                                : Theme.of(context).colorScheme.surfaceContainerHighest,
                            borderRadius: BorderRadius.circular(12),
                          ),
                          child: Column(
                            crossAxisAlignment: moiAuteur ? CrossAxisAlignment.end : CrossAxisAlignment.start,
                            children: [
                              if (message.texte != null && message.texte!.isNotEmpty)
                                Text(
                                  message.texte!,
                                  style: TextStyle(color: moiAuteur ? Colors.white : null),
                                ),
                              if (message.avecFichier)
                                Padding(
                                  padding: const EdgeInsets.only(top: 4),
                                  child: Row(
                                    mainAxisSize: MainAxisSize.min,
                                    children: [
                                      Icon(
                                        Icons.attach_file,
                                        size: 16,
                                        color: moiAuteur ? Colors.white : null,
                                      ),
                                      const SizedBox(width: 4),
                                      Flexible(
                                        child: Text(
                                          message.nomFichier!,
                                          overflow: TextOverflow.ellipsis,
                                          style: TextStyle(
                                            color: moiAuteur ? Colors.white : null,
                                            decoration: TextDecoration.underline,
                                          ),
                                        ),
                                      ),
                                    ],
                                  ),
                                ),
                              const SizedBox(height: 2),
                              Text(
                                _heure(message.envoyeLe),
                                style: TextStyle(
                                  fontSize: 10,
                                  color: moiAuteur ? Colors.white70 : Theme.of(context).hintColor,
                                ),
                              ),
                            ],
                          ),
                        ),
                      );
                    },
                  ),
          ),
          SafeArea(
            child: Padding(
              padding: const EdgeInsets.fromLTRB(12, 0, 12, 8),
              child: Row(
                children: [
                  Expanded(
                    child: TextField(
                      controller: _saisie,
                      textInputAction: TextInputAction.send,
                      onSubmitted: (_) => _envoyer(),
                      decoration: const InputDecoration(hintText: 'Écrire un message…'),
                    ),
                  ),
                  IconButton(
                    onPressed: _envoiEnCours ? null : _envoyer,
                    icon: _envoiEnCours
                        ? const SizedBox(width: 20, height: 20, child: CircularProgressIndicator(strokeWidth: 2))
                        : const Icon(Icons.send),
                  ),
                ],
              ),
            ),
          ),
        ],
      ),
    );
  }

  String _heure(DateTime instant) {
    final locale = instant.toLocal();
    return '${locale.hour.toString().padLeft(2, '0')}:${locale.minute.toString().padLeft(2, '0')}';
  }
}
