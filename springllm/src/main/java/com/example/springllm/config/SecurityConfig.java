package com.example.springllm.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final TokenFilter tokenFilter;

    // Injection du TokenFilter via le constructeur
    public SecurityConfig(TokenFilter tokenFilter) {
        this.tokenFilter = tokenFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // 1. Applique la configuration CORS
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))

                // 2. Désactive le CSRF (requis pour les API REST stateless)
                .csrf(csrf -> csrf.disable())

                // 3. Gestion fine des autorisations d'accès
                .authorizeHttpRequests(auth -> auth
                        // On laisse passer librement les routes d'authentification (Login & Register)
                        .requestMatchers("/api/auth/**").permitAll()
                        // Tout le reste (le chat) requiert d'être authentifié
                        .anyRequest().authenticated()
                )

                // CORRECTION/AJOUT : Intercepte la requête et valide le token avant la vérification de Spring Security
                .addFilterBefore(tokenFilter, UsernamePasswordAuthenticationFilter.class)

                // 4. Désactive les formulaires et l'authentification basique par défaut
                .formLogin(form -> form.disable())
                .httpBasic(basic -> basic.disable());

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(List.of("http://localhost:5173")); // URL de votre application Vite/React
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("*"));
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/**", configuration);
        return source;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}