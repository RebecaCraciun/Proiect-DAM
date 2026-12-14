package ro.dam.salafitness.application.dtos.cereri;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** UC01: datele unui client nou. Parola se accepta doar la intrare (RV03). */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ClientRequest(
        @NotBlank @Size(max = 100) String nume,
        @NotBlank @Size(max = 100) String prenume,
        @NotBlank @Email @Size(max = 150) String email,
        @NotBlank @JsonProperty(access = JsonProperty.Access.WRITE_ONLY) String parola,
        String telefon,
        @Size(max = 2000) String preferinteFitness,
        @Size(max = 150) String contactUrgenta) {
}
