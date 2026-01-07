package com.codekeys.auth.service;

import com.codekeys.auth.entite.Utilisateur;
import com.codekeys.auth.entite.Validation;
import com.codekeys.auth.repository.ValidationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Random;

import static java.time.temporal.ChronoUnit.MINUTES;

@RequiredArgsConstructor
@Service
public class ValidationService {
    private final ValidationRepository validationRepository;
    private final NotificationService notificationService;

    public void enregistrer(Utilisateur utilisateurEnregistrer) {
        Random random = new Random();
        String code =  String.format("%s", random.nextInt(999999999));
        Instant maintenant = Instant.now();
        Validation validation = Validation.builder()
                .code(code)
                .utilisateur(utilisateurEnregistrer)
                .creation(maintenant)
                .expiration(maintenant.plus(30, MINUTES))
                .build();
        validation = this.validationRepository.save(validation);
        this.notificationService.notifierInscription(validation);
    }

    public Validation findByCode(String code) {
        return this.validationRepository.findByCode(code).orElseThrow(
                () -> new RuntimeException("Aucune validation n'a été trouvée !")
        );
    }
}
