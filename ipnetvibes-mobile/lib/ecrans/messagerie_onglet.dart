import 'dart:async';

import 'package:file_picker/file_picker.dart';
import 'package:material_ui/material_ui.dart';

import '../core/api_client.dart';
import '../core/flux_temps_reel.dart';
import '../core/modeles.dart';

/// Onglet Messagerie : liste des conversations (COM-004), ouverture via
/// annuaire, historique paginé, envoi de texte et pièces jointes, temps réel.
class MessagerieOnglet extends StatefulWidget {
  const MessagerieOnglet({super.key, required this.api, this.flux});

  final ApiClient api;
  final FluxTempsReel? flux;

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

  /// Annuaire (COM-003) : recherche d'un membre par email puis ouverture
  /// d'une conversation privée en un geste — même parcours que le web.
  Future<void> _nouvelleConversation() async {
    final saisie = TextEditingController();
    final envoye = await showDialog<bool>(
      context: context,
      builder: (context) => _DialogueAnnuaire(api: widget.api, saisie: saisie),
    );
    if (envoye != true) return;
    final cible = saisie.text.trim();
    if (cible.isEmpty) return;
    try {
      await widget.api.post('conversations', {
        'type': 'PRIVEE',
        'titre': null,
        'participantIds': [cible],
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
                        builder: (context) => EcranConversation(
                          api: widget.api,
                          conversation: conversation,
                          flux: widget.flux,
                        ),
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

/// Dialogue d'annuaire (COM-003) : recherche d'un membre par email via
/// `GET /annuaire?email=…`, puis validation — l'identifiant public trouvé
/// sert de participant à la nouvelle conversation privée.
class _DialogueAnnuaire extends StatefulWidget {
  const _DialogueAnnuaire({required this.api, required this.saisie});

  final ApiClient api;
  final TextEditingController saisie;

  @override
  State<_DialogueAnnuaire> createState() => _DialogueAnnuaireState();
}

class _DialogueAnnuaireState extends State<_DialogueAnnuaire> {
  bool _recherche = false;
  String _erreur = '';
  Membre? _membre;

  Future<void> _chercher() async {
    final email = widget.saisie.text.trim();
    if (email.isEmpty) return;
    setState(() {
      _recherche = true;
      _erreur = '';
      _membre = null;
    });
    try {
      final brut = await widget.api.get('annuaire', parametres: {'email': email});
      _membre = Membre.depuis(brut as Map<String, dynamic>);
    } on ApiException catch (erreur) {
      _erreur = erreur.message;
    } catch (_) {
      _erreur = 'Membre introuvable pour cet email.';
    }
    if (mounted) setState(() => _recherche = false);
  }

  @override
  Widget build(BuildContext context) {
    return AlertDialog(
      title: const Text('Nouvelle conversation'),
      content: SizedBox(
        width: 340,
        child: Column(
          mainAxisSize: MainAxisSize.min,
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            TextField(
              controller: widget.saisie,
              autofocus: true,
              keyboardType: TextInputType.emailAddress,
              decoration: const InputDecoration(
                hintText: 'Email du membre (annuaire)',
                suffixIcon: Icon(Icons.search),
              ),
              onSubmitted: (_) => _chercher(),
            ),
            const SizedBox(height: 12),
            if (_recherche) const Center(child: CircularProgressIndicator()),
            if (_erreur.isNotEmpty)
              Padding(
                padding: const EdgeInsets.only(top: 8),
                child: Text(_erreur, style: TextStyle(color: Theme.of(context).colorScheme.error)),
              ),
            if (_membre != null)
              Padding(
                padding: const EdgeInsets.only(top: 8),
                child: Row(
                  children: [
                    CircleAvatar(child: Text(_membre!.initiale)),
                    const SizedBox(width: 12),
                    Expanded(
                      child: Column(
                        crossAxisAlignment: CrossAxisAlignment.start,
                        children: [
                          Text(_membre!.nomComplet, style: const TextStyle(fontWeight: FontWeight.bold)),
                          Text(_membre!.role, style: Theme.of(context).textTheme.bodySmall),
                        ],
                      ),
                    ),
                  ],
                ),
              ),
          ],
        ),
      ),
      actions: [
        TextButton(onPressed: () => Navigator.pop(context, false), child: const Text('Annuler')),
        FilledButton(
          // L'identifiant public est écrit dans le contrôleur pour l'appelant.
          onPressed: _membre == null ? null : () {
            widget.saisie.text = _membre!.id;
            Navigator.pop(context, true);
          },
          child: const Text('Ouvrir la conversation'),
        ),
      ],
    );
  }
}

/// Membre trouvé dans l'annuaire (`AnnuaireResponse` : publicId, nom, prenom, role).
class Membre {
  final String id;
  final String nom;
  final String prenom;
  final String role;

  Membre({required this.id, required this.nom, required this.prenom, required this.role});

  String get nomComplet => '$prenom $nom'.trim();

  String get initiale => prenom.isNotEmpty ? prenom[0] : (nom.isNotEmpty ? nom[0] : '?');

  static Membre depuis(Map<String, dynamic> json) => Membre(
        id: json['publicId'] as String,
        nom: json['nom'] as String? ?? '',
        prenom: json['prenom'] as String? ?? '',
        role: json['role'] as String? ?? '',
      );
}

/// Écran d'une conversation : historique paginé, envoi de texte et de
/// pièces jointes, temps réel (nouveaux messages, accusé « écrit… ») (COM-004).
class EcranConversation extends StatefulWidget {
  const EcranConversation({super.key, required this.api, required this.conversation, this.flux});

  final ApiClient api;
  final Conversation conversation;
  final FluxTempsReel? flux;

  @override
  State<EcranConversation> createState() => _EcranConversationState();
}

class _EcranConversationState extends State<EcranConversation> {
  final List<Message> _messages = [];
  final TextEditingController _saisie = TextEditingController();
  final ScrollController _defilement = ScrollController();
  bool _envoiEnCours = false;
  String _erreur = '';
  bool _correspondantEcrit = false;
  StreamSubscription<SignalMessage>? _abonnementSignaux;
  Timer? _finIndicateurSaisie;

  @override
  void initState() {
    super.initState();
    _charger();
    _brancherFlux();
  }

  /// Temps réel : les signaux MESSAGE de cette conversation ajoutent le
  /// message à la liste sans rechargement ; SAISIE allume « écrit… ».
  void _brancherFlux() {
    final flux = widget.flux;
    if (flux == null) return;
    _abonnementSignaux = flux.signaux.listen((signal) {
      if (!mounted) return;
      if (signal.conversationId != widget.conversation.id) return;
      switch (signal.type) {
        case 'MESSAGE':
          _charger();
          _defilerEnBas();
          break;
        case 'SAISIE':
          if (signal.auteurId != widget.api.utilisateurId) {
            setState(() => _correspondantEcrit = true);
            _finIndicateurSaisie?.cancel();
            // L'indicateur expire avec le signal (le backend envoie « jusqua »).
            _finIndicateurSaisie = Timer(const Duration(seconds: 6), () {
              if (mounted) setState(() => _correspondantEcrit = false);
            });
          }
          break;
        case 'LECTURE':
          // Rien à faire ici : l'accusé se voit sur les bulles au rechargement.
          break;
      }
    });
  }

  void _defilerEnBas() {
    if (!_defilement.hasClients) return;
    WidgetsBinding.instance.addPostFrameCallback((_) {
      if (_defilement.hasClients) {
        _defilement.animateTo(
          _defilement.position.maxScrollExtent,
          duration: const Duration(milliseconds: 250),
          curve: Curves.easeOut,
        );
      }
    });
  }

  @override
  void dispose() {
    _abonnementSignaux?.cancel();
    _finIndicateurSaisie?.cancel();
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

  /// Sélectionne un fichier natif (file_picker) et l'envoie en multipart
  /// sur `POST /conversations/{id}/messages` (pièce jointe, COM-004).
  Future<void> _joindreFichier() async {
    if (_envoiEnCours) return;
    try {
      final fichiers = await FilePicker.pickFiles();
      if (fichiers.isEmpty) return;
      final fichier = fichiers.first;
      final octets = await fichier.readAsBytes();
      setState(() => _envoiEnCours = true);
      await widget.api.postFichier(
        'conversations/${widget.conversation.id}/messages',
        fichier.name,
        octets,
        typeMime: fichier.extension == null ? null : _mimePour(fichier.extension!),
      );
      await _charger();
      _defilerEnBas();
    } catch (erreur) {
      if (mounted) {
        ScaffoldMessenger.of(context).showSnackBar(SnackBar(content: Text(messageErreur(erreur))));
      }
    } finally {
      if (mounted) setState(() => _envoiEnCours = false);
    }
  }

  /// Types MIME courants pour les pièces jointes ; application/octet-stream
  /// par défaut (le backend se fie au contenu, pas à l'extension).
  String _mimePour(String extension) {
    const mimes = {
      'pdf': 'application/pdf',
      'png': 'image/png',
      'jpg': 'image/jpeg',
      'jpeg': 'image/jpeg',
      'gif': 'image/gif',
      'webp': 'image/webp',
      'doc': 'application/msword',
      'docx': 'application/vnd.openxmlformats-officedocument.wordprocessingml.document',
      'xls': 'application/vnd.ms-excel',
      'xlsx': 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet',
      'zip': 'application/zip',
    };
    return mimes[extension.toLowerCase()] ?? 'application/octet-stream';
  }

  /// Signale la saisie au correspondant (COM-004), au plus une fois toutes
  /// les 3 secondes pour ne pas marteler l'API à chaque frappe.
  DateTime? _dernierSignalSaisie;

  void _signalerSaisie() {
    final dernier = _dernierSignalSaisie;
    final maintenant = DateTime.now();
    if (dernier != null && maintenant.difference(dernier) < const Duration(seconds: 3)) return;
    _dernierSignalSaisie = maintenant;
    widget.api.post('conversations/${widget.conversation.id}/saisie', {}).catchError((_) {});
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
          if (_correspondantEcrit)
            Padding(
              padding: const EdgeInsets.symmetric(horizontal: 16, vertical: 4),
              child: Row(
                children: [
                  SizedBox(
                    width: 14,
                    height: 14,
                    child: CircularProgressIndicator(strokeWidth: 2, color: Theme.of(context).colorScheme.primary),
                  ),
                  const SizedBox(width: 8),
                  Text('Le correspondant écrit…', style: Theme.of(context).textTheme.bodySmall),
                ],
              ),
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
                  IconButton(
                    tooltip: 'Joindre un fichier',
                    onPressed: _envoiEnCours ? null : _joindreFichier,
                    icon: const Icon(Icons.attach_file),
                  ),
                  Expanded(
                    child: TextField(
                      controller: _saisie,
                      textInputAction: TextInputAction.send,
                      onChanged: (_) => _signalerSaisie(),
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
