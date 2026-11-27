package com.ipnet.vibes.service.interfaces;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface SondageService {

    record OptionVue(UUID publicId, String libelle, long voix) {
    }

    record Vue(UUID publicId, String question, Instant cloture, boolean ouvert, UUID choix, List<OptionVue> options) {
    }

    Vue creer(UUID publicationId, String question, Instant cloture, List<String> options);

    Vue consulter(UUID publicationId);

    Vue voter(UUID publicationId, UUID optionId);
}
