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
import ro.dam.salafitness.application.AngajatWorkflowService;
import ro.dam.salafitness.application.dtos.AngajatDTO;
import ro.dam.salafitness.application.dtos.DTOFactory;
import ro.dam.salafitness.application.dtos.cereri.AngajatRequest;
import ro.dam.salafitness.application.dtos.cereri.ModificaAngajatRequest;
import ro.dam.salafitness.application.rest.Raspunsuri;
import ro.dam.salafitness.domain.exception.EntitateNegasitaException;
import ro.dam.salafitness.infrastructure.factories.DateAngajatNou;
import ro.dam.salafitness.infrastructure.repositories.AngajatRepository;
import ro.dam.salafitness.security.UtilizatorAutentificat;
import ro.dam.salafitness.services.rules.RetentieIstoricService;

import java.util.List;

/**
 * Resursa Angajat: /rest/data/angajati (UC19). Contine salarii, deci este doar pentru manager.
 */
@RestController
@RequestMapping("/rest/data/angajati")
@PreAuthorize("hasRole('MANAGER')")
@Transactional
public class AngajatRestController {

    private final AngajatRepository angajatRepository;
    private final AngajatWorkflowService angajatWorkflow;
    private final RetentieIstoricService retentieService;
    private final DTOFactory dto;

    @Autowired
    public AngajatRestController(AngajatRepository angajatRepository, AngajatWorkflowService angajatWorkflow,
                                 RetentieIstoricService retentieService, DTOFactory dto) {
        this.angajatRepository = angajatRepository;
        this.angajatWorkflow = angajatWorkflow;
        this.retentieService = retentieService;
        this.dto = dto;
    }

    @GetMapping
    @Transactional(readOnly = true)
    public List<AngajatDTO> toti() {
        return angajatRepository.findAll().stream().map(dto::angajat).toList();
    }

    @GetMapping("/{id}")
    @Transactional(readOnly = true)
    public AngajatDTO dupaId(@PathVariable Integer id) {
        return angajatRepository.findById(id).map(dto::angajat)
                .orElseThrow(() -> new EntitateNegasitaException("Angajat", id));
    }

    @PostMapping
    public ResponseEntity<AngajatDTO> adauga(@Valid @RequestBody AngajatRequest cerere,
                                             @AuthenticationPrincipal UtilizatorAutentificat utilizator) {
        AngajatDTO angajat = dto.angajat(angajatWorkflow.angajeaza(new DateAngajatNou(cerere.nume(),
                cerere.prenume(), cerere.email(), cerere.parola(), cerere.telefon(), cerere.idTipAngajat(),
                cerere.functie(), cerere.salariu(), cerere.dataAngajarii(), cerere.programLucru()),
                utilizator.getId()));
        return Raspunsuri.creat(angajat.idAngajat(), angajat);
    }

    @PutMapping("/{id}")
    public AngajatDTO modifica(@PathVariable Integer id, @Valid @RequestBody ModificaAngajatRequest cerere,
                               @AuthenticationPrincipal UtilizatorAutentificat utilizator) {
        return dto.angajat(angajatWorkflow.modificaAngajat(id, new AngajatWorkflowService.DateAngajat(cerere.nume(),
                cerere.prenume(), cerere.telefon(), cerere.idTipAngajat(), cerere.functie(), cerere.programLucru()),
                utilizator.getId()));
    }

    /** RB01: 409 daca are pontaje, salarii, vanzari etc. */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void sterge(@PathVariable Integer id, @AuthenticationPrincipal UtilizatorAutentificat utilizator) {
        retentieService.stergeAngajat(id, utilizator.getId());
    }
}
