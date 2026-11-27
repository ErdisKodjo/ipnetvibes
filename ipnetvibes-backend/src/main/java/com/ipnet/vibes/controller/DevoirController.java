package com.ipnet.vibes.controller;

import com.ipnet.vibes.mapper.DevoirMapper;

import com.ipnet.vibes.dto.response.RenduResponse;

import com.ipnet.vibes.dto.response.DevoirResponse;

import com.ipnet.vibes.dto.request.DevoirRequest;

import com.ipnet.vibes.service.interfaces.DevoirService;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
public class DevoirController {

    private final DevoirService devoirs;

    public DevoirController(DevoirService devoirs) {
        this.devoirs = devoirs;
    }

    @PostMapping("/cours/{coursId}/devoirs")
    public DevoirResponse creer(@PathVariable UUID coursId, @Valid @RequestBody DevoirRequest request) {
        var devoir = devoirs.creer(coursId, request.titre(), request.consigne(), request.dateLimite(), request.bareme(), request.autoriseRetard());
        return DevoirMapper.from(devoir.getPublicId(), devoir.getTitre(), devoir.getConsigne(), devoir.getDateLimite(), devoir.getBareme(), devoir.isAutoriseRetard());
    }

    @GetMapping("/cours/{coursId}/devoirs")
    public List<DevoirResponse> lister(@PathVariable UUID coursId) {
        return devoirs.duCours(coursId).stream()
                .map(vue -> new DevoirResponse(vue.publicId(), vue.titre(), vue.consigne(), vue.dateLimite(), vue.bareme(), vue.autoriseRetard(), vue.statut(), vue.horodatage()))
                .toList();
    }

    @GetMapping("/devoirs/{id}")
    public DevoirResponse consulter(@PathVariable UUID id) {
        var vue = devoirs.consulter(id);
        return new DevoirResponse(vue.publicId(), vue.titre(), vue.consigne(), vue.dateLimite(), vue.bareme(), vue.autoriseRetard(), vue.statut(), vue.horodatage());
    }

    @PostMapping(value = "/devoirs/{id}/rendus", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public RenduResponse deposer(@PathVariable UUID id, @RequestPart MultipartFile fichier) throws IOException {
        var rendu = devoirs.deposer(id, fichier.getOriginalFilename(), fichier.getBytes());
        return new RenduResponse(rendu.getPublicId(), rendu.getStatut(), rendu.getDateRendu());
    }

}
