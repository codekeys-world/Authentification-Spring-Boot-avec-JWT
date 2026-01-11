package com.codekeys.auth;

import com.codekeys.auth.entite.Role;
import com.codekeys.auth.entite.Utilisateur;
import com.codekeys.auth.repository.RoleRepository;
import com.codekeys.auth.repository.UtilisateurRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import static com.codekeys.auth.entite.TypeDeRole.ADMINISTRATEUR;
import static com.codekeys.auth.entite.TypeDeRole.MANAGER;

@Transactional
@RequiredArgsConstructor
@EnableScheduling
@SpringBootApplication
public class AuthApplication implements CommandLineRunner {
    private final UtilisateurRepository utilisateurRepository;
    private final BCryptPasswordEncoder bCryptPasswordEncoder;
    private final RoleRepository roleRepository;

	public static void main(String[] args) {
		SpringApplication.run(AuthApplication.class, args);
	}


    @Override
    public void run(String... args) throws Exception {
        Role roleAdministrateur = Role.builder()
                .libelle(ADMINISTRATEUR)
                .build();
        roleAdministrateur = this.roleRepository.findByLibelle(ADMINISTRATEUR).orElse(roleAdministrateur);
        this.roleRepository.save(roleAdministrateur);
        Utilisateur admin = Utilisateur.builder()
                .nom("admin")
                .prenom("admin")
                .email("admin.codekeys.dev@gmail.com")
                .password(bCryptPasswordEncoder.encode("admin"))
                .estActif(true)
                .role(
                        roleAdministrateur
                )
                .build();
        admin = this.utilisateurRepository.findByEmail(admin.getEmail()).orElse(admin);
        this.utilisateurRepository.save(admin);
        Role roleManager = Role.builder()
                .libelle(MANAGER)
                .build();
        roleManager = this.roleRepository.findByLibelle(MANAGER).orElse(roleManager);
        this.roleRepository.save(roleManager);
        Utilisateur manager = Utilisateur.builder()
                .nom("manager")
                .prenom("manager")
                .email("manager.codekeys.dev@gmail.com")
                .password(bCryptPasswordEncoder.encode("manager"))
                .estActif(true)
                .role(
                        roleManager
                )
                .build();
        manager = this.utilisateurRepository.findByEmail(manager.getEmail()).orElse(manager);
        this.utilisateurRepository.save(manager);
    }
}
