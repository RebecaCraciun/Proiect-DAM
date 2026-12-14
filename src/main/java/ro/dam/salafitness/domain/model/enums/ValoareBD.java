package ro.dam.salafitness.domain.model.enums;

import com.fasterxml.jackson.annotation.JsonValue;

/**
 * Enumerare persistata ca VARCHAR cu valoarea exacta din constrangerea CHECK a bazei de date
 * (de exemplu 'În așteptare'), nu cu numele constantei Java. Aceeasi valoare apare si in JSON.
 */
public interface ValoareBD {

    @JsonValue
    String getValoare();
}
