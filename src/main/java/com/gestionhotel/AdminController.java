
package com.gestionhotel;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.security.core.Authentication;

import java.util.List;

@Controller
public class AdminController {

    private final UtilisateurRepository utilisateurRepository;
    private final HotelRepository hotelRepository;
    private final ChambreRepository chambreRepository;
    private final ReservationRepository reservationRepository;

    public AdminController(
            UtilisateurRepository utilisateurRepository,
            HotelRepository hotelRepository,
            ChambreRepository chambreRepository,
            ReservationRepository reservationRepository) {

        this.utilisateurRepository = utilisateurRepository;
        this.hotelRepository = hotelRepository;
        this.chambreRepository = chambreRepository;
        this.reservationRepository = reservationRepository;
    }

    // Tableau de bord administrateur
    @GetMapping("/admin")
    public String dashboard(Model model) {

        long totalUtilisateurs = utilisateurRepository.count();
        long totalHotels = hotelRepository.count();
        long totalChambres = chambreRepository.count();

        List<Reservation> reservations =
                reservationRepository.findAll();

        long totalReservations = reservations.size();

        long reservationsEnAttente = reservations.stream()
                .filter(r -> "En attente".equals(r.getStatut()))
                .count();

        long reservationsValidees = reservations.stream()
                .filter(r -> "Validée".equals(r.getStatut())
                        || "Confirmée".equals(r.getStatut()))
                .count();

        long reservationsRefusees = reservations.stream()
                .filter(r -> "Refusée".equals(r.getStatut()))
                .count();

        model.addAttribute("totalUtilisateurs", totalUtilisateurs);
        model.addAttribute("totalHotels", totalHotels);
        model.addAttribute("totalChambres", totalChambres);
        model.addAttribute("totalReservations", totalReservations);

        model.addAttribute("reservationsEnAttente", reservationsEnAttente);
        model.addAttribute("reservationsValidees", reservationsValidees);
        model.addAttribute("reservationsRefusees", reservationsRefusees);

        return "admin-dashboard";
    }

    // Redirection après connexion
    @GetMapping("/apres-connexion")
    public String apresConnexion(Authentication authentication) {

        boolean estAdmin = authentication.getAuthorities()
                .stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN"));

        if (estAdmin) {
            return "redirect:/admin";
        }

        return "redirect:/accueil";
    }
}