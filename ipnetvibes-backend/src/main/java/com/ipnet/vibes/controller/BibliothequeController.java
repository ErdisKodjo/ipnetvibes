package com.ipnet.vibes.controller;

import com.ipnet.vibes.dto.response.DocumentBibliothequeResponse;
import com.ipnet.vibes.entity.DocumentBibliotheque;
import com.ipnet.vibes.service.interfaces.BibliothequeService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
public class BibliothequeController {

    private final BibliothequeService bibliotheque;

    public BibliothequeController(BibliothequeService bibliotheque) {
        this.bibliotheque = bibliotheque;
    }

    @GetMapping("/filieres/{id}/bibliotheque")
    public List<DocumentBibliothequeResponse> lister(@PathVariable UUID id) {
        return bibliotheque.deLaFiliere(id).stream().map(this::reponse).toList();
    }

    @PostMapping(value = "/filieres/{id}/bibliotheque", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public DocumentBibliothequeResponse deposer(@PathVariable UUID id, @RequestParam String titre,
                                                @RequestPart MultipartFile fichier) throws IOException {
        return reponse(bibliotheque.deposer(id, titre, fichier.getOriginalFilename(), fichier.getBytes()));
    }

    @GetMapping("/bibliotheque/{id}")
    public ResponseEntity<byte[]> telecharger(@PathVariable UUID id) {
        DocumentBibliotheque document = bibliotheque.trouver(id);
        String nom = document.getNomFichier().replace("\"", "");
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + nom + "\"")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(bibliotheque.contenu(document));
    }

    private DocumentBibliothequeResponse reponse(DocumentBibliotheque document) {
        return new DocumentBibliothequeResponse(document.getPublicId(), document.getTitre(), document.getNomFichier());
    }
}
