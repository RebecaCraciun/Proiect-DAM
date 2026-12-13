package ro.dam.salafitness.application.rest.data;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import ro.dam.salafitness.application.dtos.DTOFactory;
import ro.dam.salafitness.application.dtos.VanzareDTO;
import ro.dam.salafitness.domain.exception.EntitateNegasitaException;
import ro.dam.salafitness.domain.model.entity.Vanzare;
import ro.dam.salafitness.infrastructure.repositories.VanzareRepository;

import java.util.List;

/**
 * Resursa Vanzare: /rest/data/vanzari, doar citire. O vanzare se creeaza prin POST /rest/service/vanzari (UC14)
 * si nu se modifica sau sterge ulterior, fiind istoric financiar (RB01, RB04).
 */
@RestController
@RequestMapping("/rest/data/vanzari")
@PreAuthorize("hasAnyRole('RECEPTIONER', 'MANAGER')")
@Transactional(readOnly = true)
public class VanzareRestController {

    private final VanzareRepository vanzareRepository;
    private final DTOFactory dto;

    @Autowired
    public VanzareRestController(VanzareRepository vanzareRepository, DTOFactory dto) {
        this.vanzareRepository = vanzareRepository;
        this.dto = dto;
    }

    /** Parametrul optional idClient pastreaza doar vanzarile unui client. */
    @GetMapping
    public List<VanzareDTO> toate(@RequestParam(required = false) Integer idClient) {
        List<Vanzare> vanzari = idClient == null ? vanzareRepository.findAll()
                : vanzareRepository.findByIdClientOrderByDataVanzareDesc(idClient);
        return vanzari.stream().map(dto::vanzare).toList();
    }

    @GetMapping("/{id}")
    public VanzareDTO dupaId(@PathVariable Long id) {
        return vanzareRepository.findById(id).map(dto::vanzare)
                .orElseThrow(() -> new EntitateNegasitaException("Vanzare", id));
    }
}
