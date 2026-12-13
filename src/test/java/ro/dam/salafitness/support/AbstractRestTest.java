package ro.dam.salafitness.support;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.test.context.ActiveProfiles;
import ro.dam.salafitness.domain.model.entity.TipAngajat;
import ro.dam.salafitness.domain.model.enums.RolAngajat;
import ro.dam.salafitness.infrastructure.factories.AngajatFactory;
import ro.dam.salafitness.infrastructure.factories.DateAngajatNou;
import ro.dam.salafitness.infrastructure.repositories.AngajatRepository;
import ro.dam.salafitness.infrastructure.repositories.TipAngajatRepository;
import ro.dam.salafitness.infrastructure.repositories.UtilizatorRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Baza testelor REST (Sprint 4): aplicatia porneste pe un port liber si este apelata prin HTTP cu RestTemplate.
 * Serverul lucreaza in alte tranzactii decat testul, deci datele raman in baza: fiecare test isi creeaza propriile
 * inregistrari, cu denumiri unice. Baza H2 este separata de cea a celorlalte teste.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties =
        "spring.datasource.url=jdbc:h2:mem:sala_fitness_rest;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DEFAULT_NULL_ORDERING=HIGH")
@ActiveProfiles("test")
@Import(TestConfig.class)
public abstract class AbstractRestTest {

    protected static final LocalDateTime ACUM = AbstractIntegrationTest.ACUM;
    protected static final LocalDate AZI = ACUM.toLocalDate();
    protected static final String PAROLA = "parola123";

    protected static final String MANAGER = "manager@rest.ro";
    protected static final String RECEPTIE = "receptie@rest.ro";
    protected static final String ANTRENOR = "antrenor@rest.ro";
    protected static final String TEHNIC = "tehnic@rest.ro";

    private static final AtomicInteger CONTOR = new AtomicInteger();

    @Autowired
    protected TestRestTemplate rest;
    @Autowired
    protected CeasControlat ceas;
    @Autowired
    protected UtilizatorRepository utilizatorRepository;
    @Autowired
    private AngajatRepository angajatRepository;
    @Autowired
    private TipAngajatRepository tipAngajatRepository;
    @Autowired
    private AngajatFactory angajatFactory;

    @BeforeEach
    void pregatesteConturi() {
        ceas.seteaza(ACUM);
        cont(RolAngajat.MANAGER, MANAGER);
        cont(RolAngajat.RECEPTIONER, RECEPTIE);
        cont(RolAngajat.ANTRENOR, ANTRENOR);
        cont(RolAngajat.TEHNIC, TEHNIC);
    }

    private void cont(RolAngajat rol, String email) {
        if (utilizatorRepository.existsByEmailAdresa(email)) {
            return;
        }
        TipAngajat tip = tipAngajatRepository.findByDenumireIgnoreCase(rol.getDenumire())
                .orElseGet(() -> tipAngajatRepository.save(new TipAngajat(rol.getDenumire(), null)));
        angajatRepository.save(angajatFactory.creeazaAngajat(new DateAngajatNou("Angajat", rol.name(), email, PAROLA,
                "0722000111", tip.getIdTipAngajat(), rol.getDenumire(), new BigDecimal("4000.00"),
                AZI.minusYears(1), "L-V 08-16")));
    }

    /** Text unic, pentru campurile cu UNIQUE si pentru a regasi inregistrarile testului. */
    protected static String unic(String prefix) {
        return prefix + CONTOR.incrementAndGet();
    }

    protected Integer id(String email) {
        return utilizatorRepository.findByEmailAdresa(email).orElseThrow().getIdUtilizator();
    }

    // ---- cereri HTTP, autentificate cu HTTP Basic

    protected ResponseEntity<JsonNode> cerere(HttpMethod metoda, String email, String cale, Object corp) {
        TestRestTemplate client = email == null ? rest : rest.withBasicAuth(email, PAROLA);
        // clientul HTTP implicit al JDK-ului vechi nu poate citi un raspuns 401 la POST
        client.getRestTemplate().setRequestFactory(new JdkClientHttpRequestFactory());
        return client.exchange(cale, metoda, new HttpEntity<>(corp), JsonNode.class);
    }

    protected ResponseEntity<JsonNode> get(String email, String cale) {
        return cerere(HttpMethod.GET, email, cale, null);
    }

    protected ResponseEntity<JsonNode> post(String email, String cale, Object corp) {
        return cerere(HttpMethod.POST, email, cale, corp);
    }

    protected ResponseEntity<JsonNode> put(String email, String cale, Object corp) {
        return cerere(HttpMethod.PUT, email, cale, corp);
    }

    protected ResponseEntity<JsonNode> delete(String email, String cale) {
        return cerere(HttpMethod.DELETE, email, cale, null);
    }

    /** Verifica statusul si intoarce corpul JSON; la esec, mesajul contine raspunsul serverului. */
    protected static JsonNode corp(HttpStatus asteptat, ResponseEntity<JsonNode> raspuns) {
        assertEquals(asteptat, raspuns.getStatusCode(), () -> "Raspuns: " + raspuns.getBody());
        return raspuns.getBody();
    }

    protected static void assertRegula(String codRegula, ResponseEntity<JsonNode> raspuns) {
        assertEquals(codRegula, corp(HttpStatus.CONFLICT, raspuns).path("codRegula").asText());
    }

    // ---- date de test create prin API

    protected String clientNou() {
        String email = unic("client") + "@rest.ro";
        corp(HttpStatus.CREATED, post(RECEPTIE, "/rest/data/clienti", Map.of("nume", "Popescu", "prenume", "Ana",
                "email", email, "parola", PAROLA, "telefon", "0722123456", "contactUrgenta", "Ion 0733000111")));
        return email;
    }

    protected int tipAbonamentNou(int durataZile, String pret) {
        return corp(HttpStatus.CREATED, post(MANAGER, "/rest/data/tipuri-abonament", Map.of("denumire", unic("Tip"),
                "durataZile", durataZile, "pret", pret))).get("idTipAbonament").asInt();
    }

    protected int produsNou(String pret, int stoc) {
        return corp(HttpStatus.CREATED, post(MANAGER, "/rest/data/produse", Map.of("denumire", unic("Produs"),
                "categorie", "Snacks", "pret", pret, "stocInitial", stoc))).get("idProdus").asInt();
    }

    protected JsonNode cumparaAbonament(String emailClient) {
        return corp(HttpStatus.CREATED, post(RECEPTIE, "/rest/service/clienti/" + id(emailClient) + "/abonamente",
                Map.of("idTipAbonament", tipAbonamentNou(30, "150.00"), "metodaPlata", "Card")));
    }
}
