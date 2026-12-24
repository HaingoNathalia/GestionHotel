
package com.gestionhotel;

import org.springframework.data.jpa.repository.JpaRepository;


public interface UtilisateurRepository extends JpaRepository<Utilisateur, Long> {

    // Rechercher un utilisateur par son adresse email
    Utilisateur findByEmail(String email);

    // Vérifier si un email existe déjà
    boolean existsByEmail(String email);
}
