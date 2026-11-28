package com.ipnet.vibes.controller;

import com.ipnet.vibes.mapper.CommentaireMapper;
import com.ipnet.vibes.mapper.PublicationMapper;

import com.ipnet.vibes.dto.response.ReactionResponse;

import com.ipnet.vibes.dto.response.PublicationResponse;

import com.ipnet.vibes.dto.response.PageResponse;

import com.ipnet.vibes.dto.response.MediaResponse;

import com.ipnet.vibes.dto.response.CommentaireResponse;

import com.ipnet.vibes.dto.request.ReactionRequest;

import com.ipnet.vibes.dto.request.PublicationRequest;

import com.ipnet.vibes.dto.request.CommentaireRequest;

import com.ipnet.vibes.dto.request.PublicationEditionRequest;
import com.ipnet.vibes.exception.ApiException;
import com.ipnet.vibes.service.interfaces.PublicationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import com.ipnet.vibes.entity.Publication;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
public class PublicationController {

    private final PublicationService publications;

    public PublicationController(PublicationService publications) {
        this.publications = publications;
    }

    @PostMapping("/publications")
    public PublicationResponse creer(@Valid @RequestBody PublicationRequest request) {
        return PublicationMapper.from(publications.publier(request.texte(), request.visibilite()));
    }

    /**
     * A5 — l'auteur corrige sa publication dans les 15 minutes ; le fil
     * affiche ensuite un horodatage « modifié ».
     */
    @PatchMapping("/publications/{id}")
    public PublicationResponse modifier(@PathVariable UUID id, @Valid @RequestBody PublicationEditionRequest request) {
        return PublicationMapper.from(publications.modifier(id, request.texte()));
    }

    @GetMapping("/fil")
    public PageResponse<PublicationResponse> fil(@RequestParam int page, @RequestParam int size) {
        exigerPage(page, size);
        var resultat = publications.fil(page, size);
        return new PageResponse<>(resultat.getContent().stream().map(PublicationMapper::from).toList(), page, size, resultat.getTotalElements());
    }

    /**
     * A4 — fil paginé par curseur (keyset). Le client transmet le couple
     * (curseurDate, curseurId) du dernier élément reçu, ou rien pour la
     * première page ; la réponse renvoie le curseur suivant et un drapeau
     * « suite » pour savoir si d'autres pages existent. Un hashtag éventuel
     * (A6) filtre le fil.
     */
    @GetMapping("/fil/curseur")
    public FilCurseurResponse filCurseur(@RequestParam(required = false) Instant curseurDate,
                                         @RequestParam(required = false) UUID curseurId,
                                         @RequestParam(defaultValue = "10") int taille,
                                         @RequestParam(required = false) String hashtag) {
        if (taille < 1 || taille > 50) {
            throw new ApiException(HttpStatus.UNPROCESSABLE_ENTITY, "TAILLE_INVALIDE", "La taille de page doit être entre 1 et 50");
        }
        // On demande un élément de plus que la taille : s'il vient, une suite existe.
        List<Publication> page = publications.filCurseur(curseurDate, curseurId, taille + 1, hashtag);
        boolean suite = page.size() > taille;
        List<Publication> contenu = suite ? page.subList(0, taille) : page;
        Publication derniere = contenu.isEmpty() ? null : contenu.get(contenu.size() - 1);
        return new FilCurseurResponse(
                contenu.stream().map(PublicationMapper::from).toList(),
                derniere == null ? null : derniere.getCreeLe(),
                derniere == null ? null : derniere.getPublicId(),
                suite);
    }

    /** A4 — réponse du fil par curseur : contenu + curseur suivant + drapeau suite. */
    public record FilCurseurResponse(List<PublicationResponse> contenu,
                                     Instant curseurDate,
                                     UUID curseurId,
                                     boolean suite) {
    }

    @PostMapping("/publications/{id}/commentaires")
    public CommentaireResponse commenter(@PathVariable UUID id, @Valid @RequestBody CommentaireRequest request) {
        return CommentaireMapper.from(publications.commenter(id, request.parentId(), request.texte()));
    }

    @GetMapping("/publications/{id}/commentaires")
    public List<CommentaireResponse> commentaires(@PathVariable UUID id) {
        return publications.commentaires(id).stream().map(CommentaireMapper::from).toList();
    }

    @PostMapping("/publications/{id}/reactions")
    public ReactionResponse reagir(@PathVariable UUID id, @Valid @RequestBody ReactionRequest request) {
        var reaction = publications.reagir(id, request.type());
        return new ReactionResponse(reaction.getPublicId(), reaction.getType());
    }

    @DeleteMapping("/publications/{id}/reactions")
    public void retirer(@PathVariable UUID id) {
        publications.retirerReaction(id);
    }

    @PostMapping(value = "/publications/{id}/medias", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public MediaResponse media(@PathVariable UUID id, @RequestPart MultipartFile fichier) throws IOException {
        var media = publications.joindre(id, fichier.getOriginalFilename(), fichier.getContentType(), fichier.getBytes());
        return new MediaResponse(media.getPublicId(), media.getNomFichier(), media.getTypeMime());
    }

    @GetMapping("/publications/{id}/medias")
    public List<MediaResponse> medias(@PathVariable UUID id) {
        return publications.medias(id).stream()
                .map(media -> new MediaResponse(media.getPublicId(), media.getNomFichier(), media.getTypeMime()))
                .toList();
    }

    @GetMapping("/medias/{id}")
    public ResponseEntity<byte[]> telecharger(@PathVariable UUID id) {
        var media = publications.media(id);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + media.getNomFichier() + "\"")
                .contentType(MediaType.parseMediaType(media.getTypeMime()))
                .body(publications.contenu(media));
    }

    /**
     * A7 — miniature du média (640 px de large) : le fil ne charge plus
     * les originaux ; l'original ne part qu'à l'ouverture explicite.
     */
    @GetMapping("/medias/{id}/miniature")
    public ResponseEntity<byte[]> miniature(@PathVariable UUID id) {
        var media = publications.media(id);
        return ResponseEntity.ok()
                .header(HttpHeaders.CACHE_CONTROL, "private, max-age=86400")
                .contentType(MediaType.parseMediaType("image/jpeg"))
                .body(publications.miniature(media));
    }

    private void exigerPage(int page, int size) {
        if (page < 0 || size < 1 || size > 50) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "PAGE_INVALIDE", "page commence à 0 et size est entre 1 et 50");
        }
    }

}
