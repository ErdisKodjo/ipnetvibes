package com.ipnet.vibes.mapper;

import com.ipnet.vibes.entity.Note;
import com.ipnet.vibes.dto.response.NoteResponse;

public final class NoteMapper {

    private NoteMapper() {
    }

    public static NoteResponse from(Note note) {
        return new NoteResponse(note.getPublicId(), note.getEtudiantId(), note.getValeur(), note.getBareme(), note.isPubliee(), note.getAppreciation());
    }
}
