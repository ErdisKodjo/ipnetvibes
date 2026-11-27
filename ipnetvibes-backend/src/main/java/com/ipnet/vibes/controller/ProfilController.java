package com.ipnet.vibes.controller;

import com.ipnet.vibes.dto.request.ProfilRequest;
import com.ipnet.vibes.dto.request.RetraitRequest;
import com.ipnet.vibes.dto.response.AnnuaireResponse;
import com.ipnet.vibes.dto.response.ExportDonneesResponse;
import com.ipnet.vibes.dto.response.ProfilResponse;

import com.ipnet.vibes.service.interfaces.CompteService;
import com.ipnet.vibes.service.interfaces.ExportDonneesService;
import com.ipnet.vibes.service.interfaces.ProfilService;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
public class ProfilController {

    private final ProfilService profils;
    private final ExportDonneesService exports;
    private final CompteService comptes;

    public ProfilController(ProfilService profils, ExportDonneesService exports, CompteService comptes) {
        this.profils = profils;
        this.exports = exports;
        this.comptes = comptes;
    }

    @GetMapping("/moi")
    public ProfilResponse moi() {
        return reponse(profils.courant());
    }

    @PutMapping("/moi")
    public ProfilResponse modifier(@Valid @RequestBody ProfilRequest request) {
        return reponse(profils.modifier(request.nom(), request.prenom()));
    }

    @PostMapping("/moi/retrait")
    public void retirer(@Valid @RequestBody RetraitRequest request) {
        comptes.retirer(request.motDePasse());
    }

    @GetMapping("/moi/export")
    public ResponseEntity<ExportDonneesResponse> exporter() {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"ipnetvibes-donnees.json\"")
                .body(exports.courant());
    }

    private ProfilResponse reponse(ProfilService.Profil profil) {
        return new ProfilResponse(profil.publicId(), profil.email(), profil.nom(), profil.prenom(), profil.role(), profil.filiereId());
    }

    @GetMapping("/annuaire")
    public AnnuaireResponse annuaire(@RequestParam String email) {
        ProfilService.Annuaire personne = profils.parEmail(email);
        return new AnnuaireResponse(personne.publicId(), personne.nom(), personne.prenom(), personne.role());
    }

}
