package ro.dam.salafitness.application.dtos;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

/** Rezultatul UC05; abonamentCurent si zileRamase lipsesc daca nu exista un abonament valabil azi. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record SituatieClientDTO(Integer idClient, String numeComplet, String tipAbonament,
                                AbonamentDTO abonamentCurent, Long zileRamase, List<PlataDTO> plati) {
}
