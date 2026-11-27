package com.ipnet.vibes.dto.response;

import java.time.Instant;
import java.util.UUID;

public record NotificationResponse(UUID publicId, String type, String titre, String corps, boolean lue, Instant creeLe) {

}
