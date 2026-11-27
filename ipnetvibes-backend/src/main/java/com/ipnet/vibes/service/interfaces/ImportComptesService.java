package com.ipnet.vibes.service.interfaces;

import java.util.List;

public interface ImportComptesService {

public record Ligne(int ligne, String email, String statut, String detail) {
}

public record Rapport(List<Ligne> lignes, int reussites, int erreurs) {
}

    Rapport importer(String contenu);
}
