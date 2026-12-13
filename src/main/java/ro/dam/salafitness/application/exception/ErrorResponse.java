package ro.dam.salafitness.application.exception;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.Map;

/**
 * Corpul tuturor raspunsurilor de eroare. codRegula apare doar la incalcarea unei reguli de business (ex. "RA05"),
 * iar campuri doar la date de intrare invalide.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ErrorResponse(int status, String eroare, String codRegula, String mesaj, Map<String, String> campuri) {
}
