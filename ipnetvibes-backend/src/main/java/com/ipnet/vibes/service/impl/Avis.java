package com.ipnet.vibes.service.impl;

import java.util.UUID;

public record Avis(UUID destinataireId, String type, String titre, String corps) {
}
