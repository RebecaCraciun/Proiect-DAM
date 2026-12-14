package ro.dam.salafitness.infrastructure.repositories;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIf;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import ro.dam.salafitness.application.AngajatWorkflowService;
import ro.dam.salafitness.application.ClasaFitnessWorkflowService;
import ro.dam.salafitness.application.ClientWorkflowService;
import ro.dam.salafitness.application.VanzareWorkflowService;
import ro.dam.salafitness.application.VanzareWorkflowService.LinieComanda;
import ro.dam.salafitness.domain.model.entity.ClasaFitness;
import ro.dam.salafitness.domain.model.entity.Client;
import ro.dam.salafitness.domain.model.entity.Produs;
import ro.dam.salafitness.domain.model.entity.ProgramClasa;
import ro.dam.salafitness.domain.model.entity.SalariuIstoric;
import ro.dam.salafitness.domain.model.entity.Vanzare;
import ro.dam.salafitness.domain.model.enums.MetodaPlata;
import ro.dam.salafitness.domain.model.vo.IntervalOrar;
import ro.dam.salafitness.support.AbstractRepositoryTest;

import java.time.YearMonth;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Schema generata de JPA (ddl-auto=create-drop) pe un server PostgreSQL real, nu pe H2.
 * Ruleaza doar daca exista baza sala_fitness_test (vezi application-pg.properties).
 */
@SpringBootTest
@ActiveProfiles(profiles = "pg", inheritProfiles = false)
@EnabledIf("ro.dam.salafitness.support.BazaPostgres#esteDisponibila")
class SchemaPostgresTest extends AbstractRepositoryTest {

    private static final Set<String> TABELE = Set.of("utilizator", "client", "tip_angajat", "angajat",
            "pontaj_angajati", "salarii_istoric", "tipuri_abonament", "abonamente_clienti", "plati", "clase_fitness",
            "program_clase", "rezervari_clase", "sedinte_pt", "acces_sala", "echipamente_sala",
            "mentenanta_echipamente", "feedback_clienti", "produse", "vanzari", "linie_vanzare", "audit_log");

    @Autowired
    private JdbcTemplate jdbc;
    @Autowired
    private ClientWorkflowService clientWorkflow;
    @Autowired
    private VanzareWorkflowService vanzareWorkflow;
    @Autowired
    private ClasaFitnessWorkflowService clasaWorkflow;
    @Autowired
    private AngajatWorkflowService angajatWorkflow;

    @Test
    void ruleazaPePostgreSQL() {
        assertTrue(jdbc.queryForObject("select version()", String.class).startsWith("PostgreSQL"));
    }

    @Test
    void jpaGenereazaToateTabelele() {
        Set<String> generate = new TreeSet<>(jdbc.queryForList("select table_name from information_schema.tables "
                + "where table_schema = current_schema() and table_type = 'BASE TABLE'", String.class));

        assertEquals(new TreeSet<>(TABELE), generate);
    }

    @Test
    void jpaGenereazaTipurileSiConstrangerile() {
        assertEquals("numeric(10,2)", tipColoana("vanzari", "total_plata"));
        assertEquals("numeric(10,2)", tipColoana("angajat", "salariu"));
        assertEquals("character varying(150)", tipColoana("utilizator", "email"));
        assertEquals("bigint", tipColoana("vanzari", "id_vanzare"));
        assertTrue(areConstrangere("rezervari_clase", "u"), "RA02: UNIQUE(client, program)");
        assertTrue(areConstrangere("utilizator", "u"), "RV01: email unic");
        assertTrue(areConstrangere("linie_vanzare", "f"), "linie -> vanzare");
        assertTrue(areConstrangere("client", "f"), "mostenire JOINED: client -> utilizator");
    }

    @Test
    void agregatulVanzare_seSalveazaSiScadeStocul() {
        Client client = client("ana@x.ro");
        Produs baton = produs("Baton proteic", "9.90", 10);

        Vanzare vanzare = vanzareWorkflow.vindeProduse(client.getIdUtilizator(), receptioner.getIdUtilizator(),
                List.of(new LinieComanda(baton.getIdProdus(), 3)));
        sincronizeaza();

        assertTrue(egal("29.70", zecimalNativ("select total_plata from vanzari where id_vanzare = :id",
                vanzare.getIdVanzare())));
        assertEquals(7, numarNativ("select stoc_curent from produse where id_produs = :id", baton.getIdProdus()));
    }

    @Test
    void abonamentSiRezervare_functioneazaCuBlocareaPesimista_RA01() {
        Client client = client("ana@x.ro");
        clientWorkflow.cumparaAbonament(client.getIdUtilizator(),
                tipAbonament("Lunar", 30, "150").getIdTipAbonament(), MetodaPlata.CARD, receptioner.getIdUtilizator());
        ClasaFitness yoga = clasaWorkflow.definesteClasa("Yoga", antrenor.getIdUtilizator(), 5, null,
                manager.getIdUtilizator());
        ProgramClasa sesiune = clasaWorkflow.programeazaSesiune(yoga.getIdClasa(),
                IntervalOrar.intre(ACUM.plusDays(1), ACUM.plusDays(1).plusHours(1)), "Studio 1",
                manager.getIdUtilizator());

        clasaWorkflow.rezervaLoc(sesiune.getIdProgram(), client.getIdUtilizator());
        sincronizeaza();

        assertEquals("Confirmat", valoareNativa("select status from rezervari_clase where id_program = :id",
                sesiune.getIdProgram()));
    }

    @Test
    void valorileCuDiacritice_ajungCorectInColoana() {
        SalariuIstoric plata = angajatWorkflow.genereazaSalarii(YearMonth.from(AZI), manager.getIdUtilizator()).get(0);
        sincronizeaza();

        assertEquals("În așteptare", valoareNativa("select status_plata from salarii_istoric where id_plata = :id",
                plata.getIdPlata()));
    }

    private String tipColoana(String tabel, String coloana) {
        return jdbc.queryForObject("select format_type(atttypid, atttypmod) from pg_attribute "
                + "where attrelid = cast(? as regclass) and attname = ?", String.class, tabel, coloana);
    }

    /** tip: u = UNIQUE, f = FOREIGN KEY, p = PRIMARY KEY */
    private boolean areConstrangere(String tabel, String tip) {
        return jdbc.queryForObject("select count(*) from pg_constraint "
                + "where conrelid = cast(? as regclass) and contype = cast(? as \"char\")", Integer.class, tabel, tip) > 0;
    }
}
