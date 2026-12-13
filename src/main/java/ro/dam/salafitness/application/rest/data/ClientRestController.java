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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import ro.dam.salafitness.application.ClientWorkflowService;
import ro.dam.salafitness.application.dtos.ClientDTO;
import ro.dam.salafitness.application.dtos.ClientSumarDTO;
import ro.dam.salafitness.application.dtos.DTOFactory;
import ro.dam.salafitness.application.dtos.cereri.ClientRequest;
import ro.dam.salafitness.application.dtos.cereri.ModificaClientRequest;
import ro.dam.salafitness.application.rest.Raspunsuri;
import ro.dam.salafitness.domain.exception.EntitateNegasitaException;
import ro.dam.salafitness.domain.model.entity.Client;
import ro.dam.salafitness.infrastructure.factories.DateClientNou;
import ro.dam.salafitness.infrastructure.repositories.ClientRepository;
import ro.dam.salafitness.security.UtilizatorAutentificat;
import ro.dam.salafitness.services.rules.ProtectiaDatelorService;
import ro.dam.salafitness.services.rules.RetentieIstoricService;

import java.util.List;

/**
 * Resursa Client: /rest/data/clienti.
 */
@RestController
@RequestMapping("/rest/data/clienti")
@Transactional
public class ClientRestController {

    private final ClientRepository clientRepository;
    private final ClientWorkflowService clientWorkflow;
    private final RetentieIstoricService retentieService;
    private final ProtectiaDatelorService protectiaDatelor;
    private final DTOFactory dto;

    @Autowired
    public ClientRestController(ClientRepository clientRepository, ClientWorkflowService clientWorkflow,
                                RetentieIstoricService retentieService, ProtectiaDatelorService protectiaDatelor,
                                DTOFactory dto) {
        this.clientRepository = clientRepository;
        this.clientWorkflow = clientWorkflow;
        this.retentieService = retentieService;
        this.protectiaDatelor = protectiaDatelor;
        this.dto = dto;
    }

    /** Parametrul optional "cauta" filtreaza dupa nume sau prenume. */
    @GetMapping
    @PreAuthorize("hasAnyRole('RECEPTIONER', 'MANAGER', 'ANTRENOR')")
    @Transactional(readOnly = true)
    public List<ClientSumarDTO> toti(@RequestParam(required = false) String cauta) {
        List<Client> clienti = cauta == null || cauta.isBlank() ? clientRepository.findAll()
                : clientRepository.findByNumeContainingIgnoreCaseOrPrenumeContainingIgnoreCase(cauta, cauta);
        return clienti.stream().map(dto::clientSumar).toList();
    }

    /** RB07: antrenorul vede telefonul si contactul de urgenta mascate; accesul la datele complete se auditeaza. */
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('RECEPTIONER', 'MANAGER', 'ANTRENOR') or #id == principal.id")
    public ClientDTO dupaId(@PathVariable Integer id, @AuthenticationPrincipal UtilizatorAutentificat utilizator) {
        Client client = clientRepository.findById(id).orElseThrow(() -> new EntitateNegasitaException("Client", id));
        return detalii(client, utilizator);
    }

    /** UC01 */
    @PostMapping
    @PreAuthorize("hasRole('RECEPTIONER')")
    public ResponseEntity<ClientDTO> adauga(@Valid @RequestBody ClientRequest cerere,
                                            @AuthenticationPrincipal UtilizatorAutentificat utilizator) {
        Client client = clientWorkflow.inregistreazaClient(new DateClientNou(cerere.nume(), cerere.prenume(),
                cerere.email(), cerere.parola(), cerere.telefon(), cerere.preferinteFitness(),
                cerere.contactUrgenta()), utilizator.getId());
        return Raspunsuri.creat(client.getIdUtilizator(), detalii(client, utilizator));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('RECEPTIONER', 'MANAGER') or #id == principal.id")
    public ClientDTO modifica(@PathVariable Integer id, @Valid @RequestBody ModificaClientRequest cerere,
                              @AuthenticationPrincipal UtilizatorAutentificat utilizator) {
        Client client = clientWorkflow.modificaProfil(id, new ClientWorkflowService.DateProfil(cerere.nume(),
                cerere.prenume(), cerere.telefon(), cerere.preferinteFitness(), cerere.contactUrgenta()),
                utilizator.getId());
        return detalii(client, utilizator);
    }

    /** RB01: 409 daca are istoric; RB02: recenziile se sterg odata cu clientul. */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('MANAGER')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void sterge(@PathVariable Integer id, @AuthenticationPrincipal UtilizatorAutentificat utilizator) {
        retentieService.stergeClient(id, utilizator.getId());
    }

    private ClientDTO detalii(Client client, UtilizatorAutentificat utilizator) {
        return dto.client(client, protectiaDatelor.dateContactClient(client.getIdUtilizator(), utilizator.getId()));
    }
}
