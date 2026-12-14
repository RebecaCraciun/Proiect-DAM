package ro.dam.salafitness.services.computation;

import ro.dam.salafitness.services.computation.view.CostMentenantaView;

import java.util.List;

/**
 * Reguli de calcul pentru echipamente (V5).
 */
public interface EchipamenteComputationService {

    /** V5 */
    List<CostMentenantaView> costMentenantaEchipamente();
}
