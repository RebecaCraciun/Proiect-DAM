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
import ro.dam.salafitness.application.dtos.ProdusDTO;
import ro.dam.salafitness.application.dtos.cereri.ModificaProdusRequest;
import ro.dam.salafitness.application.dtos.cereri.ProdusRequest;
import ro.dam.salafitness.application.rest.Raspunsuri;
import ro.dam.salafitness.domain.exception.EntitateNegasitaException;
import ro.dam.salafitness.infrastructure.repositories.ProdusRepository;
import ro.dam.salafitness.security.UtilizatorAutentificat;
import ro.dam.salafitness.services.rules.RetentieIstoricService;

import java.util.List;

/**
 * Resursa Produs: /rest/data/produse (UC23). Catalogul este vizibil pentru orice utilizator autentificat.
 */
@RestController
@RequestMapping("/rest/data/produse")
@Transactional
public class ProdusRestController {

    private final ProdusRepository produsRepository;
    private final NomenclatoareWorkflowService nomenclatoareWorkflow;
    private final RetentieIstoricService retentieService;
    private final DTOFactory dto;

    @Autowired
    public ProdusRestController(ProdusRepository produsRepository, NomenclatoareWorkflowService nomenclatoareWorkflow,
                                RetentieIstoricService retentieService, DTOFactory dto) {
        this.produsRepository = produsRepository;
        this.nomenclatoareWorkflow = nomenclatoareWorkflow;
        this.retentieService = retentieService;
        this.dto = dto;
    }

    @GetMapping
    @Transactional(readOnly = true)
    public List<ProdusDTO> toate() {
        return produsRepository.findAll().stream().map(dto::produs).toList();
    }

    @GetMapping("/{id}")
    @Transactional(readOnly = true)
    public ProdusDTO dupaId(@PathVariable Integer id) {
        return produsRepository.findById(id).map(dto::produs)
                .orElseThrow(() -> new EntitateNegasitaException("Produs", id));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('MANAGER', 'RECEPTIONER')")
    public ResponseEntity<ProdusDTO> adauga(@Valid @RequestBody ProdusRequest cerere,
                                            @AuthenticationPrincipal UtilizatorAutentificat utilizator) {
        ProdusDTO produs = dto.produs(nomenclatoareWorkflow.adaugaProdus(cerere.denumire(), cerere.categorie(),
                cerere.pret(), cerere.stocInitial(), utilizator.getId()));
        return Raspunsuri.creat(produs.idProdus(), produs);
    }

    /** RB06: vanzarile existente pastreaza pretul vechi. */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('MANAGER')")
    public ProdusDTO modifica(@PathVariable Integer id, @Valid @RequestBody ModificaProdusRequest cerere,
                              @AuthenticationPrincipal UtilizatorAutentificat utilizator) {
        return dto.produs(nomenclatoareWorkflow.modificaProdus(id, cerere.denumire(), cerere.categorie(),
                cerere.pret(), utilizator.getId()));
    }

    /** RB01: 409 daca produsul a fost vandut. */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('MANAGER')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void sterge(@PathVariable Integer id, @AuthenticationPrincipal UtilizatorAutentificat utilizator) {
        retentieService.stergeProdus(id, utilizator.getId());
    }
}
