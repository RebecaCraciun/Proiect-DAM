package ro.dam.salafitness.application.dtos.cereri;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

/** UC03 flux alternativ 1a: client nou care cumpara direct un abonament. */
public record InregistrareCuAbonamentRequest(
        @NotNull @Valid ClientRequest client,
        @NotNull @Valid CumparaAbonamentRequest abonament) {
}
