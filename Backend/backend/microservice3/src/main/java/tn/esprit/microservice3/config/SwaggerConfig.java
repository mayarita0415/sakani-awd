package tn.esprit.microservice3.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI candidatureOpenAPI() {

        return new OpenAPI()
                .info(new Info()
                        .title("Sakani - Candidature Service API")
                        .description("Microservice 3 : Gestion des candidatures")
                        .version("1.0"))

                .servers(List.of(new Server().url("/")))

                .components(new Components()
                        .addSecuritySchemes(
                                "Bearer Authentication",
                                new SecurityScheme()
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")
                        ))

                .addSecurityItem(new SecurityRequirement()
                        .addList("Bearer Authentication"));
    }
}