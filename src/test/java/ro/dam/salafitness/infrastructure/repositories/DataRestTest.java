package ro.dam.salafitness.infrastructure.repositories;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import ro.dam.salafitness.support.AbstractRestTest;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Spring Data REST: nomenclatoarele expuse sub /data, doar pentru citire.
 */
class DataRestTest extends AbstractRestTest {

    @Test
    void doarNomenclatoareleSuntExpuse() {
        JsonNode legaturi = corp(HttpStatus.OK, get(MANAGER, "/data")).get("_links");

        assertTrue(legaturi.has("produse"));
        assertTrue(legaturi.has("tipuri-abonament"));
        assertTrue(legaturi.has("tipuri-angajat"));
        assertEquals(4, legaturi.size(), "cele trei nomenclatoare si profile: " + legaturi);
        corp(HttpStatus.NOT_FOUND, get(MANAGER, "/data/clients"));
        corp(HttpStatus.NOT_FOUND, get(MANAGER, "/data/utilizators"));
    }

    @Test
    void entitatea_esteSerializataCuIdSiValoriSimple() {
        int idProdus = produsNou("9.90", 10);

        JsonNode produs = corp(HttpStatus.OK, get(MANAGER, "/data/produse/" + idProdus));

        assertEquals(idProdus, produs.get("idProdus").asInt());
        assertEquals(9.9, produs.get("pret").asDouble(), "Bani este @JsonValue: " + produs);
        assertFalse(corp(HttpStatus.OK, get(MANAGER, "/data/produse?size=1&sort=denumire"))
                .get("_embedded").get("produse").isEmpty());
    }

    @Test
    void scrierileSuntDezactivate() {
        int idProdus = produsNou("9.90", 10);
        Map<String, Object> corp = Map.of("denumire", "ocolit", "pret", 1, "stocCurent", 1);

        corp(HttpStatus.METHOD_NOT_ALLOWED, post(MANAGER, "/data/produse", corp));
        corp(HttpStatus.METHOD_NOT_ALLOWED, put(MANAGER, "/data/produse/" + idProdus, corp));
        corp(HttpStatus.METHOD_NOT_ALLOWED, delete(MANAGER, "/data/produse/" + idProdus));
        corp(HttpStatus.METHOD_NOT_ALLOWED, cerere(HttpMethod.POST, MANAGER, "/data/tipuri-angajat", corp));
    }
}
