package com.codekeys.auth.service;

import com.codekeys.auth.entite.Utilisateur;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.security.Key;
import java.util.Date;
import java.util.Map;
import java.util.function.Function;

import static io.jsonwebtoken.SignatureAlgorithm.HS512;

@RequiredArgsConstructor
@Service
public class JwtService {
    private final String ENCRYPTION_KEY = "cf83e1357eefb8bdf1542850d66d8007d620e4050b5715dc83f4a921d36ce9ce47d0d13c5d85f2b0ff8318d2877eec2f63b931bd47417a81a538327af927da3e";
    private final UtilisateurService utilisateurService;

    public String generateToken(String email) {
        Utilisateur utilisateur = (Utilisateur) this.utilisateurService.loadUserByUsername(email);
        return this.generate(utilisateur);
    }

    private String generate(Utilisateur utilisateur) {
        long creation = System.currentTimeMillis();
        long expiration = creation + (30 * 60 * 1000);
        Map<String, Object> claims = Map.of(
                "nom", utilisateur.getNom() + " " + utilisateur.getPrenom(),
                Claims.SUBJECT, utilisateur.getEmail(),
                Claims.EXPIRATION, new Date(expiration)
        );
        String bearer = Jwts
                .builder()
                .setIssuedAt(new Date(creation))
                .setExpiration(new Date(expiration))
                .setSubject(utilisateur.getEmail())
                .setClaims(claims)
                .signWith(getKey(), HS512)
                .compact();
        return bearer;
    }

    private Key getKey() {
        byte[] decode = Decoders.BASE64.decode(ENCRYPTION_KEY);
        return Keys.hmacShaKeyFor(decode);
    }

    public String extractUsername(String token) {
        return this.extractClaims(token, Claims::getSubject);
    }

    private Date extractExpiration(String token) {
        return this.extractClaims(token, Claims::getExpiration);
    }

    public boolean isTokenExpired(String token) {
        return this.extractExpiration(token).before(new Date());
    }

    private <T> T extractClaims(String token, Function<Claims, T> claimsResolver) {
        Claims claims = this.extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    private Claims extractAllClaims(String token) {
        return Jwts.parser()
                .setSigningKey(this.getKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    public void deconnexion() {

    }
}
