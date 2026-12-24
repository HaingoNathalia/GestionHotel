
package com.gestionhotel;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.security.core.Authentication;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/utilisateurs")
public class AdminUtilisateurController {

    private final UtilisateurRepository utilisateurRepository;

    public AdminUtilisateurController(
            UtilisateurRepository utilisateurRepository) {
        this.utilisateurRepository = utilisateurRepository;
    }

    // Afficher tous les utilisateurs
    @GetMapping
    public String listeUtilisateurs(Model model) {
        model.addAttribute(
            "utilisateurs",
            utilisateurRepository.findAll()
        );

        return "admin-utilisateurs";
    }

    // Modifier le rôle
    @PostMapping("/modifier-role/{id}")
    public String modifierRole(
            @PathVariable Long id,
            @RequestParam String role,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        Utilisateur utilisateur = utilisateurRepository.findById(id)
                .orElse(null);

        if (utilisateur == null) {
            redirectAttributes.addFlashAttribute(
                "erreur", "Utilisateur introuvable."
            );
            return "redirect:/admin/utilisateurs";
        }

        if (!role.equals("ADMIN") && !role.equals("CLIENT")) {
            redirectAttributes.addFlashAttribute(
                "erreur", "Rôle invalide."
            );
            return "redirect:/admin/utilisateurs";
        }

        if (utilisateur.getEmail().equals(authentication.getName())
                && !role.equals("ADMIN")) {

            redirectAttributes.addFlashAttribute(
                "erreur",
                "Vous ne pouvez pas retirer votre propre rôle ADMIN."
            );

            return "redirect:/admin/utilisateurs";
        }

        utilisateur.setRole(role);
        utilisateurRepository.save(utilisateur);

        redirectAttributes.addFlashAttribute(
            "message", "Rôle modifié avec succès !"
        );

        return "redirect:/admin/utilisateurs";
    }

    // Supprimer un utilisateur
    @PostMapping("/supprimer/{id}")
    public String supprimerUtilisateur(
            @PathVariable Long id,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        Utilisateur utilisateur = utilisateurRepository.findById(id)
                .orElse(null);

        if (utilisateur == null) {
            redirectAttributes.addFlashAttribute(
                "erreur", "Utilisateur introuvable."
            );
            return "redirect:/admin/utilisateurs";
        }

        // Empêcher la suppression de son propre compte
        if (utilisateur.getEmail().equals(authentication.getName())) {
            redirectAttributes.addFlashAttribute(
                "erreur",
                "Vous ne pouvez pas supprimer votre propre compte."
            );

            return "redirect:/admin/utilisateurs";
        }

        utilisateurRepository.delete(utilisateur);

        redirectAttributes.addFlashAttribute(
            "message", "Utilisateur supprimé avec succès !"
        );

        return "redirect:/admin/utilisateurs";
    }
}
