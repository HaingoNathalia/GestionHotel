
package com.gestionhotel;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class UtilisateurController {

    private final UtilisateurService utilisateurService;

    public UtilisateurController(UtilisateurService utilisateurService) {
        this.utilisateurService = utilisateurService;
    }

    // Afficher la page d'inscription
    @GetMapping("/inscription")
    public String afficherInscription() {
        return "inscription";
    }

    // Traiter l'inscription
    @PostMapping("/inscription")
    public String inscrire(
            @ModelAttribute Utilisateur utilisateur,
            @RequestParam("confirmation") String confirmation,
            Model model) {

        if (!utilisateur.getPassword().equals(confirmation)) {
            model.addAttribute("erreur",
                    "Les mots de passe ne sont pas identiques !");
            return "inscription";
        }

        try {
            utilisateurService.inscrire(utilisateur);
            return "redirect:/connexion";

        } catch (RuntimeException e) {
            model.addAttribute("erreur", e.getMessage());
            return "inscription";
        }
    }
}
