package com.codekeys.auth.controleur;

import com.codekeys.auth.entite.AuthentificationRequest;
import com.codekeys.auth.entite.Utilisateur;
import com.codekeys.auth.service.JwtService;
import com.codekeys.auth.service.UtilisateurService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
public class UtilisateurControlleur {
    private final UtilisateurService utilisateurService;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final BCryptPasswordEncoder  bCryptPasswordEncoder;

    @PostMapping(path = "inscription")
    public Utilisateur inscription(@RequestBody Utilisateur utilisateur) {
        //log.info("Inscription utilisateur {}", utilisateur);
        return this.utilisateurService.inscription(utilisateur);
    }

    @PostMapping(path = "connexion")
    public String connexion(@RequestBody AuthentificationRequest authentificationRequest) {
        Utilisateur utilisateur = (Utilisateur) this.utilisateurService.loadUserByUsername(authentificationRequest.email());
        if(!this.bCryptPasswordEncoder.matches(authentificationRequest.password(), utilisateur.getPassword())) {
            throw new RuntimeException("Le mot de passe ne concorde pas");
        }
        if(!utilisateur.isEstActif()){
            throw new RuntimeException("Votre compte n'est pas activé !");
        }
        Authentication authenticate = this.authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(authentificationRequest.email(), authentificationRequest.password())
        );
        if(authenticate.isAuthenticated()){
            return this.jwtService.generateToken(authentificationRequest.email());
        }
        return null;
    }

    @PostMapping(path = "activation")
    public void activation(@RequestBody Map<String, String> activationParametres) {
        this.utilisateurService.activation(activationParametres);
    }

    @PostMapping(path = "deconnexion")
    public void deconnexion() {
        this.jwtService.deconnexion();
    }

    @PostMapping(path = "modifier-mot-de-passe")
    public String modifierMotDePasse(@RequestBody Map<String, String> modificationParametres) {
        return this.utilisateurService.modifierMotDePasse(modificationParametres.get("email"));
    }

    //String email, String code, String password, String passwordConfirmation
    @PostMapping(path = "reinitialiser-mot-de-passe")
    public void reinitialiserMotDePasse(@RequestBody Map<String, String> modificationParametres) {
        this.utilisateurService.reinitialiserMotDePasse(modificationParametres);
    }

}
