package ro.dam.salafitness.application.dtos.cereri;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record TipAbonamentRequest(
        @NotBlank @Size(max = 100) String denumire,
        @NotNull @Positive Integer durataZile,
        @NotNull @PositiveOrZero BigDecimal pret) {
}
