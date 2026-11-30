package tn.esprit.microservice3.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI candidatureOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Sakani - Candidature Service API")
                        .description("Microservice 3 : Gestion des candidatures des etudiants aux logements")
                        .version("1.0"));
    }
}
