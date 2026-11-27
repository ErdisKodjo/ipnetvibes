package com.ipnet.vibes.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class FiltreSuivi extends OncePerRequestFilter {

    public static final String ENTETE = "X-Correlation-Id";

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String recu = request.getHeader(ENTETE);
        String suivi = valide(recu) ? recu : UUID.randomUUID().toString();
        response.setHeader(ENTETE, suivi);
        filterChain.doFilter(request, response);
    }

    private static boolean valide(String valeur) {
        if (valeur == null || valeur.length() != 36) {
            return false;
        }
        try {
            UUID.fromString(valeur);
            return true;
        } catch (IllegalArgumentException exception) {
            return false;
        }
    }
}
