package com.ipnet.vibes.controller;

import com.ipnet.vibes.mapper.SessionMapper;

import com.ipnet.vibes.dto.response.SessionResponse;

import com.ipnet.vibes.dto.response.InvitationResponse;

import com.ipnet.vibes.dto.request.ReinitialisationRequest;

import com.ipnet.vibes.dto.request.RefreshRequest;

import com.ipnet.vibes.dto.request.InvitationRequest;

import com.ipnet.vibes.dto.request.InscriptionRequest;

import com.ipnet.vibes.dto.request.EmailRequest;

import com.ipnet.vibes.dto.request.ConnexionRequest;

import com.ipnet.vibes.service.interfaces.InvitationService;
import com.ipnet.vibes.service.interfaces.MotDePasseService;
import com.ipnet.vibes.service.interfaces.SessionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final InvitationService invitations;
    private final SessionService sessions;
    private final MotDePasseService motDePasse;

    public AuthController(InvitationService invitations, SessionService sessions, MotDePasseService motDePasse) {
        this.invitations = invitations;
        this.sessions = sessions;
        this.motDePasse = motDePasse;
    }

    @PostMapping("/invitations")
    @PreAuthorize("hasAnyRole('ADMINISTRATEUR','ADMINISTRATIF')")
    public InvitationResponse inviter(@Valid @RequestBody InvitationRequest request) {
        String token = invitations.inviter(request.email(), request.role(), request.filiereId(), request.groupeId());
        return new InvitationResponse(token, "Invitation valable 7 jours");
    }

    @PostMapping("/inscription")
    public SessionResponse inscrire(@Valid @RequestBody InscriptionRequest request) {
        return SessionMapper.from(invitations.inscrire(request.token(), request.motDePasse(), request.nom(), request.prenom()));
    }

    @PostMapping("/connexion")
    public SessionResponse connecter(@Valid @RequestBody ConnexionRequest request) {
        return SessionMapper.from(sessions.connecter(request.email(), request.motDePasse()));
    }

    @PostMapping("/refresh")
    public SessionResponse rafraichir(@Valid @RequestBody RefreshRequest request) {
        return SessionMapper.from(sessions.rafraichir(request.refreshToken()));
    }

    @PostMapping("/deconnexion")
    public void deconnecter(@RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization,
                            @Valid @RequestBody RefreshRequest request) {
        sessions.deconnecter(request.refreshToken(), authorization);
    }

    @PostMapping("/mot-de-passe/oublie")
    public void oublie(@Valid @RequestBody EmailRequest request) {
        motDePasse.demander(request.email());
    }

    @PostMapping("/mot-de-passe/reinitialiser")
    public void reinitialiser(@Valid @RequestBody ReinitialisationRequest request) {
        motDePasse.reinitialiser(request.token(), request.motDePasse());
    }

}
