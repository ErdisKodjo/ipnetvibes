package com.ipnet.vibes.dto.response;

import java.util.UUID;

public record CoursResponse(UUID publicId, String nom, String code, UUID filiereId, String annee) {

}
