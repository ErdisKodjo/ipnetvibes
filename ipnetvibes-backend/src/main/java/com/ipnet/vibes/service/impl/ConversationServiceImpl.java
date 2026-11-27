package com.ipnet.vibes.service.impl;

import com.ipnet.vibes.service.interfaces.ConversationService;

import com.ipnet.vibes.entity.Utilisateur;
import com.ipnet.vibes.repository.UtilisateurRepository;
import com.ipnet.vibes.entity.Conversation;
import com.ipnet.vibes.entity.Message;
import com.ipnet.vibes.entity.Participant;
import com.ipnet.vibes.entity.Saisie;
import com.ipnet.vibes.entity.TypeConversation;
import com.ipnet.vibes.repository.ConversationRepository;
import com.ipnet.vibes.repository.MessageRepository;
import com.ipnet.vibes.repository.ParticipantRepository;
import com.ipnet.vibes.repository.SaisieRepository;
import com.ipnet.vibes.exception.ApiException;
import com.ipnet.vibes.service.interfaces.StockageFichiers;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.UUID;

@Service
public class ConversationServiceImpl implements ConversationService {

    private final ConversationRepository conversations;
    private final ParticipantRepository participants;
    private final MessageRepository messages;
    private final SaisieRepository saisies;
    private final UtilisateurRepository utilisateurs;
    private final ActeurMessagerie acteur;
    private final StockageFichiers stockage;
    private final ApplicationEventPublisher events;
    private final Clock clock;

    public ConversationServiceImpl(ConversationRepository conversations, ParticipantRepository participants,
                               MessageRepository messages, SaisieRepository saisies, UtilisateurRepository utilisateurs,
                               ActeurMessagerie acteur, StockageFichiers stockage, ApplicationEventPublisher events, Clock clock) {
        this.conversations = conversations;
        this.participants = participants;
        this.messages = messages;
        this.saisies = saisies;
        this.utilisateurs = utilisateurs;
        this.acteur = acteur;
        this.stockage = stockage;
        this.events = events;
        this.clock = clock;
    }

