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
import ro.dam.salafitness.application.ClasaFitnessWorkflowService;
import ro.dam.salafitness.application.dtos.ClasaFitnessDTO;
import ro.dam.salafitness.application.dtos.DTOFactory;
import ro.dam.salafitness.application.dtos.cereri.ClasaFitnessRequest;
import ro.dam.salafitness.application.dtos.cereri.ModificaClasaRequest;
import ro.dam.salafitness.application.rest.Raspunsuri;
import ro.dam.salafitness.domain.exception.EntitateNegasitaException;
import ro.dam.salafitness.infrastructure.repositories.ClasaFitnessRepository;
import ro.dam.salafitness.security.UtilizatorAutentificat;
import ro.dam.salafitness.services.rules.RetentieIstoricService;

import java.util.List;

/**
 * Resursa Clasa Fitness: /rest/data/clase (UC22). Clasele sunt vizibile pentru orice utilizator autentificat.
 */
@RestController
@RequestMapping("/rest/data/clase")
@Transactional
public class ClasaFitnessRestController {

    private final ClasaFitnessRepository clasaFitnessRepository;
    private final ClasaFitnessWorkflowService clasaWorkflow;
    private final RetentieIstoricService retentieService;
    private final DTOFactory dto;

    @Autowired
    public ClasaFitnessRestController(ClasaFitnessRepository clasaFitnessRepository,
                                      ClasaFitnessWorkflowService clasaWorkflow,
                                      RetentieIstoricService retentieService, DTOFactory dto) {
        this.clasaFitnessRepository = clasaFitnessRepository;
        this.clasaWorkflow = clasaWorkflow;
        this.retentieService = retentieService;
        this.dto = dto;
    }

    @GetMapping
    @Transactional(readOnly = true)
    public List<ClasaFitnessDTO> toate() {
        return clasaFitnessRepository.findAll().stream().map(dto::clasa).toList();
    }

    @GetMapping("/{id}")
    @Transactional(readOnly = true)
    public ClasaFitnessDTO dupaId(@PathVariable Integer id) {
        return clasaFitnessRepository.findById(id).map(dto::clasa)
                .orElseThrow(() -> new EntitateNegasitaException("ClasaFitness", id));
    }

    @PostMapping
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<ClasaFitnessDTO> adauga(@Valid @RequestBody ClasaFitnessRequest cerere,
                                                  @AuthenticationPrincipal UtilizatorAutentificat utilizator) {
        ClasaFitnessDTO clasa = dto.clasa(clasaWorkflow.definesteClasa(cerere.denumire(), cerere.idAntrenor(),
                cerere.capacitateMaxima(), cerere.descriere(), utilizator.getId()));
        return Raspunsuri.creat(clasa.idClasa(), clasa);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('MANAGER')")
    public ClasaFitnessDTO modifica(@PathVariable Integer id, @Valid @RequestBody ModificaClasaRequest cerere,
                                    @AuthenticationPrincipal UtilizatorAutentificat utilizator) {
        return dto.clasa(clasaWorkflow.modificaClasa(id, cerere.idAntrenor(), cerere.capacitateMaxima(),
                utilizator.getId()));
    }

    /** RB01: 409 daca are sesiuni programate. */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('MANAGER')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void sterge(@PathVariable Integer id, @AuthenticationPrincipal UtilizatorAutentificat utilizator) {
        retentieService.stergeClasa(id, utilizator.getId());
    }
}
