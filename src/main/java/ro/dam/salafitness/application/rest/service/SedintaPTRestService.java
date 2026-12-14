package ro.dam.salafitness.application.rest.service;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import ro.dam.salafitness.application.SedintaPTWorkflowService;
import ro.dam.salafitness.application.dtos.DTOFactory;
import ro.dam.salafitness.application.dtos.SedintaPTDTO;
import ro.dam.salafitness.application.dtos.cereri.FinalizareSedintaRequest;
import ro.dam.salafitness.application.dtos.cereri.SedintaPTRequest;
import ro.dam.salafitness.domain.exception.EntitateNegasitaException;
import ro.dam.salafitness.domain.model.entity.SedintaPT;
import ro.dam.salafitness.infrastructure.repositories.SedintaPTRepository;
import ro.dam.salafitness.security.UtilizatorAutentificat;

import java.util.List;

/**
 * Sedintele de personal training: /rest/service/sedinte-pt (UC12, UC16).
 */
@RestController
@RequestMapping("/rest/service/sedinte-pt")
@PreAuthorize("hasAnyRole('CLIENT', 'ANTRENOR')")
@Transactional
public class SedintaPTRestService {

    private final SedintaPTWorkflowService sedintaWorkflow;
    private final SedintaPTRepository sedintaPTRepository;
    private final DTOFactory dto;

    @Autowired
    public SedintaPTRestService(SedintaPTWorkflowService sedintaWorkflow, SedintaPTRepository sedintaPTRepository,
                                DTOFactory dto) {
        this.sedintaWorkflow = sedintaWorkflow;
        this.sedintaPTRepository = sedintaPTRepository;
        this.dto = dto;
    }

    /** Sedintele utilizatorului autentificat, ca antrenor sau ca client. */
    @GetMapping
    @Transactional(readOnly = true)
    public List<SedintaPTDTO> aleMele(@AuthenticationPrincipal UtilizatorAutentificat utilizator) {
        return sedintaPTRepository.findAleUtilizatorului(utilizator.getId()).stream().map(dto::sedintaPT).toList();
    }

    /** UC12: clientul isi programeaza propria sedinta, antrenorul doar sedinte pe care le tine el. */
    @PostMapping
    @PreAuthorize("#cerere.idClient() == principal.id or #cerere.idAntrenor() == principal.id")
    @ResponseStatus(HttpStatus.CREATED)
    public SedintaPTDTO programeaza(@Valid @RequestBody SedintaPTRequest cerere) {
        return dto.sedintaPT(sedintaWorkflow.programeazaSedinta(cerere.idClient(), cerere.idAntrenor(),
                cerere.dataOra()));
    }

    /** UC16: RV17 */
    @PostMapping("/{id}/finalizare")
    @PreAuthorize("hasRole('ANTRENOR')")
    public SedintaPTDTO finalizeaza(@PathVariable Long id, @Valid @RequestBody FinalizareSedintaRequest cerere,
                                    @AuthenticationPrincipal UtilizatorAutentificat utilizator) {
        return dto.sedintaPT(sedintaWorkflow.finalizeazaSedinta(id, utilizator.getId(), cerere.status(),
                cerere.note()));
    }

    /** RV17: sedinta trece in statusul "Anulat"; o pot anula doar clientul sau antrenorul ei. */
    @PostMapping("/{id}/anulare")
    public SedintaPTDTO anuleaza(@PathVariable Long id, @AuthenticationPrincipal UtilizatorAutentificat utilizator) {
        SedintaPT sedinta = sedintaPTRepository.findById(id)
                .orElseThrow(() -> new EntitateNegasitaException("SedintaPT", id));
        if (!sedinta.getIdClient().equals(utilizator.getId()) && !sedinta.getIdAntrenor().equals(utilizator.getId())) {
            throw new AccessDeniedException("Sedinta apartine altor persoane");
        }
        return dto.sedintaPT(sedintaWorkflow.anuleazaSedinta(id));
    }
}
