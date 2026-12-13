package ro.dam.salafitness.application.dtos.cereri;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ModificaEchipamentRequest(
        @NotBlank @Size(max = 50) String stareUzura,
        @NotBlank @Size(max = 100) String locatieInSala) {
}
