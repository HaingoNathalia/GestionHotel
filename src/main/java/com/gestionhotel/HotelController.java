package com.gestionhotel;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@Controller
public class HotelController {

    private final HotelService hotelService;

    public HotelController(HotelService hotelService) {
        this.hotelService = hotelService;
    }

    // Page de recherche et de réservation
    @GetMapping("/hotels")
    public String afficherHotels(
            @RequestParam(required = false) String recherche,
            Model model) {

        List<Hotel> hotels;

        if (recherche != null && !recherche.trim().isEmpty()) {
            hotels = hotelService.rechercherParNom(recherche.trim());
        } else {
            hotels = hotelService.afficherTousLesHotels();
        }

        model.addAttribute("hotels", hotels);
        model.addAttribute("recherche", recherche);

        return "hotels";
    }

    // Page des détails d'un hôtel
    @GetMapping("/hotels/{id}")
    public String afficherDetailsHotel(
            @PathVariable Long id,
            Model model) {

        Hotel hotel = hotelService.trouverParId(id);

        if (hotel == null) {
            return "redirect:/hotels";
        }

        model.addAttribute("hotel", hotel);

        return "details-hotel";
    }
}