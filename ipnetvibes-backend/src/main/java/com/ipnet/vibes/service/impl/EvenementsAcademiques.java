package com.ipnet.vibes.service.impl;

import java.math.BigDecimal;
import java.util.UUID;

public final class EvenementsAcademiques {

    private EvenementsAcademiques() {
    }

    public record DevoirRendu(UUID devoirId, String titre, String emailEnseignant, String emailEtudiant) {
    }

    public record NotePubliee(UUID noteId, String emailEtudiant, String cours, BigDecimal valeur) {
    }
}
