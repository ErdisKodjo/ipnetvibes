package com.ipnet.vibes.repository;


import com.ipnet.vibes.entity.PreferenceNotification;

import java.util.Optional;
import java.util.UUID;

public interface PreferenceNotificationRepository extends IdentifieRepository<PreferenceNotification> {

    Optional<PreferenceNotification> findByUtilisateurId(UUID utilisateurId);
}
