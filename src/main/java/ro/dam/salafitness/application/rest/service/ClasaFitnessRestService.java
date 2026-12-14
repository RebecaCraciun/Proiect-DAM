package ro.dam.salafitness.application.rest.service;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import ro.dam.salafitness.application.ClasaFitnessWorkflowService;
import ro.dam.salafitness.application.dtos.DTOFactory;
import ro.dam.salafitness.application.dtos.RezervareDTO;
import ro.dam.salafitness.application.dtos.SesiuneDTO;
import ro.dam.salafitness.application.dtos.cereri.SesiuneRequest;
import ro.dam.salafitness.domain.exception.EntitateNegasitaException;
import ro.dam.salafitness.domain.model.vo.IntervalOrar;
import ro.dam.salafitness.infrastructure.repositories.ClasaFitnessRepository;
import ro.dam.salafitness.security.UtilizatorAutentificat;
import ro.dam.salafitness.services.computation.view.OcupareClasaView;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Programul claselor si rezervarile: UC08, UC09, UC11, UC15, UC22.
 */
@RestController
@RequestMapping("/rest/service")
@Transactional
public class ClasaFitnessRestService {

    private final ClasaFitnessWorkflowService clasaWorkflow;
    private final ClasaFitnessRepository clasaFitnessRepository;
    private final DTOFactory dto;

    @Autowired
    public ClasaFitnessRestService(ClasaFitnessWorkflowService clasaWorkflow,
                                   ClasaFitnessRepository clasaFitnessRepository, DTOFactory dto) {
        this.clasaWorkflow = clasaWorkflow;
        this.clasaFitnessRepository = clasaFitnessRepository;
        this.dto = dto;
    }

    /** UC08: sesiunile care incep in [de, pana), cu locurile libere. */
    @GetMapping("/sesiuni")
    @Transactional(readOnly = true)
    public List<OcupareClasaView> program(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime de,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime pana) {
        return clasaWorkflow.programClase(de, pana);
    }

    /** UC22: RV15, RA12 */
    @PostMapping("/clase/{idClasa}/sesiuni")
    @PreAuthorize("hasRole('MANAGER')")
    @ResponseStatus(HttpStatus.CREATED)
    public SesiuneDTO programeaza(@PathVariable Integer idClasa, @Valid @RequestBody SesiuneRequest cerere,
                                  @AuthenticationPrincipal UtilizatorAutentificat utilizator) {
        return dto.sesiune(clasaWorkflow.programeazaSesiune(idClasa,
                IntervalOrar.intre(cerere.inceput(), cerere.sfarsit()), cerere.salaStudio(), utilizator.getId()));
    }

    /** UC09: clientul autentificat isi rezerva un loc (RA01, RA02, RA03). */
    @PostMapping("/sesiuni/{idProgram}/rezervare")
    @PreAuthorize("hasRole('CLIENT')")
    @ResponseStatus(HttpStatus.CREATED)
    public RezervareDTO rezerva(@PathVariable Long idProgram,
                                @AuthenticationPrincipal UtilizatorAutentificat utilizator) {
        return dto.rezervare(clasaWorkflow.rezervaLoc(idProgram, utilizator.getId()));
    }

    /** UC11: rezervarea nu se sterge, ci trece in statusul "Anulat" (RA04, RB01). */
    @DeleteMapping("/sesiuni/{idProgram}/rezervare")
    @PreAuthorize("hasRole('CLIENT')")
    public RezervareDTO anuleaza(@PathVariable Long idProgram,
                                 @AuthenticationPrincipal UtilizatorAutentificat utilizator) {
        return dto.rezervare(clasaWorkflow.anuleazaRezervare(idProgram, utilizator.getId()));
    }

    /** UC15: lista participantilor. */
    @GetMapping("/sesiuni/{idProgram}/rezervari")
    @PreAuthorize("hasAnyRole('ANTRENOR', 'MANAGER', 'RECEPTIONER')")
    @Transactional(readOnly = true)
    public List<RezervareDTO> rezervari(@PathVariable Long idProgram) {
        return clasaFitnessRepository.findSesiune(idProgram)
                .orElseThrow(() -> new EntitateNegasitaException("ProgramClasa", idProgram))
                .getRezervari().stream().map(dto::rezervare).toList();
    }

    /** UC15: doar antrenorul titular, doar dupa inceperea sesiunii (RA04). */
    @PostMapping("/sesiuni/{idProgram}/prezenta/{idClient}")
    @PreAuthorize("hasRole('ANTRENOR')")
    public RezervareDTO marcheazaPrezenta(@PathVariable Long idProgram, @PathVariable Integer idClient,
                                          @AuthenticationPrincipal UtilizatorAutentificat utilizator) {
        return dto.rezervare(clasaWorkflow.marcheazaPrezenta(idProgram, idClient, utilizator.getId()));
    }
}
