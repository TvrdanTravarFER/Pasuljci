package hr.krvnaveza.repository;

import hr.krvnaveza.domain.model.ZahtjevZaUlogu;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ZahtjevZaUloguRepository extends JpaRepository<ZahtjevZaUlogu, Long> {
    boolean existsByKorisnik_UserId(Long userId);
}
