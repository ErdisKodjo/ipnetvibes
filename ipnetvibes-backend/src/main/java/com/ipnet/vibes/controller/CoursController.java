package com.ipnet.vibes.controller;

import com.ipnet.vibes.mapper.CoursMapper;

import com.ipnet.vibes.dto.response.RessourceResponse;

import com.ipnet.vibes.dto.response.CoursResponse;

import com.ipnet.vibes.dto.response.ChapitreResponse;

import com.ipnet.vibes.dto.request.InscriptionCoursRequest;

import com.ipnet.vibes.dto.request.CoursRequest;

import com.ipnet.vibes.dto.request.ChapitreRequest;

import com.ipnet.vibes.service.interfaces.CoursService;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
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
public class CoursController {

    private final CoursService cours;

    public CoursController(CoursService cours) {
        this.cours = cours;
    }

    @GetMapping("/cours")
    public List<CoursResponse> lister(@RequestParam(required = false) UUID etudiantId) {
        List<com.ipnet.vibes.entity.Cours> liste = etudiantId == null ? cours.visibles() : cours.deLEtudiant(etudiantId);
        return liste.stream().map(CoursMapper::from).toList();
    }

    @PostMapping("/cours")
    public CoursResponse creer(@Valid @RequestBody CoursRequest request) {
        return CoursMapper.from(cours.creer(request.nom(), request.code(), request.filiereId(), request.annee()));
    }

    @GetMapping("/cours/{id}")
    public CoursService.Detail detail(@PathVariable UUID id) {
        return cours.detail(id);
    }

    @PostMapping("/cours/{id}/chapitres")
    public ChapitreResponse chapitre(@PathVariable UUID id, @Valid @RequestBody ChapitreRequest request) {
        var chapitre = cours.ajouterChapitre(id, request.titre(), request.ordre());
        return new ChapitreResponse(chapitre.getPublicId(), chapitre.getTitre(), chapitre.getOrdre());
    }

    @PostMapping(value = "/chapitres/{id}/ressources", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public RessourceResponse ressource(@PathVariable UUID id, @RequestParam String titre, @RequestPart MultipartFile fichier) throws IOException {
        var ressource = cours.ajouterRessource(id, titre, fichier.getOriginalFilename(), fichier.getBytes());
        return new RessourceResponse(ressource.getPublicId(), ressource.getTitre(), ressource.getNomFichier());
    }

    @GetMapping("/ressources/{id}")
    public ResponseEntity<byte[]> telecharger(@PathVariable UUID id) {
        var ressource = cours.telecharger(id);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + ressource.getNomFichier() + "\"")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(cours.contenu(ressource));
    }

    @PostMapping("/cours/{id}/inscriptions")
    public void inscrire(@PathVariable UUID id, @Valid @RequestBody InscriptionCoursRequest request) {
        cours.inscrire(id, request.etudiantId());
    }

}
