
package com.gestionhotel;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @GetMapping("/")
    public String accueil() {
        return "index";
    }

    @GetMapping("/connexion")
    public String connexion() {
        return "connexion";
    }
}
