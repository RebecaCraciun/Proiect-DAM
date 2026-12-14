package ro.dam.salafitness.application.rest.data;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import ro.dam.salafitness.support.AbstractRestTest;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Resursele Produs, Tip abonament, Echipament, Clasa Fitness, Angajat si Vanzare.
 */
class NomenclatoareRestControllerTest extends AbstractRestTest {

    private static final String PRODUSE = "/rest/data/produse/";
    private static final String TIPURI = "/rest/data/tipuri-abonament/";
    private static final String ECHIPAMENTE = "/rest/data/echipamente";
    private static final String CLASE = "/rest/data/clase";
    private static final String ANGAJATI = "/rest/data/angajati";

    @Test
    void produs_crud() {
        int idProdus = produsNou("9.90", 10);

        JsonNode modificat = corp(HttpStatus.OK, put(MANAGER, PRODUSE + idProdus,
                Map.of("denumire", "Baton nou", "categorie", "Snacks", "pret", "12.50")));
        assertEquals("Baton nou", modificat.get("denumire").asText());
        assertEquals(12.5, modificat.get("pret").asDouble());
        assertEquals(10, modificat.get("stocCurent").asInt(), "PUT nu modifica stocul");

        corp(HttpStatus.NO_CONTENT, delete(MANAGER, PRODUSE + idProdus));
        corp(HttpStatus.NOT_FOUND, get(MANAGER, PRODUSE + idProdus));
        corp(HttpStatus.NOT_FOUND, put(MANAGER, PRODUSE + idProdus, Map.of("denumire", "X", "pret", "1")));
        corp(HttpStatus.NOT_FOUND, delete(MANAGER, PRODUSE + idProdus));
    }

    @Test
    void produsVandut_nuSePoateSterge_RB01() {
        int idProdus = produsNou("9.90", 10);
        JsonNode vanzare = corp(HttpStatus.CREATED, post(RECEPTIE, "/rest/service/vanzari",
                Map.of("idClient", id(clientNou()), "linii", List.of(Map.of("idProdus", idProdus, "cantitate", 1)))));

        assertRegula("RB01", delete(MANAGER, PRODUSE + idProdus));
        assertEquals(1, corp(HttpStatus.OK, get(MANAGER, "/rest/data/vanzari/" + vanzare.get("idVanzare").asLong()))
                .get("linii").size());
    }

    @Test
    void produs_dateInvalideSiRolNepotrivit() {
        corp(HttpStatus.BAD_REQUEST, post(MANAGER, "/rest/data/produse", Map.of("denumire", "X", "pret", "-1")));
        corp(HttpStatus.BAD_REQUEST, get(MANAGER, PRODUSE + "abc"));
        corp(HttpStatus.FORBIDDEN, post(clientNou(), "/rest/data/produse", Map.of("denumire", "X", "pret", "1")));
        corp(HttpStatus.FORBIDDEN, delete(RECEPTIE, PRODUSE + produsNou("1.00", 1)));
    }

    @Test
    void tipAbonament_crud() {
        int idTip = tipAbonamentNou(30, "150.00");

        JsonNode modificat = corp(HttpStatus.OK, put(MANAGER, TIPURI + idTip, Map.of("durataZile", 60, "pret", "280")));
        assertEquals(60, modificat.get("durataZile").asInt());
        assertEquals(280.0, corp(HttpStatus.OK, get(clientNou(), TIPURI + idTip)).get("pret").asDouble());

        corp(HttpStatus.NO_CONTENT, delete(MANAGER, TIPURI + idTip));
        corp(HttpStatus.NOT_FOUND, get(MANAGER, TIPURI + idTip));
    }

    @Test
    void tipAbonament_denumireaEsteUnica_RV07() {
        Map<String, Object> tip = Map.of("denumire", unic("Anual"), "durataZile", 365, "pret", "1400");
        corp(HttpStatus.CREATED, post(MANAGER, "/rest/data/tipuri-abonament", tip));

        assertRegula("RV07", post(MANAGER, "/rest/data/tipuri-abonament", tip));
    }

