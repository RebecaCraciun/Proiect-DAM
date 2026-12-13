package ro.dam.salafitness.application.dtos.cereri;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;

public record AutentificareRequest(
        @NotBlank String email,
        @NotBlank @JsonProperty(access = JsonProperty.Access.WRITE_ONLY) String parola) {
}
