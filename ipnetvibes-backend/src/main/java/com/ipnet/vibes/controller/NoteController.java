package com.ipnet.vibes.controller;

import com.ipnet.vibes.mapper.NoteMapper;

import com.ipnet.vibes.dto.response.NoteResponse;

import com.ipnet.vibes.dto.response.MoyenneResponse;

import com.ipnet.vibes.dto.request.NoteRequest;

import com.ipnet.vibes.service.interfaces.NoteService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
public class NoteController {

    private final NoteService notes;

    public NoteController(NoteService notes) {
        this.notes = notes;
    }

    @PostMapping("/cours/{coursId}/notes")
    public NoteResponse saisir(@PathVariable UUID coursId, @Valid @RequestBody NoteRequest request) {
        return NoteMapper.from(notes.saisir(coursId, request.etudiantId(), request.devoirId(), request.valeur(), request.bareme(), request.appreciation()));
    }

    @PostMapping("/notes/{id}/publication")
    public NoteResponse publier(@PathVariable UUID id) {
        return NoteMapper.from(notes.publier(id));
    }

    @GetMapping("/cours/{coursId}/notes")
    public List<NoteResponse> lister(@PathVariable UUID coursId, @RequestParam(required = false) UUID etudiantId) {
        return notes.duCours(coursId, etudiantId).stream().map(NoteMapper::from).toList();
    }

    @GetMapping("/cours/{coursId}/moyenne")
    public MoyenneResponse moyenne(@PathVariable UUID coursId, @RequestParam(required = false) UUID etudiantId) {
        return new MoyenneResponse(notes.moyenne(coursId, etudiantId));
    }

}
