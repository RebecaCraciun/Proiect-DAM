package ro.dam.salafitness.application.dtos.cereri;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ModificaClientRequest(
        @NotBlank @Size(max = 100) String nume,
        @NotBlank @Size(max = 100) String prenume,
        String telefon,
        @Size(max = 2000) String preferinteFitness,
        @Size(max = 150) String contactUrgenta) {
}
