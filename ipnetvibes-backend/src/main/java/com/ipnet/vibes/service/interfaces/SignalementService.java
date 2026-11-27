package com.ipnet.vibes.service.interfaces;

import com.ipnet.vibes.entity.Sanction;
import com.ipnet.vibes.entity.Signalement;
import com.ipnet.vibes.entity.TypeCible;
import com.ipnet.vibes.entity.TypeSanction;
import java.util.List;
import java.util.UUID;

public interface SignalementService {

    Signalement deposer(TypeCible type, UUID cibleId, String motif);
    List<Signalement> file();
    Signalement prendre(UUID id);
    Sanction sanctionner(UUID publicId, TypeSanction type, Integer dureeHeures);
}
