package ro.dam.salafitness.application.dtos;

import com.fasterxml.jackson.annotation.JsonRootName;
import ro.dam.salafitness.domain.model.enums.StatusSedinta;

import java.time.LocalDateTime;

@JsonRootName("sedintaPT")
public record SedintaPTDTO(Long idSedinta, Integer idAntrenor, Integer idClient, LocalDateTime dataOra,
                           StatusSedinta status, String noteAntrenor) {
}
