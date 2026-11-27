import 'package:material_ui/material_ui.dart';

import '../core/api_client.dart';
import '../core/cache_local.dart';
import '../core/modeles.dart';

/// Onglet Accueil : fil d'actualité paginé (SOC-001), publication rapide
/// (SOC-002), réactions et commentaires (SOC-003) sur l'API `/api/v1`.
class AccueilOnglet extends StatefulWidget {
  const AccueilOnglet({super.key, required this.api, required this.moiId});

  final ApiClient api;
  final String? moiId;

  @override
  State<AccueilOnglet> createState() => _AccueilOngletState();
}

class _AccueilOngletState extends State<AccueilOnglet> {
  final List<Publication> _publications = [];
  final ScrollController _defilement = ScrollController();
  final CacheLocal _cache = CacheLocal();
  bool _chargement = false;
  bool _enErreur = false;
  bool _horsLigne = false; // affichage servi depuis le cache (R07)
  String _erreur = '';
  int _page = 0;
  bool _aUneSuite = true;

  @override
  void initState() {
    super.initState();
    _charger();
    _defilement.addListener(_defileListener);
  }

  @override
  void dispose() {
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
      _enErreur = false;
    });
    try {
      final reponse = await widget.api.get('fil', parametres: {'page': '$_page', 'size': '10'});
      if (_page == 0) await _cache.ecrire('fil', reponse); // cache R07
      final page = PageApi.depuis(reponse as Map<String, dynamic>, Publication.depuis);
      if (!mounted) return;
      setState(() {
        _publications.addAll(page.contenu);
        _page += 1;
        _aUneSuite = page.aUneSuite;
        _horsLigne = false;
      });
    } on ApiException catch (erreur) {
      if (!mounted) return;
      // Repli hors ligne (R07) : servir la première page en cache si possible.
      if (_page == 0) {
        final cache = await _cache.lire('fil');
        if (cache != null) {
          final page = PageApi.depuis(cache as Map<String, dynamic>, Publication.depuis);
          setState(() {
            _publications.addAll(page.contenu);
            _aUneSuite = false;
            _horsLigne = true;
          });
          return;
        }
      }
      setState(() {
        _enErreur = true;
        _erreur = erreur.message;
      });
    } finally {
      if (mounted) setState(() => _chargement = false);
    }
  }

  Future<void> rafraichir() async {
    _page = 0;
    _aUneSuite = true;
    setState(() => _publications.clear());
    await _charger();
  }

  Future<void> _publier() async {
    final controleur = TextEditingController();
    final envoye = await showDialog<bool>(
      context: context,
      builder: (context) => AlertDialog(
        title: const Text('Nouvelle publication'),
        content: Column(
          mainAxisSize: MainAxisSize.min,
          children: [
            TextField(
              controller: controleur,
              maxLines: 4,
              autofocus: true,
              decoration: const InputDecoration(hintText: 'Que se passe-t-il sur le campus ?'),
            ),
            const SizedBox(height: 12),
            const Text('Visibilité', style: TextStyle(fontWeight: FontWeight.bold)),
            const SizedBox(height: 4),
            Wrap(
              spacing: 8,
              children: const [
                Chip(label: Text('Établissement')),
              ],
            ),
          ],
        ),
        actions: [
          TextButton(onPressed: () => Navigator.pop(context, false), child: const Text('Annuler')),
          FilledButton(onPressed: () => Navigator.pop(context, true), child: const Text('Publier')),
        ],
      ),
    );
    if (envoye != true || controleur.text.trim().isEmpty) return;
    try {
      // Visibilité par défaut : tout l'établissement (règle COM-006 du backlog).
      await widget.api.post('publications', {'texte': controleur.text.trim(), 'visibilite': 'ETABLISSEMENT'});
      await rafraichir();
    } catch (erreur) {
      if (mounted) _avertir(messageErreur(erreur));
    }
  }

  Future<void> _reagir(Publication publication, String type) async {
    try {
      await widget.api.post('publications/${publication.id}/reactions', {'type': type});
      if (mounted) _avertir('Réaction « $type » ajoutée');
    } catch (erreur) {
      if (mounted) _avertir(messageErreur(erreur));
    }
  }

  Future<void> _commentaires(Publication publication) async {
    try {
      final brut = await widget.api.get('publications/${publication.id}/commentaires');
      final commentaires = (brut as List).map((e) => Commentaire.depuis(e as Map<String, dynamic>)).toList();
      if (!mounted) return;
      await showModalBottomSheet(
        context: context,
        isScrollControlled: true,
        builder: (context) => _VoletCommentaires(api: widget.api, publication: publication, commentaires: commentaires),
      );
      // Le fil peut avoir changé (nouveau commentaire) ; rafraîchir doucement.
    } catch (erreur) {
      if (mounted) _avertir(messageErreur(erreur));
    }
  }

  void _avertir(String message) {
    ScaffoldMessenger.of(context).showSnackBar(SnackBar(content: Text(message)));
  }

  @override
  Widget build(BuildContext context) {
    Widget corps;
    if (_publications.isEmpty && _chargement) {
      corps = const Center(child: CircularProgressIndicator());
    } else if (_publications.isEmpty && _enErreur) {
      corps = ListView( // ListView pour que RefreshIndicator ait de quoi saisir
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
      );
    } else if (_publications.isEmpty) {
      corps = ListView(
        physics: const AlwaysScrollableScrollPhysics(),
        children: const [
          SizedBox(height: 80),
          Icon(Icons.feed_outlined, size: 48),
          SizedBox(height: 8),
          Center(child: Text('Aucune publication pour l\'instant.')),
        ],
      );
    } else {
      corps = ListView.builder(
        controller: _defilement,
        physics: const AlwaysScrollableScrollPhysics(),
        itemCount: _publications.length + (_aUneSuite || _chargement ? 1 : 0),
        itemBuilder: (context, index) {
          if (index >= _publications.length) {
            return const Padding(
              padding: EdgeInsets.all(16),
              child: Center(child: CircularProgressIndicator()),
            );
          }
          final publication = _publications[index];
          return CartePublication(
            api: widget.api,
            publication: publication,
            moiId: widget.moiId,
            surCommentaires: () => _commentaires(publication),
            surReagir: () => _reagir(publication, 'AIME'),
          );
        },
      );
    }
    return Column(
      children: [
        if (_horsLigne)
          Material(
            color: Theme.of(context).colorScheme.secondary.withValues(alpha: 0.2),
            child: const ListTile(
              dense: true,
              leading: Icon(Icons.cloud_off),
              title: Text('Hors ligne — dernières publications en cache', textScaler: TextScaler.linear(0.9)),
            ),
          ),
        Expanded(
          child: Stack(
            children: [
              RefreshIndicator(onRefresh: rafraichir, child: corps),
              Positioned(
                right: 12,
                bottom: 12,
                child: FloatingActionButton(
                  heroTag: 'fil_publier',
                  tooltip: 'Publier',
                  onPressed: _publier,
                  child: const Icon(Icons.edit),
                ),
              ),
            ],
          ),
        ),
      ],
    );
  }
}

