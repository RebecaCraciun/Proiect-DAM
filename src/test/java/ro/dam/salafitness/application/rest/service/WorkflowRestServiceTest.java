package ro.dam.salafitness.application.rest.service;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import ro.dam.salafitness.support.AbstractRestTest;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Serviciile REST-RPC: workflow-urile de business apelate prin HTTP.
 */
class WorkflowRestServiceTest extends AbstractRestTest {

    private static final String SERVICII = "/rest/service";

    private JsonNode sesiuneNoua(int capacitate, LocalDateTime inceput) {
        int idClasa = corp(HttpStatus.CREATED, post(MANAGER, "/rest/data/clase", Map.of("denumire", unic("Clasa"),
                "idAntrenor", id(ANTRENOR), "capacitateMaxima", capacitate))).get("idClasa").asInt();
        return corp(HttpStatus.CREATED, post(MANAGER, SERVICII + "/clase/" + idClasa + "/sesiuni",
                Map.of("inceput", inceput.toString(), "sfarsit", inceput.plusHours(1).toString(),
                        "salaStudio", unic("Studio "))));
    }

    private String rezervare(JsonNode sesiune) {
        return SERVICII + "/sesiuni/" + sesiune.get("idProgram").asLong() + "/rezervare";
    }

    @Test
    void cumparareAbonament_creeazaAbonamentSiPlata_UC03() {
        String email = clientNou();

        JsonNode achizitie = cumparaAbonament(email);

        assertEquals("2026-11-26", achizitie.get("abonament").get("dataSfarsit").asText(), "RC04");
        assertEquals(150.0, achizitie.get("plata").get("suma").asDouble(), "RC06");
        assertEquals("Card", achizitie.get("plata").get("metodaPlata").asText());
        assertEquals(id(RECEPTIE), achizitie.get("plata").get("idAngajat").asInt(), "RB04: receptionerul autentificat");

        JsonNode situatie = corp(HttpStatus.OK, get(email, SERVICII + "/clienti/" + id(email) + "/situatie"));
        assertEquals(29, situatie.get("zileRamase").asInt());
        assertEquals(1, situatie.get("plati").size());
    }

    @Test
    void metodaDePlataNecunoscuta_este400() {
        corp(HttpStatus.BAD_REQUEST, post(RECEPTIE, SERVICII + "/clienti/" + id(clientNou()) + "/abonamente",
                Map.of("idTipAbonament", tipAbonamentNou(30, "1"), "metodaPlata", "Bitcoin")));
    }

    @Test
    void inregistrareCuAbonament_esteTotSauNimic() {
        String email = unic("pachet") + "@rest.ro";
        Map<String, Object> client = Map.of("nume", "A", "prenume", "B", "email", email, "parola", PAROLA);

        corp(HttpStatus.NOT_FOUND, post(RECEPTIE, SERVICII + "/clienti/inregistrare-cu-abonament",
                Map.of("client", client, "abonament", Map.of("idTipAbonament", 999999, "metodaPlata", "Card"))));
        assertFalse(utilizatorRepository.existsByEmailAdresa(email), "clientul nu ramane salvat fara abonament");

        corp(HttpStatus.CREATED, post(RECEPTIE, SERVICII + "/clienti/inregistrare-cu-abonament",
                Map.of("client", client, "abonament",
                        Map.of("idTipAbonament", tipAbonamentNou(30, "100"), "metodaPlata", "Numerar"))));
        assertTrue(utilizatorRepository.existsByEmailAdresa(email));
    }

    @Test
    void feedback_UC13() {
        String email = clientNou();

        assertEquals(5, corp(HttpStatus.CREATED, post(email, SERVICII + "/clienti/feedback",
                Map.of("rating", 5, "comentariu", "Super"))).get("rating").asInt());
        corp(HttpStatus.BAD_REQUEST, post(email, SERVICII + "/clienti/feedback", Map.of("rating", 6)));
        corp(HttpStatus.FORBIDDEN, post(RECEPTIE, SERVICII + "/clienti/feedback", Map.of("rating", 5)));
    }

    @Test
    void accesInSala_UC06() {
        String faraAbonament = clientNou();
        String cuAbonament = clientNou();
        cumparaAbonament(cuAbonament);

        assertEquals("Respins", corp(HttpStatus.CREATED, post(RECEPTIE, SERVICII + "/acces/intrare",
                Map.of("idUtilizator", id(faraAbonament)))).get("statusAcces").asText());
        JsonNode acces = corp(HttpStatus.CREATED, post(cuAbonament, SERVICII + "/acces/intrare",
                Map.of("idUtilizator", id(cuAbonament))));
        assertEquals("Permis", acces.get("statusAcces").asText());

        String iesire = SERVICII + "/acces/" + acces.get("idAcces").asLong() + "/iesire";
        corp(HttpStatus.FORBIDDEN, post(faraAbonament, iesire, null));
        assertFalse(corp(HttpStatus.OK, post(cuAbonament, iesire, null)).get("dataOraIesire").isNull());
        assertRegula("RV18", post(RECEPTIE, iesire, null));
        corp(HttpStatus.FORBIDDEN, post(faraAbonament, SERVICII + "/acces/intrare",
                Map.of("idUtilizator", id(cuAbonament))));
    }

