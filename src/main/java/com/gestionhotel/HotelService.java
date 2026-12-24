package com.gestionhotel;

import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class HotelService {

    private final HotelRepository hotelRepository;

    public HotelService(HotelRepository hotelRepository) {
        this.hotelRepository = hotelRepository;
    }

    // Afficher tous les hôtels avec leurs chambres
    public List<Hotel> afficherTousLesHotels() {
        return hotelRepository.trouverTousAvecChambres();
    }

    // Rechercher un hôtel par son nom avec ses chambres
    public List<Hotel> rechercherParNom(String nom) {
        return hotelRepository.rechercherAvecChambres(nom);
    }

    // Rechercher un hôtel par son adresse
    public List<Hotel> rechercherParAdresse(String adresse) {
        return hotelRepository.findByAdresseContainingIgnoreCase(adresse);
    }

    // Retrouver un hôtel avec ses chambres
    public Hotel trouverParId(Long id) {
        return hotelRepository.trouverAvecChambres(id)
                .orElse(null);
    }
}