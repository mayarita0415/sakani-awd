
package tn.esprit.microservice1.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http
                .csrf(csrf -> csrf.disable())

                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )

                .authorizeHttpRequests(auth -> auth

                        // Swagger et H2 accessibles sans authentification
                        .requestMatchers(
                                "/swagger-ui/**",
                                "/v3/api-docs/**",
                                "/h2-console/**"
                        ).permitAll()

                        // Lecture des profils : tous les rôles
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/profiles/**"
                        ).hasAnyRole("ADMIN", "ETUDIANT", "PROPRIETAIRE")

                        // Création des profils : tous les rôles
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/profiles"
                        ).hasAnyRole("ADMIN", "ETUDIANT", "PROPRIETAIRE")

                        // Modification des préférences :
                        // ADMIN, ETUDIANT et PROPRIETAIRE
                        .requestMatchers(
                                HttpMethod.PUT,
                                "/api/profiles/*/housing-preferences",
                                "/api/profiles/*/lifestyle-preferences"
                        ).hasAnyRole("ADMIN", "ETUDIANT", "PROPRIETAIRE")

                        // Modification d'un profil : tous les rôles
                        .requestMatchers(
                                HttpMethod.PUT,
                                "/api/profiles/*"
                        ).hasAnyRole("ADMIN", "ETUDIANT", "PROPRIETAIRE")

                        // Suppression : ADMIN uniquement
                        .requestMatchers(
                                HttpMethod.DELETE,
                                "/api/profiles/**"
                        ).hasRole("ADMIN")

                        // Toute autre requête nécessite une authentification
                        .anyRequest().authenticated()
                )

                // Authentification JWT avec Keycloak
                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(jwt -> jwt
                                .jwtAuthenticationConverter(
                                        new KeycloakJwtAuthenticationConverter()
                                )
                        )
                );

        // Autoriser H2 Console à utiliser les frames
        http.headers(headers -> headers
                .frameOptions(frame -> frame.sameOrigin())
        );

        return http.build();
    }
}
