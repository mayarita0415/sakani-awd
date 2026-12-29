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
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        http

                .csrf(csrf -> csrf.disable())

                .sessionManagement(session -> session
                        .sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        ))

                .authorizeHttpRequests(auth -> auth

                        // Swagger, Actuator et console H2 en developpement
                        .requestMatchers(
                                "/swagger-ui.html",
                                "/swagger-ui/**",
                                "/v3/api-docs/**",
                                "/actuator/health",
                                "/actuator/info",
                                "/h2-console/**"
                        ).permitAll()

                        // Preferences directes : ADMIN uniquement
                        .requestMatchers(
                                "/api/housing-preferences",
                                "/api/housing-preferences/**",
                                "/api/lifestyle-preferences",
                                "/api/lifestyle-preferences/**"
                        ).hasRole("ADMIN")

                        // Lecture des profils
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/profiles/**"
                        ).hasAnyRole(
                                "ADMIN",
                                "ETUDIANT",
                                "PROPRIETAIRE"
                        )

                        // Creation des profils
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/profiles",
                                "/api/profiles/me/provision"
                        ).hasAnyRole(
                                "ADMIN",
                                "ETUDIANT",
                                "PROPRIETAIRE"
                        )

                        // Modification des preferences
                        .requestMatchers(
                                HttpMethod.PUT,
                                "/api/profiles/*/housing-preferences",
                                "/api/profiles/*/lifestyle-preferences"
                        ).hasAnyRole(
                                "ADMIN",
                                "ETUDIANT",
                                "PROPRIETAIRE"
                        )

                        // Modification des profils
                        .requestMatchers(
                                HttpMethod.PUT,
                                "/api/profiles/*"
                        ).hasAnyRole(
                                "ADMIN",
                                "ETUDIANT",
                                "PROPRIETAIRE"
                        )

                        // Suppression : ADMIN uniquement
                        .requestMatchers(
                                HttpMethod.DELETE,
                                "/api/profiles/**"
                        ).hasRole("ADMIN")

                        .anyRequest().authenticated()
                )

                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(
                                new KeycloakJwtAuthenticationConverter()
                        ))
                );

        http.headers(headers -> headers
                .frameOptions(frame -> frame.sameOrigin())
        );

        return http.build();
    }
}