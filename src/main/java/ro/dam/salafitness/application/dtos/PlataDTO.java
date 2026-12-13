package ro.dam.salafitness.application.dtos;

import com.fasterxml.jackson.annotation.JsonRootName;
import ro.dam.salafitness.domain.model.enums.MetodaPlata;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@JsonRootName("plata")
public record PlataDTO(Long idPlata, Integer idClient, Integer idAngajat, BigDecimal suma, MetodaPlata metodaPlata,
                       LocalDateTime dataPlata) {
}
