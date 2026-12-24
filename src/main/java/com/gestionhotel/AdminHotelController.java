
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
@RequestMapping("/admin/hotels")
public class AdminHotelController {

    private final HotelRepository hotelRepository;

    public AdminHotelController(HotelRepository hotelRepository) {
        this.hotelRepository = hotelRepository;
    }

    // Afficher la liste des hôtels
    @GetMapping
    public String listeHotels(Model model) {
        model.addAttribute("hotels", hotelRepository.findAll());
        return "admin-hotels";
    }

    // Formulaire d'ajout
    @GetMapping("/ajouter")
    public String formulaireAjout(Model model) {
        model.addAttribute("hotel", new Hotel());
        model.addAttribute("action", "Ajouter un hôtel");
        return "admin-hotel-form";
    }

    // Enregistrer un nouvel hôtel
    @PostMapping("/enregistrer")
    public String enregistrerHotel(
            @ModelAttribute Hotel hotel,
            RedirectAttributes redirectAttributes) {

        hotelRepository.save(hotel);

        redirectAttributes.addFlashAttribute(
                "message", "Hôtel ajouté avec succès !");

        return "redirect:/admin/hotels";
    }

    // Formulaire de modification
    @GetMapping("/modifier/{id}")
    public String formulaireModification(
            @PathVariable Long id, Model model) {

        Hotel hotel = hotelRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Hôtel introuvable"));

        model.addAttribute("hotel", hotel);
        model.addAttribute("action", "Modifier un hôtel");

        return "admin-hotel-form";
    }

    // Enregistrer les modifications
    @PostMapping("/modifier/{id}")
    public String modifierHotel(
            @PathVariable Long id,
            @ModelAttribute Hotel formulaire,
            RedirectAttributes redirectAttributes) {

        Hotel hotel = hotelRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Hôtel introuvable"));

        hotel.setNom(formulaire.getNom());
        hotel.setAdresse(formulaire.getAdresse());
        hotel.setDescription(formulaire.getDescription());
        hotel.setPhoto(formulaire.getPhoto());

        hotelRepository.save(hotel);

        redirectAttributes.addFlashAttribute(
                "message", "Hôtel modifié avec succès !");

        return "redirect:/admin/hotels";
    }

    // Supprimer un hôtel
    @PostMapping("/supprimer/{id}")
    public String supprimerHotel(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        Hotel hotel = hotelRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Hôtel introuvable"));

        if (hotel.getChambres() != null
                && !hotel.getChambres().isEmpty()) {

            redirectAttributes.addFlashAttribute(
                    "erreur",
                    "Impossible de supprimer cet hôtel : il possède des chambres.");

            return "redirect:/admin/hotels";
        }

        hotelRepository.delete(hotel);

        redirectAttributes.addFlashAttribute(
                "message", "Hôtel supprimé avec succès !");

        return "redirect:/admin/hotels";
    }
}
