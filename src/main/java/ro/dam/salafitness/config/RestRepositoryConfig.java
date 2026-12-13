package ro.dam.salafitness.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.rest.core.config.RepositoryRestConfiguration;
import org.springframework.data.rest.webmvc.config.RepositoryRestConfigurer;
import org.springframework.http.HttpMethod;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import ro.dam.salafitness.domain.model.entity.Produs;
import ro.dam.salafitness.domain.model.entity.TipAbonament;
import ro.dam.salafitness.domain.model.entity.TipAngajat;

/**
 * Spring Data REST (/data): nomenclatoarele, doar pentru citire. Scrierile trec numai prin servicii, altfel ar ocoli
 * validarea, rolurile si auditul de business (RB04).
 */
@Configuration
public class RestRepositoryConfig implements RepositoryRestConfigurer {

    private static final HttpMethod[] SCRIERI = {HttpMethod.POST, HttpMethod.PUT, HttpMethod.PATCH, HttpMethod.DELETE};

    @Override
    public void configureRepositoryRestConfiguration(RepositoryRestConfiguration config, CorsRegistry cors) {
        config.exposeIdsFor(Produs.class, TipAbonament.class, TipAngajat.class);
        config.getExposureConfiguration()
                .withCollectionExposure((tip, metode) -> metode.disable(SCRIERI))
                .withItemExposure((tip, metode) -> metode.disable(SCRIERI));
    }
}
