package ro.dam.salafitness.security;

import jakarta.servlet.DispatcherType;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * HTTP Basic peste conturile din baza de date. WebSecurityConfigurerAdapter nu mai exista din Spring Security 6;
 * inlocuitorul lui este bean-ul SecurityFilterChain. Rolurile cerute de fiecare operatie sunt scrise langa ea,
 * in controllere, cu @PreAuthorize.
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    /**
     * Singurul mecanism de autentificare. Ca bean, inlocuieste provider-ul implicit al Spring, care altfel ar fi
     * incercat si el parola, cu alt PasswordEncoder.
     */
    @Bean
    public AuthenticationProvider authenticationProvider(UtilizatorDetailsService utilizatori,
                                                         PasswordEncoder passwordEncoder) {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(passwordEncoder);
        provider.setUserDetailsService(utilizatori);
        return provider;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        return http
                .authorizeHttpRequests(cereri -> cereri
                        .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                        .requestMatchers(HttpMethod.POST, "/rest/service/autentificare").permitAll()
                        .anyRequest().authenticated())
                .httpBasic(Customizer.withDefaults())
                // API fara sesiune si fara cookie-uri: fiecare cerere isi trimite credentialele, deci CSRF nu se aplica
                .sessionManagement(sesiune -> sesiune.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .csrf(AbstractHttpConfigurer::disable)
                .build();
    }
}
