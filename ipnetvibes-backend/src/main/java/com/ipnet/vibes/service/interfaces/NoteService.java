package com.ipnet.vibes.service.interfaces;

import com.ipnet.vibes.entity.Note;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public interface NoteService {

    Note saisir(UUID coursId, UUID etudiantId, UUID devoirId, BigDecimal valeur, BigDecimal bareme, String appreciation);
    Note publier(UUID noteId);
    List<Note> duCours(UUID coursId, UUID etudiantId);
    BigDecimal moyenne(UUID coursId, UUID etudiantId);
}
