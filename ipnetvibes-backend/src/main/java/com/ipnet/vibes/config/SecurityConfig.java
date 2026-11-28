package com.ipnet.vibes.config;

import tools.jackson.databind.ObjectMapper;
import com.ipnet.vibes.service.interfaces.LimiteurDebit;
import com.ipnet.vibes.utils.ChiffrementFichiers;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.access.expression.WebExpressionAuthorizationManager;
import org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter;

import java.time.Clock;
import java.util.Arrays;

@Configuration
@EnableMethodSecurity
@EnableConfigurationProperties(IpnetProperties.class)
public class SecurityConfig {

    @Bean
    Clock clock() {
        return Clock.systemUTC();
    }

    @Bean
    PasswordEncoder passwordEncoder(IpnetProperties properties) {
        return new BCryptPasswordEncoder(properties.security().bcryptCost());
    }

    @Bean
    ChiffrementFichiers chiffrementFichiers(IpnetProperties properties) {
        return new ChiffrementFichiers(properties.stockage().cleChiffrement(), properties.jwt().secret());
    }

    @Bean
    FiltreDebit filtreDebit(LimiteurDebit limiteur, IpnetProperties properties, ObjectMapper json) {
        return new FiltreDebit(limiteur, properties.security().rateLimit(), json);
    }

    /** A13 — limite d'écritures sociales par utilisateur et par minute. */
    @Bean
    FiltreDebitSocial filtreDebitSocial(LimiteurDebit limiteur, IpnetProperties properties, ObjectMapper json) {
        return new FiltreDebitSocial(limiteur, properties.security().rateLimitSocial(), json);
    }

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http, JwtAuthenticationFilter jwtFilter, FiltreDebit debit,
            FiltreDebitSocial debitSocial, org.springframework.core.env.Environment environnement)
            throws Exception {
        boolean production = Arrays.stream(environnement.getActiveProfiles())
                .anyMatch(profil -> profil.equalsIgnoreCase("prod"));
        return http
                .csrf(AbstractHttpConfigurer::disable)
                .cors(Customizer.withDefaults())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                // En-têtes de sécurité — amélioration A1 : CSP stricte pour l'API,
                // HSTS, refus d'encapsulation en iframe, pas de sniffing de type,
                // politique de référent stricte. En production, Swagger est fermé.
                .headers(headers -> headers
                        .contentSecurityPolicy(csp -> csp.policyDirectives(
                                "default-src 'none'; frame-ancestors 'none'; base-uri 'none'"))
                        .httpStrictTransportSecurity(hsts -> hsts
                                .includeSubDomains(true)
                                .maxAgeInSeconds(31_536_000))
                        .frameOptions(frame -> frame.deny())
                        .contentTypeOptions(Customizer.withDefaults())
                        .referrerPolicy(referrer -> referrer.policy(ReferrerPolicyHeaderWriter.ReferrerPolicy.STRICT_ORIGIN_WHEN_CROSS_ORIGIN)))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.POST,
                                "/api/v1/auth/inscription",
                                "/api/v1/auth/connexion",
                                "/api/v1/auth/refresh",
                                "/api/v1/auth/mot-de-passe/oublie",
                                "/api/v1/auth/mot-de-passe/reinitialiser",
                                "/api/v1/auth/deconnexion").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/v1/fichiers/signe").permitAll()
                        .requestMatchers("/actuator/health", "/actuator/health/**").permitAll()
                        .requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html")
                            .access(production ? new WebExpressionAuthorizationManager("denyAll")
                                    : new WebExpressionAuthorizationManager("permitAll"))
                        .anyRequest().authenticated())
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class)
                // A13 — le débit social se compte par utilisateur : il vient
                // après l'authentification, contrairement au FiltreDebit (par IP).
                .addFilterAfter(debitSocial, JwtAuthenticationFilter.class)
                .addFilterBefore(debit, JwtAuthenticationFilter.class)
                .build();
    }
}
