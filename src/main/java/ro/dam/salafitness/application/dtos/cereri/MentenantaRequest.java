package ro.dam.salafitness.application.dtos.cereri;

import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record MentenantaRequest(
        @Size(max = 2000) String descriereProblema,
        @PositiveOrZero BigDecimal cost,
        @Size(max = 50) String stareNoua) {
}
