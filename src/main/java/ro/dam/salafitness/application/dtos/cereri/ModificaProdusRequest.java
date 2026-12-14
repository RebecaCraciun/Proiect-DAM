package ro.dam.salafitness.application.dtos.cereri;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/** Stocul nu se modifica aici, ci prin receptie (POST /rest/service/produse/{id}/stoc) sau vanzare. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ModificaProdusRequest(
        @NotBlank @Size(max = 100) String denumire,
        @Size(max = 50) String categorie,
        @NotNull @PositiveOrZero BigDecimal pret) {
}
