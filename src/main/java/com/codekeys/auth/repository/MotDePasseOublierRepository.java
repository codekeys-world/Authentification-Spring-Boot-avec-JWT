package com.codekeys.auth.repository;

import com.codekeys.auth.entite.MotDePasseOublier;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface MotDePasseOublierRepository extends JpaRepository<MotDePasseOublier, Integer> {
    Optional<MotDePasseOublier> findByCode(String code);

    void deleteAllByEstUtiliser(boolean estUtiliser);
}