/// Carte d'une publication : texte, visibilité, date, actions.
class CartePublication extends StatelessWidget {
  const CartePublication({
    super.key,
    required this.api,
    required this.publication,
    required this.moiId,
    required this.surCommentaires,
    required this.surReagir,
  });

  final ApiClient api;
  final Publication publication;
  final String? moiId;
  final VoidCallback surCommentaires;
  final VoidCallback surReagir;

  static const _visibilites = {
    'ETABLISSEMENT': 'Établissement',
    'FILIERE': 'Filière',
    'GROUPE': 'Groupe',
    'PRIVE': 'Privé',
  };

  String get _date {
    final locale = publication.creeLe.toLocal();
    return '${locale.day.toString().padLeft(2, '0')}/${locale.month.toString().padLeft(2, '0')}/${locale.year} ${locale.hour.toString().padLeft(2, '0')}:${locale.minute.toString().padLeft(2, '0')}';
  }

  @override
  Widget build(BuildContext context) {
    final estAuteur = moiId != null && publication.auteurId == moiId;
    return Card(
      margin: const EdgeInsets.symmetric(horizontal: 12, vertical: 6),
      child: Padding(
        padding: const EdgeInsets.all(12),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Row(
              children: [
                Icon(
                  publication.auteurId == moiId ? Icons.person : Icons.account_circle,
                  color: Theme.of(context).colorScheme.primary,
                ),
                const SizedBox(width: 8),
                Expanded(
                  child: Text(
                    estAuteur ? 'Vous' : 'Membre du campus',
                    style: const TextStyle(fontWeight: FontWeight.bold),
                  ),
                ),
                Chip(
                  label: Text(_visibilites[publication.visibilite] ?? publication.visibilite, textScaler: TextScaler.linear(0.8)),
                  visualDensity: VisualDensity.compact,
                ),
              ],
            ),
            const SizedBox(height: 8),
            Text(publication.texte),
            const SizedBox(height: 8),
            Text(_date, style: Theme.of(context).textTheme.bodySmall),
            const Divider(height: 20),
            Row(
              mainAxisAlignment: MainAxisAlignment.spaceEvenly,
              children: [
                TextButton.icon(
                  onPressed: surReagir,
                  icon: const Icon(Icons.favorite_border),
                  label: const Text("J'aime"),
                ),
                TextButton.icon(
                  onPressed: surCommentaires,
                  icon: const Icon(Icons.comment_outlined),
                  label: const Text('Commentaires'),
                ),
              ],
            ),
          ],
        ),
      ),
    );
  }
}

