package hr.krvnaveza.application.service;

import hr.krvnaveza.domain.dto.ZahtjevZaUloguResponse;
import hr.krvnaveza.domain.enums.Uloga;
import hr.krvnaveza.domain.model.Korisnik;
import hr.krvnaveza.domain.model.ZahtjevZaUlogu;
import hr.krvnaveza.repository.KorisnikRepository;
import hr.krvnaveza.repository.ZahtjevZaUloguRepository;
import jakarta.transaction.Transactional;
import org.apache.coyote.Response;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class ZahtjevZaUloguService {
    private final KorisnikRepository korisnikRepository;
    private final ZahtjevZaUloguRepository zahtjevZaUloguRepository;

    public ZahtjevZaUloguService(KorisnikRepository korisnikRepository, ZahtjevZaUloguRepository zahtjevZaUloguRepository){
        this.korisnikRepository = korisnikRepository;
        this.zahtjevZaUloguRepository = zahtjevZaUloguRepository;
    }

    @PreAuthorize("hasRole('DONOR')")
    public ZahtjevZaUloguResponse podnesiZahtjev(Long userId, Uloga trazenaUloga){
        if (trazenaUloga != Uloga.STAFF && trazenaUloga != Uloga.ORGANIZER) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nije moguće zatražiti tu ulogu.");
        }

        Korisnik korisnik = korisnikRepository.findByIdForUpdate(userId).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Korisnik nije pronađen."));

        if (!korisnik.isAktivan() || korisnik.isAnonimiziran() || korisnik.getUloga() != Uloga.DONOR) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Korisnik ne može podnijeti zahtjev.");
        }

        if (zahtjevZaUloguRepository.existsByKorisnik_UserId(userId)){
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Već postoji zahtjev koji čeka odobrenje.");
        }

        ZahtjevZaUlogu zahtjevZaUlogu = zahtjevZaUloguRepository.save(
                new ZahtjevZaUlogu(korisnik, trazenaUloga)
        );

        return new ZahtjevZaUloguResponse(
                zahtjevZaUlogu.getId(),
                korisnik.getUserId(),
                korisnik.getIme(),
                korisnik.getPrezime(),
                korisnik.getEmail(),
                zahtjevZaUlogu.getTrazenaUloga()
        );
    }
}
