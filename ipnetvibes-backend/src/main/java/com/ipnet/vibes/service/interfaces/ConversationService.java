package com.ipnet.vibes.service.interfaces;

import com.ipnet.vibes.entity.Conversation;
import com.ipnet.vibes.entity.Message;
import com.ipnet.vibes.entity.TypeConversation;
import org.springframework.data.domain.Page;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface ConversationService {

public record MessageVue(UUID publicId, UUID auteurId, String texte, String nomFichier, Instant envoyeLe, boolean lu) {
}

public record SaisieVue(UUID utilisateurId, Instant jusqua) {
}

    Conversation ouvrir(TypeConversation type, String titre, List<UUID> participantIds);
    Page<Conversation> miennes(int page, int taille);
    Message envoyer(UUID conversationId, String texte, String nomFichier, byte[] contenu);
    Page<MessageVue> messages(UUID conversationId, UUID apres, Instant depuis, int page, int taille);
    Message fichier(UUID messageId);
    byte[] contenu(Message message);
    Instant marquerLu(UUID conversationId);
    Instant signalerSaisie(UUID conversationId);
    List<SaisieVue> saisiesActives(UUID conversationId);
}
