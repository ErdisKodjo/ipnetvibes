package com.ipnet.vibes.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record AppareilPushRequest(
        @NotBlank @Size(max = 512) String jeton,
        @NotBlank @Pattern(regexp = "ANDROID|IOS") String plateforme
) {
}
