package ro.dam.salafitness.application.dtos.cereri;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

/** UC19: daca data angajarii lipseste, se foloseste data curenta. */
public record AngajatRequest(
        @NotBlank @Size(max = 100) String nume,
        @NotBlank @Size(max = 100) String prenume,
        @NotBlank @Email @Size(max = 150) String email,
        @NotBlank @JsonProperty(access = JsonProperty.Access.WRITE_ONLY) String parola,
        String telefon,
        @NotNull Integer idTipAngajat,
        @NotBlank @Size(max = 100) String functie,
        @PositiveOrZero BigDecimal salariu,
        LocalDate dataAngajarii,
        @Size(max = 100) String programLucru) {
}
