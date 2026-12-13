package ro.dam.salafitness.application.dtos.cereri;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ModificaClasaRequest(@NotNull Integer idAntrenor, @NotNull @Positive Integer capacitateMaxima) {
}
