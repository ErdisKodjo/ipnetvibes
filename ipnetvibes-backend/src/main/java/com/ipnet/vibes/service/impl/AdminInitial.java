package com.ipnet.vibes.service.impl;

import com.ipnet.vibes.entity.RoleUtilisateur;
import com.ipnet.vibes.entity.Utilisateur;
import com.ipnet.vibes.repository.UtilisateurRepository;
import com.ipnet.vibes.config.IpnetProperties;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.util.UUID;

@Component
public class AdminInitial implements ApplicationRunner {

    private final UtilisateurRepository utilisateurs;
    private final PasswordEncoder passwordEncoder;
    private final IpnetProperties properties;
    private final Clock clock;

    public AdminInitial(UtilisateurRepository utilisateurs, PasswordEncoder passwordEncoder,
                        IpnetProperties properties, Clock clock) {
        this.utilisateurs = utilisateurs;
        this.passwordEncoder = passwordEncoder;
        this.properties = properties;
        this.clock = clock;
    }

    @Override
    public void run(ApplicationArguments args) {
        String email = properties.admin().email();
        String password = properties.admin().password();
        if (email == null || email.isBlank() || password == null || password.isBlank()) {
            return;
        }
        if (utilisateurs.existsByEmail(email.toLowerCase())) {
            return;
        }
        utilisateurs.save(new Utilisateur(
                email,
                passwordEncoder.encode(password),
                properties.admin().nom(),
                properties.admin().prenom(),
                RoleUtilisateur.ADMINISTRATEUR,
                null,
                null,
                clock.instant()
        ));
    }
}
