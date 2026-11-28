package com.ipnet.vibes.controller;

import com.ipnet.vibes.mapper.AnnonceMapper;
import com.ipnet.vibes.mapper.AuditMapper;

import com.ipnet.vibes.dto.response.PageResponse;
import com.ipnet.vibes.dto.response.AuditResponse;

import com.ipnet.vibes.dto.response.AnnonceResponse;

import com.ipnet.vibes.dto.request.AnnonceRequest;

import com.ipnet.vibes.service.interfaces.AnnonceService;
import com.ipnet.vibes.service.interfaces.AuditService;
import com.ipnet.vibes.service.interfaces.CompteService;
import com.ipnet.vibes.service.interfaces.ImportComptesService;
import com.ipnet.vibes.exception.ApiException;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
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
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
public class AdminController {

    private final ImportComptesService imports;
    private final CompteService comptes;
    private final AnnonceService annonces;
    private final AuditService audit;

    public AdminController(ImportComptesService imports, CompteService comptes, AnnonceService annonces, AuditService audit) {
        this.imports = imports;
        this.comptes = comptes;
        this.annonces = annonces;
        this.audit = audit;
    }

    @PostMapping(value = "/imports/comptes", consumes = "multipart/form-data")
    @PreAuthorize("hasAnyRole('ADMINISTRATEUR','ADMINISTRATIF')")
    public ImportComptesService.Rapport importer(@RequestPart MultipartFile fichier) throws IOException {
        return imports.importer(new String(fichier.getBytes(), StandardCharsets.UTF_8));
    }

    @PostMapping("/comptes/{id}/suspension")
    @PreAuthorize("hasAnyRole('ADMINISTRATEUR','ADMINISTRATIF')")
    public void suspendre(@PathVariable UUID id) {
        comptes.suspendre(id);
    }

    @PostMapping("/comptes/{id}/activation")
    @PreAuthorize("hasAnyRole('ADMINISTRATEUR','ADMINISTRATIF')")
    public void activer(@PathVariable UUID id) {
        comptes.activer(id);
    }

    /**
     * A9 — anonymisation d'un compte (étudiant diplômé ou parti) :
     * identité remplacée par « Membre supprimé », contenus personnels
     * supprimés, notes et audit conservés. Réservée à l'administrateur.
     */
    @PostMapping("/comptes/{id}/anonymisation")
    @PreAuthorize("hasRole('ADMINISTRATEUR')")
    public void anonymiser(@PathVariable UUID id) {
        comptes.anonymiser(id);
    }

    @PostMapping("/annonces")
    @PreAuthorize("hasAnyRole('ADMINISTRATEUR','ADMINISTRATIF')")
    public AnnonceResponse publier(@Valid @RequestBody AnnonceRequest request) {
        return AnnonceMapper.from(annonces.publier(
                request.titre(), request.message(), request.prioritaire(), request.role(), request.filiereId(), request.groupeId()));
    }

    @GetMapping("/annonces")
    public List<AnnonceResponse> annonces() {
        return annonces.visibles().stream().map(AnnonceMapper::from).toList();
    }

    @GetMapping("/audit")
    @PreAuthorize("hasRole('ADMINISTRATEUR')")
    public PageResponse<AuditResponse> audit(@RequestParam int page, @RequestParam int size) {
        if (page < 0 || size < 1 || size > 50) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "PAGE_INVALIDE", "page commence à 0 et size est entre 1 et 50");
        }
        var resultat = audit.page(page, size);
        return new PageResponse<>(resultat.getContent().stream().map(AuditMapper::from).toList(), page, size, resultat.getTotalElements());
    }

}
