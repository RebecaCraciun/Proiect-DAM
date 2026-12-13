package ro.dam.salafitness.security;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import ro.dam.salafitness.domain.model.enums.RolAngajat;

import java.util.Collection;
import java.util.List;

/**
 * Utilizatorul care face cererea (UserDetails). Id-ul lui ajunge in servicii ca actor al operatiei (RB04),
 * deci nu se cere niciodata in corpul cererii.
 * Roluri: CLIENT sau ANGAJAT plus rolul din tip_angajat (MANAGER, RECEPTIONER, ANTRENOR, TEHNIC, FEMEIE_DE_SERVICIU).
 */
public class UtilizatorAutentificat implements UserDetails {

    private final Integer id;
    private final String email;
    private final String parolaHash;
    private final String numeComplet;
    private final List<GrantedAuthority> autoritati;

    private UtilizatorAutentificat(Integer id, String email, String parolaHash, String numeComplet,
                                   List<GrantedAuthority> autoritati) {
        this.id = id;
        this.email = email;
        this.parolaHash = parolaHash;
        this.numeComplet = numeComplet;
        this.autoritati = autoritati;
    }

    static UtilizatorAutentificat client(Integer id, String email, String parolaHash, String numeComplet) {
        return new UtilizatorAutentificat(id, email, parolaHash, numeComplet, List.of(rol("CLIENT")));
    }

    static UtilizatorAutentificat angajat(Integer id, String email, String parolaHash, String numeComplet,
                                          RolAngajat rolAngajat) {
        return new UtilizatorAutentificat(id, email, parolaHash, numeComplet,
                rolAngajat == null ? List.of(rol("ANGAJAT")) : List.of(rol("ANGAJAT"), rol(rolAngajat.name())));
    }

    private static GrantedAuthority rol(String nume) {
        return new SimpleGrantedAuthority("ROLE_" + nume);
    }

    public Integer getId() {
        return id;
    }

    public String getNumeComplet() {
        return numeComplet;
    }

    public boolean areRol(String rol) {
        return autoritati.contains(rol(rol));
    }

    @Override
    public String getUsername() {
        return email;
    }

    @Override
    public String getPassword() {
        return parolaHash;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return autoritati;
    }

    @Override
    public String toString() {
        return "UtilizatorAutentificat[id=" + id + ", autoritati=" + autoritati + "]";
    }
}
