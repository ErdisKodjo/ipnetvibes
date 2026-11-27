package com.ipnet.vibes.service.impl;

import com.ipnet.vibes.service.interfaces.MotDePasseService;

import com.ipnet.vibes.entity.JetonReinitialisation;
import com.ipnet.vibes.repository.JetonReinitialisationRepository;
import com.ipnet.vibes.repository.UtilisateurRepository;
import com.ipnet.vibes.exception.ApiException;
import com.ipnet.vibes.service.interfaces.Courrier;
import com.ipnet.vibes.utils.TokenHasher;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.util.UUID;

@Service
public class MotDePasseServiceImpl implements MotDePasseService {

    private final UtilisateurRepository utilisateurs;
    private final JetonReinitialisationRepository jetons;
    private final PasswordEncoder passwordEncoder;
    private final TokenHasher tokenHasher;
    private final Courrier courrier;
    private final Clock clock;

    public MotDePasseServiceImpl(UtilisateurRepository utilisateurs, JetonReinitialisationRepository jetons,
                             PasswordEncoder passwordEncoder, TokenHasher tokenHasher,
                             Courrier courrier, Clock clock) {
        this.utilisateurs = utilisateurs;
        this.jetons = jetons;
        this.passwordEncoder = passwordEncoder;
        this.tokenHasher = tokenHasher;
        this.courrier = courrier;
        this.clock = clock;
    }

    @Transactional
    public void demander(String email) {
        utilisateurs.findByEmail(email.toLowerCase()).ifPresent(utilisateur -> {
            String token = tokenHasher.nouveau();
            jetons.save(new JetonReinitialisation(
                                        utilisateur.getPublicId(),
                    tokenHasher.hash(token),
                    clock.instant().plusSeconds(3600)
            ));
            courrier.envoyer(utilisateur.getEmail(), "Réinitialisation IPNETVIBES",
                    "Lien valable une heure. Jeton : " + token);
        });
    }

    @Transactional
    public void reinitialiser(String token, String motDePasse) {
        MotDePasse.verifier(motDePasse);
        JetonReinitialisation jeton = jetons.findByTokenHash(tokenHasher.hash(token))
                .filter(item -> !item.isUtilise() && item.getExpireLe().isAfter(clock.instant()))
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "JETON_INVALIDE",
                        "Lien de réinitialisation absent ou expiré"));
        var utilisateur = utilisateurs.findByPublicId(jeton.getUtilisateurId())
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "JETON_INVALIDE",
                        "Lien de réinitialisation absent ou expiré"));
        utilisateur.remplacerMotDePasse(passwordEncoder.encode(motDePasse));
        jeton.consommer();
    }
}
