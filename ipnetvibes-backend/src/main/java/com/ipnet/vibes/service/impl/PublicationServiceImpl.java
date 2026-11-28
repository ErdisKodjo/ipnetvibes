package com.ipnet.vibes.service.impl;

import com.ipnet.vibes.service.interfaces.PublicationService;

import tools.jackson.databind.ObjectMapper;
import com.ipnet.vibes.entity.Utilisateur;
import com.ipnet.vibes.service.interfaces.CacheLectures;
import com.ipnet.vibes.exception.ApiException;
import com.ipnet.vibes.service.interfaces.StockageFichiers;
import com.ipnet.vibes.entity.Club;
import com.ipnet.vibes.entity.Commentaire;
import com.ipnet.vibes.entity.RoleUtilisateur;
import com.ipnet.vibes.entity.MediaPublication;
import com.ipnet.vibes.entity.Publication;
import com.ipnet.vibes.entity.Reaction;
import com.ipnet.vibes.entity.TypeReaction;
import com.ipnet.vibes.entity.Visibilite;
import com.ipnet.vibes.repository.ClubRepository;
import com.ipnet.vibes.repository.CommentaireRepository;
import com.ipnet.vibes.repository.MembreClubRepository;
import com.ipnet.vibes.repository.MediaPublicationRepository;
import com.ipnet.vibes.repository.PublicationRepository;
import com.ipnet.vibes.repository.ReactionRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class PublicationServiceImpl implements PublicationService {

    /** A5 — fenêtre d'édition d'une publication après sa création (ou dernière modification). */
    static final Duration FENETRE_EDITION = Duration.ofMinutes(15);

    private final PublicationRepository publications;
    private final ClubRepository clubs;
    private final MembreClubRepository membresClub;
    private final CommentaireRepository commentaires;
    private final ReactionRepository reactions;
    private final MediaPublicationRepository medias;
    private final Acteur acteur;
    private final StockageFichiers stockage;
    private final ApplicationEventPublisher events;
    private static final UUID NIL = new UUID(0, 0);

    private final Clock clock;
    private final CacheLectures cache;
    private final ObjectMapper json;
    private final MentionService mentions;
    private final com.ipnet.vibes.service.interfaces.NotificationService notifications;
    private final MiniatureService miniatures;

    public PublicationServiceImpl(PublicationRepository publications, ClubRepository clubs, MembreClubRepository membresClub,
                              CommentaireRepository commentaires, ReactionRepository reactions, MediaPublicationRepository medias, Acteur acteur,
                              StockageFichiers stockage, ApplicationEventPublisher events, Clock clock,
                              CacheLectures cache, ObjectMapper json, MentionService mentions,
                              com.ipnet.vibes.service.interfaces.NotificationService notifications,
                              MiniatureService miniatures) {
        this.publications = publications;
        this.clubs = clubs;
        this.membresClub = membresClub;
        this.commentaires = commentaires;
        this.reactions = reactions;
        this.medias = medias;
        this.acteur = acteur;
        this.stockage = stockage;
        this.events = events;
        this.clock = clock;
        this.cache = cache;
        this.json = json;
        this.mentions = mentions;
        this.notifications = notifications;
        this.miniatures = miniatures;
    }

    @Transactional
    public Publication publier(String texte, Visibilite visibilite) {
        Utilisateur auteur = acteur.courant();
        UUID filiere = Acteur.filiere(auteur);
        UUID groupe = Acteur.groupe(auteur);
        if (visibilite == Visibilite.FILIERE && filiere == null) {
            throw new ApiException(HttpStatus.UNPROCESSABLE_ENTITY, "FILIERE_ABSENTE", "Ce compte n'est rattaché à aucune filière");
        }
        if (visibilite == Visibilite.GROUPE && groupe == null) {
            throw new ApiException(HttpStatus.UNPROCESSABLE_ENTITY, "GROUPE_ABSENT", "Ce compte n'est rattaché à aucun groupe");
        }
        Publication publication = publications.save(new Publication(
                auteur.getPublicId(), texte.trim(), visibilite,
                visibilite == Visibilite.FILIERE ? filiere : null,
                visibilite == Visibilite.GROUPE ? groupe : null,
                clock.instant()));
        cache.invalider("fil");
        // A6 — les membres du cercle mentionnés reçoivent une notification in-app.
        aviserMentions(publication, auteur);
        return publication;
    }

    /** A6 — notification in-app des membres mentionnés, cercle par cercle. */
    private void aviserMentions(Publication publication, Utilisateur auteur) {
        UUID filiere = publication.getFiliereId();
        UUID groupe = publication.getGroupeId();
        List<com.ipnet.vibes.entity.Utilisateur> mentionnes = mentions.resoudre(
                publication.getContenu(), publication.getVisibilite(), filiere, groupe, auteur.getPublicId());
        for (com.ipnet.vibes.entity.Utilisateur mentionne : mentionnes) {
            notifications.aviser(mentionne.getPublicId(), "MENTION",
                    auteur.getPrenom() + " vous a mentionné",
                    "Dans une publication : « " + extrait(publication.getContenu()) + " »");
        }
    }

    /** A6 — extrait lisible de la publication pour le corps de la notification. */
    private String extrait(String texte) {
        return texte.length() <= 80 ? texte : texte.substring(0, 77) + "…";
    }

    /**
     * A5 — édition réservée à l'auteur, dans les 15 minutes suivant la
     * publication (ou la dernière modification). Le cache du fil est
     * invalidé pour que la correction apparaisse immédiatement.
     */
    @Transactional
    public Publication modifier(UUID publicationId, String texte) {
        Publication publication = exigerLecture(publicationId);
        Utilisateur auteur = acteur.courant();
        if (!publication.getAuteurId().equals(auteur.getPublicId())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "PAS_LAUTEUR", "Seul l'auteur peut modifier sa publication");
        }
        if (!publication.encoreEditable(clock.instant(), FENETRE_EDITION)) {
            throw new ApiException(HttpStatus.CONFLICT, "FENETRE_EXPIREE",
                    "La publication n'est plus modifiable (15 minutes après publication)");
        }
        publication.modifier(texte.trim(), clock.instant());
        Publication enregistree = publications.save(publication);
        cache.invalider("fil");
        return enregistree;
    }

    /**
     * A4 — fil par curseur (keyset) : le couple (creeLe, publicId) du
     * dernier élément reçu sert de borne strictement exclue. Le tri stable
     * (creeLe desc, publicId desc) garantit qu'une publication arrivée
     * pendant la lecture n'est ni sautée ni répétée, contrairement à la
     * pagination par décalage. Un hashtag éventuel (A6) filtre le résultat
     * dans les cercles déjà restreints par la requête.
     */
    @Transactional(readOnly = true)
    public List<Publication> filCurseur(Instant curseurDate, UUID curseurId, int taille, String hashtag) {
        Utilisateur lecteur = acteur.courant();
        UUID filiere = Acteur.filiere(lecteur);
        UUID groupe = Acteur.groupe(lecteur);
        List<Publication> page;
        if (curseurDate == null || curseurId == null) {
            page = publications.filPremierePage(
                    lecteur.getPublicId(),
                    filiere == null ? NIL : filiere,
                    groupe == null ? NIL : groupe,
                    Visibilite.ETABLISSEMENT, Visibilite.FILIERE, Visibilite.GROUPE,
                    PageRequest.of(0, taille));
        } else {
            page = publications.filApres(
                    lecteur.getPublicId(),
                    filiere == null ? NIL : filiere,
                    groupe == null ? NIL : groupe,
                    Visibilite.ETABLISSEMENT, Visibilite.FILIERE, Visibilite.GROUPE,
                    curseurDate, curseurId,
                    PageRequest.of(0, taille));
        }
        if (hashtag != null && !hashtag.isBlank()) {
            String attendu = "#" + hashtag.trim().toLowerCase();
            page = page.stream()
                    .filter(p -> containsHashtag(p.getContenu(), attendu))
                    .toList();
        }
        return page;
    }

    /** A6 — un hashtag est précédé d'un espace ou du début du texte. */
    private boolean containsHashtag(String texte, String hashtagMinuscule) {
        String contenu = " " + texte.toLowerCase();
        int indice = contenu.indexOf(hashtagMinuscule);
        while (indice >= 0) {
            char apres = indice + hashtagMinuscule.length() < contenu.length()
                    ? contenu.charAt(indice + hashtagMinuscule.length())
                    : ' ';
            if (apres == ' ' || apres == '.' || apres == ',' || apres == '!' || apres == '?'
                    || apres == ':' || apres == ';' || apres == ')') {
                return true;
            }
            indice = contenu.indexOf(hashtagMinuscule, indice + 1);
        }
        return false;
    }

    @Transactional(readOnly = true)
    public Page<Publication> fil(int page, int taille) {
        Utilisateur lecteur = acteur.courant();
        UUID filiere = Acteur.filiere(lecteur);
        UUID groupe = Acteur.groupe(lecteur);
        String cle = "fil:" + lecteur.getPublicId() + ":" + page + ":" + taille + ":" + cache.version("fil");
        var garde = cache.lire(cle);
        if (garde.isPresent()) {
            try {
                PageFil pageFil = json.readValue(garde.get(), PageFil.class);
                List<Publication> contenu = pageFil.contenu().stream().map(LigneFil::publication).toList();
                return new PageImpl<>(contenu, PageRequest.of(page, taille), pageFil.total());
            } catch (Exception ignore) {
                cache.invalider("fil");
            }
        }
        Page<Publication> resultat = publications.fil(
                lecteur.getPublicId(),
                filiere == null ? NIL : filiere,
                groupe == null ? NIL : groupe,
                Visibilite.ETABLISSEMENT,
                Visibilite.FILIERE,
                Visibilite.GROUPE,
                PageRequest.of(page, taille, Sort.by(Sort.Direction.DESC, "creeLe")));
        try {
            cache.memoriser(cle, json.writeValueAsString(PageFil.depuis(resultat)), Duration.ofMinutes(2));
        } catch (Exception ignore) {
            cache.invalider("fil");
        }
        return resultat;
    }

    public record LigneFil(UUID publicId, UUID auteurId, String contenu, Visibilite visibilite, UUID filiereId, UUID groupeId, Instant creeLe,
                           Instant modifieLe) {
        static LigneFil depuis(Publication publication) {
            return new LigneFil(publication.getPublicId(), publication.getAuteurId(), publication.getContenu(), publication.getVisibilite(),
                    publication.getFiliereId(), publication.getGroupeId(), publication.getCreeLe(), publication.getModifieLe());
        }

        Publication publication() {
            Publication copie = new Publication(auteurId, contenu, visibilite, filiereId, groupeId, creeLe);
            copie.definirPublicId(publicId);
            if (modifieLe != null) {
                copie.modifier(contenu, modifieLe);
            }
            return copie;
        }
    }

    public record PageFil(List<LigneFil> contenu, long total) {
        static PageFil depuis(Page<Publication> page) {
            return new PageFil(page.getContent().stream().map(LigneFil::depuis).toList(), page.getTotalElements());
        }
    }

    @Transactional
    public Commentaire commenter(UUID publicationId, UUID parentId, String texte) {
        Publication publication = exigerLecture(publicationId);
        Utilisateur auteur = acteur.courant();
        if (parentId != null) {
            Commentaire parent = commentaires.findByPublicId(parentId)
                    .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "COMMENTAIRE_INTROUVABLE", "Commentaire introuvable"));
            if (!parent.getPublicationId().equals(publicationId)) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "COMMENTAIRE_HORS_PUBLICATION", "Le commentaire parent appartient à une autre publication");
            }
            if (parent.getParentId() != null) {
                throw new ApiException(HttpStatus.UNPROCESSABLE_ENTITY, "COMMENTAIRE_NIVEAU", "Un commentaire ne répond qu'au message ou à une réponse");
            }
        }
        Commentaire commentaire = commentaires.save(new Commentaire(
                publicationId, auteur.getPublicId(), parentId, texte.trim(), clock.instant()));
        if (!publication.getAuteurId().equals(auteur.getPublicId())) {
            events.publishEvent(new Avis(publication.getAuteurId(), "COMMENTAIRE", "Nouveau commentaire", texte.trim()));
        }
        return commentaire;
    }

    @Transactional(readOnly = true)
    public java.util.List<Commentaire> commentaires(UUID publicationId) {
        exigerLecture(publicationId);
        return commentaires.findByPublicationIdOrderByCreeLeAsc(publicationId);
    }

    @Transactional
    public Reaction reagir(UUID publicationId, TypeReaction type) {
        Publication publication = exigerLecture(publicationId);
        Utilisateur auteur = acteur.courant();
        Reaction reaction = reactions.findByPublicationIdAndAuteurId(publicationId, auteur.getPublicId())
                .orElseGet(() -> reactions.save(new Reaction(publicationId, auteur.getPublicId(), type)));
        reaction.changer(type);
        if (!publication.getAuteurId().equals(auteur.getPublicId())) {
            events.publishEvent(new Avis(publication.getAuteurId(), "REACTION", "Nouvelle réaction", type.name()));
        }
        return reaction;
    }

    @Transactional
    public void retirerReaction(UUID publicationId) {
        exigerLecture(publicationId);
        reactions.findByPublicationIdAndAuteurId(publicationId, acteur.courant().getPublicId())
                .ifPresent(reactions::delete);
    }

    @Transactional
    public MediaPublication joindre(UUID publicationId, String nom, String typeMime, byte[] contenu) {
        Publication publication = publications.findByPublicId(publicationId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "PUBLICATION_INTROUVABLE", "Publication introuvable"));
        if (!publication.getAuteurId().equals(acteur.courant().getPublicId())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "ACCES_REFUSE", "Seul l'auteur joint un média");
        }
        if (contenu.length == 0 || contenu.length > 20 * 1024 * 1024) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "FICHIER_REFUSE", "Le fichier est vide ou dépasse 20 Mo");
        }
        String cle = stockage.deposer("publications/" + publicationId, nom, contenu);
        // A7 — miniature 640 px pour le fil : l'original ne part qu'à la demande.
        String cleMiniature = null;
        if (miniatures.estUneImage(typeMime)) {
            byte[] reduite = miniatures.miniature(contenu);
            if (reduite != null) {
                cleMiniature = stockage.deposer("miniatures/" + publicationId,
                        "miniature-" + nom, reduite);
            } else {
                miniatures.signalerEchec(nom);
            }
        }
        return medias.save(new MediaPublication(publicationId, nom, cle,
                typeMime == null || typeMime.isBlank() ? "application/octet-stream" : typeMime,
                cleMiniature));
    }

    @Transactional(readOnly = true)
    public List<MediaPublication> medias(UUID publicationId) {
        exigerLecture(publicationId);
        return medias.findByPublicationId(publicationId);
    }

    @Transactional(readOnly = true)
    public MediaPublication media(UUID mediaId) {
        MediaPublication media = medias.findByPublicId(mediaId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "MEDIA_INTROUVABLE", "Média introuvable"));
        exigerLecture(media.getPublicationId());
        return media;
    }

    public byte[] contenu(MediaPublication media) {
        return stockage.lire(media.getCleStockage());
    }

    /**
     * A7 — contenu de la miniature du média ; lève MINIATURE_ABSENTE
     * si le média n'en a pas (non-image ou déjà plus étroit que 640 px).
     */
    public byte[] miniature(MediaPublication media) {
        if (media.getCleMiniature() == null) {
            throw MiniatureService.pasDeMiniature();
        }
        return stockage.lire(media.getCleMiniature());
    }

    public Publication exigerLecture(UUID publicationId) {
        Publication publication = publications.findByPublicId(publicationId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "PUBLICATION_INTROUVABLE", "Publication introuvable"));
        Utilisateur lecteur = acteur.courant();
        if (publication.getClubId() != null) {
            return exigerClub(publication, lecteur);
        }
        if (!publication.visiblePar(lecteur.getPublicId(), Acteur.filiere(lecteur), Acteur.groupe(lecteur))) {
            throw new ApiException(HttpStatus.FORBIDDEN, "ACCES_REFUSE", "Cette publication ne vous est pas visible");
        }
        return publication;
    }

    private Publication exigerClub(Publication publication, Utilisateur lecteur) {
        if (lecteur.getRole() == RoleUtilisateur.PARENT) {
            throw new ApiException(HttpStatus.FORBIDDEN, "ACCES_REFUSE", "Les clubs sont réservés au campus");
        }
        Club club = clubs.findByPublicId(publication.getClubId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "CLUB_INTROUVABLE", "Club introuvable"));
        boolean membre = membresClub.existsByClubIdAndUtilisateurId(club.getPublicId(), lecteur.getPublicId());
        if (club.isPrive() && !membre) {
            throw new ApiException(HttpStatus.FORBIDDEN, "ACCES_REFUSE", "Ce club est réservé à ses membres");
        }
        return publication;
    }
}
