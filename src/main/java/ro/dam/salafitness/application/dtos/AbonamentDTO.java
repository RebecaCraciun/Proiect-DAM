package ro.dam.salafitness.application.dtos;

import com.fasterxml.jackson.annotation.JsonRootName;
import ro.dam.salafitness.domain.model.enums.StatusAbonament;

import java.time.LocalDate;

@JsonRootName("abonament")
public record AbonamentDTO(Long idAbonamentClient, Integer idTipAbonament, LocalDate dataInceput,
                           LocalDate dataSfarsit, StatusAbonament status) {
}
