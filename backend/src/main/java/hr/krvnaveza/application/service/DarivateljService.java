package hr.krvnaveza.application.service;

import hr.krvnaveza.domain.dto.PostavkeObavijestiResponse;
import hr.krvnaveza.domain.dto.PostavkeObavijestiRequest;
import hr.krvnaveza.domain.dto.ProfilRequest;
import hr.krvnaveza.domain.dto.ProfilResponse;
import hr.krvnaveza.domain.enums.Uloga;
import hr.krvnaveza.domain.model.Darivatelj;
import hr.krvnaveza.domain.model.Korisnik;
import hr.krvnaveza.repository.DarivateljRepository;
import hr.krvnaveza.repository.KorisnikRepository;
import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
@PreAuthorize("hasRole('DONOR')")
public class DarivateljService {
    private final DarivateljRepository darivateljRepository;
    private final KorisnikRepository korisnikRepository;

    public DarivateljService(DarivateljRepository darivateljRepository, KorisnikRepository korisnikRepository) {
        this.darivateljRepository = darivateljRepository;
        this.korisnikRepository = korisnikRepository;
    }

    private void provjeriKorisnika(Korisnik korisnik){
        if (!korisnik.isAktivan() || korisnik.isAnonimiziran() || korisnik.getUloga() != Uloga.DONOR){
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Korisnik nema pristup profilu darivatelja.");
        }
    }

    private boolean nijePrazno(String val){
        return val != null && !val.isBlank();
    }

    private ProfilResponse mapirajProfil(Darivatelj darivatelj){
        Korisnik korisnik = darivatelj.getKorisnik();
        boolean profilPotpun = nijePrazno(korisnik.getIme()) && nijePrazno(korisnik.getPrezime()) && korisnik.getDatumRodenja() != null
                && korisnik.getSpol() != null && nijePrazno(korisnik.getMjestoStanovanja()) && nijePrazno(korisnik.getBrojTelefona());

        return new ProfilResponse(
                korisnik.getUserId(),
                korisnik.getEmail(),
                korisnik.getIme(),
                korisnik.getPrezime(),
                korisnik.getDatumRodenja(),
                korisnik.getSpol(),
                korisnik.getMjestoStanovanja(),
                korisnik.getBrojTelefona(),
                darivatelj.getKrvnaGrupa(),
                darivatelj.isKrvnaGrupaPotvrdena(),
                darivatelj.getLatitude(),
                darivatelj.getLongitude(),
                profilPotpun
        );
    }

    private PostavkeObavijestiResponse mapirajPostavke(Darivatelj darivatelj){
        return new PostavkeObavijestiResponse(
                darivatelj.isObavijestiSMS(),
                darivatelj.isObavijestiEmail(),
                darivatelj.getMaksimalnaUdaljenostKm()
        );
    }

    private Darivatelj pronadiDarivatelja(Long userId) {
        Darivatelj darivatelj = darivateljRepository.findById(userId).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Profil darivatelja nije pronađen."));

        provjeriKorisnika(darivatelj.getKorisnik());
        return darivatelj;
    }

    private Korisnik zakljucajKorisnika(Long userId){
        Korisnik korisnik = korisnikRepository.findByIdForUpdate(userId).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Korisnik nije pronađen."));
        provjeriKorisnika(korisnik);
        return korisnik;
    }

    @Transactional
    public ProfilResponse dohvatiProfil(Long userId){
        Darivatelj darivatelj = pronadiDarivatelja(userId);
        return mapirajProfil(darivatelj);
    }

    public ProfilResponse azurirajProfil(Long userId, ProfilRequest req){
        Korisnik korisnik = zakljucajKorisnika(userId);
        Darivatelj darivatelj = pronadiDarivatelja(userId);

        try {
            darivatelj.setKrvnaGrupa(req.krvnaGrupa());
        } catch (IllegalStateException e){
            throw new ResponseStatusException(HttpStatus.CONFLICT, e.getMessage());
        }
        try {
            darivatelj.azurirajLokaciju(req.latitude(), req.longitude());
        } catch (IllegalStateException e){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
        korisnik.azurirajProfil(
                req.ime().trim(),
                req.prezime().trim(),
                req.datumRodenja(),
                req.spol(),
                req.mjestoStanovanja().trim(),
                req.brojTelefona()
        );

        return mapirajProfil(darivatelj);
    }

    @Transactional
    public PostavkeObavijestiResponse dohvatiPostavke(Long userId){
        Darivatelj darivatelj = pronadiDarivatelja(userId);
        return mapirajPostavke(darivatelj);
    }

    public PostavkeObavijestiResponse azurirajPostavke(Long userId, PostavkeObavijestiRequest req){
        Korisnik korisnik = zakljucajKorisnika(userId);
        Darivatelj darivatelj = pronadiDarivatelja(userId);
        if(Boolean.TRUE.equals(req.sms()) && !nijePrazno(korisnik.getBrojTelefona())){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Za SMS obavijesti potrebno je unijeti telefon.");
        }

        if (Boolean.TRUE.equals(req.email()) && !nijePrazno(korisnik.getEmail())){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Za e-mail obavijesti potrebno je unijeti e-mail.");
        }

        darivatelj.azurirajPostavkeObavijesti(
                req.sms(),
                req.email(),
                req.maksimalnaUdaljenostKm()
        );

        return mapirajPostavke(darivatelj);
    }


}
