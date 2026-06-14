package com.example.springllm.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;

@Component
public class TokenFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");
        // Étape 1 : Récupérer la valeur transmise par le header X-User-Name
        String usernameHeader = request.getHeader("X-User-Name");

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7).trim();

            if (!token.isEmpty() && !token.equalsIgnoreCase("null") && !token.equalsIgnoreCase("undefined")) {

                // Étape 2 : Si X-User-Name est fourni, on prend sa valeur.
                // Sinon, on essaie d'utiliser le token lui-même comme identifiant (si votre frontend envoie le username en guise de token)
                String username = "user";
                if (usernameHeader != null && !usernameHeader.isEmpty()) {
                    username = usernameHeader;
                } else {
                    username = token; // Sécurité de repli
                }

                // Étape 3 : Injecter dynamiquement l'utilisateur trouvé dans le contexte de sécurité
                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(username, null, Collections.emptyList());
                SecurityContextHolder.getContext().setAuthentication(authentication);
            }
        }

        filterChain.doFilter(request, response);
    }
}