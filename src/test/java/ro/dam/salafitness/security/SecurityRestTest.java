package ro.dam.salafitness.security;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import ro.dam.salafitness.support.AbstractRestTest;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Autentificarea HTTP Basic cu conturile din tabela utilizator si adresa publica UC02.
 */
class SecurityRestTest extends AbstractRestTest {

    private static final String AUTENTIFICARE = "/rest/service/autentificare";

    @Test
    void faraCredentiale_este401() {
        for (String cale : new String[]{"/rest/data/produse", "/rest/service/rapoarte/feedback", "/data/produse"}) {
            ResponseEntity<JsonNode> raspuns = get(null, cale);
            assertEquals(HttpStatus.UNAUTHORIZED, raspuns.getStatusCode(), cale);
            assertTrue(raspuns.getHeaders().getFirst(HttpHeaders.WWW_AUTHENTICATE).startsWith("Basic"));
        }
    }

    @Test
    void parolaGresita_este401() {
        assertEquals(HttpStatus.UNAUTHORIZED, rest.withBasicAuth(MANAGER, "gresita")
                .getForEntity("/rest/data/produse", JsonNode.class).getStatusCode());
        assertEquals(HttpStatus.UNAUTHORIZED, rest.withBasicAuth("nimeni@rest.ro", PAROLA)
                .getForEntity("/rest/data/produse", JsonNode.class).getStatusCode());
    }

    @Test
    void credentialeCorecte_este200_siNuCreeazaSesiune() {
        ResponseEntity<JsonNode> raspuns = get(MANAGER, "/rest/data/produse");

        corp(HttpStatus.OK, raspuns);
        assertFalse(raspuns.getHeaders().containsKey(HttpHeaders.SET_COOKIE));
    }

    @Test
    void autentificare_UC02_intoarceRolul_faraParola() {
        JsonNode receptioner = corp(HttpStatus.OK, post(null, AUTENTIFICARE,
                Map.of("email", RECEPTIE, "parola", PAROLA)));
        JsonNode client = corp(HttpStatus.OK, post(null, AUTENTIFICARE,
                Map.of("email", clientNou(), "parola", PAROLA)));

        assertEquals("Recepționer", receptioner.get("rol").asText());
        assertEquals("Client", client.get("rol").asText());
        assertFalse(receptioner.has("parola"));
    }

    @Test
    void autentificareEsuata_UC02_este401() {
        ResponseEntity<JsonNode> raspuns = post(null, AUTENTIFICARE, Map.of("email", MANAGER, "parola", "gresita"));

        assertEquals("UC02", corp(HttpStatus.UNAUTHORIZED, raspuns).get("codRegula").asText());
    }
}
