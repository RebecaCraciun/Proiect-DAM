package ro.dam.salafitness.application.dtos.cereri;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

/** Denumirea nu se modifica: este copiata in profilul clientilor (RC10). */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ModificaTipAbonamentRequest(
        @NotNull @Positive Integer durataZile,
        @NotNull @PositiveOrZero BigDecimal pret) {
}
