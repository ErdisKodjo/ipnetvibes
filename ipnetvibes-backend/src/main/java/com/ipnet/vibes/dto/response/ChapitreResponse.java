package com.ipnet.vibes.dto.response;

import java.util.UUID;

public record ChapitreResponse(UUID publicId, String titre, int ordre) {
}
