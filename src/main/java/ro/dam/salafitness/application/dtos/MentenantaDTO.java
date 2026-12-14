package ro.dam.salafitness.application.dtos;

import com.fasterxml.jackson.annotation.JsonRootName;

import java.math.BigDecimal;
import java.time.LocalDate;

@JsonRootName("interventie")
public record MentenantaDTO(Long idMentenanta, LocalDate dataVerificare, String descriereProblema, BigDecimal cost,
                            Integer idAngajatResponsabil) {
}
