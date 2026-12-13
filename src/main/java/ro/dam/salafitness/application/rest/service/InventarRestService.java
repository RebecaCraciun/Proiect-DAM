package ro.dam.salafitness.application.rest.service;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import ro.dam.salafitness.application.EchipamentWorkflowService;
import ro.dam.salafitness.application.NomenclatoareWorkflowService;
import ro.dam.salafitness.application.dtos.DTOFactory;
import ro.dam.salafitness.application.dtos.MentenantaDTO;
import ro.dam.salafitness.application.dtos.ProdusDTO;
import ro.dam.salafitness.application.dtos.cereri.MentenantaRequest;
import ro.dam.salafitness.application.dtos.cereri.StocRequest;
import ro.dam.salafitness.security.UtilizatorAutentificat;

/**
 * Receptia stocului (UC23) si mentenanta echipamentelor (UC25).
 */
@RestController
@RequestMapping("/rest/service")
@Transactional
public class InventarRestService {

    private final NomenclatoareWorkflowService nomenclatoareWorkflow;
    private final EchipamentWorkflowService echipamentWorkflow;
    private final DTOFactory dto;

    @Autowired
    public InventarRestService(NomenclatoareWorkflowService nomenclatoareWorkflow,
                               EchipamentWorkflowService echipamentWorkflow, DTOFactory dto) {
        this.nomenclatoareWorkflow = nomenclatoareWorkflow;
        this.echipamentWorkflow = echipamentWorkflow;
        this.dto = dto;
    }

    /** UC23: adauga cantitatea primita la stocul curent. */
    @PostMapping("/produse/{id}/stoc")
    @PreAuthorize("hasAnyRole('MANAGER', 'RECEPTIONER')")
    public ProdusDTO receptioneazaStoc(@PathVariable Integer id, @Valid @RequestBody StocRequest cerere,
                                       @AuthenticationPrincipal UtilizatorAutentificat utilizator) {
        return dto.produs(nomenclatoareWorkflow.receptioneazaStoc(id, cerere.cantitate(), utilizator.getId()));
    }

    /** UC25: responsabilul este tehnicianul autentificat (RA10, RB04). */
    @PostMapping("/echipamente/{id}/mentenanta")
    @PreAuthorize("hasRole('TEHNIC')")
    @ResponseStatus(HttpStatus.CREATED)
    public MentenantaDTO inregistreazaMentenanta(@PathVariable Integer id,
                                                 @Valid @RequestBody MentenantaRequest cerere,
                                                 @AuthenticationPrincipal UtilizatorAutentificat utilizator) {
        return dto.mentenanta(echipamentWorkflow.inregistreazaMentenanta(id, utilizator.getId(),
                cerere.descriereProblema(), cerere.cost(), cerere.stareNoua()));
    }
}
