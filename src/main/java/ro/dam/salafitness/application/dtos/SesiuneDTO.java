package ro.dam.salafitness.application.dtos;

import com.fasterxml.jackson.annotation.JsonRootName;

import java.time.LocalDateTime;

/** O sesiune programata; locurile disponibile sunt calculate (RC09). */
@JsonRootName("sesiune")
public record SesiuneDTO(Long idProgram, Integer idClasa, LocalDateTime inceput, LocalDateTime sfarsit,
                         String salaStudio, int locuriOcupate, int locuriDisponibile) {
}
