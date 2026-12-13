package ro.dam.salafitness.application.rest;

import org.springframework.http.ResponseEntity;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

/** Raspunsul standard pentru o resursa noua: 201 Created, cu adresa ei in antetul Location. */
public final class Raspunsuri {

    private Raspunsuri() {
    }

    public static <T> ResponseEntity<T> creat(Object id, T corp) {
        return ResponseEntity.created(ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}")
                .buildAndExpand(id).toUri()).body(corp);
    }
}
