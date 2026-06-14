package com.example.springllm.controller;


import com.example.springllm.dto.*;
import com.example.springllm.entity.User;
import com.example.springllm.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:5173") // Autorise le frontend Vite à communiquer
public class AuthController {

    @Autowired
    private UserRepository userRepository;

    // 1. ENDPOINT D'INSCRIPTION (Création de compte)
    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@RequestBody RegisterRequest registerRequest) {

        // Vérifier si l'identifiant est déjà pris
        if (userRepository.existsByUsername(registerRequest.getUsername())) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("message", "Erreur : Ce nom d'utilisateur est déjà pris !"));
        }

        // Vérifier si l'email est déjà utilisé
        if (userRepository.existsByEmail(registerRequest.getEmail())) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("message", "Erreur : Cet email est déjà utilisé !"));
        }

        // Créer le nouvel utilisateur
        User user = User.builder()
                .username(registerRequest.getUsername())
                .email(registerRequest.getEmail())
                .password(registerRequest.getPassword()) // Idéalement : passwordEncoder.encode(...)
                .build();

        userRepository.save(user);

        // Générer un jeton de session factice pour connecter l'utilisateur immédiatement
        String fakeToken = UUID.randomUUID().toString();

        return ResponseEntity.ok(new AuthResponse(fakeToken, user.getUsername()));
    }

    // 2. ENDPOINT DE CONNEXION
    @PostMapping("/login")
    public ResponseEntity<?> authenticateUser(@RequestBody LoginRequest loginRequest) {

        Optional<User> userOpt = userRepository.findByUsername(loginRequest.getUsername());

        // Vérification des identifiants (simple comparaison ici)
        if (userOpt.isPresent() && userOpt.get().getPassword().equals(loginRequest.getPassword())) {

            // Génération d'un Token unique pour la session
            String token = UUID.randomUUID().toString();

            return ResponseEntity.ok(new AuthResponse(token, userOpt.get().getUsername()));
        }

        // Si la connexion échoue
        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("message", "Identifiants invalides. Veuillez réessuyer."));
    }
}