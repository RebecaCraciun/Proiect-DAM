package ro.dam.salafitness.application.dtos;

import com.fasterxml.jackson.annotation.JsonRootName;

/** Randul din lista de clienti: fara date de contact (RB07). */
@JsonRootName("client")
public record ClientSumarDTO(Integer idClient, String nume, String prenume, String email, String tipAbonament) {
}
