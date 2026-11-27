import 'package:file_picker/file_picker.dart';
import 'package:material_ui/material_ui.dart';

import '../core/api_client.dart';
import '../core/cache_local.dart';
import '../core/modeles.dart';

/// Onglet Académique : cours, devoirs (statut de rendu), notes publiées
/// et emploi du temps hebdomadaire (ACA-001 à ACA-004 du backlog).
class AcademiqueOnglet extends StatefulWidget {
  const AcademiqueOnglet({super.key, required this.api});

  final ApiClient api;

  @override
  State<AcademiqueOnglet> createState() => _AcademiqueOngletState();
}

class _AcademiqueOngletState extends State<AcademiqueOnglet> {
  final CacheLocal _cache = CacheLocal();
  List<Cours> _cours = [];
  List<Seance> _seances = [];
  bool _chargement = false;
  bool _horsLigne = false;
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
      final profil = Profil.depuis(await widget.api.get('moi') as Map<String, dynamic>);
      final coursBrut = await widget.api.get('cours');
      final cours = (coursBrut as List).map((e) => Cours.depuis(e as Map<String, dynamic>)).toList();
      // Emploi du temps : les séances sont publiées par filière.
      List<Seance> seances = [];
      if (profil.filiereId != null) {
        final seancesBrut = await widget.api.get('filieres/${profil.filiereId}/seances');
        seances = (seancesBrut as List).map((e) => Seance.depuis(e as Map<String, dynamic>)).toList();
      }
      // Cache hors ligne (R07) : cours et EDT de la filière.
      await _cache.ecrire('cours', coursBrut);
      await _cache.ecrire('seances', seances);
      if (!mounted) return;
      setState(() {
        _cours = cours;
        _seances = seances;
        _horsLigne = false;
      });
    } on ApiException catch (_) {
      // Repli hors ligne (R07) : servir le cache s'il existe.
      final coursCache = await _cache.lire('cours');
      final seancesCache = await _cache.lire('seances');
      if (coursCache != null) {
        if (!mounted) return;
        setState(() {
          _cours = (coursCache as List).map((e) => Cours.depuis(e as Map<String, dynamic>)).toList();
          _seances = (seancesCache == null)
              ? []
              : (seancesCache as List).map((e) => Seance.depuis(e as Map<String, dynamic>)).toList();
          _horsLigne = true;
        });
      } else if (mounted) {
        setState(() => _erreur = 'Connexion impossible et aucun cache disponible.');
      }
    } finally {
      if (mounted) setState(() => _chargement = false);
    }
  }

  @override
  Widget build(BuildContext context) {
    if (_chargement) return const Center(child: CircularProgressIndicator());
    if (_erreur.isNotEmpty) {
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
    return Column(
      children: [
        if (_horsLigne)
          Material(
            color: Theme.of(context).colorScheme.secondary.withValues(alpha: 0.2),
            child: const ListTile(
              dense: true,
              leading: Icon(Icons.cloud_off),
              title: Text('Hors ligne — cours et emploi du temps en cache', textScaler: TextScaler.linear(0.9)),
            ),
          ),
        Expanded(
          child: DefaultTabController(
            length: 2,
            child: Column(
              children: [
                const TabBar(
                  tabs: [
                    Tab(text: 'Mes cours'),
                    Tab(text: 'Emploi du temps'),
                  ],
                ),
                Expanded(
                  child: TabBarView(
                    children: [
                      _ListeCours(api: widget.api, cours: _cours),
                      _EmploiDuTemps(seances: _seances),
                    ],
                  ),
                ),
              ],
            ),
          ),
        ),
      ],
    );
    // Les rôles enseignant et administrateur voient tous les cours ;
    // l'API filtre déjà selon la session (`GET /cours`).
  }
}

/// Liste des cours ; un appui ouvre le détail (chapitres, devoirs, notes).
class _ListeCours extends StatelessWidget {
  const _ListeCours({required this.api, required this.cours});

  final ApiClient api;
  final List<Cours> cours;

  @override
  Widget build(BuildContext context) {
    if (cours.isEmpty) {
      return const Center(child: Text('Aucun cours visible pour votre profil.'));
    }
    return ListView.builder(
      itemCount: cours.length,
      itemBuilder: (context, index) {
        final c = cours[index];
        return ListTile(
          leading: const Icon(Icons.menu_book_outlined),
          title: Text(c.nom),
          subtitle: Text([if (c.code.isNotEmpty) c.code, if (c.annee != null) c.annee].whereType<String>().join(' · ')),
          trailing: const Icon(Icons.chevron_right),
          onTap: () => Navigator.push(
            context,
            MaterialPageRoute(builder: (context) => EcranDetailCours(api: api, cours: c)),
          ),
        );
      },
    );
  }
}

