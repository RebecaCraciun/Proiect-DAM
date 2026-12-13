package ro.dam.salafitness.domain.model.entity;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.Test;
import ro.dam.salafitness.domain.model.enums.MetodaPlata;
import ro.dam.salafitness.domain.model.enums.StatusPlataSalariu;
import ro.dam.salafitness.domain.model.vo.Bani;
import ro.dam.salafitness.domain.model.vo.ContactUrgenta;
import ro.dam.salafitness.domain.model.vo.Email;
import ro.dam.salafitness.domain.model.vo.IntervalOrar;
import ro.dam.salafitness.domain.model.vo.Telefon;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

/**
 * Adnotarile Jackson de pe entitati: agregatele se serializeaza fara cicluri si fara date confidentiale.
 */
class EntitatiJsonTest {

    private static final LocalDateTime ACUM = LocalDateTime.of(2026, 10, 28, 10, 0);

    private final ObjectMapper mapper = JsonMapper.builder().addModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS).build();

    @Test
    void client_faraCiclu_faraParolaSiDateDeContact() {
        Client client = new Client("Popescu", "Ana", Email.of("ana@x.ro"), "hash-secret", Telefon.of("0722123456"),
                ACUM, "yoga", ContactUrgenta.of("Ion 0733000111"));
        client.cumparaAbonament(new TipAbonament("Lunar", 30, Bani.of("150")), ACUM.toLocalDate());
        client.adaugaFeedback(5, "ok", ACUM);

        JsonNode json = mapper.valueToTree(client);

        assertEquals("ana@x.ro", json.get("email").asText());
        assertEquals("Activ", json.get("abonamente").get(0).get("status").asText());
        assertFalse(json.get("abonamente").get(0).has("client"), "@JsonBackReference");
        assertEquals(5, json.get("feedbackuri").get(0).get("rating").asInt());
        for (String confidential : new String[]{"hash-secret", "0722123456", "0733000111"}) {
            assertFalse(json.toString().contains(confidential), confidential);
        }
    }

    @Test
    void angajat_cuPontajeSiSalarii_faraCiclu() {
        Angajat angajat = new Angajat("Pop", "Dan", Email.of("dan@x.ro"), "hash-secret", null, ACUM, 1, "Antrenor",
                Bani.of("5000"), LocalDate.of(2025, 1, 1), null);
        angajat.checkIn(ACUM);
        angajat.genereazaSalariu(YearMonth.of(2026, 10));

        JsonNode json = mapper.valueToTree(angajat);

        assertFalse(json.get("pontaje").get(0).has("angajat"));
        assertEquals("În așteptare", json.get("salarii").get(0).get("statusPlata").asText());
        assertEquals(5000.0, json.get("salariu").asDouble());
    }

    @Test
    void clasa_vanzare_echipament_faraCiclu() {
        ClasaFitness clasa = new ClasaFitness("Yoga", 1, 10, null);
        clasa.programeazaSesiune(IntervalOrar.intre(ACUM, ACUM.plusHours(1)), "Studio 1");
        Vanzare vanzare = new Vanzare(1, 2, ACUM);
        vanzare.adaugaLinie(new Produs("Baton", "Snacks", Bani.of("9.90"), 10), 2);
        Echipament echipament = new Echipament("Banda", null, "Bun", "Cardio");
        echipament.inregistreazaMentenanta(ACUM.toLocalDate(), "curea", Bani.of("100"), 3, null);

        JsonNode sesiune = mapper.valueToTree(clasa).get("sesiuni").get(0);
        JsonNode jsonVanzare = mapper.valueToTree(vanzare);
        JsonNode interventie = mapper.valueToTree(echipament).get("interventii").get(0);

        assertFalse(sesiune.has("clasa"));
        assertFalse(sesiune.get("interval").has("intervalValid"), "validarile nu apar in JSON");
        assertFalse(jsonVanzare.get("linii").get(0).has("vanzare"));
        assertEquals(19.8, jsonVanzare.get("totalPlata").asDouble());
        assertFalse(interventie.has("echipament"));
    }

    @Test
    void valueObjecturile_seCitescDinValoareSimpla() throws Exception {
        assertEquals(Bani.of("9.90"), mapper.readValue("9.9", Bani.class));
        assertEquals(Email.of("ana@x.ro"), mapper.readValue("\"Ana@X.ro\"", Email.class));
    }

    @Test
    void enumerarile_folosescAceeasiValoareCaInBazaDeDate() throws Exception {
        assertEquals("\"Achitat\"", mapper.writeValueAsString(StatusPlataSalariu.ACHITAT));
        assertEquals(MetodaPlata.CARD, mapper.readValue("\"Card\"", MetodaPlata.class));
    }
}
