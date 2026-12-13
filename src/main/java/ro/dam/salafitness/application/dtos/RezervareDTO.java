package ro.dam.salafitness.application.dtos;

import com.fasterxml.jackson.annotation.JsonRootName;
import ro.dam.salafitness.domain.model.enums.StatusRezervare;

import java.time.LocalDateTime;

@JsonRootName("rezervare")
public record RezervareDTO(Long idRezervare, Long idProgram, Integer idClient, StatusRezervare status,
                           LocalDateTime dataRezervare) {
}
