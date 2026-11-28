package com.ipnet.vibes.config;

import tools.jackson.databind.ObjectMapper;
import com.ipnet.vibes.exception.ApiError;
import com.ipnet.vibes.service.interfaces.LimiteurDebit;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Duration;

/**
 * A13 — limitation de débit des écritures sociales par utilisateur
 * authentifié. Le FiltreDebit protège l'authentification par adresse IP ;
 * ce filtre complète pour les routes d'écriture du social (publications,
 * commentaires, réactions, stories, messages, sondages) : un compte
 * compromis ou un script ne peut pas inonder le fil ni la messagerie.
 * Il s'exécute après l'authentification pour compter par utilisateur.
 */
public class FiltreDebitSocial extends OncePerRequestFilter {

    /** Préfixes des routes d'écriture du social, comptées par utilisateur. */
    private static final String[] PREFIXES = {
            "/api/v1/publications",
            "/api/v1/stories",
            "/api/v1/conversations",
            "/api/v1/clubs",
            "/api/v1/evenements"
    };

    private final LimiteurDebit limiteur;
    private final int maximum;
    private final ObjectMapper json;

    public FiltreDebitSocial(LimiteurDebit limiteur, int maximum, ObjectMapper json) {
        this.limiteur = limiteur;
        this.maximum = maximum;
        this.json = json;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        if (estUneEcritureSociale(request)) {
            Authentication identite = SecurityContextHolder.getContext().getAuthentication();
            if (identite != null && identite.isAuthenticated() && identite.getName() != null) {
                // Clé par utilisateur : le quota suit la personne, pas l'adresse.
                if (!limiteur.autoriser("social:" + identite.getName(), maximum, Duration.ofMinutes(1))) {
                    response.setStatus(429);
                    response.setContentType(MediaType.APPLICATION_JSON_VALUE);
                    response.getWriter().write(json.writeValueAsString(
                            ApiError.of("TROP_DE_REQUETES", "Vous publiez trop vite, patientez un instant")));
                    return;
                }
            }
        }
        filterChain.doFilter(request, response);
    }

    private boolean estUneEcritureSociale(HttpServletRequest request) {
        if (!"POST".equals(request.getMethod()) && !"PATCH".equals(request.getMethod())
                && !"PUT".equals(request.getMethod()) && !"DELETE".equals(request.getMethod())) {
            return false;
        }
        String chemin = request.getRequestURI();
        for (String prefixe : PREFIXES) {
            if (chemin.startsWith(prefixe)) {
                return true;
            }
        }
        return false;
    }
}
