package com.codekeys.auth.repository;

import com.codekeys.auth.entite.Role;
import com.codekeys.auth.entite.TypeDeRole;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RoleRepository extends JpaRepository<Role, Integer> {
    Optional<Role> findByLibelle(TypeDeRole libelle);
}
