package ro.dam.salafitness.application.dtos;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonRootName;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Agregatul Client: radacina si componentele ei (@OneToMany) ca DTO-uri fara referinta inapoi, deci fara cicluri.
 * Telefonul si contactul de urgenta sunt mascate pentru cine nu este autorizat (RB07).
 */
@JsonRootName("client")
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ClientDTO(Integer idClient, String nume, String prenume, String email, String telefon,
                        String contactUrgenta, boolean dateMascate, String preferinteFitness, String tipAbonament,
                        LocalDateTime dataInregistrare, List<AbonamentDTO> abonamente,
                        List<FeedbackDTO> feedbackuri) {
}
