package ro.dam.salafitness.application.dtos;

import com.fasterxml.jackson.annotation.JsonRootName;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** Agregatul Echipament, cu interventiile de mentenanta si costul lor total. */
@JsonRootName("echipament")
public record EchipamentDTO(Integer idEchipament, String denumire, LocalDate dataAchizitie, String stareUzura,
                            String locatieInSala, BigDecimal costTotalMentenanta, List<MentenantaDTO> interventii) {
}
