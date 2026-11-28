package com.ipnet.vibes.repository;


import com.ipnet.vibes.entity.RoleUtilisateur;
import com.ipnet.vibes.entity.StatutCompte;
import com.ipnet.vibes.entity.Utilisateur;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UtilisateurRepository extends IdentifieRepository<Utilisateur> {

    Optional<Utilisateur> findByEmail(String email);

    boolean existsByEmail(String email);

    List<Utilisateur> findByFiliere_PublicId(UUID filiereId);

    List<Utilisateur> findByGroupe_PublicId(UUID groupeId);

    long countByStatut(StatutCompte statut);

    long countByRoleAndStatut(RoleUtilisateur role, StatutCompte statut);
}
