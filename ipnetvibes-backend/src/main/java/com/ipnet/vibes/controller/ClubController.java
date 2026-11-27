package com.ipnet.vibes.controller;

import com.ipnet.vibes.dto.request.ClubRequest;
import com.ipnet.vibes.dto.request.MembreGroupeRequest;
import com.ipnet.vibes.dto.request.TexteRequest;
import com.ipnet.vibes.dto.response.ClubResponse;
import com.ipnet.vibes.dto.response.PublicationClubResponse;
import com.ipnet.vibes.service.interfaces.ClubService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/clubs")
public class ClubController {

    private final ClubService clubs;

    public ClubController(ClubService clubs) {
        this.clubs = clubs;
    }

    @GetMapping
    public List<ClubResponse> lister() {
        return clubs.visibles().stream().map(this::club).toList();
    }

    @PostMapping
    public ClubResponse creer(@Valid @RequestBody ClubRequest request) {
        return club(clubs.creer(request.nom(), request.prive()));
    }

    @PostMapping("/{id}/adhesions")
    public ClubResponse adherer(@PathVariable UUID id) {
        return club(clubs.adherer(id));
    }

    @PostMapping("/{id}/membres")
    public ClubResponse inviter(@PathVariable UUID id, @Valid @RequestBody MembreGroupeRequest request) {
        return club(clubs.inviter(id, request.etudiantId()));
    }

    @DeleteMapping("/{id}/adhesions")
    public ClubResponse quitter(@PathVariable UUID id) {
        return club(clubs.quitter(id));
    }

    @GetMapping("/{id}/publications")
    public List<PublicationClubResponse> publications(@PathVariable UUID id) {
        return clubs.publications(id).stream().map(this::publication).toList();
    }

    @PostMapping("/{id}/publications")
    public PublicationClubResponse publier(@PathVariable UUID id, @Valid @RequestBody TexteRequest request) {
        return publication(clubs.publier(id, request.texte()));
    }

    private ClubResponse club(ClubService.Vue vue) {
        return new ClubResponse(vue.publicId(), vue.nom(), vue.prive(), vue.membres(), vue.membre());
    }

    private PublicationClubResponse publication(ClubService.PublicationVue vue) {
        return new PublicationClubResponse(vue.publicId(), vue.auteurId(), vue.nom(), vue.prenom(), vue.texte(), vue.creeLe());
    }
}
