package ro.dam.salafitness.application.dtos.cereri;

import ro.dam.salafitness.domain.model.enums.StatusSedinta;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** UC16: status "Finalizat" sau "Absent" (RV17). */
public record FinalizareSedintaRequest(@NotNull StatusSedinta status, @Size(max = 2000) String note) {
}
