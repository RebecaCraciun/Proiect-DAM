package ro.dam.salafitness.application.dtos;

import com.fasterxml.jackson.annotation.JsonRootName;

import java.math.BigDecimal;
import java.time.LocalDate;

@JsonRootName("angajat")
public record AngajatDTO(Integer idAngajat, String nume, String prenume, String email, String telefon,
                         Integer idTipAngajat, String functie, BigDecimal salariu, LocalDate dataAngajarii,
                         String programLucru) {
}
