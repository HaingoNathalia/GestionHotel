
package com.gestionhotel;

import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class ReservationService {

    private final ChambreRepository chambreRepository;
    private final ReservationRepository reservationRepository;

    public ReservationService(
            ChambreRepository chambreRepository,
            ReservationRepository reservationRepository) {

        this.chambreRepository = chambreRepository;
        this.reservationRepository = reservationRepository;
    }

    public Chambre trouverChambreParId(Long chambreId) {
        return chambreRepository.findById(chambreId)
                .orElse(null);
    }

    // Enregistrer une réservation
    public Reservation enregistrer(
            Chambre chambre,
            Utilisateur utilisateur,
            int nombreClients,
            LocalDate dateArrivee,
            LocalDate dateDepart) {

        long nuits = ChronoUnit.DAYS.between(
                dateArrivee, dateDepart);

        double total = chambre.getPrixParNuit() * nuits;

        Reservation reservation = new Reservation();

        reservation.setChambre(chambre);
        reservation.setUtilisateur(utilisateur);
        reservation.setNombreClients(nombreClients);
        reservation.setDateArrivee(dateArrivee);
        reservation.setDateDepart(dateDepart);
        reservation.setNombreNuits(nuits);
        reservation.setPrixTotal(total);
        reservation.setStatut("En attente");
        reservation.setDateReservation(LocalDateTime.now());

        return reservationRepository.save(reservation);
    }

    // Afficher les réservations d'un client
    public List<Reservation> mesReservations(String email) {
        return reservationRepository
                .findByUtilisateur_EmailOrderByIdDesc(email);
    }
}
