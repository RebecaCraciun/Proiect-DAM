package ro.dam.salafitness.application.rest.data;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import ro.dam.salafitness.application.EchipamentWorkflowService;
import ro.dam.salafitness.application.dtos.DTOFactory;
import ro.dam.salafitness.application.dtos.EchipamentDTO;
import ro.dam.salafitness.application.dtos.cereri.EchipamentRequest;
import ro.dam.salafitness.application.dtos.cereri.ModificaEchipamentRequest;
import ro.dam.salafitness.application.rest.Raspunsuri;
import ro.dam.salafitness.domain.exception.EntitateNegasitaException;
import ro.dam.salafitness.infrastructure.repositories.EchipamentRepository;
import ro.dam.salafitness.security.UtilizatorAutentificat;
import ro.dam.salafitness.services.rules.RetentieIstoricService;

import java.util.List;

/**
 * Resursa Echipament: /rest/data/echipamente (UC24).
 */
@RestController
@RequestMapping("/rest/data/echipamente")
@PreAuthorize("hasAnyRole('MANAGER', 'TEHNIC')")
@Transactional
public class EchipamentRestController {

    private final EchipamentRepository echipamentRepository;
    private final EchipamentWorkflowService echipamentWorkflow;
    private final RetentieIstoricService retentieService;
    private final DTOFactory dto;

    @Autowired
    public EchipamentRestController(EchipamentRepository echipamentRepository,
                                    EchipamentWorkflowService echipamentWorkflow,
                                    RetentieIstoricService retentieService, DTOFactory dto) {
        this.echipamentRepository = echipamentRepository;
        this.echipamentWorkflow = echipamentWorkflow;
        this.retentieService = retentieService;
        this.dto = dto;
    }

    @GetMapping
    @Transactional(readOnly = true)
    public List<EchipamentDTO> toate() {
        return echipamentRepository.findAll().stream().map(dto::echipament).toList();
    }

    @GetMapping("/{id}")
    @Transactional(readOnly = true)
    public EchipamentDTO dupaId(@PathVariable Integer id) {
        return echipamentRepository.findById(id).map(dto::echipament)
                .orElseThrow(() -> new EntitateNegasitaException("Echipament", id));
    }

    @PostMapping
    public ResponseEntity<EchipamentDTO> adauga(@Valid @RequestBody EchipamentRequest cerere,
                                                @AuthenticationPrincipal UtilizatorAutentificat utilizator) {
        EchipamentDTO echipament = dto.echipament(echipamentWorkflow.inregistreazaEchipament(cerere.denumire(),
                cerere.dataAchizitie(), cerere.stareUzura(), cerere.locatieInSala(), utilizator.getId()));
        return Raspunsuri.creat(echipament.idEchipament(), echipament);
    }

    @PutMapping("/{id}")
    public EchipamentDTO modifica(@PathVariable Integer id, @Valid @RequestBody ModificaEchipamentRequest cerere,
                                  @AuthenticationPrincipal UtilizatorAutentificat utilizator) {
        return dto.echipament(echipamentWorkflow.modificaEchipament(id, cerere.stareUzura(), cerere.locatieInSala(),
                utilizator.getId()));
    }

    /** RB01: 409 daca are interventii de mentenanta. */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('MANAGER')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void sterge(@PathVariable Integer id, @AuthenticationPrincipal UtilizatorAutentificat utilizator) {
        retentieService.stergeEchipament(id, utilizator.getId());
    }
}
