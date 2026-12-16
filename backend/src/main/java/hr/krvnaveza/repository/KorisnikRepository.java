package hr.krvnaveza.repository;

import hr.krvnaveza.domain.enums.Uloga;
import hr.krvnaveza.domain.model.Korisnik;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface KorisnikRepository extends JpaRepository<Korisnik, Long> {
    Optional<Korisnik> findByEmail(String email);

    Optional<Korisnik> findByOauthProviderAndOauthSubject(String oauthProvider, String oauthSubject);

    boolean existsByEmail(String email);

    List<Korisnik> findByUloga(Uloga uloga);

    List<Korisnik> findByAktivanTrue(boolean aktivan);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT k FROM Korisnik k WHERE k.userId = :id")
    Optional<Korisnik> findByIdForUpdate(@Param("id") Long id);
}