    @Transactional
    public Conversation ouvrir(TypeConversation type, String titre, List<UUID> participantIds) {
        Utilisateur auteur = acteur.courant();
        LinkedHashSet<UUID> autres = new LinkedHashSet<>();
        for (UUID id : participantIds) {
            if (!id.equals(auteur.getPublicId())) {
                if (!utilisateurs.existsByPublicId(id)) {
                    throw new ApiException(HttpStatus.BAD_REQUEST, "PARTICIPANT_INCONNU", "Participant introuvable");
                }
                autres.add(id);
            }
        }
        if (type == TypeConversation.PRIVEE) {
            if (autres.size() != 1) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "CONVERSATION_INVALIDE", "Une conversation privée relie deux personnes");
            }
            UUID autre = autres.iterator().next();
            return conversations.privee(auteur.getPublicId(), autre, TypeConversation.PRIVEE)
                    .orElseGet(() -> creer(type, null, auteur.getPublicId(), autres));
        }
        if (titre == null || titre.isBlank() || autres.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "CONVERSATION_INVALIDE", "Un groupe a un titre et au moins un autre participant");
        }
        return creer(type, titre.trim(), auteur.getPublicId(), autres);
    }

    @Transactional(readOnly = true)
    public Page<Conversation> miennes(int page, int taille) {
        return conversations.des(acteur.courant().getPublicId(),
                PageRequest.of(page, taille, Sort.by(Sort.Direction.DESC, "majLe")));
    }

    @Transactional
    public Message envoyer(UUID conversationId, String texte, String nomFichier, byte[] contenu) {
        exigerParticipant(conversationId);
        Utilisateur auteur = acteur.courant();
        String propre = texte == null ? "" : texte.trim();
        boolean fichier = contenu != null && contenu.length > 0;
        if (propre.isEmpty() && !fichier) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "MESSAGE_VIDE", "Un message contient un texte ou un fichier");
        }
        if (fichier && contenu.length > 20 * 1024 * 1024) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "FICHIER_REFUSE", "Le fichier dépasse 20 Mo");
        }
        Instant maintenant = clock.instant();
        String cle = fichier ? stockage.deposer("messages/" + conversationId, nomFichier, contenu) : null;
        Message message = messages.save(new Message(
                                conversationId,
                auteur.getPublicId(),
                propre.isEmpty() ? null : propre,
                fichier ? nomFichier : null,
                cle,
                maintenant));
        conversations.findByPublicId(conversationId).orElseThrow().toucher(maintenant);
        String apercu = propre.isEmpty() ? "Pièce jointe" : propre;
        diffuser("MESSAGE", conversationId, auteur.getPublicId(), apercu, maintenant, true);
        return message;
    }

    @Transactional(readOnly = true)
    public Page<ConversationService.MessageVue> messages(UUID conversationId, UUID apres, Instant depuis, int page, int taille) {
        exigerParticipant(conversationId);
        Instant plancher = Instant.EPOCH;
        if (apres != null) {
            Message curseur = messages.findByPublicId(apres)
                    .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "MESSAGE_INTROUVABLE", "Message introuvable"));
            if (!curseur.getConversationId().equals(conversationId)) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "CURSEUR_INVALIDE", "Ce message n'appartient pas à la conversation");
            }
            plancher = curseur.getEnvoyeLe();
        } else if (depuis != null) {
            plancher = depuis;
        }
        return messages.findByConversationIdAndEnvoyeLeAfter(
                        conversationId, plancher, PageRequest.of(page, taille, Sort.by(Sort.Direction.ASC, "envoyeLe")))
                .map(message -> new ConversationService.MessageVue(
                        message.getPublicId(),
                        message.getAuteurId(),
                        message.getTexte(),
                        message.getNomFichier(),
                        message.getEnvoyeLe(),
                        luParLesAutres(message)));
    }

    @Transactional(readOnly = true)
    public Message fichier(UUID messageId) {
        Message message = messages.findByPublicId(messageId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "MESSAGE_INTROUVABLE", "Message introuvable"));
        if (message.getCleStockage() == null) {
            throw new ApiException(HttpStatus.NOT_FOUND, "FICHIER_INTROUVABLE", "Ce message n'a pas de pièce jointe");
        }
        exigerParticipant(message.getConversationId());
        return message;
    }

    public byte[] contenu(Message message) {
        return stockage.lire(message.getCleStockage());
    }

    @Transactional
    public Instant marquerLu(UUID conversationId) {
        Participant participant = exigerParticipant(conversationId);
        Instant maintenant = clock.instant();
        participant.marquerLu(maintenant);
        diffuser("LECTURE", conversationId, participant.getUtilisateurId(), null, maintenant, false);
        return maintenant;
    }

    @Transactional
    public Instant signalerSaisie(UUID conversationId) {
        Participant participant = exigerParticipant(conversationId);
        Instant jusqua = clock.instant().plusSeconds(5);
        saisies.findByConversationIdAndUtilisateurId(conversationId, participant.getUtilisateurId())
                .ifPresentOrElse(saisie -> saisie.prolonger(jusqua),
                        () -> saisies.save(new Saisie(conversationId, participant.getUtilisateurId(), jusqua)));
        diffuser("SAISIE", conversationId, participant.getUtilisateurId(), null, jusqua, false);
        return jusqua;
    }

    @Transactional(readOnly = true)
    public List<ConversationService.SaisieVue> saisiesActives(UUID conversationId) {
        Utilisateur lecteur = acteur.courant();
        exigerParticipant(conversationId);
        return saisies.findByConversationIdAndJusquaAfter(conversationId, clock.instant()).stream()
                .filter(saisie -> !saisie.getUtilisateurId().equals(lecteur.getPublicId()))
                .map(saisie -> new ConversationService.SaisieVue(saisie.getUtilisateurId(), saisie.getJusqua()))
                .toList();
    }

    private Conversation creer(TypeConversation type, String titre, UUID auteurId, LinkedHashSet<UUID> autres) {
        Instant maintenant = clock.instant();
        Conversation conversation = conversations.save(new Conversation(type, titre, maintenant));
        List<UUID> membres = new ArrayList<>();
        membres.add(auteurId);
        membres.addAll(autres);
        membres.forEach(id -> participants.save(new Participant(conversation.getPublicId(), id)));
        return conversation;
    }

    private Participant exigerParticipant(UUID conversationId) {
        if (!conversations.existsByPublicId(conversationId)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "CONVERSATION_INTROUVABLE", "Conversation introuvable");
        }
        return participants.findByConversationIdAndUtilisateurId(conversationId, acteur.courant().getPublicId())
                .orElseThrow(() -> new ApiException(HttpStatus.FORBIDDEN, "ACCES_REFUSE", "Vous ne participez pas à cette conversation"));
    }

    private boolean luParLesAutres(Message message) {
        return participants.findByConversationId(message.getConversationId()).stream()
                .filter(participant -> !participant.getUtilisateurId().equals(message.getAuteurId()))
                .allMatch(participant -> participant.getDernierLu() != null && !participant.getDernierLu().isBefore(message.getEnvoyeLe()));
    }

    private void diffuser(String type, UUID conversationId, UUID auteurId, String texte, Instant horodatage, boolean notifier) {
        for (Participant participant : participants.findByConversationId(conversationId)) {
            if (participant.getUtilisateurId().equals(auteurId)) {
                continue;
            }
            events.publishEvent(new SignauxMessagerie.TempsReel(
                    type, participant.getUtilisateurId(), conversationId, auteurId, texte, horodatage));
            if (notifier) {
                events.publishEvent(new SignauxMessagerie.MessageRecu(participant.getUtilisateurId(), texte));
            }
        }
    }

}
