package com.ipnet.vibes.service.interfaces;

import java.util.UUID;

public interface CompteService {

    void suspendre(UUID id);
    void activer(UUID id);
    void retirer(String motDePasse);

    /**
     * A9 — anonymisation d'un compte pilotée par l'administration : un
     * étudiant diplômé ou parti. L'identité devient « Membre supprimé »,
     * les contenus personnels (publications, commentaires, stories) sont
     * supprimés, les données académiques et l'audit demeurent, les jetons
     * sont révoqués et l'action est journalisée.
     */
    void anonymiser(UUID id);
}
