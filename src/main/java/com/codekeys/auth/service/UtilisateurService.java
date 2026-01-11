package com.codekeys.auth.service;

import com.codekeys.auth.entite.*;
import com.codekeys.auth.entite.MotDePasseOublier;
import com.codekeys.auth.repository.MotDePasseOublierRepository;
import com.codekeys.auth.repository.RoleRepository;
import com.codekeys.auth.repository.UtilisateurRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Random;

import static com.codekeys.auth.entite.TypeDeRole.ADMINISTRATEUR;
import static com.codekeys.auth.entite.TypeDeRole.UTILISATEUR;
import static java.time.temporal.ChronoUnit.MINUTES;

@Transactional
@Service
@RequiredArgsConstructor
public class UtilisateurService implements UserDetailsService {
    private final UtilisateurRepository utilisateurRepository;
    private final ValidationService validationService;

    private final BCryptPasswordEncoder  bCryptPasswordEncoder;
    private final RoleRepository roleRepository;
    private final MotDePasseOublierRepository motDePasseOublierRepository;
    private final NotificationService notificationService;


    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return this.utilisateurRepository.findByEmail(username).orElseThrow(
                ()->new UsernameNotFoundException("Aucun utilisateur n'a été trouvé !")
        );
    }

    @Transactional
    public Utilisateur inscription(Utilisateur utilisateur) {
        Role role = new Role();
        if(utilisateur.getRole() != null && utilisateur.getRole().getLibelle().equals(ADMINISTRATEUR)) {
            role.setLibelle(ADMINISTRATEUR);
            utilisateur.setRole(role);
            utilisateur.setEstActif(true);
        }
        if(utilisateur.getRole() != null && utilisateur.getRole().getLibelle().equals(UTILISATEUR)) {
            role.setLibelle(UTILISATEUR);
            utilisateur.setRole(role);
        }
        role = this.roleRepository.save(role);
        utilisateur.setPassword(bCryptPasswordEncoder.encode(utilisateur.getPassword()));
        Utilisateur utilisateurEnregistrer = this.utilisateurRepository.save(utilisateur);
        this.validationService.enregistrer(utilisateurEnregistrer);
        return utilisateurEnregistrer;
    }

    public void activation(Map<String, String> activationParametres) {
        Validation validation = this.validationService.findByCode(activationParametres.get("code"));
        Utilisateur utilisateur = (Utilisateur) this.loadUserByUsername(validation.getUtilisateur().getEmail());
        Instant maintenant = Instant.now();
        if(validation.getExpiration().isBefore(maintenant)){
            throw new RuntimeException("Le code d'activation de votre compte est expiré !");
        }
        utilisateur.setEstActif(true);
        validation.setActivation(maintenant);
    }


    public String modifierMotDePasse(String email) {
        Utilisateur utilisateur = (Utilisateur) this.loadUserByUsername(email);
        Random random = new Random();
        String code = String.format("%06d", random.nextInt(999999));
        Instant maintenant = Instant.now();
        MotDePasseOublier motDePasseOublier = MotDePasseOublier.builder()
                .utilisateur(utilisateur)
                .code(code)
                .estUtiliser(false)
                .creation(maintenant)
                .expiration(maintenant.plus(30, MINUTES))
                .build();
        this.motDePasseOublierRepository.save(motDePasseOublier);
        this.notificationService.notifierMotDePasseOublier(motDePasseOublier);
        return code;
    }

    public void reinitialiserMotDePasse(Map<String, String> modificationParametres) {
        String code = modificationParametres.get("code");
        MotDePasseOublier motDePasseOublier = this.motDePasseOublierRepository.findByCode(code).orElseThrow(
                () -> new RuntimeException("Erreur sur le code !")
        );
        if(!modificationParametres.get("password").equals(modificationParametres.get("passwordConfirmation"))){
            throw new RuntimeException("Les 2 mots de passe ne se concordent pas");
        }
        Utilisateur utilisateur = motDePasseOublier.getUtilisateur();
        if(!motDePasseOublier.getExpiration().isBefore(Instant.now()) && utilisateur.getUsername().equals(modificationParametres.get("email"))){
            motDePasseOublier.setEstUtiliser(true);
            motDePasseOublier.setActivation(Instant.now());
            utilisateur.setPassword(bCryptPasswordEncoder.encode(modificationParametres.get("password")));
        }
        this.motDePasseOublierRepository.save(motDePasseOublier);
        this.utilisateurRepository.save(utilisateur);
    }

    @Scheduled(cron = "0 */1 * * * *")
    public void suppimerValidationMotDePasseUtiliser(){
        this.motDePasseOublierRepository.deleteAllByEstUtiliser(true);
    }

    public List<Utilisateur> liste() {
        return this.utilisateurRepository.findAll();
    }
}
