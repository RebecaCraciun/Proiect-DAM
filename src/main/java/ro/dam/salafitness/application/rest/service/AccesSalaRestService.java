package ro.dam.salafitness.application.rest.service;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import ro.dam.salafitness.application.AccesSalaWorkflowService;
import ro.dam.salafitness.application.dtos.AccesSalaDTO;
import ro.dam.salafitness.application.dtos.DTOFactory;
import ro.dam.salafitness.application.dtos.cereri.IntrareRequest;
import ro.dam.salafitness.domain.exception.EntitateNegasitaException;
import ro.dam.salafitness.domain.model.entity.AccesSala;
import ro.dam.salafitness.infrastructure.repositories.AccesSalaRepository;
import ro.dam.salafitness.security.UtilizatorAutentificat;

/**
 * UC06 Acces in sala: /rest/service/acces. Receptia inregistreaza pe oricine, ceilalti doar propriul acces.
 */
@RestController
@RequestMapping("/rest/service/acces")
@Transactional
public class AccesSalaRestService {

    private final AccesSalaWorkflowService accesWorkflow;
    private final AccesSalaRepository accesSalaRepository;
    private final DTOFactory dto;

    @Autowired
    public AccesSalaRestService(AccesSalaWorkflowService accesWorkflow, AccesSalaRepository accesSalaRepository,
                                DTOFactory dto) {
        this.accesWorkflow = accesWorkflow;
        this.accesSalaRepository = accesSalaRepository;
        this.dto = dto;
    }

    /** RA07: si o incercare respinsa se inregistreaza, deci raspunsul este 201 cu statusAcces "Respins". */
    @PostMapping("/intrare")
    @PreAuthorize("hasRole('RECEPTIONER') or #cerere.idUtilizator() == principal.id")
    @ResponseStatus(HttpStatus.CREATED)
    public AccesSalaDTO intrare(@Valid @RequestBody IntrareRequest cerere) {
        return dto.acces(accesWorkflow.inregistreazaIntrare(cerere.idUtilizator()));
    }

    /** RV18 */
    @PostMapping("/{idAcces}/iesire")
    public AccesSalaDTO iesire(@PathVariable Long idAcces,
                               @AuthenticationPrincipal UtilizatorAutentificat utilizator) {
        AccesSala acces = accesSalaRepository.findById(idAcces)
                .orElseThrow(() -> new EntitateNegasitaException("AccesSala", idAcces));
        if (!utilizator.areRol("RECEPTIONER") && !acces.getIdUtilizator().equals(utilizator.getId())) {
            throw new AccessDeniedException("Accesul apartine altui utilizator");
        }
        return dto.acces(accesWorkflow.inregistreazaIesire(idAcces));
    }
}
