package com.ipnet.vibes.controller;

import com.ipnet.vibes.mapper.NotificationMapper;

import com.ipnet.vibes.dto.response.PageResponse;
import com.ipnet.vibes.dto.response.NotificationResponse;

import com.ipnet.vibes.dto.request.PreferenceRequest;

import com.ipnet.vibes.service.impl.Acteur;
import com.ipnet.vibes.service.impl.BusNotifications;
import com.ipnet.vibes.service.interfaces.NotificationService;
import com.ipnet.vibes.exception.ApiException;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/notifications")
public class NotificationController {

    private final NotificationService notifications;
    private final BusNotifications bus;
    private final Acteur acteur;

    public NotificationController(NotificationService notifications, BusNotifications bus, Acteur acteur) {
        this.notifications = notifications;
        this.bus = bus;
        this.acteur = acteur;
    }

    @GetMapping
    public PageResponse<NotificationResponse> lister(@RequestParam int page, @RequestParam int size) {
        if (page < 0 || size < 1 || size > 50) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "PAGE_INVALIDE", "page commence à 0 et size est entre 1 et 50");
        }
        var resultat = notifications.miennes(page, size);
        return new PageResponse<>(
                resultat.getContent().stream().map(NotificationMapper::from).toList(), page, size, resultat.getTotalElements());
    }

    @GetMapping(value = "/flux", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter flux(@RequestParam(required = false) Instant depuis) {
        return bus.abonner(acteur.courant().getPublicId(), depuis);
    }

    @GetMapping("/temps-reel")
    public List<BusNotifications.Signal> repli(@RequestParam Instant depuis) {
        return bus.depuis(acteur.courant().getPublicId(), depuis);
    }

    @PostMapping("/{id}/lecture")
    public NotificationResponse lire(@PathVariable UUID id) {
        return NotificationMapper.from(notifications.lire(id));
    }

    @GetMapping("/preferences")
    public NotificationService.PreferenceVue preferences() {
        return notifications.preferences();
    }

    @PutMapping("/preferences")
    public NotificationService.PreferenceVue enregistrer(@Valid @RequestBody PreferenceRequest request) {
        return notifications.enregistrerPreferences(request.email(), request.push(), request.digest());
    }

}
