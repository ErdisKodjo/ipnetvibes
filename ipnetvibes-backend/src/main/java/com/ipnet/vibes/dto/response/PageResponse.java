package com.ipnet.vibes.dto.response;

import java.util.List;

public record PageResponse<T>(List<T> contenu, int page, int taille, long total) {
}
