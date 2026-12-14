package ro.dam.salafitness.application.dtos;

import org.springframework.stereotype.Component;
import ro.dam.salafitness.application.ClientWorkflowService.AchizitieAbonament;
import ro.dam.salafitness.application.ClientWorkflowService.SituatieClient;
import ro.dam.salafitness.domain.model.entity.AbonamentClient;
import ro.dam.salafitness.domain.model.entity.AccesSala;
import ro.dam.salafitness.domain.model.entity.Angajat;
import ro.dam.salafitness.domain.model.entity.ClasaFitness;
import ro.dam.salafitness.domain.model.entity.Client;
import ro.dam.salafitness.domain.model.entity.Echipament;
import ro.dam.salafitness.domain.model.entity.FeedbackClient;
import ro.dam.salafitness.domain.model.entity.LinieVanzare;
import ro.dam.salafitness.domain.model.entity.MentenantaEchipament;
import ro.dam.salafitness.domain.model.entity.Plata;
import ro.dam.salafitness.domain.model.entity.PontajAngajat;
import ro.dam.salafitness.domain.model.entity.Produs;
import ro.dam.salafitness.domain.model.entity.ProgramClasa;
import ro.dam.salafitness.domain.model.entity.RezervareClasa;
import ro.dam.salafitness.domain.model.entity.SalariuIstoric;
import ro.dam.salafitness.domain.model.entity.SedintaPT;
import ro.dam.salafitness.domain.model.entity.TipAbonament;
import ro.dam.salafitness.domain.model.entity.Vanzare;
import ro.dam.salafitness.services.rules.ProtectiaDatelorService.DateContact;

import java.time.YearMonth;

/**
 * Conversia entitate -> DTO. Se apeleaza in interiorul unei tranzactii, pentru ca relatiile agregatelor sunt LAZY,
 * iar open-in-view este dezactivat.
 */
@Component
public class DTOFactory {

    public ClientSumarDTO clientSumar(Client c) {
        return new ClientSumarDTO(c.getIdUtilizator(), c.getNume(), c.getPrenume(), c.getEmail().getAdresa(),
                c.getTipAbonament());
    }

    /** contact vine din ProtectiaDatelorService, care decide daca datele sunt mascate (RB07). */
    public ClientDTO client(Client c, DateContact contact) {
        return new ClientDTO(c.getIdUtilizator(), c.getNume(), c.getPrenume(), c.getEmail().getAdresa(),
                contact.telefon(), contact.contactUrgenta(), contact.mascat(), c.getPreferinteFitness(),
                c.getTipAbonament(), c.getDataInregistrare(),
                c.getAbonamente().stream().map(this::abonament).toList(),
                c.getFeedbackuri().stream().map(this::feedback).toList());
    }

    public AbonamentDTO abonament(AbonamentClient a) {
        return new AbonamentDTO(a.getIdAbonamentClient(), a.getIdTipAbonament(), a.getPerioada().getDataInceput(),
                a.getPerioada().getDataSfarsit(), a.getStatus());
    }

    public FeedbackDTO feedback(FeedbackClient f) {
        return new FeedbackDTO(f.getIdFeedback(), f.getRating(), f.getComentariu(), f.getDataFeedback());
    }

    public PlataDTO plata(Plata p) {
        return new PlataDTO(p.getIdPlata(), p.getIdClient(), p.getIdAngajat(), p.getSuma().getValoare(),
                p.getMetodaPlata(), p.getDataPlata());
    }

    public AchizitieAbonamentDTO achizitie(AchizitieAbonament a) {
        return new AchizitieAbonamentDTO(a.plata().getIdClient(), abonament(a.abonament()), plata(a.plata()));
    }

    public SituatieClientDTO situatie(SituatieClient s) {
        return new SituatieClientDTO(s.idClient(), s.numeComplet(), s.tipAbonament(),
                s.abonamentCurent() == null ? null : abonament(s.abonamentCurent()), s.zileRamase(),
                s.plati().stream().map(this::plata).toList());
    }

