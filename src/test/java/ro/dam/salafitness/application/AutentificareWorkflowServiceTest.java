package ro.dam.salafitness.application;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import ro.dam.salafitness.domain.model.entity.Client;
import ro.dam.salafitness.domain.model.entity.Utilizator;
import ro.dam.salafitness.support.AbstractIntegrationTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * UC02 Autentificare: RV03.
 */
@SpringBootTest
class AutentificareWorkflowServiceTest extends AbstractIntegrationTest {

    @Autowired
    private AutentificareWorkflowService autentificareWorkflow;

    @Test
    void clientCuParolaCorecta_esteAutentificat_UC02() {
        Client client = client("ana@x.ro");

        Utilizator autentificat = autentificareWorkflow.autentifica("ana@x.ro", "parola123");

        assertEquals(client.getIdUtilizator(), autentificat.getIdUtilizator());
        assertFalse(autentificat.esteAngajat());
    }

    @Test
    void angajatCuParolaCorecta_esteAutentificat_UC02() {
        Utilizator autentificat = autentificareWorkflow.autentifica("manager@sala.ro", "parola123");

        assertEquals(manager.getIdUtilizator(), autentificat.getIdUtilizator());
        assertTrue(autentificat.esteAngajat());
    }

    @Test
    void emailulNuTineContDeMajusculeSiSpatii() {
        assertEquals(manager.getIdUtilizator(),
                autentificareWorkflow.autentifica("  Manager@Sala.RO ", "parola123").getIdUtilizator());
    }

    @Test
    void emailSauParolaGresite_auAcelasiMesaj() {
        String parolaGresita = assertRegula("UC02",
                () -> autentificareWorkflow.autentifica("manager@sala.ro", "alta")).getMessage();
        String emailNecunoscut = assertRegula("UC02",
                () -> autentificareWorkflow.autentifica("nimeni@sala.ro", "parola123")).getMessage();

        assertEquals(parolaGresita, emailNecunoscut);
    }

    @Test
    void credentialeLipsa_suntRefuzate() {
        assertRegula("UC02", () -> autentificareWorkflow.autentifica(null, "parola123"));
        assertRegula("UC02", () -> autentificareWorkflow.autentifica("manager@sala.ro", null));
    }

    @Test
    void hashulStocat_nuPoateFiFolositCaParola_RV03() {
        assertNotEquals("parola123", manager.getParola());
        assertRegula("UC02", () -> autentificareWorkflow.autentifica("manager@sala.ro", manager.getParola()));
    }
}
