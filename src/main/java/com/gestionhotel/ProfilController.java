
package com.gestionhotel;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;

@Controller
public class ProfilController {

    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder passwordEncoder;

    public ProfilController(
            UtilisateurRepository utilisateurRepository,
            PasswordEncoder passwordEncoder) {
        this.utilisateurRepository = utilisateurRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // Afficher le profil du client
    @GetMapping("/mon-profil")
    public String afficherProfil(Authentication authentication, Model model) {

        Utilisateur utilisateur =
                utilisateurRepository.findByEmail(authentication.getName());

        if (utilisateur == null) {
            return "redirect:/connexion";
        }

        model.addAttribute("utilisateur", utilisateur);

        return "mon-profil";
    }

    // Modifier les informations personnelles
    @PostMapping("/mon-profil/modifier")
    public String modifierProfil(
            @RequestParam String nom,
            @RequestParam String email,
            Authentication authentication) {

        Utilisateur utilisateur =
                utilisateurRepository.findByEmail(authentication.getName());

        if (utilisateur == null || nom.isBlank() || email.isBlank()) {
            return "redirect:/mon-profil?erreur=invalide";
        }

        Utilisateur autreUtilisateur =
                utilisateurRepository.findByEmail(email);

        if (autreUtilisateur != null
                && !autreUtilisateur.getId().equals(utilisateur.getId())) {
            return "redirect:/mon-profil?erreur=email";
        }

        // Pour le moment, on conserve l'adresse email de connexion.
        // Le changement d'email sera ajouté avec la mise à jour de session.
        if (!email.equals(utilisateur.getEmail())) {
            return "redirect:/mon-profil?erreur=email";
        }

        utilisateur.setNom(nom.trim());
        utilisateurRepository.save(utilisateur);

        return "redirect:/mon-profil?succes=profil";
    }

    // Changer le mot de passe
    @PostMapping("/mon-profil/changer-mot-de-passe")
    public String changerMotDePasse(
            @RequestParam String ancienMotDePasse,
            @RequestParam String nouveauMotDePasse,
            @RequestParam String confirmationMotDePasse,
            Authentication authentication) {

        Utilisateur utilisateur =
                utilisateurRepository.findByEmail(authentication.getName());

        if (utilisateur == null) {
            return "redirect:/connexion";
        }

        if (!passwordEncoder.matches(
                ancienMotDePasse, utilisateur.getPassword())) {
            return "redirect:/mon-profil?erreur=ancien";
        }

        if (nouveauMotDePasse.length() < 8) {
            return "redirect:/mon-profil?erreur=longueur";
        }

        if (!nouveauMotDePasse.equals(confirmationMotDePasse)) {
            return "redirect:/mon-profil?erreur=confirmation";
        }

        utilisateur.setPassword(passwordEncoder.encode(nouveauMotDePasse));
        utilisateurRepository.save(utilisateur);

        return "redirect:/mon-profil?succes=motdepasse";
    }
}
