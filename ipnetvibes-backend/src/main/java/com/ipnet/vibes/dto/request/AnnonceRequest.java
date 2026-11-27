package com.ipnet.vibes.dto.request;

import com.ipnet.vibes.entity.RoleUtilisateur;
import jakarta.validation.constraints.NotBlank;
import java.util.UUID;

public record AnnonceRequest(@NotBlank String titre, @NotBlank String message, boolean prioritaire,
                             RoleUtilisateur role, UUID filiereId, UUID groupeId) {
}
