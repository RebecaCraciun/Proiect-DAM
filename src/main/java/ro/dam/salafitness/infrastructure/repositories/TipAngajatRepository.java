package ro.dam.salafitness.infrastructure.repositories;

import org.springframework.data.rest.core.annotation.RepositoryRestResource;
import org.springframework.data.jpa.repository.JpaRepository;
import ro.dam.salafitness.domain.model.entity.TipAngajat;

import java.util.Optional;

@RepositoryRestResource(path = "tipuri-angajat", collectionResourceRel = "tipuri-angajat")
public interface TipAngajatRepository extends JpaRepository<TipAngajat, Integer> {

    Optional<TipAngajat> findByDenumireIgnoreCase(String denumire);
}
