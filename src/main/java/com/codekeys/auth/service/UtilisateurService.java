package com.codekeys.auth.service;

import com.codekeys.auth.entite.*;
import com.codekeys.auth.repository.RoleRepository;
import com.codekeys.auth.repository.UtilisateurRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Map;

@Transactional
@Service
@RequiredArgsConstructor
public class UtilisateurService implements UserDetailsService {
    private final UtilisateurRepository utilisateurRepository;
    private final ValidationService validationService;

    private final BCryptPasswordEncoder  bCryptPasswordEncoder;
    private final RoleRepository roleRepository;


    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return this.utilisateurRepository.findByEmail(username).orElseThrow(
                ()->new UsernameNotFoundException("Aucun utilisateur n'a été trouvé !")
        );
    }

    @Transactional
    public Utilisateur inscription(Utilisateur utilisateur) {
        Role role = new Role();
        role.setLibelle(TypeDeRole.UTILISATEUR);
        utilisateur.setRole(role);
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


}
