package hr.krvnaveza.repository;

import hr.krvnaveza.domain.enums.StatusRezervacije;
import hr.krvnaveza.domain.model.Rezervacija;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RezervacijaRepository extends JpaRepository<Rezervacija, Long> {
    Optional<Rezervacija> findByQrToken(UUID token);
    List<Rezervacija> findByCentar_CenterId(int centerId);

    @Query("""
        SELECT r.pocetak
        FROM Rezervacija r
        WHERE r.darivatelj.userId = :userId
        AND r.status = :status
        ORDER BY r.pocetak ASC 
    """)
    List<OffsetDateTime> dohvatiDatumeDarivanja(@Param("userId") Long userId, @Param("status") StatusRezervacije status);
}
