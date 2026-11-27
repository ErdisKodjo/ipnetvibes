package com.ipnet.vibes.controller;

import com.ipnet.vibes.mapper.ConversationMapper;

import com.ipnet.vibes.dto.response.PageResponse;
import com.ipnet.vibes.dto.response.SaisieResponse;

import com.ipnet.vibes.dto.response.LectureResponse;

import com.ipnet.vibes.dto.response.ConversationResponse;

import com.ipnet.vibes.dto.request.MessageRequest;

import com.ipnet.vibes.dto.request.ConversationRequest;

import com.ipnet.vibes.service.impl.ActeurMessagerie;
import com.ipnet.vibes.service.impl.BusMessages;
import com.ipnet.vibes.service.interfaces.ConversationService;
import com.ipnet.vibes.service.impl.SignauxMessagerie;
import com.ipnet.vibes.exception.ApiException;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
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
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/conversations")
public class ConversationController {

    private final ConversationService conversations;
    private final BusMessages bus;
    private final ActeurMessagerie acteur;

    public ConversationController(ConversationService conversations, BusMessages bus, ActeurMessagerie acteur) {
        this.conversations = conversations;
        this.bus = bus;
        this.acteur = acteur;
    }

    @PostMapping
    public ConversationResponse ouvrir(@Valid @RequestBody ConversationRequest request) {
        return ConversationMapper.from(conversations.ouvrir(request.type(), request.titre(), request.participantIds()));
    }

    @GetMapping
    public PageResponse<ConversationResponse> lister(@RequestParam int page, @RequestParam int size) {
        exigerPage(page, size);
        var resultat = conversations.miennes(page, size);
        return new PageResponse<>(resultat.getContent().stream().map(ConversationMapper::from).toList(), page, size, resultat.getTotalElements());
    }

    @PostMapping(value = "/{id}/messages", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ConversationService.MessageVue envoyer(@PathVariable UUID id, @Valid @RequestBody MessageRequest request) {
        var message = conversations.envoyer(id, request.texte(), null, null);
        return new ConversationService.MessageVue(message.getPublicId(), message.getAuteurId(), message.getTexte(),
                message.getNomFichier(), message.getEnvoyeLe(), false);
    }

    @PostMapping(value = "/{id}/messages", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ConversationService.MessageVue joindre(@PathVariable UUID id, @RequestParam(required = false) String texte,
                                                  @RequestPart(required = false) MultipartFile fichier) throws IOException {
        byte[] contenu = fichier == null ? null : fichier.getBytes();
        String nom = fichier == null ? null : fichier.getOriginalFilename();
        var message = conversations.envoyer(id, texte, nom, contenu);
        return new ConversationService.MessageVue(message.getPublicId(), message.getAuteurId(), message.getTexte(),
                message.getNomFichier(), message.getEnvoyeLe(), false);
    }

    @GetMapping("/{id}/messages")
    public PageResponse<ConversationService.MessageVue> messages(@PathVariable UUID id,
                                                                 @RequestParam(required = false) UUID apres,
                                                                 @RequestParam(required = false) Instant depuis,
                                                                 @RequestParam int page,
                                                                 @RequestParam int size) {
        exigerPage(page, size);
        var resultat = conversations.messages(id, apres, depuis, page, size);
        return new PageResponse<>(resultat.getContent(), page, size, resultat.getTotalElements());
    }

    @GetMapping("/messages/{messageId}/fichier")
    public ResponseEntity<byte[]> fichier(@PathVariable UUID messageId) {
        var message = conversations.fichier(messageId);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + message.getNomFichier() + "\"")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(conversations.contenu(message));
    }

    @PostMapping("/{id}/lecture")
    public LectureResponse lecture(@PathVariable UUID id) {
        return new LectureResponse(conversations.marquerLu(id));
    }

    @PostMapping("/{id}/saisie")
    public SaisieResponse saisie(@PathVariable UUID id) {
        return new SaisieResponse(conversations.signalerSaisie(id));
    }

    @GetMapping("/{id}/saisie")
    public List<ConversationService.SaisieVue> saisies(@PathVariable UUID id) {
        return conversations.saisiesActives(id);
    }

    @GetMapping(value = "/flux", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter flux(@RequestParam(required = false) Instant depuis) {
        return bus.abonner(acteur.courant().getPublicId(), depuis);
    }

    @GetMapping("/temps-reel")
    public List<SignauxMessagerie.TempsReel> repli(@RequestParam Instant depuis) {
        return bus.depuis(acteur.courant().getPublicId(), depuis);
    }

    private void exigerPage(int page, int size) {
        if (page < 0 || size < 1 || size > 50) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "PAGE_INVALIDE", "page commence à 0 et size est entre 1 et 50");
        }
    }

}
