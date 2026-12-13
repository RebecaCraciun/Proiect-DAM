package ro.dam.salafitness.application.rest.service;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import ro.dam.salafitness.application.VanzareWorkflowService;
import ro.dam.salafitness.application.dtos.DTOFactory;
import ro.dam.salafitness.application.dtos.VanzareDTO;
import ro.dam.salafitness.application.dtos.cereri.VanzareRequest;
import ro.dam.salafitness.security.UtilizatorAutentificat;

/**
 * UC14 Vanzare produse: POST /rest/service/vanzari.
 */
@RestController
@RequestMapping("/rest/service/vanzari")
@Transactional
public class VanzareRestService {

    private final VanzareWorkflowService vanzareWorkflow;
    private final DTOFactory dto;

    @Autowired
    public VanzareRestService(VanzareWorkflowService vanzareWorkflow, DTOFactory dto) {
        this.vanzareWorkflow = vanzareWorkflow;
        this.dto = dto;
    }

    /** RA14: daca un produs nu are stoc suficient, nu se salveaza nicio linie. */
    @PostMapping
    @PreAuthorize("hasRole('RECEPTIONER')")
    @ResponseStatus(HttpStatus.CREATED)
    public VanzareDTO vinde(@Valid @RequestBody VanzareRequest cerere,
                            @AuthenticationPrincipal UtilizatorAutentificat utilizator) {
        return dto.vanzare(vanzareWorkflow.vindeProduse(cerere.idClient(), utilizator.getId(), cerere.linii().stream()
                .map(l -> new VanzareWorkflowService.LinieComanda(l.idProdus(), l.cantitate())).toList()));
    }
}