/// Détail d'un cours : chapitres, devoirs, notes et moyenne (ACA-002/003).
class EcranDetailCours extends StatefulWidget {
  const EcranDetailCours({super.key, required this.api, required this.cours});

  final ApiClient api;
  final Cours cours;

  @override
  State<EcranDetailCours> createState() => _EcranDetailCoursState();
}

class _EcranDetailCoursState extends State<EcranDetailCours> {
  List<Devoir> _devoirs = [];
  List<Note> _notes = [];
  String _moyenne = '';
  bool _chargement = false;

  @override
  void initState() {
    super.initState();
    _charger();
  }

  Future<void> _charger() async {
    setState(() => _chargement = true);
    try {
      final devoirsBrut = await widget.api.get('cours/${widget.cours.id}/devoirs');
      final notesBrut = await widget.api.get('cours/${widget.cours.id}/notes');
      final moyenneBrut = await widget.api.get('cours/${widget.cours.id}/moyenne');
      if (!mounted) return;
      setState(() {
        _devoirs = (devoirsBrut as List).map((e) => Devoir.depuis(e as Map<String, dynamic>)).toList();
        _notes = (notesBrut as List)
            .map((e) => Note.depuis(e as Map<String, dynamic>))
            .where((n) => n.publiee) // un étudiant ne voit que les notes publiées
            .toList();
        _moyenne = (moyenneBrut as Map<String, dynamic>)['moyenne']?.toString() ?? '';
      });
    } catch (erreur) {
      if (mounted) {
        ScaffoldMessenger.of(context).showSnackBar(SnackBar(content: Text(messageErreur(erreur))));
      }
    } finally {
      if (mounted) setState(() => _chargement = false);
    }
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: Text(widget.cours.nom)),
      floatingActionButton: null,
      body: _chargement
          ? const Center(child: CircularProgressIndicator())
          : RefreshIndicator(
              onRefresh: _charger,
              child: ListView(
                padding: const EdgeInsets.all(12),
                children: [
                  if (_moyenne.isNotEmpty)
                    Card(
                      color: Theme.of(context).colorScheme.secondary.withValues(alpha: 0.15),
                      child: ListTile(
                        leading: const Icon(Icons.calculate_outlined),
                        title: const Text('Moyenne du cours'),
                        trailing: Text(_moyenne, style: const TextStyle(fontSize: 18, fontWeight: FontWeight.bold)),
                      ),
                    ),
                  const SizedBox(height: 8),
                  Text('Devoirs', style: Theme.of(context).textTheme.titleMedium),
                  if (_devoirs.isEmpty)
                    const Padding(
                      padding: EdgeInsets.all(16),
                      child: Text('Aucun devoir pour ce cours.'),
                    ),
                  ..._devoirs.map((d) => _CarteDevoir(api: widget.api, devoir: d, surChange: _charger)),
                  const SizedBox(height: 8),
                  Text('Notes publiées', style: Theme.of(context).textTheme.titleMedium),
                  if (_notes.isEmpty)
                    const Padding(
                      padding: EdgeInsets.all(16),
                      child: Text('Aucune note publiée pour ce cours.'),
                    ),
                  ..._notes.map((n) => ListTile(
                        leading: const Icon(Icons.grade_outlined),
                        title: Text('${n.valeur} / ${n.bareme}'),
                        subtitle: n.appreciation != null && n.appreciation!.isNotEmpty ? Text(n.appreciation!) : null,
                      )),
                ],
              ),
            ),
    );
  }
}

/// Carte d'un devoir : consigne, date limite, statut, dépôt de fichier.
class _CarteDevoir extends StatelessWidget {
  const _CarteDevoir({required this.api, required this.devoir, required this.surChange});

  final ApiClient api;
  final Devoir devoir;
  final VoidCallback surChange;

  static const _couleursStatut = {
    'A_RENDRE': Colors.orange,
    'RENDU': Colors.blue,
    'EN_RETARD': Colors.red,
    'CORRIGE': Colors.green,
  };

  static const _libellesStatut = {
    'A_RENDRE': 'À rendre',
    'RENDU': 'Rendu',
    'EN_RETARD': 'En retard',
    'CORRIGE': 'Corrigé',
  };

