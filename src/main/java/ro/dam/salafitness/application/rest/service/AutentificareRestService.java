package ro.dam.salafitness.application.rest.service;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ro.dam.salafitness.application.AutentificareWorkflowService;
import ro.dam.salafitness.application.dtos.UtilizatorDTO;
import ro.dam.salafitness.application.dtos.cereri.AutentificareRequest;
import ro.dam.salafitness.domain.model.entity.Angajat;
import ro.dam.salafitness.domain.model.entity.TipAngajat;
import ro.dam.salafitness.domain.model.entity.Utilizator;
import ro.dam.salafitness.infrastructure.repositories.TipAngajatRepository;

/**
 * UC02: verifica emailul si parola si intoarce cine este utilizatorul. Singura adresa accesibila fara autentificare.
 */
@RestController
@RequestMapping("/rest/service/autentificare")
@Transactional(readOnly = true)
public class AutentificareRestService {

    private final AutentificareWorkflowService autentificareWorkflow;
    private final TipAngajatRepository tipAngajatRepository;

    @Autowired
    public AutentificareRestService(AutentificareWorkflowService autentificareWorkflow,
                                    TipAngajatRepository tipAngajatRepository) {
        this.autentificareWorkflow = autentificareWorkflow;
        this.tipAngajatRepository = tipAngajatRepository;
    }

    @PostMapping
    public UtilizatorDTO autentifica(@Valid @RequestBody AutentificareRequest cerere) {
        Utilizator utilizator = autentificareWorkflow.autentifica(cerere.email(), cerere.parola());
        return new UtilizatorDTO(utilizator.getIdUtilizator(), utilizator.getNumeComplet(),
                utilizator.getEmail().getAdresa(), rol(utilizator));
    }

    private String rol(Utilizator utilizator) {
        if (utilizator instanceof Angajat angajat) {
            return tipAngajatRepository.findById(angajat.getIdTipAngajat()).map(TipAngajat::getDenumire)
                    .orElse("Angajat");
        }
        return "Client";
    }
}
