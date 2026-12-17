package hr.krvnaveza.application.service;

import hr.krvnaveza.domain.dto.PodobnostResponse;
import hr.krvnaveza.domain.enums.Spol;
import hr.krvnaveza.domain.enums.StatusRezervacije;
import hr.krvnaveza.domain.model.Darivatelj;
import hr.krvnaveza.domain.model.Korisnik;
import hr.krvnaveza.domain.model.OdgodaDarivanja;
import hr.krvnaveza.repository.DarivateljRepository;
import hr.krvnaveza.repository.OdgodaDarivanjaRepository;
import hr.krvnaveza.repository.RezervacijaRepository;
import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.*;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class PodobnostService {
    private final DarivateljRepository darivateljRepository;
    private final RezervacijaRepository rezervacijaRepository;
    private final OdgodaDarivanjaRepository odgodaDarivanjaRepository;
    private final KonstantaService konstantaService;
    private final Clock clock;

    public PodobnostService(DarivateljRepository darivateljRepository, RezervacijaRepository rezervacijaRepository, OdgodaDarivanjaRepository odgodaDarivanjaRepository, KonstantaService konstantaService, Clock clock) {
        this.darivateljRepository = darivateljRepository;
        this.rezervacijaRepository = rezervacijaRepository;
        this.odgodaDarivanjaRepository = odgodaDarivanjaRepository;
        this.konstantaService = konstantaService;
        this.clock = clock;
    }

    private boolean nijePrazno(String val){
        return val != null && !val.isBlank();
    }

    private LocalDate lokalniDatum(OffsetDateTime datum){
        return datum.atZoneSameInstant(clock.getZone()).toLocalDate();
    }

    private LocalDate kasnijiDatum(LocalDate prvi, LocalDate drugi){
        return prvi.isAfter(drugi) ? prvi : drugi;
    }

    public boolean jePodoban(Long userId, LocalDate datum){
        if (datum == null || datum.isBefore(LocalDate.now(clock))){
            return false;
        }
        return sljedeciDatumDarivanja(userId).map(najraniji->!datum.isBefore(najraniji)).orElse(false);
    }

    private boolean rezerviranjeBlokirano(Darivatelj darivatelj){
        return darivatelj.getBlokiranDo() != null && darivatelj.getBlokiranDo().isAfter(OffsetDateTime.now(clock));
    }

    private Darivatelj pronadiDarivatelja(Long userId){
        return darivateljRepository.findById(userId).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Darivatelj nije pronađen."));
    }

    private boolean profilPotpun(Korisnik korisnik){
        return korisnik.getSpol() != null && korisnik.getDatumRodenja() != null && korisnik.getDatumRodenja().isBefore(LocalDate.now(clock))
                && nijePrazno(korisnik.getIme()) && nijePrazno(korisnik.getPrezime()) && nijePrazno(korisnik.getMjestoStanovanja())
                && nijePrazno(korisnik.getBrojTelefona());
    }

    public PodobnostResponse dohvatiPodobnost(Long userId){
        Darivatelj darivatelj = pronadiDarivatelja(userId);
        boolean potpun = profilPotpun(darivatelj.getKorisnik());
        boolean trajna = odgodaDarivanjaRepository.existsByDarivatelj_UserIdAndTrajnaTrue(userId);
        boolean blokiran = rezerviranjeBlokirano(darivatelj);
        LocalDate datum = sljedeciDatumDarivanja(userId).orElse(null);
        boolean podobanDanas = datum != null && !LocalDate.now(clock).isBefore(datum);
        String poruka;
        if(trajna){
            poruka = "Darivatelj je trajno nepodoban.";
        } else if(!potpun){
            poruka = "Potrebno je dovršiti profil.";
        } else if (blokiran){
            poruka = "Rezerviranje je privremeno blokirano.";
        } else if (podobanDanas){
            poruka = "Prema evidenciji možete rezervirati darivanje.";
        } else {
            poruka = "Darivanje je moguće od: " + datum;
        }

        return new PodobnostResponse(
                podobanDanas,
                trajna,
                datum,
                blokiran,
                blokiran ? darivatelj.getBlokiranDo() : null,
                potpun,
                poruka
        );
    }

    public Optional<LocalDate> sljedeciDatumDarivanja(Long userId){
        Darivatelj darivatelj = pronadiDarivatelja(userId);
        if (odgodaDarivanjaRepository.existsByDarivatelj_UserIdAndTrajnaTrue(userId)){
            return Optional.empty();
        }
        if (!profilPotpun(darivatelj.getKorisnik())){
            return Optional.empty();
        }

        Spol spol = darivatelj.getKorisnik().getSpol();
        int minRazmak = konstantaService.dohvatiInt(spol == Spol.M ? "MIN_INTERVAL_DAYS_MALE" : "MIN_INTERVAL_DAYS_FEMALE");
        int maxDonacija = konstantaService.dohvatiInt(spol == Spol.M ? "MAX_DONATIONS_PER_YEAR_MALE" : "MAX_DONATIONS_PER_YEAR_FEMALE");
        LocalDate najranijiDatum = LocalDate.now(clock);
        List<LocalDate> darivanja = rezervacijaRepository.dohvatiDatumeDarivanja(userId, StatusRezervacije.FINISHED).stream()
                .map(this::lokalniDatum).sorted().toList();

        if(!darivanja.isEmpty()) {
            LocalDate zadnjeDarivanje = darivanja.getLast();
            najranijiDatum = kasnijiDatum(najranijiDatum, zadnjeDarivanje.plusDays(minRazmak));
        }
        if(darivanja.size()>= maxDonacija){
            int idx = darivanja.size() - maxDonacija;
            LocalDate ogranicavajuceDarivanje = darivanja.get(idx);
            najranijiDatum = kasnijiDatum(najranijiDatum, ogranicavajuceDarivanje.plusYears(1));
        }
        List<OdgodaDarivanja> odgode = odgodaDarivanjaRepository.findByDarivatelj_UserIdAndTrajnaFalse(userId);
        for(OdgodaDarivanja odgoda : odgode){
            if(odgoda.getVrijediDo() != null && odgoda.getVrijediDo().isAfter(OffsetDateTime.now(clock))){
                ZonedDateTime krajOdgode = odgoda.getVrijediDo().atZoneSameInstant(clock.getZone());
                LocalDate datum = krajOdgode.toLocalDate();
                if(!krajOdgode.toLocalTime().equals(LocalTime.MIDNIGHT)) {
                    datum = datum.plusDays(1);
                }
                najranijiDatum = kasnijiDatum(najranijiDatum, datum);
            }
        }

        return Optional.of(najranijiDatum);
    }

    public void provjeriPodobnost(Long userId, LocalDate datum){
        Darivatelj darivatelj = pronadiDarivatelja(userId);
        if(!profilPotpun(darivatelj.getKorisnik())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Potrebno je dovršiti profil darivatelja.");
        }
        if(datum == null || datum.isBefore(LocalDate.now(clock))){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Datum darivanja nije valjan.");
        }
        if(odgodaDarivanjaRepository.existsByDarivatelj_UserIdAndTrajnaTrue(userId)){
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Darivatelj je trajno nepodoban.");
        }
        if(rezerviranjeBlokirano(darivatelj)){
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Rezerviranje je privremeno blokirano do: " + darivatelj.getBlokiranDo());
        }
        LocalDate sljedeci = sljedeciDatumDarivanja(userId).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.CONFLICT, "Darivanje trenutno nije moguće."));
        if (datum.isBefore(sljedeci)){
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Darivanje je moguće od: " + sljedeci);
        }
    }

}
