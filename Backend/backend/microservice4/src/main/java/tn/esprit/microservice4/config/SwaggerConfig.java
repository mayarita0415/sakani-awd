package tn.esprit.microservice4.config;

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
    public OpenAPI visiteOpenAPI() {

        return new OpenAPI()
                .info(new Info()
                        .title("Sakani - Visite Service API")
                        .description("Microservice 4 : Gestion des visites")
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