package ro.dam.salafitness.application.dtos;

import com.fasterxml.jackson.annotation.JsonRootName;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/** Agregatul Vanzare, cu liniile lui. */
@JsonRootName("vanzare")
public record VanzareDTO(Long idVanzare, Integer idClient, Integer idAngajat, LocalDateTime dataVanzare,
                         BigDecimal totalPlata, List<LinieVanzareDTO> linii) {
}
