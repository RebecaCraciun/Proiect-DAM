package ro.dam.salafitness.application.dtos;

import com.fasterxml.jackson.annotation.JsonRootName;

import java.math.BigDecimal;

@JsonRootName("tipAbonament")
public record TipAbonamentDTO(Integer idTipAbonament, String denumire, Integer durataZile, BigDecimal pret) {
}
