
package com.gestionhotel;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ReservationRepository
        extends JpaRepository<Reservation, Long> {

    // Réservations d'un client
    List<Reservation> findByUtilisateur_EmailOrderByIdDesc(String email);

    // Toutes les réservations pour l'administrateur
    List<Reservation> findAllByOrderByIdDesc();

    // Vérifier si un utilisateur possède des réservations
    boolean existsByUtilisateur_Id(Long utilisateurId);
}
