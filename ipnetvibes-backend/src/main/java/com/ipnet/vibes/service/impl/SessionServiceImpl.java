package com.ipnet.vibes.service.impl;

import com.ipnet.vibes.service.interfaces.SessionService;

import com.ipnet.vibes.entity.JetonRefresh;
import com.ipnet.vibes.entity.StatutCompte;
import com.ipnet.vibes.entity.Utilisateur;
import com.ipnet.vibes.repository.JetonRefreshRepository;
import com.ipnet.vibes.repository.UtilisateurRepository;
import com.ipnet.vibes.service.interfaces.PisteAudit;
import com.ipnet.vibes.service.interfaces.JetonsRevoques;
import com.ipnet.vibes.exception.ApiException;
import com.ipnet.vibes.config.IpnetProperties;
import com.ipnet.vibes.utils.JwtService;
import com.ipnet.vibes.utils.TokenHasher;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

@Service
public class SessionServiceImpl implements SessionService {

    private final UtilisateurRepository utilisateurs;
    private final JetonRefreshRepository refreshTokens;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final TokenHasher tokenHasher;
    private final IpnetProperties properties;
    private final Clock clock;
    private final PisteAudit audit;
    private final JetonsRevoques jetonsRevoques;

    public SessionServiceImpl(UtilisateurRepository utilisateurs, JetonRefreshRepository refreshTokens,
                          PasswordEncoder passwordEncoder, JwtService jwtService, TokenHasher tokenHasher,
                          IpnetProperties properties, Clock clock, PisteAudit audit, JetonsRevoques jetonsRevoques) {
        this.utilisateurs = utilisateurs;
        this.refreshTokens = refreshTokens;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.tokenHasher = tokenHasher;
        this.properties = properties;
        this.clock = clock;
        this.audit = audit;
        this.jetonsRevoques = jetonsRevoques;
    }

    @Transactional(noRollbackFor = ApiException.class)
    public Session connecter(String email, String motDePasse) {
        Utilisateur utilisateur = utilisateurs.findByEmail(email.toLowerCase())
                .orElseThrow(this::identifiantsInvalides);
        Instant maintenant = clock.instant();
        if (utilisateur.getStatut() == StatutCompte.SUSPENDU) {
            throw new ApiException(HttpStatus.FORBIDDEN, "COMPTE_SUSPENDU", "Ce compte est suspendu");
        }
        if (utilisateur.getVerrouilleJusqua() != null && utilisateur.getVerrouilleJusqua().isAfter(maintenant)) {
            throw new ApiException(HttpStatus.LOCKED, "COMPTE_VERROUILLE",
                    "Compte temporairement verrouillé après plusieurs échecs");
        }
        if (!passwordEncoder.matches(motDePasse, utilisateur.getPasswordHash())) {
            utilisateur.enregistrerEchec(maintenant, properties.security().lockAttempts(), properties.security().lockMinutes());
            throw identifiantsInvalides();
        }
        utilisateur.enregistrerConnexion(maintenant);
        audit.noter(utilisateur.getPublicId(), "CONNEXION", "UTILISATEUR", utilisateur.getPublicId().toString());
        return ouvrirSession(utilisateur);
    }

    @Transactional
    public Session rafraichir(String refreshToken) {
        JetonRefresh jeton = refreshTokens.findByTokenHash(tokenHasher.hash(refreshToken))
                .orElseThrow(this::sessionInvalide);
        if (jeton.isRevoque()) {
            refreshTokens.revoquerTous(jeton.getUtilisateurId());
            throw sessionInvalide();
        }
        if (!jeton.getExpireLe().isAfter(clock.instant())) {
            throw sessionInvalide();
        }
        jeton.revoquer();
        Utilisateur utilisateur = utilisateurs.findByPublicId(jeton.getUtilisateurId()).orElseThrow(this::sessionInvalide);
        if (utilisateur.getStatut() == StatutCompte.SUSPENDU) {
            throw new ApiException(HttpStatus.FORBIDDEN, "COMPTE_SUSPENDU", "Ce compte est suspendu");
        }
        return ouvrirSession(utilisateur);
    }

    @Transactional
    public void deconnecter(String refreshToken, String authorization) {
        refreshTokens.findByTokenHash(tokenHasher.hash(refreshToken)).ifPresent(JetonRefresh::revoquer);
        if (authorization != null && authorization.startsWith("Bearer ")) {
            String access = authorization.substring(7);
            if (jwtService.valide(access)) {
                var claims = jwtService.lire(access);
                Duration reste = Duration.between(clock.instant(), claims.getExpiration().toInstant());
                jetonsRevoques.revoquerJeton(claims.getId(), reste);
            }
        }
    }

    private Session ouvrirSession(Utilisateur utilisateur) {
        String refresh = tokenHasher.nouveau();
        Instant expiration = clock.instant().plusSeconds(properties.jwt().refreshDays() * 86_400L);
        refreshTokens.save(new JetonRefresh(utilisateur.getPublicId(), tokenHasher.hash(refresh), expiration));
        String access = jwtService.accessToken(utilisateur.getPublicId(), utilisateur.getEmail(), utilisateur.getRole().name());
        return new Session(access, refresh, jwtService.accessSeconds(), utilisateur.getRole());
    }

    private ApiException identifiantsInvalides() {
        return new ApiException(HttpStatus.UNAUTHORIZED, "IDENTIFIANTS_INVALIDES", "E-mail ou mot de passe incorrect");
    }

    private ApiException sessionInvalide() {
        return new ApiException(HttpStatus.UNAUTHORIZED, "SESSION_INVALIDE", "Session expirée ou révoquée");
    }
}
