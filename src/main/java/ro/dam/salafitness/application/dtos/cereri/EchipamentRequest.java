package ro.dam.salafitness.application.dtos.cereri;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record EchipamentRequest(
        @NotBlank @Size(max = 100) String denumire,
        LocalDate dataAchizitie,
        @Size(max = 50) String stareUzura,
        @Size(max = 100) String locatieInSala) {
}
