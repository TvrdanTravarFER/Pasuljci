package hr.krvnaveza.security;

import hr.krvnaveza.application.service.KorisnikService;
import hr.krvnaveza.domain.model.Korisnik;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

@Component
public class GoogleJwtAuthenticationConverter implements Converter<Jwt, AbstractAuthenticationToken> {
    private final KorisnikService korisnikService;

    public GoogleJwtAuthenticationConverter(KorisnikService korisnikService){
        this.korisnikService = korisnikService;
    }

    @Override
    public AbstractAuthenticationToken convert(Jwt jwt){
        String subject = jwt.getSubject();
        String email = jwt.getClaimAsString("email");
        String ime = jwt.getClaimAsString("given_name");
        String prezime = jwt.getClaimAsString("family_name");
        if (email == null || email.isBlank()){
            throw new OAuth2AuthenticationException(new OAuth2Error(
                    "invalid_token",
                    "Nedostaje e-mail adresa.",
                    null
            ));
        }
        Korisnik korisnik;

        try{
            korisnik = korisnikService.pronadiIliRegistriraj(
                    "google", subject, email, ime, prezime
            );
        } catch(IllegalArgumentException | IllegalStateException e) {
            throw new OAuth2AuthenticationException(new OAuth2Error(
                    "invalid_token",
                    e.getMessage(),
                    null
            ));
        }

        PrijavljeniKorisnik principal = new PrijavljeniKorisnik(
                korisnik.getUserId(),
                korisnik.getEmail(),
                korisnik.getUloga()
        );

        return new KrvnaVezaAuthentication(principal);
    }
}
