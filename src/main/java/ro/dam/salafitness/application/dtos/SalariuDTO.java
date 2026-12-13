package ro.dam.salafitness.application.dtos;

import com.fasterxml.jackson.annotation.JsonRootName;
import ro.dam.salafitness.domain.model.enums.StatusPlataSalariu;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;

@JsonRootName("salariu")
public record SalariuDTO(Long idPlata, Integer idAngajat, BigDecimal sumaPlatita, YearMonth luna,
                         StatusPlataSalariu statusPlata, LocalDate dataPlatii) {
}
