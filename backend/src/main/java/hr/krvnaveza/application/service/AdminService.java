package hr.krvnaveza.application.service;

import hr.krvnaveza.domain.dto.*;
import hr.krvnaveza.domain.enums.Uloga;
import hr.krvnaveza.domain.model.*;
import hr.krvnaveza.repository.*;
import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional
@PreAuthorize("hasRole('ADMIN')")
public class AdminService {
    private final KorisnikRepository korisnikRepository;
    private final ZahtjevZaUloguRepository zahtjevZaUloguRepository;
    private final DjelatnikCentraRepository djelatnikCentraRepository;
    private final OrganizatorRepository organizatorRepository;
    private final CentarRepository centarRepository;
    private final KonstantaRepository konstantaRepository;
    private final KonstantaService konstantaService;

    public AdminService(KorisnikRepository korisnikRepository, ZahtjevZaUloguRepository zahtjevZaUloguRepository, DjelatnikCentraRepository djelatnikCentraRepository, OrganizatorRepository organizatorRepository, CentarRepository centarRepository, KorisnikService korisnikService, KonstantaRepository konstantaRepository, KonstantaService konstantaService) {
        this.korisnikRepository = korisnikRepository;
        this.zahtjevZaUloguRepository = zahtjevZaUloguRepository;
        this.djelatnikCentraRepository = djelatnikCentraRepository;
        this.organizatorRepository = organizatorRepository;
        this.centarRepository = centarRepository;
        this.konstantaRepository = konstantaRepository;
        this.konstantaService = konstantaService;
    }

    private KorisnikResponse mapirajKorisnika(Korisnik korisnik) {
        return new KorisnikResponse(
                korisnik.getUserId(),
                korisnik.getEmail(),
                korisnik.getIme(),
                korisnik.getPrezime(),
                korisnik.getUloga(),
                korisnik.isAktivan()
        );
    }

    private ZahtjevZaUloguResponse mapirajZahtjev(ZahtjevZaUlogu zahtjev){
        Korisnik korisnik = zahtjev.getKorisnik();

        return new ZahtjevZaUloguResponse(
                zahtjev.getId(),
                korisnik.getUserId(),
                korisnik.getIme(),
                korisnik.getPrezime(),
                korisnik.getEmail(),
                zahtjev.getTrazenaUloga()
        );
    }

    private Korisnik pronadiKorisnika(Long id){
        return korisnikRepository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Korisnik nije pronađen."));
    }

    private ZahtjevZaUlogu pronadiZahtjev(Long id){
        return zahtjevZaUloguRepository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Zahtjev nije pronađen."));
    }

    private void dodijeliDjelatnika(Korisnik korisnik, Integer centerId){
        if (centerId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Djelatniku je potrebno dodijeliti centar.");
        }

        Centar centar = centarRepository.findById(centerId).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Transfuzijski centar nije pronađen."));

        DjelatnikCentra djelatnik = djelatnikCentraRepository.findById(korisnik.getUserId()).orElse(null);

        if (djelatnik == null) {
            djelatnikCentraRepository.save(new DjelatnikCentra(korisnik, centar));
        }
        else {
            djelatnik.promijeniCentar(centar);
        }

        korisnik.setUloga(Uloga.STAFF);
    }

    private void dodijeliOrganizatora(Korisnik korisnik, String nazivOrganizacije){
        if (nazivOrganizacije == null || nazivOrganizacije.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Naziv organizacije je obavezan.");
        }

        Organizator organizator = organizatorRepository.findById(korisnik.getUserId()).orElse(null);

        if (organizator == null){
            organizatorRepository.save(new Organizator(korisnik, nazivOrganizacije.trim()));
        }
        else {
            organizator.setNazivOrganizacije(nazivOrganizacije.trim());
        }

        korisnik.setUloga(Uloga.ORGANIZER);
    }

    private void validirajCentar(CentarRequest req){
        if (req.naziv() == null || req.naziv().isBlank() || req.adresa() == null || req.adresa().isBlank()){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Naziv i adresa centra su obavezni.");
        }

        if (req.latitude() == null || !Double.isFinite(req.latitude()) || req.latitude()<-90 || req.latitude()>90){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Neispravna geografska širina.");
        }

        if (req.longitude() == null ||!Double.isFinite(req.longitude()) || req.longitude()<-180 || req.longitude()>180){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Neispravna goegrafska dužina.");
        }
    }

    private CentarResponse mapirajCentar(Centar centar){
        return new CentarResponse(
                centar.getCenterId(),
                centar.getNaziv(),
                centar.getAdresa(),
                centar.getLatitude(),
                centar.getLongitude()
        );
    }

    @Transactional
    public List<KorisnikResponse> dohvatiKorisnike(){
        return  korisnikRepository.findAll().stream().map(this::mapirajKorisnika).toList();
    }

