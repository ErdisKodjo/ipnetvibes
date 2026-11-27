package com.ipnet.vibes.service.interfaces;

import com.ipnet.vibes.entity.Devoir;
import com.ipnet.vibes.entity.Rendu;
import com.ipnet.vibes.entity.StatutRendu;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface DevoirService {

public record DevoirVue(UUID publicId, UUID coursId, String titre, String consigne, Instant dateLimite,
                        BigDecimal bareme, boolean autoriseRetard, StatutRendu statut, Instant horodatage) {
}

    Devoir creer(UUID coursId, String titre, String consigne, Instant dateLimite, BigDecimal bareme, boolean autoriseRetard);
    List<DevoirVue> duCours(UUID coursId);
    DevoirVue consulter(UUID devoirId);
    Rendu deposer(UUID devoirId, String nomFichier, byte[] contenu);
}
