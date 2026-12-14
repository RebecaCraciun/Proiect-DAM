package ro.dam.salafitness.security;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.dam.salafitness.domain.model.entity.Angajat;
import ro.dam.salafitness.domain.model.entity.TipAngajat;
import ro.dam.salafitness.domain.model.entity.Utilizator;
import ro.dam.salafitness.domain.model.enums.RolAngajat;
import ro.dam.salafitness.domain.model.vo.Email;
import ro.dam.salafitness.infrastructure.repositories.TipAngajatRepository;
import ro.dam.salafitness.infrastructure.repositories.UtilizatorRepository;

/**
 * Conturile vin din tabela utilizator: numele de utilizator este emailul, parola este hash-ul BCrypt (RV03).
 */
@Service
public class UtilizatorDetailsService implements UserDetailsService {

    private final UtilizatorRepository utilizatorRepository;
    private final TipAngajatRepository tipAngajatRepository;

    public UtilizatorDetailsService(UtilizatorRepository utilizatorRepository,
                                    TipAngajatRepository tipAngajatRepository) {
        this.utilizatorRepository = utilizatorRepository;
        this.tipAngajatRepository = tipAngajatRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String email) {
        Utilizator u = utilizatorRepository.findByEmailAdresa(Email.of(email).getAdresa())
                .orElseThrow(() -> new UsernameNotFoundException("Email sau parola incorecte"));
        if (u instanceof Angajat angajat) {
            RolAngajat rol = tipAngajatRepository.findById(angajat.getIdTipAngajat())
                    .map(TipAngajat::getDenumire)
                    .flatMap(RolAngajat::dinDenumire)
                    .orElse(null);
            return UtilizatorAutentificat.angajat(u.getIdUtilizator(), u.getEmail().getAdresa(), u.getParola(),
                    u.getNumeComplet(), rol);
        }
        return UtilizatorAutentificat.client(u.getIdUtilizator(), u.getEmail().getAdresa(), u.getParola(),
                u.getNumeComplet());
    }
}
