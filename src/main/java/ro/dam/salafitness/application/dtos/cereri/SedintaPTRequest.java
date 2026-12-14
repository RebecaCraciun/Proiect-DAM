package ro.dam.salafitness.application.dtos.cereri;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record SedintaPTRequest(
        @NotNull Integer idClient,
        @NotNull Integer idAntrenor,
        @NotNull LocalDateTime dataOra) {
}
