package com.codekeys.auth.controleur;

import com.codekeys.auth.entite.Avis;
import com.codekeys.auth.entite.Utilisateur;
import com.codekeys.auth.service.UtilisateurService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("utilisateur")
public class UtilisateurControlleur {
    private UtilisateurService utilisateurService;

    @PreAuthorize("hasAuthority('ADMINISTRATEUR_READ')")
    @GetMapping
    public List<Utilisateur> liste()
    {
        return this.utilisateurService.liste();
    }
}
