package tn.esprit.microservice3.exceptions;

import feign.FeignException;
import feign.codec.DecodeException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(FeignException.NotFound.class)
    public ResponseEntity<String> remoteNotFound(FeignException.NotFound e) {
        boolean profile = e.request().url().contains("/api/profiles");
        return reply(HttpStatus.NOT_FOUND, profile ? "Profil introuvable" : "Logement introuvable", e);
    }

    @ExceptionHandler(DecodeException.class)
    public ResponseEntity<String> remoteUnreadable(DecodeException e) {
        return reply(HttpStatus.BAD_GATEWAY, "Reponse illisible d'un service distant", e);
    }

    /** Service arrete, absent d'Eureka, timeout ou erreur 5xx. */
    @ExceptionHandler(FeignException.class)
    public ResponseEntity<String> remoteUnavailable(FeignException e) {
        return reply(HttpStatus.SERVICE_UNAVAILABLE, "Microservice profil ou logement indisponible", e);
    }

    @ExceptionHandler({OptimisticLockingFailureException.class, DataIntegrityViolationException.class})
    public ResponseEntity<String> concurrentChange(Exception e) {
        return reply(HttpStatus.CONFLICT, "La candidature a ete modifiee entre-temps", e);
    }

    private ResponseEntity<String> reply(HttpStatus status, String message, Exception cause) {
        log.warn("{} : {}", message, cause.getMessage());
        return ResponseEntity.status(status).body(message);
    }
}
