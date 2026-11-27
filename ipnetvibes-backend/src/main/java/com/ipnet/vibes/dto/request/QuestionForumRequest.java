package com.ipnet.vibes.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record QuestionForumRequest(@NotBlank @Size(max = 160) String titre, @NotBlank @Size(max = 4000) String texte) {
}
