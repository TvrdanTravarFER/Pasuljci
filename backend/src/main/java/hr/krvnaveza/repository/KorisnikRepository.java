package hr.krvnaveza.repository;

import hr.krvnaveza.domain.enums.Uloga;
import hr.krvnaveza.domain.model.Korisnik;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface KorisnikRepository extends JpaRepository<Korisnik, Long> {
    Optional<Korisnik> findByEmail(String email);
    Optional<Korisnik> findByOauthProviderAndOauthSubject(String oauthProvider, String oauthSubject);
    boolean existsByEmail(String email);
    List<Korisnik> findByUloga(Uloga uloga);
    List<Korisnik> findByAktivanTrue(boolean aktivan);
}
