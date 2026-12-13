package ro.dam.salafitness.application.dtos;

/** Rezultatul UC03: abonamentul nou si plata lui. */
public record AchizitieAbonamentDTO(Integer idClient, AbonamentDTO abonament, PlataDTO plata) {
}
