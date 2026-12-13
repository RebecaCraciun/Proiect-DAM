package ro.dam.salafitness.application.dtos;

import com.fasterxml.jackson.annotation.JsonRootName;

import java.math.BigDecimal;

@JsonRootName("linie")
public record LinieVanzareDTO(Long idLinieVanzare, Integer idProdus, Integer cantitate, BigDecimal pretUnitar,
                              BigDecimal totalLinie) {
}
