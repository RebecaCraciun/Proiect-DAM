package ro.dam.salafitness.application.dtos.cereri;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record ProdusRequest(
        @NotBlank @Size(max = 100) String denumire,
        @Size(max = 50) String categorie,
        @NotNull @PositiveOrZero BigDecimal pret,
        @PositiveOrZero Integer stocInitial) {
}
