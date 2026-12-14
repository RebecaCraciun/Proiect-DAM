package ro.dam.salafitness.application.dtos.cereri;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record StocRequest(@NotNull @Positive Integer cantitate) {
}
