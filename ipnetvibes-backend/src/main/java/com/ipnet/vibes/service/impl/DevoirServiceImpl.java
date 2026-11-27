package com.ipnet.vibes.service.impl;

import com.ipnet.vibes.service.interfaces.DevoirService;

import com.ipnet.vibes.entity.Devoir;
import com.ipnet.vibes.entity.Rendu;
import com.ipnet.vibes.entity.StatutRendu;
import com.ipnet.vibes.repository.DevoirRepository;
import com.ipnet.vibes.repository.RenduRepository;
import com.ipnet.vibes.entity.RoleUtilisateur;
import com.ipnet.vibes.entity.Utilisateur;
import com.ipnet.vibes.repository.UtilisateurRepository;
import com.ipnet.vibes.exception.ApiException;
import com.ipnet.vibes.service.interfaces.StockageFichiers;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class DevoirServiceImpl implements DevoirService {

    private final DevoirRepository devoirs;
    private final RenduRepository rendus;
    private final UtilisateurRepository utilisateurs;
    private final AccesCours acces;
    private final StockageFichiers stockage;
    private final ApplicationEventPublisher events;
    private final Clock clock;

    public DevoirServiceImpl(DevoirRepository devoirs, RenduRepository rendus, UtilisateurRepository utilisateurs,
                         AccesCours acces, StockageFichiers stockage, ApplicationEventPublisher events, Clock clock) {
        this.devoirs = devoirs;
        this.rendus = rendus;
        this.utilisateurs = utilisateurs;
        this.acces = acces;
        this.stockage = stockage;
        this.events = events;
        this.clock = clock;
    }

    @Transactional
    public Devoir creer(UUID coursId, String titre, String consigne, Instant dateLimite, BigDecimal bareme, boolean autoriseRetard) {
        acces.exigerGestion(coursId);
        return devoirs.save(new Devoir(coursId, titre.trim(), consigne.trim(), dateLimite, bareme, autoriseRetard));
    }

    @Transactional(readOnly = true)
    public List<DevoirService.DevoirVue> duCours(UUID coursId) {
        acces.exigerLecture(coursId);
        return devoirs.findByCoursId(coursId).stream().map(devoir -> vue(devoir, acces.courant())).toList();
    }

    @Transactional(readOnly = true)
    public DevoirService.DevoirVue consulter(UUID devoirId) {
        Devoir devoir = trouver(devoirId);
        acces.exigerLecture(devoir.getCoursId());
        return vue(devoir, acces.courant());
    }

    private DevoirService.DevoirVue vue(Devoir devoir, Utilisateur utilisateur) {
        StatutRendu statut = StatutRendu.A_RENDRE;
        Instant horodatage = null;
        if (utilisateur.getRole() == RoleUtilisateur.ETUDIANT) {
            var rendu = rendus.findByDevoirIdAndEtudiantId(devoir.getPublicId(), utilisateur.getPublicId());
            if (rendu.isPresent()) {
                statut = rendu.get().getStatut();
                horodatage = rendu.get().getDateRendu();
            }
        }
        return new DevoirService.DevoirVue(devoir.getPublicId(), devoir.getCoursId(), devoir.getTitre(), devoir.getConsigne(),
                devoir.getDateLimite(), devoir.getBareme(), devoir.isAutoriseRetard(), statut, horodatage);
    }

    @Transactional
    public Rendu deposer(UUID devoirId, String nomFichier, byte[] contenu) {
        Devoir devoir = trouver(devoirId);
        acces.exigerLecture(devoir.getCoursId());
        Utilisateur etudiant = acces.courant();
        if (etudiant.getRole() != RoleUtilisateur.ETUDIANT) {
            throw new ApiException(HttpStatus.FORBIDDEN, "ACCES_REFUSE", "Seul un étudiant dépose un devoir");
        }
        if (contenu.length == 0 || contenu.length > 20 * 1024 * 1024) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "FICHIER_REFUSE", "Le fichier est vide ou dépasse 20 Mo");
        }
        Instant maintenant = clock.instant();
        boolean enRetard = !maintenant.isBefore(devoir.getDateLimite());
        if (enRetard && !devoir.isAutoriseRetard()) {
            throw new ApiException(HttpStatus.UNPROCESSABLE_ENTITY, "DEPOT_REFUSE", "La date limite est dépassée");
        }
        StatutRendu statut = enRetard ? StatutRendu.EN_RETARD : StatutRendu.RENDU;
        Rendu existant = rendus.findByDevoirIdAndEtudiantId(devoirId, etudiant.getPublicId()).orElse(null);
        if (existant != null && existant.getStatut() == StatutRendu.CORRIGE) {
            throw new ApiException(HttpStatus.CONFLICT, "DEVOIR_CORRIGE", "Ce devoir est déjà corrigé");
        }
        String cle = stockage.deposer("devoirs/" + devoirId, nomFichier, contenu);
        Rendu rendu = existant == null
                ? rendus.save(new Rendu(devoirId, etudiant.getPublicId(), nomFichier, cle, maintenant, statut))
                : existant;
        rendu.remplacer(nomFichier, cle, maintenant, statut);
        Utilisateur enseignant = utilisateurs.findByPublicId(acces.lire(devoir.getCoursId()).getEnseignantId()).orElseThrow();
        events.publishEvent(new EvenementsAcademiques.DevoirRendu(devoirId, devoir.getTitre(), enseignant.getEmail(), etudiant.getEmail()));
        return rendu;
    }

    private Devoir trouver(UUID devoirId) {
        return devoirs.findByPublicId(devoirId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "DEVOIR_INTROUVABLE", "Devoir introuvable"));
    }

}
