package ro.dam.salafitness.application.rest.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ro.dam.salafitness.services.computation.AbonamenteComputationService;
import ro.dam.salafitness.services.computation.AngajatiComputationService;
import ro.dam.salafitness.services.computation.ClaseComputationService;
import ro.dam.salafitness.services.computation.ClientiComputationService;
import ro.dam.salafitness.services.computation.EchipamenteComputationService;
import ro.dam.salafitness.services.computation.VanzariComputationService;
import ro.dam.salafitness.services.computation.view.AbonamentActivView;
import ro.dam.salafitness.services.computation.view.CostMentenantaView;
import ro.dam.salafitness.services.computation.view.FeedbackLunarView;
import ro.dam.salafitness.services.computation.view.OcupareClasaView;
import ro.dam.salafitness.services.computation.view.OreLucrateLunarView;
import ro.dam.salafitness.services.computation.view.VenitLunarView;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

/**
 * Rapoartele managerului: /rest/service/rapoarte (view-urile calculate in serviciile de calcul).
 */
@RestController
@RequestMapping("/rest/service/rapoarte")
@PreAuthorize("hasRole('MANAGER')")
@Transactional(readOnly = true)
public class RapoarteRestService {

    private final AbonamenteComputationService abonamente;
    private final ClaseComputationService clase;
    private final VanzariComputationService vanzari;
    private final AngajatiComputationService angajati;
    private final EchipamenteComputationService echipamente;
    private final ClientiComputationService clienti;
    private final Clock clock;

    @Autowired
    public RapoarteRestService(AbonamenteComputationService abonamente, ClaseComputationService clase,
                               VanzariComputationService vanzari, AngajatiComputationService angajati,
                               EchipamenteComputationService echipamente, ClientiComputationService clienti,
                               Clock clock) {
        this.abonamente = abonamente;
        this.clase = clase;
        this.vanzari = vanzari;
        this.angajati = angajati;
        this.echipamente = echipamente;
        this.clienti = clienti;
        this.clock = clock;
    }

    @GetMapping("/abonamente-active")
    public List<AbonamentActivView> abonamenteActive() {
        return abonamente.abonamenteActive(LocalDate.now(clock));
    }

    @GetMapping("/ocupare-clase")
    public List<OcupareClasaView> ocupareClase() {
        return clase.ocupareClase();
    }

    @GetMapping("/venituri-lunare")
    public List<VenitLunarView> venituriLunare() {
        return vanzari.venituriLunare();
    }

    @GetMapping("/ore-lucrate")
    public List<OreLucrateLunarView> oreLucrate() {
        return angajati.oreLucrateLunar();
    }

    @GetMapping("/cost-mentenanta")
    public List<CostMentenantaView> costMentenanta() {
        return echipamente.costMentenantaEchipamente();
    }

    @GetMapping("/feedback")
    public List<FeedbackLunarView> feedback() {
        return clienti.feedbackLunar();
    }
}
