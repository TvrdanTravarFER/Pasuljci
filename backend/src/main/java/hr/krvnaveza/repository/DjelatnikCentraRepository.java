package hr.krvnaveza.repository;

import hr.krvnaveza.domain.model.DjelatnikCentra;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DjelatnikCentraRepository extends JpaRepository<DjelatnikCentra, Long> {
    List<DjelatnikCentra> findByCentar_CenterId(int centarCenterId);
}
