package com.ipnet.vibes.service.impl;

import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

@Component
public class BusNotifications {

    private static final int PLAFOND = 100;

    private final ConcurrentHashMap<UUID, List<Signal>> journal = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<UUID, List<SseEmitter>> abonnes = new ConcurrentHashMap<>();

    public SseEmitter abonner(UUID utilisateur, Instant depuis) {
        SseEmitter emitter = new SseEmitter(30 * 60_000L);
        abonnes.computeIfAbsent(utilisateur, cle -> new CopyOnWriteArrayList<>()).add(emitter);
        Runnable retrait = () -> retirer(utilisateur, emitter);
        emitter.onCompletion(retrait);
        emitter.onTimeout(retrait);
        emitter.onError(erreur -> retrait.run());
        depuis(utilisateur, depuis == null ? Instant.EPOCH : depuis).forEach(signal -> envoyer(emitter, signal));
        return emitter;
    }

    public void diffuser(Signal signal) {
        List<Signal> historique = journal.computeIfAbsent(signal.destinataireId(), cle -> new ArrayList<>());
        synchronized (historique) {
            historique.add(signal);
            if (historique.size() > PLAFOND) {
                historique.subList(0, historique.size() - PLAFOND).clear();
            }
        }
        for (SseEmitter emitter : abonnes.getOrDefault(signal.destinataireId(), List.of())) {
            envoyer(emitter, signal);
        }
    }

    public List<Signal> depuis(UUID utilisateur, Instant depuis) {
        List<Signal> historique = journal.getOrDefault(utilisateur, List.of());
        synchronized (historique) {
            return historique.stream().filter(signal -> signal.creeLe().isAfter(depuis)).toList();
        }
    }

    private void envoyer(SseEmitter emitter, Signal signal) {
        try {
            emitter.send(SseEmitter.event().name(signal.type()).data(signal, MediaType.APPLICATION_JSON));
        } catch (IOException exception) {
            emitter.complete();
        }
    }

    private void retirer(UUID utilisateur, SseEmitter emitter) {
        List<SseEmitter> liste = abonnes.get(utilisateur);
        if (liste != null) {
            liste.remove(emitter);
        }
    }

    public record Signal(UUID destinataireId, UUID publicId, String type, String titre, String corps, Instant creeLe) {
    }
}
