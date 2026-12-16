package hr.krvnaveza.application.service;

import hr.krvnaveza.domain.model.Darivatelj;
import hr.krvnaveza.domain.model.Korisnik;
import hr.krvnaveza.repository.DarivateljRepository;
import hr.krvnaveza.repository.KorisnikRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

@Service
@Transactional
public class KorisnikService {
    private final KorisnikRepository korisnikRepository;
    private final DarivateljRepository darivateljRepository;

    public KorisnikService(KorisnikRepository korisnikRepository, DarivateljRepository darivateljRepository) {
        this.korisnikRepository = korisnikRepository;
        this.darivateljRepository = darivateljRepository;
    }

    private Korisnik registriraj(String provider, String subject, String email, String ime, String prezime) {
        if (korisnikRepository.existsByEmail(email)){
            throw new IllegalStateException("Račun s tom e-mail adresom već postoji.");
        }
        Korisnik korisnik = new Korisnik(email, provider, subject, ime!=null ? ime : "", prezime!=null ? prezime : "");
        korisnikRepository.save(korisnik);
        Darivatelj darivatelj = new Darivatelj(korisnik);
        darivateljRepository.save(darivatelj);
        return korisnik;
    }

    private Korisnik provjeriAktivnost(Korisnik korisnik){
        if(!korisnik.isAktivan() || korisnik.isAnonimiziran()) {
            throw new IllegalStateException("Korisnički račun nije aktivan.");
        }
        return korisnik;
    }

    @Transactional
    public Korisnik dohvatiKorisnika(Long id){
        return korisnikRepository.findById(id).orElseThrow(()->
                new IllegalArgumentException("Korisnik nije pronađen."));
    }

    public Korisnik pronadiIliRegistriraj(
            String provider, String subject, String email, String ime, String prezime
    ) {
        if(provider == null || provider.isBlank() || subject == null || subject.isBlank() || email == null || email.isBlank()) {
            throw new IllegalArgumentException("Nedostaju obavezni OAuth podaci.");
        }
        return korisnikRepository.findByOauthProviderAndOauthSubject(provider, subject).map(this::provjeriAktivnost).orElseGet(()->
                registriraj(provider,subject,email,ime,prezime));
    }

}
