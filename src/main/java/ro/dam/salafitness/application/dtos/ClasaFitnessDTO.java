package ro.dam.salafitness.application.dtos;

import com.fasterxml.jackson.annotation.JsonRootName;

import java.util.List;

/** Agregatul Clasa Fitness, cu sesiunile programate. */
@JsonRootName("clasa")
public record ClasaFitnessDTO(Integer idClasa, String denumire, Integer idAntrenor, Integer capacitateMaxima,
                              String descriere, List<SesiuneDTO> sesiuni) {
}
