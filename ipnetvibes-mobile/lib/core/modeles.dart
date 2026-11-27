import '../core/api_client.dart';

/// Modèles de données consommés par l'application mobile.
///
/// Chaque modèle reflète le DTO correspondant de l'API `/api/v1`
/// (voir `ipnetvibes-backend/src/main/java/com/ipnet/vibes/dto/response/`).
/// Les dates arrivent en ISO 8601 UTC ; elles sont converties en `DateTime`
/// et restituées au format local dans les écrans.

/// Page paginée renvoyée par l'API (fil, conversations, notifications).
/// Renommée `PageApi` : `Page` est déjà un widget Flutter.
class PageApi<T> {
  final List<T> contenu;
  final int page;
  final int taille;
  final int total;

  PageApi({required this.contenu, required this.page, required this.taille, required this.total});

  bool get aUneSuite => (page + 1) * taille < total;

  static PageApi<T> depuis<T>(Map<String, dynamic> json, T Function(Map<String, dynamic>) depuisJson) {
    return PageApi(
      contenu: (json['contenu'] as List).map((e) => depuisJson(e as Map<String, dynamic>)).toList(),
      page: json['page'] as int,
      taille: json['taille'] as int,
      total: json['total'] as int,
    );
  }
}

/// Profil de la session (`GET /moi`) — utilisé par l'onglet Profil.
class Profil {
  final String id;
  final String email;
  final String nom;
  final String prenom;
  final String role;
  final String? filiereId;

  Profil({required this.id, required this.email, required this.nom, required this.prenom, required this.role, this.filiereId});

  String get nomComplet => '$prenom $nom'.trim();

  static Profil depuis(Map<String, dynamic> json) => Profil(
        id: json['publicId'] as String,
        email: json['email'] as String,
        nom: json['nom'] as String,
        prenom: json['prenom'] as String,
        role: json['role'] as String,
        filiereId: json['filiereId'] as String?,
      );
}

/// Publication du fil d'actualité (`GET /fil`).
class Publication {
  final String id;
  final String auteurId;
  final String texte;
  final String visibilite; // ETABLISSEMENT, FILIERE, GROUPE, PRIVE
  final DateTime creeLe;

  Publication({required this.id, required this.auteurId, required this.texte, required this.visibilite, required this.creeLe});

  static Publication depuis(Map<String, dynamic> json) => Publication(
        id: json['publicId'] as String,
        auteurId: json['auteurId'] as String,
        texte: json['texte'] as String,
        visibilite: json['visibilite'] as String,
        creeLe: DateTime.parse(json['creeLe'] as String),
      );
}

/// Commentaire d'une publication.
class Commentaire {
  final String id;
  final String auteurId;
  final String? parentId;
  final String texte;

  Commentaire({required this.id, required this.auteurId, this.parentId, required this.texte});

  static Commentaire depuis(Map<String, dynamic> json) => Commentaire(
        id: json['publicId'] as String,
        auteurId: json['auteurId'] as String,
        parentId: json['parentId'] as String?,
        texte: json['texte'] as String,
      );
}

/// Cours (`GET /cours`) — champ `annee` ajouté en V6 (établissement).
class Cours {
  final String id;
  final String nom;
  final String code;
  final String? filiereId;
  final String? annee;

  Cours({required this.id, required this.nom, required this.code, this.filiereId, this.annee});

  static Cours depuis(Map<String, dynamic> json) => Cours(
        id: json['publicId'] as String,
        nom: json['nom'] as String,
        code: json['code'] as String,
        filiereId: json['filiereId'] as String?,
        annee: json['annee'] as String?,
      );
}

/// Devoir d'un cours, avec son statut de rendu pour l'étudiant connecté.
class Devoir {
  final String id;
  final String titre;
  final String consigne;
  final DateTime? dateLimite;
  final String? bareme;
  final bool autoriseRetard;
  final String statut; // A_RENDRE, RENDU, EN_RETARD, CORRIGE
  final DateTime? horodatage;

  Devoir({
    required this.id,
    required this.titre,
    required this.consigne,
    this.dateLimite,
    this.bareme,
    required this.autoriseRetard,
    required this.statut,
    this.horodatage,
  });

  bool get aRendre => statut == 'A_RENDRE';

