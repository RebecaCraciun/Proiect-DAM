package ro.dam.salafitness.application.dtos;

import com.fasterxml.jackson.annotation.JsonRootName;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@JsonRootName("pontaj")
public record PontajDTO(Long idPontaj, Integer idAngajat, LocalDateTime checkIn, LocalDateTime checkOut,
                        BigDecimal oreLucrate) {
}