    @Test
    void rezervareLoc_capacitateaSiAnularea_UC09_UC11() {
        String ana = clientNou();
        String dan = clientNou();
        cumparaAbonament(ana);
        cumparaAbonament(dan);
        JsonNode sesiune = sesiuneNoua(1, ACUM.plusDays(1));

        assertEquals("Confirmat", corp(HttpStatus.CREATED, post(ana, rezervare(sesiune), null)).get("status").asText());
        assertRegula("RA02", post(ana, rezervare(sesiune), null));
        assertRegula("RA01", post(dan, rezervare(sesiune), null));

        assertEquals("Anulat", corp(HttpStatus.OK, delete(ana, rezervare(sesiune))).get("status").asText());
        corp(HttpStatus.CREATED, post(dan, rezervare(sesiune), null));
    }

    @Test
    void rezervareFaraAbonament_esteRefuzata_RA03() {
        assertRegula("RA03", post(clientNou(), rezervare(sesiuneNoua(5, ACUM.plusDays(1))), null));
    }

    @Test
    void programulClaselor_arataLocurileLibere_UC08() {
        JsonNode sesiune = sesiuneNoua(7, ACUM.plusDays(3));

        JsonNode program = corp(HttpStatus.OK, get(clientNou(), SERVICII + "/sesiuni?de=2026-10-31T00:00:00"
                + "&pana=2026-11-01T00:00:00"));

        boolean gasita = false;
        for (JsonNode s : program) {
            if (s.get("idProgram").asLong() == sesiune.get("idProgram").asLong()) {
                gasita = true;
                assertEquals(7, s.get("locuriLibere").asInt());
            }
        }
        assertTrue(gasita);
        corp(HttpStatus.BAD_REQUEST, get(MANAGER, SERVICII + "/sesiuni"));
    }

    @Test
    void prezenta_seMarcheazaDupaInceputulSesiunii_UC15() {
        String ana = clientNou();
        cumparaAbonament(ana);
        JsonNode sesiune = sesiuneNoua(5, ACUM.plusHours(1));
        corp(HttpStatus.CREATED, post(ana, rezervare(sesiune), null));
        String baza = SERVICII + "/sesiuni/" + sesiune.get("idProgram").asLong();

        assertRegula("RA04", post(ANTRENOR, baza + "/prezenta/" + id(ana), null));
        ceas.avanseaza(Duration.ofMinutes(70));
        assertEquals("Participat", corp(HttpStatus.OK, post(ANTRENOR, baza + "/prezenta/" + id(ana), null))
                .get("status").asText());
        assertEquals(id(ana), corp(HttpStatus.OK, get(ANTRENOR, baza + "/rezervari")).get(0).get("idClient").asInt());
    }

    @Test
    void sedintaPT_programareSiFinalizare_UC12_UC16() {
        String ana = clientNou();
        String altClient = clientNou();
        LocalDateTime ora = ACUM.plusDays(40).plusHours(CONTOR_ORE++);
        Map<String, Object> cerere = Map.of("idClient", id(ana), "idAntrenor", id(ANTRENOR), "dataOra", ora.toString());

        corp(HttpStatus.FORBIDDEN, post(altClient, SERVICII + "/sedinte-pt", cerere));
        JsonNode sedinta = corp(HttpStatus.CREATED, post(ana, SERVICII + "/sedinte-pt", cerere));
        assertRegula("RA13", post(ana, SERVICII + "/sedinte-pt", cerere));
        assertEquals(1, corp(HttpStatus.OK, get(ana, SERVICII + "/sedinte-pt")).size());

        String url = SERVICII + "/sedinte-pt/" + sedinta.get("idSedinta").asLong();
        corp(HttpStatus.FORBIDDEN, post(altClient, url + "/anulare", null));
        ceas.seteaza(ora.plusHours(1));
        assertEquals("Finalizat", corp(HttpStatus.OK, post(ANTRENOR, url + "/finalizare",
                Map.of("status", "Finalizat", "note", "ok"))).get("status").asText());
        assertRegula("RV17", post(ana, url + "/anulare", null));
    }

    private static int CONTOR_ORE = 0;

    @Test
    void vanzare_calculeazaTotalulSiScadeStocul_UC14() {
        int baton = produsNou("9.90", 10);
        int apa = produsNou("4.50", 10);

        JsonNode vanzare = corp(HttpStatus.CREATED, post(RECEPTIE, SERVICII + "/vanzari", Map.of(
                "idClient", id(clientNou()), "linii", List.of(Map.of("idProdus", baton, "cantitate", 2),
                        Map.of("idProdus", apa, "cantitate", 1)))));

        assertEquals(24.3, vanzare.get("totalPlata").asDouble(), "RC02");
        assertEquals(2, vanzare.get("linii").size());
        assertEquals(8, stoc(baton), "RC08");
    }

