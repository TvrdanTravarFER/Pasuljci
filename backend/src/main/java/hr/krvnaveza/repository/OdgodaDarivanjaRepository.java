package hr.krvnaveza.repository;

import hr.krvnaveza.domain.model.OdgodaDarivanja;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OdgodaDarivanjaRepository extends JpaRepository<OdgodaDarivanja, Long> {
    boolean existsByDarivatelj_UserIdAndTrajnaTrue(Long userId);
    List<OdgodaDarivanja> findByDarivatelj_UserIdAndTrajnaFalse(Long userId);
}
