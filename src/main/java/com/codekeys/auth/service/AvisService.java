package com.codekeys.auth.service;

import com.codekeys.auth.entite.Avis;
import com.codekeys.auth.entite.Utilisateur;
import com.codekeys.auth.repository.AvisRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AvisService {
    private final AvisRepository avisRepository;

    public Avis enregistrer(Avis avis) {
        Utilisateur Utilisateur = (Utilisateur) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        avis.setUtilisateur(Utilisateur);
        return avisRepository.save(avis);
    }

    public List<Avis> liste() {
        return this.avisRepository.findAll();
    }
}
