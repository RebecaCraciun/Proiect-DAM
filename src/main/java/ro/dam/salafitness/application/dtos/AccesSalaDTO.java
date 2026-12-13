package ro.dam.salafitness.application.dtos;

import com.fasterxml.jackson.annotation.JsonRootName;
import ro.dam.salafitness.domain.model.enums.StatusAcces;

import java.time.LocalDateTime;

@JsonRootName("acces")
public record AccesSalaDTO(Long idAcces, Integer idUtilizator, LocalDateTime dataOraIntrare,
                           LocalDateTime dataOraIesire, StatusAcces statusAcces) {
}
