package ro.dam.salafitness.application.dtos.cereri;

import ro.dam.salafitness.domain.model.enums.MetodaPlata;
import jakarta.validation.constraints.NotNull;

public record CumparaAbonamentRequest(@NotNull Integer idTipAbonament, @NotNull MetodaPlata metodaPlata) {
}
