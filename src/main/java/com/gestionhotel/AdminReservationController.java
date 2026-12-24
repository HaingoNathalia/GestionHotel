
package com.gestionhotel;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/reservations")
public class AdminReservationController {

    private final ReservationRepository reservationRepository;

    public AdminReservationController(
            ReservationRepository reservationRepository) {
        this.reservationRepository = reservationRepository;
    }

    // Afficher toutes les réservations
    @GetMapping
    public String listeReservations(Model model) {

        model.addAttribute(
            "reservations",
            reservationRepository.findAllByOrderByIdDesc()
        );

        return "admin-reservations";
    }

    // Modifier le statut d'une réservation
    @PostMapping("/modifier-statut/{id}")
    public String modifierStatut(
            @PathVariable Long id,
            @RequestParam String statut,
            @RequestParam(required = false) String motifRefus,
            RedirectAttributes redirectAttributes) {

        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() ->
                    new IllegalArgumentException("Réservation introuvable"));

        if (!statut.equals("Validée")
                && !statut.equals("Refusée")
                && !statut.equals("En attente")) {

            redirectAttributes.addFlashAttribute(
                "erreur", "Statut invalide."
            );

            return "redirect:/admin/reservations";
        }

        // Vérifier le motif si la réservation est refusée
        if (statut.equals("Refusée")
                && (motifRefus == null || motifRefus.trim().isEmpty())) {

            redirectAttributes.addFlashAttribute(
                "erreur",
                "Veuillez saisir le motif du refus."
            );

            return "redirect:/admin/reservations";
        }

        reservation.setStatut(statut);

        if (statut.equals("Refusée")) {
            reservation.setMotifRefus(motifRefus.trim());
        } else {
            reservation.setMotifRefus(null);
        }

        reservationRepository.save(reservation);

        redirectAttributes.addFlashAttribute(
            "message",
            "Statut de la réservation modifié avec succès !"
        );

        return "redirect:/admin/reservations";
    }
}
