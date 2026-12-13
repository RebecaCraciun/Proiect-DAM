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
import ro.dam.salafitness.application.NomenclatoareWorkflowService;
import ro.dam.salafitness.application.dtos.DTOFactory;
import ro.dam.salafitness.application.dtos.TipAbonamentDTO;
import ro.dam.salafitness.application.dtos.cereri.ModificaTipAbonamentRequest;
import ro.dam.salafitness.application.dtos.cereri.TipAbonamentRequest;
import ro.dam.salafitness.application.rest.Raspunsuri;
import ro.dam.salafitness.domain.exception.EntitateNegasitaException;
import ro.dam.salafitness.infrastructure.repositories.TipAbonamentRepository;
import ro.dam.salafitness.security.UtilizatorAutentificat;
import ro.dam.salafitness.services.rules.RetentieIstoricService;

import java.util.List;

/**
 * Resursa Tip abonament: /rest/data/tipuri-abonament (UC21).
 */
@RestController
@RequestMapping("/rest/data/tipuri-abonament")
@Transactional
public class TipAbonamentRestController {

    private final TipAbonamentRepository tipAbonamentRepository;
    private final NomenclatoareWorkflowService nomenclatoareWorkflow;
    private final RetentieIstoricService retentieService;
    private final DTOFactory dto;

    @Autowired
    public TipAbonamentRestController(TipAbonamentRepository tipAbonamentRepository,
                                      NomenclatoareWorkflowService nomenclatoareWorkflow,
                                      RetentieIstoricService retentieService, DTOFactory dto) {
        this.tipAbonamentRepository = tipAbonamentRepository;
        this.nomenclatoareWorkflow = nomenclatoareWorkflow;
        this.retentieService = retentieService;
        this.dto = dto;
    }

    @GetMapping
    @Transactional(readOnly = true)
    public List<TipAbonamentDTO> toate() {
        return tipAbonamentRepository.findAll().stream().map(dto::tipAbonament).toList();
    }

    @GetMapping("/{id}")
    @Transactional(readOnly = true)
    public TipAbonamentDTO dupaId(@PathVariable Integer id) {
        return tipAbonamentRepository.findById(id).map(dto::tipAbonament)
                .orElseThrow(() -> new EntitateNegasitaException("TipAbonament", id));
    }

    @PostMapping
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<TipAbonamentDTO> adauga(@Valid @RequestBody TipAbonamentRequest cerere,
                                                  @AuthenticationPrincipal UtilizatorAutentificat utilizator) {
        TipAbonamentDTO tip = dto.tipAbonament(nomenclatoareWorkflow.definesteTipAbonament(cerere.denumire(),
                cerere.durataZile(), cerere.pret(), utilizator.getId()));
        return Raspunsuri.creat(tip.idTipAbonament(), tip);
    }

    /** RB06: abonamentele si platile existente nu se schimba. */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('MANAGER')")
    public TipAbonamentDTO modifica(@PathVariable Integer id, @Valid @RequestBody ModificaTipAbonamentRequest cerere,
                                    @AuthenticationPrincipal UtilizatorAutentificat utilizator) {
        return dto.tipAbonament(nomenclatoareWorkflow.modificaTipAbonament(id, cerere.durataZile(), cerere.pret(),
                utilizator.getId()));
    }

    /** RB01: 409 daca exista abonamente cumparate de acest tip. */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('MANAGER')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void sterge(@PathVariable Integer id, @AuthenticationPrincipal UtilizatorAutentificat utilizator) {
        retentieService.stergeTipAbonament(id, utilizator.getId());
    }
}
