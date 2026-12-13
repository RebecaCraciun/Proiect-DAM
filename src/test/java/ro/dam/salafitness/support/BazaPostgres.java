package ro.dam.salafitness.support;

import org.springframework.core.env.StandardEnvironment;
import org.springframework.core.io.support.ResourcePropertySource;

import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Verifica daca baza de test din application-pg.properties raspunde. Testele pe PostgreSQL sunt sarite (nu picate)
 * pe calculatoarele unde baza nu exista, ca mvn test sa functioneze oriunde.
 */
public final class BazaPostgres {

    private BazaPostgres() {
    }

    public static boolean esteDisponibila() throws IOException {
        StandardEnvironment mediu = new StandardEnvironment();
        mediu.getPropertySources().addLast(new ResourcePropertySource("classpath:application-pg.properties"));
        DriverManager.setLoginTimeout(3);
        try (Connection conexiune = DriverManager.getConnection(
                mediu.getRequiredProperty("spring.datasource.url"),
                mediu.getRequiredProperty("spring.datasource.username"),
                mediu.getRequiredProperty("spring.datasource.password"))) {
            return conexiune.isValid(3);
        } catch (SQLException e) {
            System.err.println("Testele pe PostgreSQL sunt sarite: " + e.getMessage());
            return false;
        }
    }
}
