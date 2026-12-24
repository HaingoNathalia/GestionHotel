
package com.gestionhotel;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;

@Controller
public class ChambreController {

    private final ChambreRepository chambreRepository;

    public ChambreController(ChambreRepository chambreRepository) {
        this.chambreRepository = chambreRepository;
    }

    @GetMapping("/api/hotels/{hotelId}/chambres")
    @ResponseBody
    public List<Chambre> afficherChambres(
            @PathVariable Long hotelId) {

        return chambreRepository.findByHotel_Id(hotelId);
    }
}
