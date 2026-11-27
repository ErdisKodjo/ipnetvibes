package com.ipnet.vibes.service.interfaces;

import com.ipnet.vibes.entity.DocumentBibliotheque;

import java.util.List;
import java.util.UUID;

public interface BibliothequeService {

    DocumentBibliotheque deposer(UUID filiereId, String titre, String nomFichier, byte[] contenu);

    List<DocumentBibliotheque> deLaFiliere(UUID filiereId);

    DocumentBibliotheque trouver(UUID documentId);

    byte[] contenu(DocumentBibliotheque document);
}
