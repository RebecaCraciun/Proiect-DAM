package ro.dam.salafitness.infrastructure.repositories;

import org.springframework.data.rest.core.annotation.RestResource;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ro.dam.salafitness.domain.model.entity.Produs;

import java.util.Optional;

@RepositoryRestResource(path = "produse", collectionResourceRel = "produse")
public interface ProdusRepository extends JpaRepository<Produs, Integer> {

    /** UC14: blocheaza produsul pana la scaderea stocului (RC08). */
    @RestResource(exported = false) // blocheaza randul: doar pentru VanzareWorkflowService
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Produs p where p.idProdus = :id")
    Optional<Produs> findByIdPentruVanzare(@Param("id") Integer id);
}
