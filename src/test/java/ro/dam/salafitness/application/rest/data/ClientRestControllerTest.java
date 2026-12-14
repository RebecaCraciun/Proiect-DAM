package ro.dam.salafitness.application.rest.data;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import ro.dam.salafitness.infrastructure.repositories.AuditLogRepository;
import ro.dam.salafitness.support.AbstractRestTest;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Resursa Client: CRUD, erori si protectia datelor (RB07).
 */
class ClientRestControllerTest extends AbstractRestTest {

    private static final String URL = "/rest/data/clienti";

    @Autowired
    private AuditLogRepository auditLogRepository;

    @Test
    void post_creeazaClientul_siIntoarceAdresaLui() {
        String email = unic("nou") + "@rest.ro";

        ResponseEntity<JsonNode> raspuns = post(RECEPTIE, URL, Map.of("nume", "Ionescu", "prenume", "Dan",
                "email", email, "parola", PAROLA));

        JsonNode client = corp(HttpStatus.CREATED, raspuns);
        assertEquals(email, client.get("email").asText());
        assertEquals("Ionescu", client.get("nume").asText());
        assertTrue(raspuns.getHeaders().getLocation().getPath()
                .endsWith("/sala-fitness/rest/data/clienti/" + client.get("idClient").asInt()));
        assertFalse(client.has("parola"), "RV03: parola nu se intoarce");
    }

    @Test
    void get_intoarceAgregatulCuAbonamente() {
        String email = clientNou();
        cumparaAbonament(email);

        JsonNode client = corp(HttpStatus.OK, get(RECEPTIE, URL + "/" + id(email)));

        assertEquals(1, client.get("abonamente").size());
        assertEquals("Activ", client.get("abonamente").get(0).get("status").asText());
        assertEquals("2026-10-28", client.get("abonamente").get(0).get("dataInceput").asText());
    }

    @Test
    void get_colectie_filtreazaDupaNume_faraDateDeContact() {
        String nume = unic("Cautat");
        corp(HttpStatus.CREATED, post(RECEPTIE, URL, Map.of("nume", nume, "prenume", "X",
                "email", nume + "@rest.ro", "parola", PAROLA, "telefon", "0722123456")));

        JsonNode clienti = corp(HttpStatus.OK, get(RECEPTIE, URL + "?cauta=" + nume.toLowerCase()));

        assertEquals(1, clienti.size());
        assertEquals(nume, clienti.get(0).get("nume").asText());
        assertFalse(clienti.get(0).has("telefon"));
    }

    @Test
    void put_modificaProfilul() {
        String email = clientNou();

        JsonNode client = corp(HttpStatus.OK, put(email, URL + "/" + id(email), Map.of("nume", "Nou", "prenume", "Ana",
                "telefon", "0744 111 222", "preferinteFitness", "pilates")));

        assertEquals("Nou", client.get("nume").asText());
        assertEquals("0744111222", client.get("telefon").asText());
        assertEquals("pilates", corp(HttpStatus.OK, get(RECEPTIE, URL + "/" + id(email)))
                .get("preferinteFitness").asText());
    }

    @Test
    void put_cuTelefonInvalid_nuSalveazaNimic() {
        String email = clientNou();

        JsonNode eroare = corp(HttpStatus.BAD_REQUEST, put(email, URL + "/" + id(email),
                Map.of("nume", "Schimbat", "prenume", "Ana", "telefon", "123")));

        assertTrue(eroare.get("campuri").has("telefon.numar"), eroare.toString());
        assertEquals("Popescu", corp(HttpStatus.OK, get(RECEPTIE, URL + "/" + id(email))).get("nume").asText());
    }

    @Test
    void delete_clientFaraIstoric_esteSters() {
        int idClient = id(clientNou());

        corp(HttpStatus.NO_CONTENT, delete(MANAGER, URL + "/" + idClient));

        corp(HttpStatus.NOT_FOUND, get(MANAGER, URL + "/" + idClient));
    }

    @Test
    void delete_clientCuAbonament_esteRefuzat_RB01() {
        String email = clientNou();
        cumparaAbonament(email);

        assertRegula("RB01", delete(MANAGER, URL + "/" + id(email)));

        corp(HttpStatus.OK, get(MANAGER, URL + "/" + id(email)));
    }

    @Test
    void emailFolosit_esteConflict_RV01() {
        String email = clientNou();

        assertRegula("RV01", post(RECEPTIE, URL, Map.of("nume", "A", "prenume", "B", "email", email,
                "parola", PAROLA)));
    }

    @Test
    void dateInvalide_intorcCampurileGresite() {
        JsonNode eroare = corp(HttpStatus.BAD_REQUEST, post(RECEPTIE, URL, Map.of("nume", "", "prenume", "B",
                "email", "nu-e-email", "parola", PAROLA)));

        assertTrue(eroare.get("campuri").has("nume"));
        assertTrue(eroare.get("campuri").has("email"));
    }

    @Test
    void clientInexistent_este404() {
        corp(HttpStatus.NOT_FOUND, get(MANAGER, URL + "/999999"));
    }

    @Test
    void antrenorul_vedeDateleDeContactMascate_RB07() {
        int idClient = id(clientNou());

        JsonNode pentruAntrenor = corp(HttpStatus.OK, get(ANTRENOR, URL + "/" + idClient));
        JsonNode pentruReceptie = corp(HttpStatus.OK, get(RECEPTIE, URL + "/" + idClient));

        assertTrue(pentruAntrenor.get("dateMascate").asBoolean());
        assertEquals("07******56", pentruAntrenor.get("telefon").asText());
        assertEquals("****", pentruAntrenor.get("contactUrgenta").asText());
        assertEquals("0722123456", pentruReceptie.get("telefon").asText());
        assertTrue(auditLogRepository.findByEntitateAndIdEntitateOrderByDataOraAsc("Client", String.valueOf(idClient))
                .stream().anyMatch(a -> "ACCES_DATE_PERSONALE".equals(a.getActiune())));
    }

    @Test
    void clientul_vedeSiModificaDoarProfilulPropriu() {
        String ana = clientNou();
        String dan = clientNou();

        corp(HttpStatus.OK, get(ana, URL + "/" + id(ana)));
        corp(HttpStatus.FORBIDDEN, get(ana, URL + "/" + id(dan)));
        corp(HttpStatus.FORBIDDEN, put(ana, URL + "/" + id(dan), Map.of("nume", "X", "prenume", "Y")));
        corp(HttpStatus.FORBIDDEN, get(ana, URL));
    }
}
