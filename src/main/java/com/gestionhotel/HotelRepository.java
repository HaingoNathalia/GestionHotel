package com.gestionhotel;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface HotelRepository extends JpaRepository<Hotel, Long> {

    // Afficher tous les hôtels avec leurs chambres
    @Query("SELECT DISTINCT h FROM Hotel h LEFT JOIN FETCH h.chambres")
    List<Hotel> trouverTousAvecChambres();

    // Rechercher les hôtels par nom avec leurs chambres
    @Query("SELECT DISTINCT h FROM Hotel h LEFT JOIN FETCH h.chambres WHERE LOWER(h.nom) LIKE LOWER(CONCAT('%', :nom, '%'))")
    List<Hotel> rechercherAvecChambres(@Param("nom") String nom);

    // Rechercher par nom
    List<Hotel> findByNomContainingIgnoreCase(String nom);

    // Rechercher par adresse
    List<Hotel> findByAdresseContainingIgnoreCase(String adresse);

    // Retrouver un hôtel avec ses chambres
    @Query("SELECT DISTINCT h FROM Hotel h LEFT JOIN FETCH h.chambres WHERE h.id = :id")
    Optional<Hotel> trouverAvecChambres(@Param("id") Long id);
}