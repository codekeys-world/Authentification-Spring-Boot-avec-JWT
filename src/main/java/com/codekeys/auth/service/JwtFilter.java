package com.codekeys.auth.service;

import com.codekeys.auth.entite.Jwt;
import com.codekeys.auth.entite.Utilisateur;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.HandlerExceptionResolver;

import java.io.IOException;


@RequiredArgsConstructor
@Service
public class JwtFilter extends OncePerRequestFilter {
    private HandlerExceptionResolver exceptionResolver;
    private final JwtService jwtService;
    private final UtilisateurService utilisateurService;
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        String token = null;
        String username = null;
        boolean isExpired = true;
        token = request.getHeader("Authorization");
        Jwt tokenBdd = null;
        try {
            if (token != null && token.startsWith("Bearer ")) {
                token = token.substring(7);
                username = this.jwtService.extractUsername(token);
                isExpired = this.jwtService.isTokenExpired(token);
                tokenBdd = this.jwtService.findTokenByValue(token, false, false);
            }

            if (username != null && !isExpired && tokenBdd.getUtilisateur().getUsername().equals(username) && SecurityContextHolder.getContext().getAuthentication() == null) {
                Utilisateur utilisateur = (Utilisateur) this.utilisateurService.loadUserByUsername(username);
                UsernamePasswordAuthenticationToken usernamePasswordAuthenticationToken = new UsernamePasswordAuthenticationToken(utilisateur, null, utilisateur.getAuthorities());
                SecurityContextHolder.getContext().setAuthentication(usernamePasswordAuthenticationToken);
            }
            filterChain.doFilter(request, response);
        }catch (Exception exception) {
            this.exceptionResolver.resolveException(request, response, null, exception);
        }
    }
}
