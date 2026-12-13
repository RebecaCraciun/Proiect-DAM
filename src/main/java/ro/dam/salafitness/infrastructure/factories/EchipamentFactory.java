package ro.dam.salafitness.infrastructure.factories;

import ro.dam.salafitness.domain.model.entity.Echipament;

import java.time.LocalDate;

/**
 * Fabrica agregatului Echipament (UC24).
 */
public interface EchipamentFactory {

    Echipament creeazaEchipament(String denumire, LocalDate dataAchizitie, String stareUzura, String locatieInSala);
}