  String _dateLimite() {
    final d = devoir.dateLimite;
    if (d == null) return '';
    final locale = d.toLocal();
    return '${locale.day.toString().padLeft(2, '0')}/${locale.month.toString().padLeft(2, '0')}/${locale.year} ${locale.hour.toString().padLeft(2, '0')}:${locale.minute.toString().padLeft(2, '0')}';
  }

  @override
  Widget build(BuildContext context) {
    final couleur = _couleursStatut[devoir.statut] ?? Colors.grey;
    return Card(
      margin: const EdgeInsets.symmetric(vertical: 4),
      child: Padding(
        padding: const EdgeInsets.all(12),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Row(
              children: [
                Expanded(child: Text(devoir.titre, style: const TextStyle(fontWeight: FontWeight.bold))),
                Chip(
                  label: Text(
                    _libellesStatut[devoir.statut] ?? devoir.statut,
                    style: TextStyle(color: couleur),
                  ),
                  visualDensity: VisualDensity.compact,
                ),
              ],
            ),
            if (devoir.consigne.isNotEmpty) ...[
              const SizedBox(height: 4),
              Text(devoir.consigne),
            ],
            const SizedBox(height: 4),
            Text(
              'Limite : ${_dateLimite()}${devoir.bareme != null ? ' · barème $devoir.bareme' : ''}',
              style: Theme.of(context).textTheme.bodySmall,
            ),
            if (devoir.aRendre)
              Align(
                alignment: Alignment.centerRight,
                child: TextButton.icon(
                  icon: const Icon(Icons.upload_file),
                  label: const Text('Déposer un rendu'),
                  onPressed: () => _deposer(context),
                ),
              ),
          ],
        ),
      ),
    );
  }

  /// Sélectionne un fichier natif (file_picker) et le dépose en multipart
  /// sur `POST /devoirs/{id}/rendus` (ACA-002) ; le statut passe à RENDU.
  Future<void> _deposer(BuildContext context) async {
    try {
      final fichiers = await FilePicker.pickFiles();
      if (fichiers.isEmpty) return;
      final fichier = fichiers.first;
      final octets = await fichier.readAsBytes();
      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(content: Text('Dépôt en cours…'), duration: Duration(seconds: 1)),
      );
      await api.postFichier('devoirs/${devoir.id}/rendus', fichier.name, octets);
      if (context.mounted) {
        ScaffoldMessenger.of(context).showSnackBar(
          SnackBar(content: Text('« ${devoir.titre} » déposé — statut mis à jour.')),
        );
      }
      surChange();
    } on ApiException catch (erreur) {
      if (context.mounted) {
        ScaffoldMessenger.of(context).showSnackBar(SnackBar(content: Text(erreur.message)));
      }
    } catch (_) {
      if (context.mounted) {
        ScaffoldMessenger.of(context).showSnackBar(
          const SnackBar(content: Text('Dépôt impossible : vérifiez le fichier et le réseau.')),
        );
      }
    }
  }
}

/// Emploi du temps hebdomadaire groupé par jour (ACA-004).
class _EmploiDuTemps extends StatelessWidget {
  const _EmploiDuTemps({required this.seances});

  final List<Seance> seances;

  static const _jours = ['LUNDI', 'MARDI', 'MERCREDI', 'JEUDI', 'VENDREDI', 'SAMEDI', 'DIMANCHE'];
  static const _libellesJour = {
    'LUNDI': 'Lundi', 'MARDI': 'Mardi', 'MERCREDI': 'Mercredi', 'JEUDI': 'Jeudi',
    'VENDREDI': 'Vendredi', 'SAMEDI': 'Samedi', 'DIMANCHE': 'Dimanche',
  };

  @override
  Widget build(BuildContext context) {
    if (seances.isEmpty) {
      return const Center(child: Text('Aucune séance programmée pour votre filière.'));
    }
    final parJour = <String, List<Seance>>{};
    for (final s in seances) {
      parJour.putIfAbsent(s.jour, () => []).add(s);
    }
    final joursTries = parJour.keys.toList()..sort((a, b) => _jours.indexOf(a).compareTo(_jours.indexOf(b)));
    return ListView(
      padding: const EdgeInsets.all(12),
      children: [
        for (final jour in joursTries) ...[
          Text(_libellesJour[jour] ?? jour, style: const TextStyle(fontWeight: FontWeight.bold, fontSize: 16)),
          ...parJour[jour]!.map((s) => ListTile(
                contentPadding: EdgeInsets.zero,
                leading: const Icon(Icons.schedule),
                title: Text('${s.heureDebut} – ${s.heureFin}'),
                subtitle: Text(s.salle),
              )),
          const Divider(),
        ],
      ],
    );
  }
}
