package ro.dam.salafitness.application.dtos.cereri;

import jakarta.validation.constraints.NotNull;

public record IntrareRequest(@NotNull Integer idUtilizator) {
}
