package com.codekeys.auth.repository;

import com.codekeys.auth.entite.Role;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoleRepository extends JpaRepository<Role, Integer> {
}
