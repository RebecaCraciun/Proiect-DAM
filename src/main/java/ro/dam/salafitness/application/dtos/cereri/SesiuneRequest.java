package ro.dam.salafitness.application.dtos.cereri;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public record SesiuneRequest(
        @NotNull LocalDateTime inceput,
        @NotNull LocalDateTime sfarsit,
        @NotBlank @Size(max = 50) String salaStudio) {
}