/// Volet inférieur : liste des commentaires et saisie d'un nouveau commentaire
/// ou d'une réponse (deux niveaux, SOC-003).
class _VoletCommentaires extends StatefulWidget {
  const _VoletCommentaires({required this.api, required this.publication, required this.commentaires});

  final ApiClient api;
  final Publication publication;
  final List<Commentaire> commentaires;

  @override
  State<_VoletCommentaires> createState() => _VoletCommentairesState();
}

class _VoletCommentairesState extends State<_VoletCommentaires> {
  final TextEditingController _saisie = TextEditingController();
  String? _reponseA; // identifiant du commentaire auquel répondre

  @override
  void dispose() {
    _saisie.dispose();
    super.dispose();
  }

  Future<void> _envoyer() async {
    final texte = _saisie.text.trim();
    if (texte.isEmpty) return;
    try {
      await widget.api.post('publications/${widget.publication.id}/commentaires', {
        if (_reponseA != null) 'parentId': _reponseA,
        'texte': texte,
      });
      _saisie.clear();
      setState(() => _reponseA = null);
      if (!mounted) return;
      // Recharger la liste dans le volet.
      final brut = await widget.api.get('publications/${widget.publication.id}/commentaires');
      setState(() {
        widget.commentaires
          ..clear()
          ..addAll((brut as List).map((e) => Commentaire.depuis(e as Map<String, dynamic>)));
      });
    } catch (erreur) {
      if (mounted) {
        ScaffoldMessenger.of(context).showSnackBar(SnackBar(content: Text(messageErreur(erreur))));
      }
    }
  }

  @override
  Widget build(BuildContext context) {
    final racines = widget.commentaires.where((c) => c.parentId == null).toList();
    final reponses = widget.commentaires.where((c) => c.parentId != null).toList();
    return Padding(
      padding: EdgeInsets.only(bottom: MediaQuery.of(context).viewInsets.bottom),
      child: DraggableScrollableSheet(
        expand: false,
        initialChildSize: 0.6,
        builder: (context, scrollController) => Column(
          children: [
            Padding(
              padding: const EdgeInsets.all(16),
              child: Text('Commentaires', style: Theme.of(context).textTheme.titleLarge),
            ),
            Expanded(
              child: ListView(
                controller: scrollController,
                children: [
                  for (final commentaire in racines)
                    ListTile(
                      leading: const Icon(Icons.account_circle),
                      title: Text(commentaire.texte),
                      trailing: TextButton(
                        onPressed: () => setState(() => _reponseA = commentaire.id),
                        child: const Text('Répondre'),
                      ),
                      subtitle: reponses
                          .where((r) => r.parentId == commentaire.id)
                          .map((r) => Padding(
                                padding: const EdgeInsets.only(top: 4),
                                child: Text('↳ ${r.texte}', style: Theme.of(context).textTheme.bodySmall),
                              ))
                          .toList()
                          .isEmpty
                          ? null
                          : Column(
                              crossAxisAlignment: CrossAxisAlignment.start,
                              children: reponses
                                  .where((r) => r.parentId == commentaire.id)
                                  .map((r) => Padding(
                                        padding: const EdgeInsets.only(top: 4),
                                        child: Text('↳ ${r.texte}', style: Theme.of(context).textTheme.bodySmall),
                                      ))
                                  .toList(),
                            ),
                    ),
                  if (racines.isEmpty)
                    const Padding(
                      padding: EdgeInsets.all(24),
                      child: Center(child: Text('Soyez le premier à commenter.')),
                    ),
                ],
              ),
            ),
            if (_reponseA != null)
              Padding(
                padding: const EdgeInsets.symmetric(horizontal: 16),
                child: Row(
                  children: [
                    Expanded(child: Text('Réponse en cours', style: Theme.of(context).textTheme.bodySmall)),
                    TextButton(onPressed: () => setState(() => _reponseA = null), child: const Text('Annuler')),
                  ],
                ),
              ),
            Padding(
              padding: const EdgeInsets.fromLTRB(16, 0, 16, 16),
              child: Row(
                children: [
                  Expanded(
                    child: TextField(
                      controller: _saisie,
                      decoration: const InputDecoration(hintText: 'Écrire un commentaire…'),
                      onSubmitted: (_) => _envoyer(),
                    ),
                  ),
                  IconButton(
                    icon: const Icon(Icons.send),
                    onPressed: _envoyer,
                  ),
                ],
              ),
            ),
          ],
        ),
      ),
    );
  }
}
