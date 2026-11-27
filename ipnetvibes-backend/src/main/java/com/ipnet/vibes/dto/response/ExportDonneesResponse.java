package com.ipnet.vibes.dto.response;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record ExportDonneesResponse(
        ProfilResponse profil,
        Preferences preferences,
        List<Publication> publications,
        List<Message> messages,
        List<Note> notes,
        List<BadgeResponse> badges
) {

    public record Preferences(boolean email, boolean push, boolean digest) {
    }

    public record Publication(String texte, Instant creeLe) {
    }

    public record Message(String texte, String nomFichier, Instant envoyeLe) {
    }

    public record Note(String cours, BigDecimal valeur, BigDecimal bareme, String appreciation) {
    }
}
