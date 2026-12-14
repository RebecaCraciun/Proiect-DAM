package ro.dam.salafitness.application.dtos.cereri;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.List;

/** UC14: receptionerul este cel autentificat, nu se trimite in cerere. */
public record VanzareRequest(@NotNull Integer idClient, @NotEmpty List<@NotNull @Valid Linie> linii) {

    public record Linie(@NotNull Integer idProdus, @NotNull @Positive Integer cantitate) {
    }
}
