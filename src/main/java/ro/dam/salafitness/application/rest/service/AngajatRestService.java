package ro.dam.salafitness.application.rest.service;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import ro.dam.salafitness.application.AngajatWorkflowService;
import ro.dam.salafitness.application.dtos.AngajatDTO;
import ro.dam.salafitness.application.dtos.DTOFactory;
import ro.dam.salafitness.application.dtos.OreLucrateDTO;
import ro.dam.salafitness.application.dtos.PontajDTO;
import ro.dam.salafitness.application.dtos.SalariuDTO;
import ro.dam.salafitness.application.dtos.cereri.SalariuRequest;
import ro.dam.salafitness.security.UtilizatorAutentificat;

import java.time.YearMonth;
import java.util.List;

/**
 * Pontaj si salarii: /rest/service/angajati (UC17, UC18, UC19, UC20).
 */
@RestController
@RequestMapping("/rest/service/angajati")
@Transactional
public class AngajatRestService {

    private final AngajatWorkflowService angajatWorkflow;
    private final DTOFactory dto;

    @Autowired
    public AngajatRestService(AngajatWorkflowService angajatWorkflow, DTOFactory dto) {
        this.angajatWorkflow = angajatWorkflow;
        this.dto = dto;
    }

    /** UC17: fiecare angajat isi face propriul pontaj (RA08). */
    @PostMapping("/check-in")
    @PreAuthorize("hasRole('ANGAJAT')")
    @ResponseStatus(HttpStatus.CREATED)
    public PontajDTO checkIn(@AuthenticationPrincipal UtilizatorAutentificat utilizator) {
        return dto.pontaj(angajatWorkflow.checkIn(utilizator.getId()));
    }

    /** UC17: RV11, RC03 */
    @PostMapping("/check-out")
    @PreAuthorize("hasRole('ANGAJAT')")
    public PontajDTO checkOut(@AuthenticationPrincipal UtilizatorAutentificat utilizator) {
        return dto.pontaj(angajatWorkflow.checkOut(utilizator.getId()));
    }

    /** UC18: luna in formatul 2026-10. */
    @GetMapping("/{id}/ore-lucrate")
    @PreAuthorize("hasRole('MANAGER') or #id == principal.id")
    @Transactional(readOnly = true)
    public OreLucrateDTO oreLucrate(@PathVariable Integer id, @RequestParam YearMonth luna) {
        return new OreLucrateDTO(id, luna, angajatWorkflow.oreLucrate(id, luna));
    }

    /** UC19 / RC11: platile salariale deja generate nu se modifica. */
    @PutMapping("/{id}/salariu")
    @PreAuthorize("hasRole('MANAGER')")
    public AngajatDTO modificaSalariu(@PathVariable Integer id, @Valid @RequestBody SalariuRequest cerere,
                                      @AuthenticationPrincipal UtilizatorAutentificat utilizator) {
        return dto.angajat(angajatWorkflow.modificaSalariu(id, cerere.salariu(), utilizator.getId()));
    }

    /** UC20: genereaza plata lunii pentru angajatii care nu o au inca. */
    @PostMapping("/salarii")
    @PreAuthorize("hasRole('MANAGER')")
    @ResponseStatus(HttpStatus.CREATED)
    public List<SalariuDTO> genereazaSalarii(@RequestParam YearMonth luna,
                                             @AuthenticationPrincipal UtilizatorAutentificat utilizator) {
        return angajatWorkflow.genereazaSalarii(luna, utilizator.getId()).stream().map(dto::salariu).toList();
    }

    /** UC20 / RB05 */
    @PostMapping("/{id}/salarii/{idPlata}/confirmare")
    @PreAuthorize("hasRole('MANAGER')")
    public SalariuDTO confirmaPlata(@PathVariable Integer id, @PathVariable Long idPlata,
                                    @AuthenticationPrincipal UtilizatorAutentificat utilizator) {
        return dto.salariu(angajatWorkflow.confirmaPlataSalariu(id, idPlata, utilizator.getId()));
    }
}
