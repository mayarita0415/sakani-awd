package tn.esprit.microservice3.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ApplicationRequest {

    @NotNull
    @Positive
    private Long studentId;

    @NotNull
    @Positive
    private Long housingId;

    // message facultatif
    @Size(max = 2000)
    private String message;
}
