
package tn.esprit.microservice3.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/fallback")
public class FallbackController {

    @RequestMapping("/ms3")
    public ResponseEntity<Map<String, String>> ms3Fallback() {

        Map<String, String> response = Map.of(
                "service", "Microservice 3",
                "status", "UNAVAILABLE",
                "message", "Microservice 3 est temporairement indisponible. Réessayez plus tard."
        );

        return ResponseEntity
                .status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(response);
    }
}
