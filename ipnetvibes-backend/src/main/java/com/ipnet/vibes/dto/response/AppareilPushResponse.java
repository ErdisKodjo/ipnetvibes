package com.ipnet.vibes.dto.response;

import java.time.Instant;
import java.util.UUID;

public record AppareilPushResponse(UUID publicId, String plateforme, Instant derniereVue) {
}
