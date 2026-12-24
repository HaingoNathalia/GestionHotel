
package com.gestionhotel;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import org.springframework.security.core.Authentication;

import java.time.LocalDate;

@Controller
public class ReservationController {

    private final ReservationService reservationService;
    private final UtilisateurRepository utilisateurRepository;

    public ReservationController(
            ReservationService reservationService,
            UtilisateurRepository utilisateurRepository) {

        this.reservationService = reservationService;
        this.utilisateurRepository = utilisateurRepository;
    }

    // Afficher le récapitulatif
    @GetMapping("/reservation/nouvelle")
    public String nouvelleReservation(
            @RequestParam Long hotelId,
            @RequestParam Long chambreId,
            @RequestParam int nombreClients,
            @RequestParam LocalDate dateArrivee,
            @RequestParam LocalDate dateDepart,
            Model model) {

        Chambre chambre =
                reservationService.trouverChambreParId(chambreId);

        if (chambre == null
                || chambre.getHotel() == null
                || !chambre.getHotel().getId().equals(hotelId)
                || nombreClients < 1
                || nombreClients > chambre.getNombrePersonnes()
                || dateArrivee.isBefore(LocalDate.now())
                || !dateDepart.isAfter(dateArrivee)) {

            return "redirect:/hotels";
        }

        long nuits = java.time.temporal.ChronoUnit.DAYS.between(
                dateArrivee, dateDepart);

        double total = chambre.getPrixParNuit() * nuits;

        model.addAttribute("chambre", chambre);
        model.addAttribute("hotel", chambre.getHotel());
        model.addAttribute("nombreClients", nombreClients);
        model.addAttribute("dateArrivee", dateArrivee);
        model.addAttribute("dateDepart", dateDepart);
        model.addAttribute("nombreNuits", nuits);
        model.addAttribute("prixTotal", total);

        return "reservation";
    }

    // Confirmer et enregistrer
    @PostMapping("/reservation/confirmer")
    public String confirmerReservation(
            @RequestParam Long chambreId,
            @RequestParam int nombreClients,
            @RequestParam LocalDate dateArrivee,
            @RequestParam LocalDate dateDepart,
            Authentication authentication) {

        if (authentication == null
                || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getName())) {
            return "redirect:/connexion";
        }

        Chambre chambre =
                reservationService.trouverChambreParId(chambreId);

        Utilisateur utilisateur =
                utilisateurRepository.findByEmail(authentication.getName());

        if (chambre == null || utilisateur == null
                || nombreClients < 1
                || nombreClients > chambre.getNombrePersonnes()
                || dateArrivee.isBefore(LocalDate.now())
                || !dateDepart.isAfter(dateArrivee)) {

            return "redirect:/hotels";
        }

        reservationService.enregistrer(
                chambre,
                utilisateur,
                nombreClients,
                dateArrivee,
                dateDepart
        );

        return "redirect:/mes-reservations";
    }

    // Afficher les réservations du client connecté
    @GetMapping("/mes-reservations")
    public String afficherMesReservations(
            Authentication authentication,
            Model model) {

        if (authentication == null
                || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getName())) {
            return "redirect:/connexion";
        }

        model.addAttribute(
                "reservations",
                reservationService.mesReservations(
                        authentication.getName())
        );

        return "mes-reservations";
    }
}
