package com.ipnet.vibes.mapper;

import com.ipnet.vibes.entity.Signalement;
import com.ipnet.vibes.dto.response.SignalementResponse;

public final class SignalementMapper {

    private SignalementMapper() {
    }

    public static SignalementResponse complet(Signalement signalement) {
        return new SignalementResponse(signalement.getPublicId(), signalement.getRapporteurId(), signalement.getCibleType(),
                signalement.getCibleId(), signalement.getMotif(), signalement.getStatut(), signalement.getCreeLe());
    }

    public static SignalementResponse sansRapporteur(Signalement signalement) {
        return new SignalementResponse(signalement.getPublicId(), null, signalement.getCibleType(), signalement.getCibleId(),
                signalement.getMotif(), signalement.getStatut(), signalement.getCreeLe());
    }
}
