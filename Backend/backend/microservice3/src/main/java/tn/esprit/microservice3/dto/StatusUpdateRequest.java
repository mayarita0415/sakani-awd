package tn.esprit.microservice3.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import tn.esprit.microservice3.enums.ApplicationStatus;

@Data
public class StatusUpdateRequest {

    @NotNull
    private ApplicationStatus status;
}
