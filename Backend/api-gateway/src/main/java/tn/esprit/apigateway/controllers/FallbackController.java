package tn.esprit.apigateway.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/fallback")
public class FallbackController {

    @GetMapping("/ms3")
    public ResponseEntity<Map<String, String>> fallback() {

        Map<String, String> response = Map.of(
                "message", "MS3 est temporairement indisponible",
                "status", "SERVICE_UNAVAILABLE"
        );

        return ResponseEntity
                .status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(response);
    }
}