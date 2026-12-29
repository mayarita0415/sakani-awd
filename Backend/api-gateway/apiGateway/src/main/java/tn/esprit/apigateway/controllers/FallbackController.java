
package tn.esprit.apigateway.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class FallbackController {

    @RequestMapping("/fallback/annonces")
    public ResponseEntity<Map<String, Object>> annonceFallback() {

        return ResponseEntity
                .status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(Map.of(
                        "status", 503,
                        "service", "ANNONCE-SERVICE",
                        "message", "Le service des annonces est temporairement indisponible.",
                        "details", "Veuillez reessayer dans quelques instants."
                ));
    }
}
