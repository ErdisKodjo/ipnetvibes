package com.ipnet.vibes.dto.response;

import java.util.UUID;

public record GroupeResponse(UUID publicId, String nom, UUID filiereId) {

}
