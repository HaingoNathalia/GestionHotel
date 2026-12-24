
package com.gestionhotel;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/chambres")
public class AdminChambreController {

    private final ChambreRepository chambreRepository;
    private final HotelRepository hotelRepository;

    public AdminChambreController(
            ChambreRepository chambreRepository,
            HotelRepository hotelRepository) {

        this.chambreRepository = chambreRepository;
        this.hotelRepository = hotelRepository;
    }

    // Afficher toutes les chambres
    @GetMapping
    public String listeChambres(Model model) {

        model.addAttribute("chambres", chambreRepository.findAll());

        return "admin-chambres";
    }

    // Formulaire d'ajout
    @GetMapping("/ajouter")
    public String formulaireAjout(Model model) {

        model.addAttribute("chambre", new Chambre());
        model.addAttribute("hotels", hotelRepository.findAll());
        model.addAttribute("action", "Ajouter une chambre");

        return "admin-chambre-form";
    }

    // Enregistrer une nouvelle chambre
    @PostMapping("/enregistrer")
    public String enregistrerChambre(
            @ModelAttribute Chambre formulaire,
            @org.springframework.web.bind.annotation.RequestParam Long hotelId,
            RedirectAttributes redirectAttributes) {

        Hotel hotel = hotelRepository.findById(hotelId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Hôtel introuvable"));

        formulaire.setHotel(hotel);

        chambreRepository.save(formulaire);

        redirectAttributes.addFlashAttribute(
                "message", "Chambre ajoutée avec succès !");

        return "redirect:/admin/chambres";
    }

    // Formulaire de modification
    @GetMapping("/modifier/{id}")
    public String formulaireModification(
            @PathVariable Long id,
            Model model) {

        Chambre chambre = chambreRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Chambre introuvable"));

        model.addAttribute("chambre", chambre);
        model.addAttribute("hotels", hotelRepository.findAll());
        model.addAttribute("action", "Modifier une chambre");

        return "admin-chambre-form";
    }

    // Enregistrer les modifications
    @PostMapping("/modifier/{id}")
    public String modifierChambre(
            @PathVariable Long id,
            @ModelAttribute Chambre formulaire,
            @org.springframework.web.bind.annotation.RequestParam Long hotelId,
            RedirectAttributes redirectAttributes) {

        Chambre chambre = chambreRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Chambre introuvable"));

        Hotel hotel = hotelRepository.findById(hotelId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Hôtel introuvable"));

        chambre.setType(formulaire.getType());
        chambre.setPrixParNuit(formulaire.getPrixParNuit());
        chambre.setNombrePersonnes(formulaire.getNombrePersonnes());
        chambre.setDescription(formulaire.getDescription());
        chambre.setPhoto(formulaire.getPhoto());
        chambre.setHotel(hotel);

        chambreRepository.save(chambre);

        redirectAttributes.addFlashAttribute(
                "message", "Chambre modifiée avec succès !");

        return "redirect:/admin/chambres";
    }

    // Supprimer une chambre
    @PostMapping("/supprimer/{id}")
    public String supprimerChambre(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        Chambre chambre = chambreRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Chambre introuvable"));

        if (chambre.getHotel() != null) {
            // La suppression sera refusée si une réservation
            // est encore liée à cette chambre.
            try {
                chambreRepository.delete(chambre);
                chambreRepository.flush();

                redirectAttributes.addFlashAttribute(
                        "message", "Chambre supprimée avec succès !");

            } catch (org.springframework.dao.DataIntegrityViolationException e) {

                redirectAttributes.addFlashAttribute(
                        "erreur",
                        "Impossible de supprimer cette chambre : elle possède des réservations.");
            }
        }

        return "redirect:/admin/chambres";
    }
}
