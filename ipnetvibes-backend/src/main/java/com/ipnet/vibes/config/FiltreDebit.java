package com.ipnet.vibes.config;

import tools.jackson.databind.ObjectMapper;
import com.ipnet.vibes.service.interfaces.LimiteurDebit;
import com.ipnet.vibes.exception.ApiError;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Duration;
import java.util.Set;

public class FiltreDebit extends OncePerRequestFilter {

    private static final Set<String> CIBLES = Set.of(
            "/api/v1/auth/connexion",
            "/api/v1/auth/inscription",
            "/api/v1/auth/refresh",
            "/api/v1/auth/mot-de-passe/oublie",
            "/api/v1/auth/mot-de-passe/reinitialiser"
    );

    private final LimiteurDebit limiteur;
    private final int maximum;
    private final ObjectMapper json;

    public FiltreDebit(LimiteurDebit limiteur, int maximum, ObjectMapper json) {
        this.limiteur = limiteur;
        this.maximum = maximum;
        this.json = json;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        if ("POST".equals(request.getMethod()) && CIBLES.contains(request.getRequestURI())) {
            String ip = ip(request);
            if (!limiteur.autoriser("auth:" + ip, maximum, Duration.ofMinutes(1))) {
                response.setStatus(429);
                response.setContentType(MediaType.APPLICATION_JSON_VALUE);
                response.getWriter().write(json.writeValueAsString(
                        ApiError.of("TROP_DE_REQUETES", "Trop de tentatives, réessayez dans une minute")));
                return;
            }
        }
        filterChain.doFilter(request, response);
    }

    private static String ip(HttpServletRequest request) {
        String transmis = request.getHeader("X-Forwarded-For");
        if (transmis != null && !transmis.isBlank()) {
            return transmis.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