    @Test
    void vanzareFaraStoc_nuSalveazaNicioLinie_RA14() {
        int baton = produsNou("9.90", 10);
        int rar = produsNou("50", 1);
        int idClient = id(clientNou());

        assertRegula("RA14", post(RECEPTIE, SERVICII + "/vanzari", Map.of("idClient", idClient, "linii",
                List.of(Map.of("idProdus", baton, "cantitate", 2), Map.of("idProdus", rar, "cantitate", 5)))));

        assertEquals(10, stoc(baton), "stocul primului produs nu s-a schimbat");
        assertEquals(0, corp(HttpStatus.OK, get(RECEPTIE, "/rest/data/vanzari?idClient=" + idClient)).size());
        corp(HttpStatus.BAD_REQUEST, post(RECEPTIE, SERVICII + "/vanzari",
                Map.of("idClient", idClient, "linii", List.of())));
    }

    @Test
    void receptieStoc_UC23() {
        int baton = produsNou("9.90", 10);

        assertEquals(15, corp(HttpStatus.OK, post(RECEPTIE, SERVICII + "/produse/" + baton + "/stoc",
                Map.of("cantitate", 5))).get("stocCurent").asInt());
        corp(HttpStatus.BAD_REQUEST, post(RECEPTIE, SERVICII + "/produse/" + baton + "/stoc", Map.of("cantitate", 0)));
    }

    @Test
    void pontaj_UC17_UC18() {
        String angajati = SERVICII + "/angajati";
        corp(HttpStatus.CREATED, post(TEHNIC, angajati + "/check-in", null));
        assertRegula("RA08", post(TEHNIC, angajati + "/check-in", null));

        ceas.avanseaza(Duration.ofMinutes(90));
        assertEquals(1.5, corp(HttpStatus.OK, post(TEHNIC, angajati + "/check-out", null))
                .get("oreLucrate").asDouble(), "RC03");

        String ore = angajati + "/" + id(TEHNIC) + "/ore-lucrate?luna=2026-10";
        assertEquals(1.5, corp(HttpStatus.OK, get(TEHNIC, ore)).get("oreLucrate").asDouble());
        corp(HttpStatus.FORBIDDEN, get(RECEPTIE, ore));
        corp(HttpStatus.FORBIDDEN, post(clientNou(), angajati + "/check-in", null));
    }

    @Test
    void salarii_UC20() {
        String angajati = SERVICII + "/angajati";
        JsonNode plati = corp(HttpStatus.CREATED, post(MANAGER, angajati + "/salarii?luna=2026-09", null));
        assertTrue(plati.size() >= 4);
        JsonNode plata = plati.get(0);
        assertEquals("În așteptare", plata.get("statusPlata").asText());
        assertEquals("2026-09", plata.get("luna").asText());

        String confirmare = angajati + "/" + plata.get("idAngajat").asInt() + "/salarii/"
                + plata.get("idPlata").asLong() + "/confirmare";
        corp(HttpStatus.FORBIDDEN, post(RECEPTIE, confirmare, null));
        assertEquals("Achitat", corp(HttpStatus.OK, post(MANAGER, confirmare, null)).get("statusPlata").asText());
        assertRegula("RB05", post(MANAGER, confirmare, null));
    }

    @Test
    void modificareSalariu_UC19() {
        JsonNode angajat = corp(HttpStatus.OK, put(MANAGER, SERVICII + "/angajati/" + id(ANTRENOR) + "/salariu",
                Map.of("salariu", "5500.00")));

        assertEquals(5500.0, angajat.get("salariu").asDouble());
        corp(HttpStatus.FORBIDDEN, put(ANTRENOR, SERVICII + "/angajati/" + id(ANTRENOR) + "/salariu",
                Map.of("salariu", "9000")));
    }

    @Test
    void rapoarte_doarPentruManager() {
        cumparaAbonament(clientNou());
        for (String raport : List.of("abonamente-active", "ocupare-clase", "venituri-lunare", "ore-lucrate",
                "cost-mentenanta", "feedback")) {
            assertTrue(corp(HttpStatus.OK, get(MANAGER, SERVICII + "/rapoarte/" + raport)).isArray(), raport);
            corp(HttpStatus.FORBIDDEN, get(RECEPTIE, SERVICII + "/rapoarte/" + raport));
        }
        assertFalse(corp(HttpStatus.OK, get(MANAGER, SERVICII + "/rapoarte/abonamente-active")).isEmpty());
    }

    private int stoc(int idProdus) {
        return corp(HttpStatus.OK, get(MANAGER, "/rest/data/produse/" + idProdus)).get("stocCurent").asInt();
    }
}
