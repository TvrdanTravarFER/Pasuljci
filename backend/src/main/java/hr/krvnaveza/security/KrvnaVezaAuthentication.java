package hr.krvnaveza.security;

import org.jspecify.annotations.Nullable;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.List;

public class KrvnaVezaAuthentication extends AbstractAuthenticationToken {
    private final PrijavljeniKorisnik korisnik;

    public KrvnaVezaAuthentication(PrijavljeniKorisnik korisnik){
        super(List.of(new SimpleGrantedAuthority("ROLE_" + korisnik.uloga().name())));
        this.korisnik = korisnik;
        super.setAuthenticated(true);
    }

    @Override
    public Object getCredentials() {
        return "";
    }

    @Override
    public PrijavljeniKorisnik getPrincipal() {
        return korisnik;
    }

    @Override
    public String getName(){
        return korisnik.userId().toString();
    }
}
