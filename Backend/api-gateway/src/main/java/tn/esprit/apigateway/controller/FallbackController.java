package tn.esprit.apigateway.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class FallbackController {

    @GetMapping("/fallback/microservice1")
    public String microservice1Fallback() {
        return "Microservice 1 is currently unavailable. Please try again later.";
    }
}