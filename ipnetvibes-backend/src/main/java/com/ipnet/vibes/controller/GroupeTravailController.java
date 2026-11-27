package com.ipnet.vibes.controller;

import com.ipnet.vibes.dto.request.GroupeTravailRequest;
import com.ipnet.vibes.dto.request.MembreGroupeRequest;
import com.ipnet.vibes.dto.response.GroupeTravailResponse;
import com.ipnet.vibes.service.interfaces.GroupeTravailService;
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
@RequestMapping("/api/v1")
public class GroupeTravailController {

    private final GroupeTravailService groupes;

    public GroupeTravailController(GroupeTravailService groupes) {
        this.groupes = groupes;
    }

    @PostMapping("/cours/{coursId}/groupes-travail")
    public GroupeTravailResponse creer(@PathVariable UUID coursId, @Valid @RequestBody GroupeTravailRequest request) {
        return reponse(groupes.creer(coursId, request.nom()));
    }

    @GetMapping("/cours/{coursId}/groupes-travail")
    public List<GroupeTravailResponse> lister(@PathVariable UUID coursId) {
        return groupes.duCours(coursId).stream().map(this::reponse).toList();
    }

    @PostMapping("/groupes-travail/{id}/membres")
    public GroupeTravailResponse ajouter(@PathVariable UUID id, @Valid @RequestBody MembreGroupeRequest request) {
        return reponse(groupes.ajouter(id, request.etudiantId()));
    }

    @DeleteMapping("/groupes-travail/{id}/membres/{etudiantId}")
    public GroupeTravailResponse retirer(@PathVariable UUID id, @PathVariable UUID etudiantId) {
        return reponse(groupes.retirer(id, etudiantId));
    }

    private GroupeTravailResponse reponse(GroupeTravailService.Vue vue) {
        return new GroupeTravailResponse(vue.publicId(), vue.nom(),
                vue.membres().stream()
                        .map(membre -> new GroupeTravailResponse.Membre(membre.publicId(), membre.nom(), membre.prenom()))
                        .toList());
    }
}
