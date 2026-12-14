package ro.dam.salafitness.application.dtos;

import com.fasterxml.jackson.annotation.JsonRootName;

import java.math.BigDecimal;

@JsonRootName("produs")
public record ProdusDTO(Integer idProdus, String denumire, String categorie, BigDecimal pret, Integer stocCurent) {
}
