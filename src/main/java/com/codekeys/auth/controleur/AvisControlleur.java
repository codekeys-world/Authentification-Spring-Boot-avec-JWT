package com.codekeys.auth.controleur;

import com.codekeys.auth.entite.Avis;
import com.codekeys.auth.service.AvisService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("avis")
public class AvisControlleur {
    private final AvisService avisService;

    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping
    public Avis ajouterAvis(@RequestBody Avis avis)
    {
        return this.avisService.enregistrer(avis);
    }
}
