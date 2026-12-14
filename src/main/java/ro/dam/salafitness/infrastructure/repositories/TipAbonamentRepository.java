package ro.dam.salafitness.infrastructure.repositories;

import org.springframework.data.rest.core.annotation.RepositoryRestResource;
import org.springframework.data.jpa.repository.JpaRepository;
import ro.dam.salafitness.domain.model.entity.TipAbonament;

import java.util.Optional;

@RepositoryRestResource(path = "tipuri-abonament", collectionResourceRel = "tipuri-abonament")
public interface TipAbonamentRepository extends JpaRepository<TipAbonament, Integer> {

    boolean existsByDenumireIgnoreCase(String denumire);

    Optional<TipAbonament> findByDenumireIgnoreCase(String denumire);
}
