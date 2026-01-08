package com.codekeys.auth.repository;

import com.codekeys.auth.entite.Jwt;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;
import java.util.stream.Stream;

public interface JwtRepository extends JpaRepository<Jwt, String> {
    Optional<Jwt> findByTokenAndDesactiveAndExpire(String token, boolean desactive, boolean expired);

    @Query("FROM Jwt j WHERE j.utilisateur.email = :email AND j.desactive= :desactive AND j.expire= :expire")
    Optional<Jwt> findUtilisateurValidToken(String email, boolean desactive, boolean expire);

    @Query("FROM Jwt j WHERE j.utilisateur.email = :email")
    Stream<Jwt> findUtilisateurAlltoken(String email);

    void deleteAllByDesactiveAndExpire(boolean desactive, boolean expire);



}
