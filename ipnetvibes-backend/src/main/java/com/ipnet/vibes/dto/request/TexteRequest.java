package com.ipnet.vibes.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record TexteRequest(@NotBlank @Size(max = 4000) String texte) {
}
