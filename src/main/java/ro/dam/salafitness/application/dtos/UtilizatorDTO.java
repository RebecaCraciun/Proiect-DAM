package ro.dam.salafitness.application.dtos;

import com.fasterxml.jackson.annotation.JsonRootName;

/** Rezultatul UC02: cine este utilizatorul si ce rol are (Client sau rolul de angajat). */
@JsonRootName("utilizator")
public record UtilizatorDTO(Integer idUtilizator, String numeComplet, String email, String rol) {
}