    @Transactional
    public KorisnikResponse dohvatiKorisnika(Long id){
        return mapirajKorisnika(pronadiKorisnika(id));
    }

    @Transactional
    public List<ZahtjevZaUloguResponse> dohvatiZahtjeve(){
        return zahtjevZaUloguRepository.findAll().stream().map(this::mapirajZahtjev).toList();
    }

    public KorisnikResponse odobriZahtjev(Long zahtjevId, OdobriUloguRequest req) {
        ZahtjevZaUlogu zahtjev = pronadiZahtjev(zahtjevId);

        Korisnik korisnik = korisnikRepository.findByIdForUpdate(zahtjev.getKorisnik().getUserId()).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Korisnik nije pronađen."));

        if (!korisnik.isAktivan() || korisnik.isAnonimiziran()){
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Korisnički račun nije aktivan.");
        }

        if (korisnik.getUloga() != Uloga.DONOR){
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Korisnik više nema ulogu darivatelja.");
        }

        switch(zahtjev.getTrazenaUloga()) {
            case STAFF -> dodijeliDjelatnika(korisnik, req.centerId());
            case ORGANIZER -> dodijeliOrganizatora(korisnik, req.nazivOrganizacije());
            default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nedopuštena uloga.");
        }

        zahtjevZaUloguRepository.delete(zahtjev);
        return mapirajKorisnika(korisnik);
    }

    public void odbijZahtjev(Long zahtjevId){
        ZahtjevZaUlogu zahtjev = pronadiZahtjev(zahtjevId);
        korisnikRepository.findByIdForUpdate(zahtjev.getKorisnik().getUserId()).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Korisnik nije pronađen."));
        zahtjevZaUloguRepository.delete(zahtjev);
    }

    public KorisnikResponse promijeniAktivnost(Long userId, Long adminId, Boolean aktivan){
        if (aktivan == null){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Potrebno je navesti status aktivnosti računa.");
        }

        Korisnik korisnik = korisnikRepository.findByIdForUpdate(userId).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Korisnik nije pronađen."));

        if (korisnik.getUserId().equals(adminId)){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Ne možete mijenjati aktivnost vlastitog računa.");
        }

        if (korisnik.getUloga() == Uloga.ADMIN){
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Ne možete mijenjati aktivnost drugog administratorskog računa.");
        }

        if (korisnik.isAnonimiziran()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Anonimizirani račun nije moguće aktivirati.");
        }

        if (aktivan)
            korisnik.setAktivan(true);
        else
            korisnik.setAktivan(false);

        return mapirajKorisnika(korisnik);
    }

    public CentarResponse kreirajCentar(CentarRequest req){
        validirajCentar(req);
        Centar centar = new Centar(
                req.naziv().trim(),
                req.adresa().trim(),
                req.latitude(),
                req.longitude()
        );

        return mapirajCentar(centarRepository.save(centar));
    }

    public CentarResponse azurirajCentar(Integer id, CentarRequest req){
        validirajCentar(req);
        Centar centar = centarRepository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Centar nije pronađen."));

        centar.azurirajPodatke(
                req.naziv().trim(),
                req.adresa().trim(),
                req.latitude(),
                req.longitude()
        );

        return mapirajCentar(centar);
    }

    private void postaviKonstantu(String key, Integer val){
        if(val==null || val <= 0){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Vrijednost mora biti pozitivna: "+key);
        }
        Konstanta konstanta = konstantaRepository.findById(key).orElseThrow(() ->
                new IllegalStateException("Nedostaje konstanta: "+key));
        konstanta.setVal(String.valueOf(val));
    }

    @Transactional
    public PravilaPodobnostiDto dohvatiPravilaPodobnosti(){
        return new PravilaPodobnostiDto(
                konstantaService.dohvatiInt("MIN_INTERVAL_DAYS_MALE"),
                konstantaService.dohvatiInt("MIN_INTERVAL_DAYS_FEMALE"),
                konstantaService.dohvatiInt("MAX_DONATIONS_PER_YEAR_MALE"),
                konstantaService.dohvatiInt("MAX_DONATIONS_PER_YEAR_FEMALE")
        );
    }

    public PravilaPodobnostiDto azurirajPravilaPodobnosti(PravilaPodobnostiDto req){
        postaviKonstantu("MIN_INTERVAL_DAYS_MALE", req.minRazmakMuskarci());
        postaviKonstantu("MIN_INTERVAL_DAYS_FEMALE", req.minRazmakZene());
        postaviKonstantu("MAX_DONATIONS_PER_YEAR_MALE", req.maxDarivanjeMuskarci());
        postaviKonstantu("MAX_DONATIONS_PER_YEAR_FEMALE", req.maxDarivanjeZene());
        return dohvatiPravilaPodobnosti();
    }


}