    public TipAbonamentDTO tipAbonament(TipAbonament t) {
        return new TipAbonamentDTO(t.getIdTipAbonament(), t.getDenumire(), t.getDurataZile(), t.getPret().getValoare());
    }

    public ProdusDTO produs(Produs p) {
        return new ProdusDTO(p.getIdProdus(), p.getDenumire(), p.getCategorie(), p.getPret().getValoare(),
                p.getStocCurent());
    }

    public EchipamentDTO echipament(Echipament e) {
        return new EchipamentDTO(e.getIdEchipament(), e.getDenumire(), e.getDataAchizitie(), e.getStareUzura(),
                e.getLocatieInSala(), e.costTotalMentenanta().getValoare(),
                e.getInterventii().stream().map(this::mentenanta).toList());
    }

    public MentenantaDTO mentenanta(MentenantaEchipament m) {
        return new MentenantaDTO(m.getIdMentenanta(), m.getDataVerificare(), m.getDescriereProblema(),
                m.getCost().getValoare(), m.getIdAngajatResponsabil());
    }

    public ClasaFitnessDTO clasa(ClasaFitness c) {
        return new ClasaFitnessDTO(c.getIdClasa(), c.getDenumire(), c.getIdAntrenor(), c.getCapacitateMaxima(),
                c.getDescriere(), c.getSesiuni().stream().map(this::sesiune).toList());
    }

    public SesiuneDTO sesiune(ProgramClasa s) {
        return new SesiuneDTO(s.getIdProgram(), s.getClasa().getIdClasa(), s.getInterval().getInceput(),
                s.getInterval().getSfarsit(), s.getSalaStudio(), s.locuriOcupate(), s.locuriDisponibile());
    }

    public RezervareDTO rezervare(RezervareClasa r) {
        return new RezervareDTO(r.getIdRezervare(), r.getProgram().getIdProgram(), r.getIdClient(), r.getStatus(),
                r.getDataRezervare());
    }

    public SedintaPTDTO sedintaPT(SedintaPT s) {
        return new SedintaPTDTO(s.getIdSedinta(), s.getIdAntrenor(), s.getIdClient(), s.getDataOra(), s.getStatus(),
                s.getNoteAntrenor());
    }

    public AccesSalaDTO acces(AccesSala a) {
        return new AccesSalaDTO(a.getIdAcces(), a.getIdUtilizator(), a.getDataOraIntrare(), a.getDataOraIesire(),
                a.getStatusAcces());
    }

    public AngajatDTO angajat(Angajat a) {
        return new AngajatDTO(a.getIdUtilizator(), a.getNume(), a.getPrenume(), a.getEmail().getAdresa(),
                a.getTelefon() == null ? null : a.getTelefon().getNumar(), a.getIdTipAngajat(), a.getFunctie(),
                a.getSalariu().getValoare(), a.getDataAngajarii(), a.getProgramLucru());
    }

    public PontajDTO pontaj(PontajAngajat p) {
        return new PontajDTO(p.getIdPontaj(), p.getAngajat().getIdUtilizator(), p.getCheckIn(), p.getCheckOut(),
                p.getOreLucrate());
    }

    public SalariuDTO salariu(SalariuIstoric s) {
        return new SalariuDTO(s.getIdPlata(), s.getAngajat().getIdUtilizator(), s.getSumaPlatita().getValoare(),
                YearMonth.from(s.getLunaAn()), s.getStatusPlata(), s.getDataPlatii());
    }

    public VanzareDTO vanzare(Vanzare v) {
        return new VanzareDTO(v.getIdVanzare(), v.getIdClient(), v.getIdAngajat(), v.getDataVanzare(),
                v.getTotalPlata().getValoare(), v.getLinii().stream().map(this::linie).toList());
    }

    private LinieVanzareDTO linie(LinieVanzare l) {
        return new LinieVanzareDTO(l.getIdLinieVanzare(), l.getIdProdus(), l.getCantitate(),
                l.getPretUnitar().getValoare(), l.getTotalLinie().getValoare());
    }
}