    @Test
    void echipament_crudSiIstoric_RB01() {
        int idEchipament = corp(HttpStatus.CREATED, post(TEHNIC, ECHIPAMENTE, Map.of("denumire", "Banda",
                "stareUzura", "Nou", "locatieInSala", "Cardio"))).get("idEchipament").asInt();
        String url = ECHIPAMENTE + "/" + idEchipament;

        assertEquals("Etaj 1", corp(HttpStatus.OK, put(TEHNIC, url, Map.of("stareUzura", "Bun",
                "locatieInSala", "Etaj 1"))).get("locatieInSala").asText());

        corp(HttpStatus.CREATED, post(TEHNIC, "/rest/service/echipamente/" + idEchipament + "/mentenanta",
                Map.of("descriereProblema", "curea", "cost", "120.50")));
        JsonNode echipament = corp(HttpStatus.OK, get(MANAGER, url));
        assertEquals(120.5, echipament.get("costTotalMentenanta").asDouble());
        assertEquals(1, echipament.get("interventii").size());

        corp(HttpStatus.FORBIDDEN, delete(TEHNIC, url));
        assertRegula("RB01", delete(MANAGER, url));
    }

    @Test
    void echipamentFaraInterventii_seSterge() {
        int idEchipament = corp(HttpStatus.CREATED, post(MANAGER, ECHIPAMENTE, Map.of("denumire", "Banca")))
                .get("idEchipament").asInt();

        corp(HttpStatus.NO_CONTENT, delete(MANAGER, ECHIPAMENTE + "/" + idEchipament));
        corp(HttpStatus.NOT_FOUND, get(MANAGER, ECHIPAMENTE + "/" + idEchipament));
    }

    @Test
    void clasa_crud() {
        int idClasa = corp(HttpStatus.CREATED, post(MANAGER, CLASE, Map.of("denumire", "Yoga",
                "idAntrenor", id(ANTRENOR), "capacitateMaxima", 10))).get("idClasa").asInt();
        String url = CLASE + "/" + idClasa;

        assertEquals(20, corp(HttpStatus.OK, put(MANAGER, url, Map.of("idAntrenor", id(ANTRENOR),
                "capacitateMaxima", 20))).get("capacitateMaxima").asInt());
        assertEquals("Yoga", corp(HttpStatus.OK, get(clientNou(), url)).get("denumire").asText());

        corp(HttpStatus.NO_CONTENT, delete(MANAGER, url));
        corp(HttpStatus.NOT_FOUND, get(MANAGER, url));
    }

    @Test
    void clasa_antrenorulTrebuieSaAibaRolulAntrenor_RA09() {
        assertRegula("RA09", post(MANAGER, CLASE, Map.of("denumire", "Box", "idAntrenor", id(TEHNIC),
                "capacitateMaxima", 10)));
    }

    @Test
    void angajat_crud_doarPentruManager() {
        String email = unic("angajat") + "@rest.ro";
        int idTip = corp(HttpStatus.OK, get(MANAGER, ANGAJATI + "/" + id(ANTRENOR))).get("idTipAngajat").asInt();
        JsonNode angajat = corp(HttpStatus.CREATED, post(MANAGER, ANGAJATI, Map.of("nume", "Radu", "prenume", "Ion",
                "email", email, "parola", PAROLA, "idTipAngajat", idTip, "functie", "Antrenor", "salariu", "5000")));
        String url = ANGAJATI + "/" + angajat.get("idAngajat").asInt();

        JsonNode modificat = corp(HttpStatus.OK, put(MANAGER, url, Map.of("nume", "Radu", "prenume", "Ion",
                "idTipAngajat", idTip, "functie", "Antrenor sef")));
        assertEquals("Antrenor sef", modificat.get("functie").asText());
        assertEquals(5000.0, modificat.get("salariu").asDouble());

        corp(HttpStatus.FORBIDDEN, get(RECEPTIE, ANGAJATI));
        corp(HttpStatus.NO_CONTENT, delete(MANAGER, url));
        corp(HttpStatus.NOT_FOUND, get(MANAGER, url));
    }

    @Test
    void colectiile_raspund() {
        for (String cale : List.of("/rest/data/produse", "/rest/data/tipuri-abonament", ECHIPAMENTE, CLASE, ANGAJATI,
                "/rest/data/vanzari", "/rest/data/clienti")) {
            assertTrue(corp(HttpStatus.OK, get(MANAGER, cale)).isArray(), cale);
        }
    }
}
