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
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import ro.dam.salafitness.application.ClientWorkflowService;
import ro.dam.salafitness.application.dtos.AchizitieAbonamentDTO;
import ro.dam.salafitness.application.dtos.DTOFactory;
import ro.dam.salafitness.application.dtos.FeedbackDTO;
import ro.dam.salafitness.application.dtos.SituatieClientDTO;
import ro.dam.salafitness.application.dtos.cereri.ClientRequest;
import ro.dam.salafitness.application.dtos.cereri.CumparaAbonamentRequest;
import ro.dam.salafitness.application.dtos.cereri.FeedbackRequest;
import ro.dam.salafitness.application.dtos.cereri.InregistrareCuAbonamentRequest;
import ro.dam.salafitness.infrastructure.factories.DateClientNou;
import ro.dam.salafitness.security.UtilizatorAutentificat;

/**
 * Workflow-urile agregatului Client: /rest/service/clienti (UC03, UC05, UC13).
 */
@RestController
@RequestMapping("/rest/service/clienti")
@Transactional
public class ClientRestService {

    private final ClientWorkflowService clientWorkflow;
    private final DTOFactory dto;

    @Autowired
    public ClientRestService(ClientWorkflowService clientWorkflow, DTOFactory dto) {
        this.clientWorkflow = clientWorkflow;
        this.dto = dto;
    }

    /** UC03 + UC04: abonamentul si plata, incasata de receptionerul autentificat (RA11). */
    @PostMapping("/{id}/abonamente")
    @PreAuthorize("hasRole('RECEPTIONER')")
    @ResponseStatus(HttpStatus.CREATED)
    public AchizitieAbonamentDTO cumparaAbonament(@PathVariable Integer id,
                                                  @Valid @RequestBody CumparaAbonamentRequest cerere,
                                                  @AuthenticationPrincipal UtilizatorAutentificat utilizator) {
        return dto.achizitie(clientWorkflow.cumparaAbonament(id, cerere.idTipAbonament(), cerere.metodaPlata(),
                utilizator.getId()));
    }

    /** UC03 flux alternativ 1a: client nou si abonament, in aceeasi tranzactie. */
    @PostMapping("/inregistrare-cu-abonament")
    @PreAuthorize("hasRole('RECEPTIONER')")
    @ResponseStatus(HttpStatus.CREATED)
    public AchizitieAbonamentDTO inregistreazaSiCumpara(@Valid @RequestBody InregistrareCuAbonamentRequest cerere,
                                                        @AuthenticationPrincipal UtilizatorAutentificat utilizator) {
        ClientRequest c = cerere.client();
        return dto.achizitie(clientWorkflow.inregistreazaSiCumparaAbonament(
                new DateClientNou(c.nume(), c.prenume(), c.email(), c.parola(), c.telefon(), c.preferinteFitness(),
                        c.contactUrgenta()),
                cerere.abonament().idTipAbonament(), cerere.abonament().metodaPlata(), utilizator.getId()));
    }

    /** UC05 */
    @GetMapping("/{id}/situatie")
    @PreAuthorize("hasAnyRole('RECEPTIONER', 'MANAGER') or #id == principal.id")
    @Transactional(readOnly = true)
    public SituatieClientDTO situatie(@PathVariable Integer id) {
        return dto.situatie(clientWorkflow.consultaSituatie(id));
    }

    /** UC13: feedback-ul il da clientul insusi. */
    @PostMapping("/feedback")
    @PreAuthorize("hasRole('CLIENT')")
    @ResponseStatus(HttpStatus.CREATED)
    public FeedbackDTO acordaFeedback(@Valid @RequestBody FeedbackRequest cerere,
                                      @AuthenticationPrincipal UtilizatorAutentificat utilizator) {
        return dto.feedback(clientWorkflow.acordaFeedback(utilizator.getId(), cerere.rating(), cerere.comentariu()));
    }
}
