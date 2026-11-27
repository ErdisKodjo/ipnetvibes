package com.ipnet.vibes.service.impl;

import com.ipnet.vibes.service.interfaces.SessionService;

import com.ipnet.vibes.service.interfaces.InvitationService;

import com.ipnet.vibes.entity.Filiere;
import com.ipnet.vibes.entity.Groupe;
import com.ipnet.vibes.entity.Invitation;
import com.ipnet.vibes.entity.RoleUtilisateur;
import com.ipnet.vibes.entity.Utilisateur;
import com.ipnet.vibes.repository.FiliereRepository;
import com.ipnet.vibes.repository.GroupeRepository;
import com.ipnet.vibes.repository.InvitationRepository;
import com.ipnet.vibes.repository.UtilisateurRepository;
import com.ipnet.vibes.exception.ApiException;
import com.ipnet.vibes.service.interfaces.Courrier;
import com.ipnet.vibes.utils.TokenHasher;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.UUID;

@Service
public class InvitationServiceImpl implements InvitationService {

    private final InvitationRepository invitations;
    private final UtilisateurRepository utilisateurs;
    private final FiliereRepository filieres;
    private final GroupeRepository groupes;
    private final PasswordEncoder passwordEncoder;
    private final TokenHasher tokenHasher;
    private final Courrier courrier;
    private final Clock clock;
    private final SessionService sessions;

    public InvitationServiceImpl(InvitationRepository invitations, UtilisateurRepository utilisateurs,
                             FiliereRepository filieres, GroupeRepository groupes,
                             PasswordEncoder passwordEncoder, TokenHasher tokenHasher,
                             Courrier courrier, Clock clock, SessionService sessions) {
        this.invitations = invitations;
        this.utilisateurs = utilisateurs;
        this.filieres = filieres;
        this.groupes = groupes;
        this.passwordEncoder = passwordEncoder;
        this.tokenHasher = tokenHasher;
        this.courrier = courrier;
        this.clock = clock;
        this.sessions = sessions;
    }

    @Transactional
    public String inviter(String email, RoleUtilisateur role, UUID filiereId, UUID groupeId) {
        String normalise = email.toLowerCase();
        if (utilisateurs.existsByEmail(normalise)) {
            throw new ApiException(HttpStatus.CONFLICT, "EMAIL_DEJA_UTILISE", "Un compte existe déjà pour cet e-mail");
        }
        if (role == RoleUtilisateur.ETUDIANT && filiereId == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "FILIERE_REQUISE", "Un étudiant est rattaché à une filière");
        }
        verifierRattachement(filiereId, groupeId);
        String token = tokenHasher.nouveau();
        Instant maintenant = clock.instant();
        invitations.save(new Invitation(
                                normalise,
                role,
                tokenHasher.hash(token),
                filiereId,
                groupeId,
                maintenant,
                maintenant.plusSeconds(7 * 86_400L)
        ));
        courrier.envoyer(normalise, "Invitation IPNETVIBES",
                "Votre lien est valable 7 jours. Jeton d'inscription : " + token);
        return token;
    }

    @Transactional
    public Session inscrire(String token, String motDePasse, String nom, String prenom) {
        MotDePasse.verifier(motDePasse);
        Invitation invitation = invitations.findByTokenHash(tokenHasher.hash(token))
                .filter(item -> item.utilisable(clock.instant()))
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "INVITATION_INVALIDE",
                        "Invitation absente, expirée ou déjà utilisée"));
        if (utilisateurs.existsByEmail(invitation.getEmail())) {
            throw new ApiException(HttpStatus.CONFLICT, "EMAIL_DEJA_UTILISE", "Un compte existe déjà pour cet e-mail");
        }
        Filiere filiere = invitation.getFiliereId() == null ? null : filieres.findByPublicId(invitation.getFiliereId()).orElse(null);
        Groupe groupe = invitation.getGroupeId() == null ? null : groupes.findByPublicId(invitation.getGroupeId()).orElse(null);
        Utilisateur utilisateur = new Utilisateur(
                invitation.getEmail(),
                passwordEncoder.encode(motDePasse),
                nom.trim(),
                prenom.trim(),
                invitation.getRole(),
                filiere,
                groupe,
                clock.instant()
        );
        utilisateurs.save(utilisateur);
        invitation.marquerUtilisee(clock.instant());
        return sessions.connecter(utilisateur.getEmail(), motDePasse);
    }

    private void verifierRattachement(UUID filiereId, UUID groupeId) {
        if (filiereId != null && !filieres.existsByPublicId(filiereId)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "FILIERE_INCONNUE", "Filière introuvable");
        }
        if (groupeId != null) {
            Groupe groupe = groupes.findByPublicId(groupeId)
                    .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "GROUPE_INCONNU", "Groupe introuvable"));
            if (filiereId != null && !groupe.getFiliere().getPublicId().equals(filiereId)) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "GROUPE_HORS_FILIERE", "Ce groupe n'appartient pas à la filière");
            }
        }
    }
}
