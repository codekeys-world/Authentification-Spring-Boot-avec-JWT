package com.codekeys.auth.service;

import com.codekeys.auth.entite.MotDePasseOublier;
import com.codekeys.auth.entite.Utilisateur;
import com.codekeys.auth.entite.Validation;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@RequiredArgsConstructor
@Service
public class NotificationService {
    @Autowired
    private final JavaMailSender javaMailSender;

    public void notifierInscription(Validation validation) {
        SimpleMailMessage mailMessage = new SimpleMailMessage();
        mailMessage.setTo(validation.getUtilisateur().getEmail());
        mailMessage.setSubject("Activation de compte !");
        String message = String.format("Bonjour %s ; \n Veuillez recevoir le code d'activation de votre compte %s",
                validation.getUtilisateur().getPrenom() + " " + validation.getUtilisateur().getNom(),
                validation.getCode()
        );
        mailMessage.setText(message);
        mailMessage.setFrom("codekeys.dev@gmail.com");
        javaMailSender.send(mailMessage);
    }

    public void notifierMotDePasseOublier(MotDePasseOublier motDePasseOublier) {
        SimpleMailMessage mailMessage = new SimpleMailMessage();
        mailMessage.setTo(motDePasseOublier.getUtilisateur().getEmail());
        mailMessage.setSubject("Modification de mot de passe !");
        String message = String.format("Bonjour %s ; \n Veuillez recevoir le code de confirmation pour la modification de votre mot de passe %s",
                motDePasseOublier.getUtilisateur().getPrenom() + " " + motDePasseOublier.getUtilisateur().getNom(),
                motDePasseOublier.getCode()
        );
        mailMessage.setText(message);
        mailMessage.setFrom("codekeys.dev@gmail.com");
        javaMailSender.send(mailMessage);
    }
}
