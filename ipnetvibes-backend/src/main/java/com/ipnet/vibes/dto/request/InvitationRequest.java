package com.ipnet.vibes.dto.request;

import com.ipnet.vibes.entity.RoleUtilisateur;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record InvitationRequest(
        @Email @NotBlank String email,
        @NotNull RoleUtilisateur role,
        UUID filiereId,
        UUID groupeId
) {
}
