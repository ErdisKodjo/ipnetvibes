package com.ipnet.vibes.repository;


import com.ipnet.vibes.entity.Note;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface NoteRepository extends IdentifieRepository<Note> {

    List<Note> findByCoursIdAndEtudiantIdAndPublieeTrue(UUID coursId, UUID etudiantId);

    List<Note> findByCoursId(UUID coursId);

    List<Note> findByEtudiantIdAndPublieeTrue(UUID etudiantId);
}
