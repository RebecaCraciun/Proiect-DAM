package ro.dam.salafitness.application.dtos.cereri;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

public record SalariuRequest(@NotNull @PositiveOrZero BigDecimal salariu) {
}