  static Devoir depuis(Map<String, dynamic> json) => Devoir(
        id: json['publicId'] as String,
        titre: json['titre'] as String,
        consigne: json['consigne'] as String? ?? '',
        dateLimite: json['dateLimite'] == null ? null : DateTime.parse(json['dateLimite'] as String),
        bareme: json['bareme'] == null ? null : json['bareme'].toString(),
        autoriseRetard: json['autoriseRetard'] as bool? ?? false,
        statut: json['statut'] as String? ?? 'A_RENDRE',
        horodatage: json['horodatage'] == null ? null : DateTime.parse(json['horodatage'] as String),
      );
}

/// Note publiée d'un cours.
class Note {
  final String id;
  final String etudiantId;
  final String valeur;
  final String bareme;
  final bool publiee;
  final String? appreciation;

  Note({required this.id, required this.etudiantId, required this.valeur, required this.bareme, required this.publiee, this.appreciation});

  static Note depuis(Map<String, dynamic> json) => Note(
        id: json['publicId'] as String,
        etudiantId: json['etudiantId'] as String,
        valeur: json['valeur'].toString(),
        bareme: json['bareme'].toString(),
        publiee: json['publiee'] as bool? ?? false,
        appreciation: json['appreciation'] as String?,
      );
}

/// Séance de l'emploi du temps (`GET /filieres/{id}/seances`).
class Seance {
  final String id;
  final String salle;
  final String jour; // LUNDI … DIMANCHE
  final String heureDebut; // HH:MM
  final String heureFin;

  Seance({required this.id, required this.salle, required this.jour, required this.heureDebut, required this.heureFin});

  static const _jours = ['LUNDI', 'MARDI', 'MERCREDI', 'JEUDI', 'VENDREDI', 'SAMEDI', 'DIMANCHE'];

  int get indexJour => _jours.indexOf(jour);

  static Seance depuis(Map<String, dynamic> json) => Seance(
        id: json['publicId'] as String,
        salle: json['salle'] as String? ?? '',
        jour: json['jour'] as String,
        heureDebut: _heure(json['heureDebut']),
        heureFin: _heure(json['heureFin']),
      );

  /// L'API sérialise `LocalTime` en `HH:MM:SS` ; on affiche `HH:MM`.
  static String _heure(dynamic valeur) {
    final brute = valeur?.toString() ?? '';
    return brute.length >= 5 ? brute.substring(0, 5) : brute;
  }
}

/// Conversation privée ou de groupe (`GET /conversations`).
class Conversation {
  final String id;
  final String type; // PRIVEE, GROUPE
  final String? titre;
  final DateTime? majLe;

  Conversation({required this.id, required this.type, this.titre, this.majLe});

  static Conversation depuis(Map<String, dynamic> json) => Conversation(
        id: json['publicId'] as String,
        type: json['type'] as String,
        titre: json['titre'] as String?,
        majLe: json['majLe'] == null ? null : DateTime.parse(json['majLe'] as String),
      );
}

/// Message d'une conversation (`ConversationService.MessageVue`).
class Message {
  final String id;
  final String auteurId;
  final String? texte;
  final String? nomFichier;
  final DateTime envoyeLe;
  final bool lu;

  Message({required this.id, required this.auteurId, this.texte, this.nomFichier, required this.envoyeLe, required this.lu});

  bool get avecFichier => nomFichier != null && nomFichier!.isNotEmpty;

  static Message depuis(Map<String, dynamic> json) => Message(
        id: json['publicId'] as String,
        auteurId: json['auteurId'] as String,
        texte: json['texte'] as String?,
        nomFichier: json['nomFichier'] as String?,
        envoyeLe: DateTime.parse(json['envoyeLe'] as String),
        lu: json['lu'] as bool? ?? false,
      );
}

/// Notification in-app (`GET /notifications`).
class Notification {
  final String id;
  final String type;
  final String titre;
  final String corps;
  final bool lue;
  final DateTime creeLe;

  Notification({required this.id, required this.type, required this.titre, required this.corps, required this.lue, required this.creeLe});

  static Notification depuis(Map<String, dynamic> json) => Notification(
        id: json['publicId'] as String,
        type: json['type'] as String,
        titre: json['titre'] as String,
        corps: json['corps'] as String,
        lue: json['lue'] as bool? ?? false,
        creeLe: DateTime.parse(json['creeLe'] as String),
      );
}

/// Petit utilitaire commun : exécute [appel] et transforme une `ApiException`
/// en message d'interface affichable (snack-bar), sans faire planter l'onglet.
String messageErreur(Object erreur) {
  if (erreur is ApiException) {
    return erreur.message;
  }
  return 'Connexion impossible. Vérifiez le réseau et réessayez.';
}
