package ro.dam.salafitness.application.dtos.cereri;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Salariul se modifica separat: PUT /rest/service/angajati/{id}/salariu. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ModificaAngajatRequest(
        @NotBlank @Size(max = 100) String nume,
        @NotBlank @Size(max = 100) String prenume,
        String telefon,
        @NotNull Integer idTipAngajat,
        @NotBlank @Size(max = 100) String functie,
        @Size(max = 100) String programLucru) {
}
