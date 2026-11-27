package com.ipnet.vibes.service.interfaces;

import com.ipnet.vibes.entity.Notification;
import org.springframework.data.domain.Page;
import java.util.UUID;

public interface NotificationService {

public record PreferenceVue(boolean email, boolean push, boolean digest) {
}

    void aviser(UUID destinataireId, String type, String titre, String corps);
    Page<Notification> miennes(int page, int taille);
    Notification lire(UUID id);
    PreferenceVue preferences();
    PreferenceVue enregistrerPreferences(boolean email, boolean push, boolean digest);
}
